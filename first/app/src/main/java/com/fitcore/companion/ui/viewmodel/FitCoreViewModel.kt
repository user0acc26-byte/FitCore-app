package com.fitcore.companion.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitcore.companion.data.model.AnnouncementItem
import com.fitcore.companion.data.model.AttendanceLog
import com.fitcore.companion.data.model.ChatHistoryTurn
import com.fitcore.companion.data.model.FitnessPlanRequest
import com.fitcore.companion.data.model.FitnessPlanResponse
import com.fitcore.companion.data.model.GymClass
import com.fitcore.companion.data.model.GymFacility
import com.fitcore.companion.data.model.HealthChatRequest
import com.fitcore.companion.data.model.MemberContextPayload
import com.fitcore.companion.data.model.MemberProfile
import com.fitcore.companion.data.model.NotificationItem
import com.fitcore.companion.data.model.PaymentLog
import com.fitcore.companion.data.model.PortalAccountType
import com.fitcore.companion.data.model.ProgressRecordItem
import com.fitcore.companion.data.model.ShopProduct
import com.fitcore.companion.data.model.SubscriptionRecord
import com.fitcore.companion.data.model.TrainerProfile
import com.fitcore.companion.data.model.TrainingScheduleItem
import com.fitcore.companion.data.model.WebsiteUserProfile
import com.fitcore.companion.data.model.WorkoutPlanItem
import com.fitcore.companion.data.remote.FitCoreApiService
import com.fitcore.companion.data.repository.AuthRepository
import com.fitcore.companion.data.repository.FirestoreRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CoachChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)

data class FitCoreUiState(
    val isAuthLoading: Boolean = false,
    val authError: String? = null,
    val isSignedIn: Boolean = false,
    val portalType: PortalAccountType = PortalAccountType.MEMBER,
    val member: MemberProfile? = null,
    val websiteUser: WebsiteUserProfile? = null,
    val passwordUpdateLoading: Boolean = false,
    val passwordUpdateMessage: String? = null,

    val subscriptions: List<SubscriptionRecord> = emptyList(),
    val schedules: List<TrainingScheduleItem> = emptyList(),
    val attendance: List<AttendanceLog> = emptyList(),
    val payments: List<PaymentLog> = emptyList(),
    val workoutPlans: List<WorkoutPlanItem> = emptyList(),
    val progressRecords: List<ProgressRecordItem> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),

    val facilities: List<GymFacility> = emptyList(),
    val classes: List<GymClass> = emptyList(),
    val trainers: List<TrainerProfile> = emptyList(),
    val shopProducts: List<ShopProduct> = emptyList(),
    val announcements: List<AnnouncementItem> = emptyList(),

    val aiPlanLoading: Boolean = false,
    val aiPlanError: String? = null,
    val aiPlanResult: FitnessPlanResponse? = null,

    val coachLoading: Boolean = false,
    val coachError: String? = null,
    val coachMessages: List<CoachChatMessage> = listOf(
        CoachChatMessage(
            id = "welcome",
            isUser = false,
            text = "Ask me about hypertrophy programming, macro targets, recovery protocols, or mobility drills tailored to your FitCore training."
        )
    )
)

class FitCoreViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val firestoreRepository: FirestoreRepository = FirestoreRepository(),
    private val apiService: FitCoreApiService = FitCoreApiService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FitCoreUiState())
    val uiState: StateFlow<FitCoreUiState> = _uiState.asStateFlow()

    private var memberSyncJobs = mutableListOf<Job>()
    private var publicSyncJobs = mutableListOf<Job>()

    init {
        startPublicSync()
        restoreExistingSession()
    }

    private fun restoreExistingSession() {
        val current = authRepository.currentUser ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authError = null) }
            val memberAttempt = runCatching { authRepository.resolveSession(current, PortalAccountType.MEMBER) }
            if (memberAttempt.isSuccess) {
                val res = memberAttempt.getOrThrow()
                onAuthenticated(PortalAccountType.MEMBER, res.member, null)
            } else {
                val webAttempt = runCatching { authRepository.resolveSession(current, PortalAccountType.WEBSITE_USER) }
                if (webAttempt.isSuccess) {
                    val res = webAttempt.getOrThrow()
                    onAuthenticated(PortalAccountType.WEBSITE_USER, null, res.websiteUser)
                } else {
                    _uiState.update { it.copy(isAuthLoading = false) }
                }
            }
        }
    }

    fun signInWithEmail(email: String, password: String, portalType: PortalAccountType) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authError = null) }
            authRepository.signInWithEmail(email, password, portalType)
                .onSuccess { res ->
                    onAuthenticated(res.portalType, res.member, res.websiteUser)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAuthLoading = false, authError = err.message ?: "Authentication failed") }
                }
        }
    }

    fun signUpWebsiteUser(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authError = null) }
            authRepository.signUpWebsiteUser(name, email, password)
                .onSuccess { res ->
                    onAuthenticated(res.portalType, null, res.websiteUser)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAuthLoading = false, authError = err.message ?: "Sign-up failed") }
                }
        }
    }

    fun signInWithGoogle(context: Context, portalType: PortalAccountType) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authError = null) }
            authRepository.signInWithGoogle(context, portalType)
                .onSuccess { res ->
                    onAuthenticated(res.portalType, res.member, res.websiteUser)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAuthLoading = false, authError = err.message ?: "Google Sign-In failed") }
                }
        }
    }

    private fun onAuthenticated(
        portalType: PortalAccountType,
        member: MemberProfile?,
        websiteUser: WebsiteUserProfile?
    ) {
        _uiState.update {
            it.copy(
                isAuthLoading = false,
                authError = null,
                isSignedIn = true,
                portalType = portalType,
                member = member,
                websiteUser = websiteUser
            )
        }
        if (portalType == PortalAccountType.MEMBER && member != null) {
            startMemberSync(member.id, member.authUid)
        }
    }

    private fun startMemberSync(memberId: String, authUid: String) {
        memberSyncJobs.forEach { it.cancel() }
        memberSyncJobs.clear()

        memberSyncJobs += viewModelScope.launch {
            firestoreRepository.observeSubscriptions(memberId, authUid).collect { list ->
                _uiState.update { it.copy(subscriptions = list) }
            }
        }
        memberSyncJobs += viewModelScope.launch {
            firestoreRepository.observeTrainingSchedules(memberId, authUid).collect { list ->
                _uiState.update { it.copy(schedules = list) }
            }
        }
        memberSyncJobs += viewModelScope.launch {
            firestoreRepository.observeAttendance(memberId, authUid).collect { list ->
                _uiState.update { it.copy(attendance = list) }
            }
        }
        memberSyncJobs += viewModelScope.launch {
            firestoreRepository.observePayments(memberId, authUid).collect { list ->
                _uiState.update { it.copy(payments = list) }
            }
        }
        memberSyncJobs += viewModelScope.launch {
            firestoreRepository.observeWorkoutPlans(memberId, authUid).collect { list ->
                _uiState.update { it.copy(workoutPlans = list) }
            }
        }
        memberSyncJobs += viewModelScope.launch {
            firestoreRepository.observeProgressRecords(memberId, authUid).collect { list ->
                _uiState.update { it.copy(progressRecords = list) }
            }
        }
        memberSyncJobs += viewModelScope.launch {
            firestoreRepository.observeNotifications(memberId, authUid).collect { list ->
                _uiState.update { it.copy(notifications = list) }
            }
        }
    }

    private fun startPublicSync() {
        publicSyncJobs.forEach { it.cancel() }
        publicSyncJobs.clear()

        publicSyncJobs += viewModelScope.launch {
            firestoreRepository.observeFacilities().collect { list ->
                _uiState.update { it.copy(facilities = list) }
            }
        }
        publicSyncJobs += viewModelScope.launch {
            firestoreRepository.observeClasses().collect { list ->
                _uiState.update { it.copy(classes = list) }
            }
        }
        publicSyncJobs += viewModelScope.launch {
            firestoreRepository.observeTrainers().collect { list ->
                _uiState.update { it.copy(trainers = list) }
            }
        }
        publicSyncJobs += viewModelScope.launch {
            firestoreRepository.observeShopProducts().collect { list ->
                _uiState.update { it.copy(shopProducts = list) }
            }
        }
        publicSyncJobs += viewModelScope.launch {
            firestoreRepository.observeAnnouncements().collect { list ->
                _uiState.update { it.copy(announcements = list) }
            }
        }
    }

    fun updatePassword(newPassword: String) {
        val memberId = _uiState.value.member?.id.orEmpty()
        viewModelScope.launch {
            _uiState.update { it.copy(passwordUpdateLoading = true, passwordUpdateMessage = null) }
            authRepository.updateMemberPassword(memberId, newPassword)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            passwordUpdateLoading = false,
                            passwordUpdateMessage = "Password updated.",
                            member = state.member?.copy(mustChangePassword = false)
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            passwordUpdateLoading = false,
                            passwordUpdateMessage = err.message ?: "Failed to update password"
                        )
                    }
                }
        }
    }

    fun estimateFitnessPlan(
        fitnessGoal: String,
        targetWeight: Double?,
        weeklyWorkoutDays: Int,
        experienceLevel: String,
        notes: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(aiPlanLoading = true, aiPlanError = null) }
            val tokenResult = authRepository.getIdToken()
            if (tokenResult.isFailure) {
                _uiState.update { it.copy(aiPlanLoading = false, aiPlanError = "Unable to verify Firebase ID token.") }
                return@launch
            }
            val latestWeight = _uiState.value.progressRecords.lastOrNull()?.weight
            val request = FitnessPlanRequest(
                fitnessGoal = fitnessGoal,
                targetWeight = targetWeight,
                weeklyWorkoutDays = weeklyWorkoutDays.coerceIn(3, 6),
                experienceLevel = experienceLevel,
                notes = notes,
                currentWeight = latestWeight
            )
            apiService.generateFitnessPlan(tokenResult.getOrThrow(), request)
                .onSuccess { plan ->
                    _uiState.update { it.copy(aiPlanLoading = false, aiPlanResult = plan) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(aiPlanLoading = false, aiPlanError = err.message ?: "Request failed") }
                }
        }
    }

    fun sendCoachMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isBlank()) return

        val userMsg = CoachChatMessage(id = "u-${System.currentTimeMillis()}", isUser = true, text = trimmed)
        val priorMessages = _uiState.value.coachMessages
        _uiState.update {
            it.copy(
                coachMessages = priorMessages + userMsg,
                coachLoading = true,
                coachError = null
            )
        }

        viewModelScope.launch {
            val tokenResult = authRepository.getIdToken()
            if (tokenResult.isFailure) {
                _uiState.update { it.copy(coachLoading = false, coachError = "Unable to verify Firebase ID token.") }
                return@launch
            }

            val state = _uiState.value
            val latestProgress = state.progressRecords.lastOrNull()
            val memberContext = MemberContextPayload(
                name = state.member?.name ?: state.websiteUser?.displayName.orEmpty(),
                goal = state.member?.goal.orEmpty(),
                latestWeightKg = latestProgress?.weight,
                latestBodyFatPct = latestProgress?.bodyFat,
                activePlanTitle = state.workoutPlans.firstOrNull()?.title.orEmpty()
            )
            val history = priorMessages
                .filter { it.id != "welcome" }
                .map { ChatHistoryTurn(role = if (it.isUser) "user" else "assistant", content = it.text) }

            apiService.sendHealthChat(
                idToken = tokenResult.getOrThrow(),
                requestPayload = HealthChatRequest(
                    message = trimmed,
                    history = history,
                    memberContext = memberContext
                )
            ).onSuccess { response ->
                val assistantMsg = CoachChatMessage(
                    id = "a-${System.currentTimeMillis()}",
                    isUser = false,
                    text = response.reply
                )
                _uiState.update {
                    it.copy(
                        coachLoading = false,
                        coachMessages = it.coachMessages + assistantMsg
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        coachLoading = false,
                        coachError = err.message ?: "Failed to reach FitCore Health Coach"
                    )
                }
            }
        }
    }

    fun signOut() {
        memberSyncJobs.forEach { it.cancel() }
        memberSyncJobs.clear()
        authRepository.signOut()
        _uiState.update {
            FitCoreUiState(
                facilities = it.facilities,
                classes = it.classes,
                trainers = it.trainers,
                shopProducts = it.shopProducts,
                announcements = it.announcements
            )
        }
    }
}
