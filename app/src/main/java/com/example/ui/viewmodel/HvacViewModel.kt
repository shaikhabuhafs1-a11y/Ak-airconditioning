package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AcAiAssistantRepository
import com.example.data.ai.AiRecommendationResult
import com.example.data.firebase.HvacRepository
import com.example.data.model.AmcPlan
import com.example.data.model.AppLanguage
import com.example.data.model.BookingStatus
import com.example.data.model.CompanySettings
import com.example.data.model.DefaultCatalogSeed
import com.example.data.model.HvacService
import com.example.data.model.ServiceBooking
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "HvacViewModel"
private const val STOP_TIMEOUT_MILLIS = 5000L

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class AiChatMessage(
    val isUser: Boolean,
    val text: String,
    val hasImage: Boolean = false,
    val recommendedServiceIds: List<String> = emptyList(),
    val sourceSymptom: String = ""
)

sealed interface AiRecommendationState {
    data object Idle : AiRecommendationState
    data object Loading : AiRecommendationState
    data class Success(val result: AiRecommendationResult, val sourceSymptom: String = "") : AiRecommendationState
    data class Error(val message: String) : AiRecommendationState
}

@OptIn(ExperimentalCoroutinesApi::class)
class HvacViewModel(
    private val repository: HvacRepository,
    private val aiRepository: AcAiAssistantRepository,
    val currentUserId: String,
    val userEmail: String?,
    val isEmailVerified: Boolean,
    val userDisplayName: String?
) : ViewModel() {

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    fun toggleLanguage() {
        _language.value = if (_language.value == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
    }

    private fun <T> Flow<T>.toUiState(errorFallback: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, errorFallback, rootError)
                emit(UiState.Error(rootError.message ?: errorFallback))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val isAdmin: StateFlow<Boolean> = repository.observeIsAdmin(
        userId = currentUserId,
        userEmail = userEmail,
        isEmailVerified = isEmailVerified
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = isEmailVerified && userEmail.equals("shaikhabuhafs1@gmail.com", ignoreCase = true)
    )

    val servicesState: StateFlow<UiState<List<HvacService>>> =
        repository.observeServices().toUiState("Failed to load HVAC services")

    val amcPlansState: StateFlow<UiState<List<AmcPlan>>> =
        repository.observeAmcPlans().toUiState("Failed to load AMC plans")

    val companySettingsState: StateFlow<CompanySettings> =
        repository.observeCompanySettings()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(DefaultCatalogSeed.defaultCompanySettings)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = DefaultCatalogSeed.defaultCompanySettings
            )

    val customerBookingsState: StateFlow<UiState<List<ServiceBooking>>> =
        repository.observeCustomerBookings(currentUserId).toUiState("Failed to load your bookings")

    val adminBookingsState: StateFlow<UiState<List<ServiceBooking>>> =
        isAdmin.flatMapLatest { admin ->
            if (admin) {
                repository.observeAllBookingsForAdmin().map<List<ServiceBooking>, UiState<List<ServiceBooking>>> {
                    UiState.Success(it)
                }
            } else {
                kotlinx.coroutines.flow.flowOf(UiState.Success(emptyList()))
            }
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Failed to observe admin bookings", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load admin bookings"))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    // Track My Booking State
    private val _trackedBookingCode = MutableStateFlow("")
    val trackedBookingCode: StateFlow<String> = _trackedBookingCode.asStateFlow()

    val trackedBookingState: StateFlow<UiState<ServiceBooking?>> =
        combine(_trackedBookingCode, isAdmin) { code, admin -> code to admin }
            .flatMapLatest { (code, admin) ->
                if (code.isBlank()) {
                    kotlinx.coroutines.flow.flowOf<UiState<ServiceBooking?>>(UiState.Success(null))
                } else {
                    repository.observeBookingByCode(code, currentUserId, admin)
                        .map<ServiceBooking?, UiState<ServiceBooking?>> { UiState.Success(it) }
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Track booking listener failed", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to track booking"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(null)
            )

    fun setTrackedBookingCode(code: String) {
        _trackedBookingCode.value = code.trim().uppercase()
    }

    // Transient Action Feedback
    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    // Booking Creation State
    private val _isSubmittingBooking = MutableStateFlow(false)
    val isSubmittingBooking: StateFlow<Boolean> = _isSubmittingBooking.asStateFlow()

    private val _lastCreatedBooking = MutableStateFlow<ServiceBooking?>(null)
    val lastCreatedBooking: StateFlow<ServiceBooking?> = _lastCreatedBooking.asStateFlow()

    fun clearLastCreatedBooking() {
        _lastCreatedBooking.value = null
    }

    // AI Assistant State
    private val _chatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

    private val _streamingReply = MutableStateFlow<String?>(null)
    val streamingReply: StateFlow<String?> = _streamingReply.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _isAiBusy = MutableStateFlow(false)
    val isAiBusy: StateFlow<Boolean> = _isAiBusy.asStateFlow()

    private val _recommendationState = MutableStateFlow<AiRecommendationState>(AiRecommendationState.Idle)
    val recommendationState: StateFlow<AiRecommendationState> = _recommendationState.asStateFlow()

    private val aiHistory = mutableListOf<Content>()

    init {
        viewModelScope.launch {
            if (isEmailVerified && userEmail.equals("shaikhabuhafs1@gmail.com", ignoreCase = true)) {
                repository.seedInitialCatalogIfAdmin()
            }
        }
    }

    fun seedCatalogNow() {
        viewModelScope.launch {
            val result = repository.seedInitialCatalogIfAdmin()
            _actionMessage.value = result.fold(
                onSuccess = { "Catalog & AMC plans synced to Firestore." },
                onFailure = { it.localizedMessage ?: "Failed to sync catalog." }
            )
        }
    }

    fun submitBooking(booking: ServiceBooking) {
        viewModelScope.launch {
            _isSubmittingBooking.value = true
            val result = repository.createBooking(booking)
            _isSubmittingBooking.value = false
            result.fold(
                onSuccess = { created ->
                    _lastCreatedBooking.value = created
                    _trackedBookingCode.value = created.bookingCode
                    _actionMessage.value = "Booking ${created.bookingCode} created!"
                },
                onFailure = { error ->
                    _actionMessage.value = error.localizedMessage ?: "Failed to create booking."
                }
            )
        }
    }

    fun cancelMyBooking(booking: ServiceBooking) {
        viewModelScope.launch {
            val result = repository.cancelCustomerBooking(booking)
            _actionMessage.value = result.fold(
                onSuccess = { "Booking ${booking.bookingCode} cancelled." },
                onFailure = { it.localizedMessage ?: "Could not cancel booking." }
            )
        }
    }

    fun updateBookingAsAdmin(
        booking: ServiceBooking,
        newStatus: BookingStatus,
        technicianName: String,
        technicianPhone: String,
        adminNotes: String,
        adjustedTotalPriceInr: Int? = null
    ) {
        viewModelScope.launch {
            val result = repository.updateBookingAsAdmin(
                booking = booking,
                newStatus = newStatus,
                technicianName = technicianName,
                technicianPhone = technicianPhone,
                adminNotes = adminNotes,
                adjustedTotalPriceInr = adjustedTotalPriceInr
            )
            _actionMessage.value = result.fold(
                onSuccess = { "Updated ${booking.bookingCode} to ${newStatus.value}." },
                onFailure = { it.localizedMessage ?: "Failed to update booking." }
            )
        }
    }

    fun saveService(service: HvacService) {
        viewModelScope.launch {
            val result = repository.saveService(service)
            _actionMessage.value = result.fold(
                onSuccess = { "Saved service: ${service.title}" },
                onFailure = { it.localizedMessage ?: "Failed to save service." }
            )
        }
    }

    fun toggleServiceActive(service: HvacService) {
        viewModelScope.launch {
            val result = repository.toggleServiceActive(service)
            _actionMessage.value = result.fold(
                onSuccess = { "${service.title} is now ${if (!service.active) "enabled" else "disabled"}." },
                onFailure = { it.localizedMessage ?: "Failed to toggle service." }
            )
        }
    }

    fun deleteService(serviceId: String) {
        viewModelScope.launch {
            val result = repository.deleteService(serviceId)
            _actionMessage.value = result.fold(
                onSuccess = { "Service deleted." },
                onFailure = { it.localizedMessage ?: "Failed to delete service." }
            )
        }
    }

    fun saveAmcPlan(plan: AmcPlan) {
        viewModelScope.launch {
            val result = repository.saveAmcPlan(plan)
            _actionMessage.value = result.fold(
                onSuccess = { "Saved AMC Plan: ${plan.name}" },
                onFailure = { it.localizedMessage ?: "Failed to save AMC plan." }
            )
        }
    }

    fun deleteAmcPlan(planId: String) {
        viewModelScope.launch {
            val result = repository.deleteAmcPlan(planId)
            _actionMessage.value = result.fold(
                onSuccess = { "AMC plan deleted." },
                onFailure = { it.localizedMessage ?: "Failed to delete AMC plan." }
            )
        }
    }

    fun saveCompanySettings(settings: CompanySettings) {
        viewModelScope.launch {
            val result = repository.saveCompanySettings(settings)
            _actionMessage.value = result.fold(
                onSuccess = { "Company settings & pricing defaults saved." },
                onFailure = { it.localizedMessage ?: "Failed to save company settings." }
            )
        }
    }

    fun sendAiMessage(userText: String, attachedImage: Bitmap?) {
        val clean = userText.trim()
        if (clean.isBlank() || _isAiBusy.value) return
        val currentServices = (servicesState.value as? UiState.Success)?.data
            ?.takeIf { it.isNotEmpty() }
            ?: DefaultCatalogSeed.defaultServices

        _aiError.value = null
        _isAiBusy.value = true
        _streamingReply.value = ""
        _chatMessages.value = _chatMessages.value + AiChatMessage(
            isUser = true,
            text = clean,
            hasImage = attachedImage != null
        )

        viewModelScope.launch {
            try {
                var finalReply = ""
                aiRepository.streamAssistantReply(
                    history = aiHistory.toList(),
                    userPrompt = clean,
                    attachedImage = attachedImage,
                    availableServices = currentServices,
                    language = _language.value
                ).collect { partial ->
                    finalReply = partial
                    _streamingReply.value = partial
                }
                if (finalReply.isNotBlank()) {
                    aiHistory.add(content("user") { text(clean) })
                    aiHistory.add(content("model") { text(finalReply) })
                    val matchedServices = aiRepository.matchMentionedServices(finalReply, currentServices)
                    _chatMessages.value = _chatMessages.value + AiChatMessage(
                        isUser = false,
                        text = finalReply,
                        recommendedServiceIds = matchedServices.map { it.id },
                        sourceSymptom = clean
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out", e)
                _aiError.value = "AI response timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                _aiError.value = e.localizedMessage ?: "AI request failed."
            } finally {
                _streamingReply.value = null
                _isAiBusy.value = false
            }
        }
    }

    fun requestServiceRecommendation(symptom: String, attachedImage: Bitmap?) {
        val clean = symptom.trim()
        if (clean.isBlank()) return
        val currentServices = (servicesState.value as? UiState.Success)?.data
            ?.takeIf { it.isNotEmpty() }
            ?: DefaultCatalogSeed.defaultServices

        _recommendationState.value = AiRecommendationState.Loading
        viewModelScope.launch {
            try {
                val result = aiRepository.recommendService(
                    symptomDescription = clean,
                    attachedImage = attachedImage,
                    availableServices = currentServices,
                    language = _language.value
                )
                _recommendationState.value = AiRecommendationState.Success(result, clean)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI recommendation timed out", e)
                _recommendationState.value = AiRecommendationState.Error("Recommendation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI recommendation failed", e)
                _recommendationState.value = AiRecommendationState.Error(
                    e.localizedMessage ?: "Unable to generate recommendation."
                )
            }
        }
    }

    fun clearChat() {
        aiHistory.clear()
        _chatMessages.value = emptyList()
        _aiError.value = null
    }
}
