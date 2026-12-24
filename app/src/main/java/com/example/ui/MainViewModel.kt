package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AnimationStyle
import com.example.data.AspectRatioOption
import com.example.data.CreditCalculator
import com.example.data.GenerationProgress
import com.example.data.GenerationRequest
import com.example.data.MediaStorageHelper
import com.example.data.MotionIntensity
import com.example.data.MotionMode
import com.example.data.PhotoMotionRepository
import com.example.data.SubscriptionPlan
import com.example.data.VideoDuration
import com.example.data.VideoQuality
import com.example.data.local.ApiIntegrationEntity
import com.example.data.local.AppDatabase
import com.example.data.local.CreditTransactionEntity
import com.example.data.local.GeneratedVideoEntity
import com.example.data.local.UserAccountEntity
import com.example.data.PlaceholderAiRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateDraftState(
    val sourceImageRef: String = "",
    val title: String = "",
    val prompt: String = "",
    val enhancedPromptNotes: String? = null,
    val isEnhancingPrompt: Boolean = false,
    val motionMode: MotionMode = MotionMode.CINEMATIC_CAMERA,
    val duration: VideoDuration = VideoDuration.FIVE,
    val aspectRatio: AspectRatioOption = AspectRatioOption.PORTRAIT_9_16,
    val quality: VideoQuality = VideoQuality.HD_720,
    val style: AnimationStyle = AnimationStyle.CINEMATIC,
    val motionIntensity: MotionIntensity = MotionIntensity.MEDIUM,
    val isGenerating: Boolean = false,
    val generationProgress: GenerationProgress? = null,
    val errorMessage: String? = null
) {
    val estimatedCost: Int
        get() = CreditCalculator.calculate(duration, quality, style)
}

sealed interface AppEvent {
    data class ShowMessage(val message: String, val isError: Boolean = false) : AppEvent
    data class OpenVideoResult(val videoId: String) : AppEvent
    data class LaunchShareIntent(val intent: android.content.Intent) : AppEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: PhotoMotionRepository
) : ViewModel() {

    private val _activeUserId = MutableStateFlow<String?>(null)
    val activeUserId: StateFlow<String?> = _activeUserId.asStateFlow()

    val aiStatusNotice: String = repository.aiRepository.statusBannerText

    val currentUser: StateFlow<UserAccountEntity?> = _activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(null) else repository.observeUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userVideos: StateFlow<List<GeneratedVideoEntity>> = _activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repository.observeVideosForUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTransactions: StateFlow<List<CreditTransactionEntity>> = _activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repository.observeTransactionsForUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers = repository.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVideos = repository.observeAllVideos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appStats = repository.observeAppStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.data.AppStats())

    val apiIntegrations = repository.observeIntegrations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _draft = MutableStateFlow(CreateDraftState())
    val draft: StateFlow<CreateDraftState> = _draft.asStateFlow()

    private val _events = MutableSharedFlow<AppEvent>()
    val events: SharedFlow<AppEvent> = _events.asSharedFlow()

    private var generationJob: Job? = null

    init {
        viewModelScope.launch {
            val demo = repository.getDefaultDemoUser()
            _activeUserId.value = demo?.id
        }
    }

    fun observeVideoById(videoId: String) = repository.observeVideoById(videoId)

    fun canClaimDaily(user: UserAccountEntity): Boolean = repository.canClaimDailyCredits(user)

    fun onPhotoPicked(context: Context, uri: Uri) {
        viewModelScope.launch {
            val res = MediaStorageHelper.copyPickedImageToInternal(context, uri)
            res.onSuccess { path ->
                _draft.update { it.copy(sourceImageRef = path, errorMessage = null) }
                _events.emit(AppEvent.ShowMessage("Photo uploaded and ready to animate."))
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Failed to load selected photo."
                _draft.update { it.copy(errorMessage = msg) }
                _events.emit(AppEvent.ShowMessage(msg, isError = true))
            }
        }
    }

    fun useSamplePhoto(drawableRef: String, suggestedPrompt: String? = null, mode: MotionMode? = null) {
        _draft.update {
            it.copy(
                sourceImageRef = drawableRef,
                prompt = suggestedPrompt ?: it.prompt,
                motionMode = mode ?: it.motionMode,
                errorMessage = null
            )
        }
    }

    fun removePhoto() {
        _draft.update { it.copy(sourceImageRef = "", errorMessage = null) }
    }

    fun updateTitle(value: String) {
        _draft.update { it.copy(title = value) }
    }

    fun updatePrompt(value: String) {
        _draft.update { it.copy(prompt = value, errorMessage = null) }
    }

    fun updateMotionMode(mode: MotionMode) {
        _draft.update { it.copy(motionMode = mode) }
    }

    fun updateDuration(duration: VideoDuration) {
        _draft.update { it.copy(duration = duration) }
    }

    fun updateAspectRatio(ratio: AspectRatioOption) {
        _draft.update { it.copy(aspectRatio = ratio) }
    }

    fun updateQuality(quality: VideoQuality) {
        _draft.update { it.copy(quality = quality) }
    }

    fun updateStyle(style: AnimationStyle) {
        _draft.update { it.copy(style = style) }
    }

    fun updateIntensity(intensity: MotionIntensity) {
        _draft.update { it.copy(motionIntensity = intensity) }
    }

    fun applyPreset(prompt: String, mode: MotionMode, style: AnimationStyle) {
        _draft.update { it.copy(prompt = prompt, motionMode = mode, style = style, errorMessage = null) }
    }

    fun enhancePromptWithAi() {
        val current = _draft.value
        if (current.isEnhancingPrompt) return
        viewModelScope.launch {
            _draft.update { it.copy(isEnhancingPrompt = true, errorMessage = null) }
            val result = repository.aiRepository.enhancePrompt(
                rawPrompt = current.prompt,
                mode = current.motionMode,
                style = current.style
            )
            result.onSuccess { res ->
                _draft.update {
                    it.copy(
                        prompt = res.enhancedPrompt,
                        enhancedPromptNotes = res.directorNotes,
                        isEnhancingPrompt = false
                    )
                }
            }.onFailure { err ->
                _draft.update {
                    it.copy(
                        isEnhancingPrompt = false,
                        errorMessage = err.localizedMessage ?: "Prompt enhancement failed."
                    )
                }
            }
        }
    }

    fun startGeneration() {
        val uid = _activeUserId.value
        if (uid == null) {
            viewModelScope.launch {
                _events.emit(AppEvent.ShowMessage("Please sign in to generate videos.", isError = true))
            }
            return
        }
        val state = _draft.value
        if (state.isGenerating) return
        if (state.sourceImageRef.isBlank()) {
            _draft.update { it.copy(errorMessage = "Please upload or pick a photo first.") }
            return
        }

        generationJob = viewModelScope.launch {
            _draft.update {
                it.copy(
                    isGenerating = true,
                    errorMessage = null,
                    generationProgress = GenerationProgress("Starting", "Validating credits and photo…", 0.06f)
                )
            }
            val request = GenerationRequest(
                sourceImageRef = state.sourceImageRef,
                title = state.title,
                prompt = state.prompt,
                motionMode = state.motionMode,
                duration = state.duration,
                aspectRatio = state.aspectRatio,
                quality = state.quality,
                style = state.style,
                motionIntensity = state.motionIntensity
            )
            val result = repository.generateAndSaveVideo(uid, request) { progress ->
                _draft.update { it.copy(generationProgress = progress) }
            }
            result.onSuccess { video ->
                _draft.update { it.copy(isGenerating = false, generationProgress = null, errorMessage = null) }
                _events.emit(AppEvent.OpenVideoResult(video.id))
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Generation failed."
                _draft.update { it.copy(isGenerating = false, generationProgress = null, errorMessage = msg) }
                _events.emit(AppEvent.ShowMessage(msg, isError = true))
            }
        }
    }

    fun cancelGeneration() {
        generationJob?.cancel()
        generationJob = null
        _draft.update { it.copy(isGenerating = false, generationProgress = null) }
    }

    fun loadForRegeneration(video: GeneratedVideoEntity) {
        val mode = MotionMode.entries.firstOrNull { it.label == video.motionMode } ?: MotionMode.CINEMATIC_CAMERA
        val style = AnimationStyle.entries.firstOrNull { it.label == video.style } ?: AnimationStyle.CINEMATIC
        val intensity = MotionIntensity.entries.firstOrNull { it.label == video.motionIntensity } ?: MotionIntensity.MEDIUM
        val duration = VideoDuration.entries.firstOrNull { it.seconds == video.durationSeconds } ?: VideoDuration.FIVE
        val ratio = AspectRatioOption.entries.firstOrNull { it.label == video.aspectRatio } ?: AspectRatioOption.PORTRAIT_9_16
        val quality = VideoQuality.entries.firstOrNull { it.label == video.quality } ?: VideoQuality.HD_720
        _draft.value = CreateDraftState(
            sourceImageRef = video.sourceImageRef,
            title = "${video.title} v2",
            prompt = video.prompt,
            motionMode = mode,
            duration = duration,
            aspectRatio = ratio,
            quality = quality,
            style = style,
            motionIntensity = intensity
        )
    }

    fun toggleSaveVideo(video: GeneratedVideoEntity) {
        viewModelScope.launch {
            repository.toggleSaveToGallery(video.id, video.savedToGallery)
            _events.emit(
                AppEvent.ShowMessage(
                    if (video.savedToGallery) "Removed from Saved Gallery."
                    else "Saved to your gallery."
                )
            )
        }
    }

    fun deleteVideo(videoId: String, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.deleteVideo(videoId)
            _events.emit(AppEvent.ShowMessage("Video deleted."))
            onDone?.invoke()
        }
    }

    fun exportSnapshotToGallery(context: Context, video: GeneratedVideoEntity) {
        viewModelScope.launch {
            val result = MediaStorageHelper.saveSnapshotToGallery(
                context = context,
                sourceRef = video.sourceImageRef,
                title = video.title,
                styleLabel = video.style,
                ratioLabel = video.aspectRatio
            )
            result.onSuccess { msg -> _events.emit(AppEvent.ShowMessage(msg)) }
                .onFailure { err ->
                    _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Export failed.", isError = true))
                }
        }
    }

    fun shareVideoPreview(context: Context, video: GeneratedVideoEntity) {
        viewModelScope.launch {
            val result = MediaStorageHelper.createShareIntent(
                context = context,
                sourceRef = video.sourceImageRef,
                title = video.title,
                prompt = video.prompt,
                styleLabel = video.style,
                ratioLabel = video.aspectRatio
            )
            result.onSuccess { intent -> _events.emit(AppEvent.LaunchShareIntent(intent)) }
                .onFailure { err ->
                    _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Share failed.", isError = true))
                }
        }
    }

    fun claimDailyCredits() {
        val uid = _activeUserId.value ?: return
        viewModelScope.launch {
            repository.claimDailyCredits(uid)
                .onSuccess { newBal ->
                    _events.emit(AppEvent.ShowMessage("+15 daily credits claimed! Balance: $newBal"))
                }
                .onFailure { err ->
                    _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Already claimed.", isError = true))
                }
        }
    }

    fun selectSubscriptionPlan(plan: SubscriptionPlan) {
        val uid = _activeUserId.value ?: return
        viewModelScope.launch {
            repository.selectPlan(uid, plan)
                .onSuccess {
                    _events.emit(
                        AppEvent.ShowMessage("${plan.displayName} activated (billing preview).")
                    )
                }
                .onFailure { err ->
                    _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Upgrade failed.", isError = true))
                }
        }
    }

    fun signIn(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.signIn(email, password)
                .onSuccess { user ->
                    _activeUserId.value = user.id
                    _events.emit(AppEvent.ShowMessage("Welcome back, ${user.name}!"))
                    onSuccess()
                }
                .onFailure { err -> onError(err.localizedMessage ?: "Login failed.") }
        }
    }

    fun signUp(name: String, email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.signUp(name, email, password)
                .onSuccess { user ->
                    _activeUserId.value = user.id
                    _events.emit(AppEvent.ShowMessage("Account created with 40 free credits!"))
                    onSuccess()
                }
                .onFailure { err -> onError(err.localizedMessage ?: "Sign up failed.") }
        }
    }

    fun resetPassword(email: String, newPassword: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.resetPassword(email, newPassword)
                .onSuccess {
                    _events.emit(AppEvent.ShowMessage("Password updated locally. You can log in now."))
                    onSuccess()
                }
                .onFailure { err -> onError(err.localizedMessage ?: "Password reset failed.") }
        }
    }

    fun signOut() {
        _activeUserId.value = null
    }

    fun updateDisplayName(name: String) {
        val uid = _activeUserId.value ?: return
        viewModelScope.launch {
            repository.updateProfileName(uid, name)
                .onSuccess { _events.emit(AppEvent.ShowMessage("Profile updated.")) }
                .onFailure { err -> _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Update failed.", isError = true)) }
        }
    }

    fun adminAdjustCredits(userId: String, delta: Int, note: String) {
        viewModelScope.launch {
            repository.adminAdjustCredits(userId, delta, note)
                .onSuccess { bal -> _events.emit(AppEvent.ShowMessage("Updated credits to $bal.")) }
                .onFailure { err -> _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Update failed.", isError = true)) }
        }
    }

    fun adminToggleActive(user: UserAccountEntity) {
        viewModelScope.launch {
            repository.adminToggleUserActive(user)
            _events.emit(
                AppEvent.ShowMessage("${user.name} ${if (user.active) "paused" else "activated"}.")
            )
        }
    }

    fun adminToggleRole(user: UserAccountEntity) {
        viewModelScope.launch {
            repository.adminToggleUserRole(user)
            _events.emit(AppEvent.ShowMessage("Updated role for ${user.name}."))
        }
    }

    fun updateApiEndpoint(item: ApiIntegrationEntity, endpoint: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateApiEndpoint(item, endpoint, enabled)
            _events.emit(AppEvent.ShowMessage("Saved ${item.providerName} settings."))
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = AppDatabase.getInstance(context)
                val repo = PhotoMotionRepository(db, PlaceholderAiRepository())
                MainViewModel(repo)
            }
        }
    }
}
