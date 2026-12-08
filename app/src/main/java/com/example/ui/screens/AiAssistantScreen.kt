package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.HvacService
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.viewmodel.AiChatMessage
import com.example.ui.viewmodel.AiRecommendationState
import com.example.util.loadScaledBitmapFromUri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    services: List<HvacService>,
    language: AppLanguage,
    chatMessages: List<AiChatMessage>,
    streamingReply: String?,
    isAiBusy: Boolean,
    aiError: String?,
    recommendationState: AiRecommendationState,
    onSendMessage: (String, Bitmap?) -> Unit,
    onRequestRecommendation: (String, Bitmap?) -> Unit,
    onClearChat: () -> Unit,
    onBookRecommendedService: (HvacService) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var promptInput by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            attachedBitmap = uri?.let { loadScaledBitmapFromUri(context, it, 1024) }
        }
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Safety Disclaimer Banner
        Surface(
            color = AmberSoft.copy(alpha = 0.8f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (language == AppLanguage.HI)
                        "AI केवल प्रारंभिक सुझाव देता है — सटीक जांच के लिए प्रमाणित टेक्नीशियन विजिट बुक करें।"
                    else
                        "AI provides preliminary guidance only & cannot diagnose faults with certainty. Book a technician inspection when needed.",
                    style = MaterialTheme.typography.labelSmall,
                    color = NavyPrimary
                )
            }
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("AC & Inquiry Chat", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("ai_tab_chat")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Service Recommender", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("ai_tab_recommender")
            )
        }

        if (selectedTab == 0) {
            val quickPrompts = listOf(
                "My Split AC is blowing warm air",
                "Water dripping from indoor AC unit",
                "Difference between General Service & Deep Cleaning?",
                "What is included in your AMC plans?"
            )

            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (chatMessages.isEmpty() && streamingReply == null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SkyBlueSoft.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.SmartToy, contentDescription = null, tint = NavyPrimary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "AK Airconditioner AI Assistant",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "Ask about AC symptoms, error codes (you can attach a photo!), General Servicing vs Deep Cleaning, installation requirements, or AMC benefits.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(quickPrompts) { prompt ->
                                    AssistChip(
                                        onClick = { onSendMessage(prompt, null) },
                                        label = { Text(prompt, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }

                    items(chatMessages) { msg ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (msg.isUser) NavyPrimary else MaterialTheme.colorScheme.surface,
                            border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (msg.isUser) "You${if (msg.hasImage) " (Photo attached)" else ""}" else "AK AI Assistant",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg.isUser) PureWhite.copy(alpha = 0.75f) else SkyBluePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isUser) PureWhite else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (streamingReply != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, SkyBluePrimary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("AK AI Assistant • typing...", style = MaterialTheme.typography.labelSmall, color = SkyBluePrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = streamingReply.ifBlank { "Analyzing your AC question..." },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    aiError?.let { err ->
                        item {
                            Surface(color = CoralSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(err, color = CoralAlert, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                }

                // Input Bar
                Surface(
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (attachedBitmap != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("AC photo ready to inspect", style = MaterialTheme.typography.labelSmall, color = SkyBluePrimary)
                                IconButton(onClick = { attachedBitmap = null }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove photo", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.testTag("ai_attach_photo_button")
                            ) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Attach AC photo", tint = SkyBluePrimary)
                            }
                            OutlinedTextField(
                                value = promptInput,
                                onValueChange = { promptInput = it },
                                placeholder = { Text("Describe AC issue or ask...") },
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_chat_input")
                            )
                            Button(
                                onClick = {
                                    val msg = promptInput
                                    val img = attachedBitmap
                                    promptInput = ""
                                    attachedBitmap = null
                                    onSendMessage(msg, img)
                                },
                                enabled = promptInput.isNotBlank() && !isAiBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("ai_send_button")
                            ) {
                                if (isAiBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = PureWhite, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                                }
                            }
                        }
                        if (chatMessages.isNotEmpty()) {
                            TextButton(onClick = onClearChat, modifier = Modifier.align(Alignment.End)) {
                                Text("Clear Conversation", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        } else {
            var symptomText by remember { mutableStateOf("") }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SkyBluePrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Smart AC Service Recommender", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "Tell us what your AC is doing (or attach a photo). Gemini will match the best AK Airconditioner service from our live catalog.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = symptomText,
                                onValueChange = { symptomText = it },
                                label = { Text("Describe AC symptoms (e.g., bad smell, low cooling, noise)") },
                                minLines = 3,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_symptom_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (attachedBitmap == null) "Attach Photo" else "Photo Ready")
                                }
                                Button(
                                    onClick = { onRequestRecommendation(symptomText, attachedBitmap) },
                                    enabled = symptomText.isNotBlank() && recommendationState !is AiRecommendationState.Loading,
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ai_recommend_button")
                                ) {
                                    Text("Find Service")
                                }
                            }
                        }
                    }
                }

                item {
                    when (recommendationState) {
                        is AiRecommendationState.Idle -> {}
                        is AiRecommendationState.Loading -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        is AiRecommendationState.Error -> {
                            Surface(color = CoralSoft, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(recommendationState.message, color = CoralAlert, modifier = Modifier.padding(14.dp))
                            }
                        }
                        is AiRecommendationState.Success -> {
                            val res = recommendationState.result
                            val matchedService = services.firstOrNull {
                                it.title.equals(res.recommendedServiceTitle, ignoreCase = true)
                            } ?: services.firstOrNull {
                                it.title.contains(res.recommendedServiceTitle, ignoreCase = true)
                            }

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SkyBlueSoft.copy(alpha = 0.5f),
                                border = BorderStroke(1.5.dp, SkyBluePrimary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Recommended Service • ${res.urgencyLevel}", style = MaterialTheme.typography.labelMedium, color = SkyBluePrimary, fontWeight = FontWeight.Bold)
                                    Text(res.recommendedServiceTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)
                                    Text(res.reason, style = MaterialTheme.typography.bodyMedium)
                                    if (res.safeChecklist.isNotEmpty()) {
                                        Text("Safe Checks Before Technician Arrives:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        res.safeChecklist.forEach { tip ->
                                            Text("• $tip", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    Text(res.technicianNotice, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    if (matchedService != null) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Button(
                                            onClick = { onBookRecommendedService(matchedService) },
                                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Book ${matchedService.title}")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
