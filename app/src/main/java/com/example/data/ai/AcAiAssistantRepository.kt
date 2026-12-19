package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AppLanguage
import com.example.data.model.HvacService
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AcAiAssistantRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class AiRecommendationResult(
    val recommendedServiceTitle: String,
    val reason: String,
    val safeChecklist: List<String>,
    val urgencyLevel: String,
    val technicianNotice: String
)

class AcAiAssistantRepository {
    private val systemPrompt = content {
        text(
            """
            You are the helpful AI AC & HVAC Service Assistant for AK Airconditioning in Pune, Maharashtra, India (Phone/WhatsApp: +91 7057055877).
            When a customer describes an AC problem (such as "not cooling", "making strange noises", "water leaking", or "bad smell"):
            1. Start with a brief empathetic summary of likely common causes (using cautious phrasing like "may indicate" or "common causes include").
            2. Provide 2 to 4 SAFE, basic homeowner troubleshooting steps (e.g., check MCB/power switch, verify Cool mode & temperature on remote, clean washable indoor dust filter, ensure indoor/outdoor airflow isn't blocked).
            3. Recommend the single best matching service (and optionally 1 alternative) from the AK Airconditioning catalog using its EXACT title verbatim so the app can link directly to booking.
            4. Keep responses concise, scannable, and practical. Also answer AMC, installation, and pricing questions using the live INR catalog provided.

            CRITICAL SAFETY RULES:
            - NEVER claim to diagnose an AC fault with certainty.
            - NEVER advise customers to open sealed electrical panels, touch capacitors/wiring, handle refrigerant gas, bypass fuses, or climb unsafe ledges/balconies.
            - Always recommend an on-site inspection by a certified AK Airconditioning technician whenever electrical, compressor, PCB, refrigerant leak, ice buildup, or burning smell issues are mentioned.
            - If the user writes in Hindi or selects Hindi, respond clearly in Hindi (Devanagari) with simple everyday terms while still keeping the recommended service's exact English title in parentheses if helpful.
            """.trimIndent()
        )
    }

    private val recommendationSchema = Schema.obj(
        properties = mapOf(
            "recommendedServiceTitle" to Schema.string(description = "Exact matching service title from the provided list"),
            "reason" to Schema.string(description = "Brief explanation why this service fits the customer's symptom"),
            "safeChecklist" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 safe, non-invasive homeowner troubleshooting checks"
            ),
            "urgencyLevel" to Schema.enumeration(
                values = listOf("Routine", "Soon (24-48 hrs)", "Urgent Inspection"),
                description = "Suggested inspection urgency"
            ),
            "technicianNotice" to Schema.string(
                description = "Clear disclaimer stating AI cannot confirm a fault and recommending technician inspection"
            )
        )
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private fun createStructuredModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = recommendationSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryStructuredModel by lazy {
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackStructuredModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary AI model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary AI model transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun matchMentionedServices(
        replyText: String,
        availableServices: List<HvacService>
    ): List<HvacService> {
        val active = availableServices.filter { it.active }
        if (replyText.isBlank() || active.isEmpty()) return emptyList()
        val normalizedReply = replyText.lowercase()
        val matched = active
            .sortedByDescending { it.title.length }
            .filter { svc ->
                svc.title.isNotBlank() && normalizedReply.contains(svc.title.lowercase())
            }
            .distinctBy { it.id }
            .take(2)
        if (matched.isNotEmpty()) return matched

        // Fallback keyword heuristics only if the model phrased a service slightly differently
        val fallbackTitle = when {
            "gas" in normalizedReply || "refrigerant" in normalizedReply -> "AC Gas Refilling"
            "deep clean" in normalizedReply || "jet" in normalizedReply -> "AC Deep Cleaning"
            "install" in normalizedReply && "un" !in normalizedReply -> "AC Installation"
            "uninstall" in normalizedReply -> "AC Uninstallation"
            "amc" in normalizedReply || "annual maintenance" in normalizedReply -> "Annual Maintenance Contract (AMC)"
            "servicing" in normalizedReply || "filter" in normalizedReply -> "AC General Servicing"
            "repair" in normalizedReply || "noise" in normalizedReply || "inspect" in normalizedReply -> "AC Repair"
            else -> null
        }
        return if (fallbackTitle != null) {
            listOfNotNull(active.firstOrNull { it.title.equals(fallbackTitle, ignoreCase = true) })
        } else {
            emptyList()
        }
    }

    fun streamAssistantReply(
        history: List<Content>,
        userPrompt: String,
        attachedImage: Bitmap?,
        availableServices: List<HvacService>,
        language: AppLanguage
    ): Flow<String> = flow {
        val catalogSummary = availableServices
            .filter { it.active }
            .joinToString("\n") { "- ${it.title} (₹${it.basePriceInr}): ${it.description}" }

        val enrichedPrompt = buildString {
            appendLine("Preferred response language: ${if (language == AppLanguage.HI) "Hindi (हिंदी)" else "English"}")
            if (catalogSummary.isNotBlank()) {
                appendLine("Current AK Airconditioning Active Services & Base Rates (INR):")
                appendLine(catalogSummary)
            }
            appendLine("Customer Question / AC Symptom:")
            append(userPrompt)
        }

        val userMessageContent = content("user") {
            if (attachedImage != null) {
                image(attachedImage)
            }
            text(enrichedPrompt)
        }

        val fullReply = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessageContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
            buffer.toString()
        }
        if (fullReply.isBlank()) {
            throw IllegalStateException("AI assistant returned an empty response.")
        }
    }

    suspend fun recommendService(
        symptomDescription: String,
        attachedImage: Bitmap?,
        availableServices: List<HvacService>,
        language: AppLanguage
    ): AiRecommendationResult {
        val activeServices = availableServices.filter { it.active }
        val catalogDetails = activeServices.joinToString("\n") { "- ${it.title} (₹${it.basePriceInr}): ${it.description}" }
        val prompt = content {
            if (attachedImage != null) {
                image(attachedImage)
            }
            text(
                """
                Language: ${if (language == AppLanguage.HI) "Hindi" else "English"}.
                Available AK Airconditioning active services:
                $catalogDetails
                Customer AC problem: "$symptomDescription"
                Pick the single most relevant service title verbatim from the available list, explain why it fits, list 2-4 safe basic non-invasive troubleshooting checks the homeowner can try safely first, set urgencyLevel, and remind the customer that a certified AK Airconditioning technician inspection is needed for an accurate diagnosis.
                """.trimIndent()
            )
        }

        val jsonString = runWithFallback(primaryStructuredModel, fallbackStructuredModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("AI recommender returned empty JSON.")
        }
        val json = JSONObject(jsonString)
        val checklistArray = json.optJSONArray("safeChecklist")
        val checklist = if (checklistArray != null) {
            (0 until checklistArray.length()).mapNotNull { idx ->
                checklistArray.optString(idx).takeIf { it.isNotBlank() }
            }
        } else emptyList()

        return AiRecommendationResult(
            recommendedServiceTitle = json.optString("recommendedServiceTitle", "AC Repair"),
            reason = json.optString("reason", ""),
            safeChecklist = checklist,
            urgencyLevel = json.optString("urgencyLevel", "Soon (24-48 hrs)"),
            technicianNotice = json.optString(
                "technicianNotice",
                "AI suggestions are preliminary only. Please schedule an AK Airconditioning technician for proper inspection."
            )
        )
    }
}
