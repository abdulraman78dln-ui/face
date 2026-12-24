package com.example.data

import kotlinx.coroutines.delay

/**
 * Single AI boundary for PhotoMotion AI.
 *
 * Firebase setup was declined, so [PlaceholderAiRepository] supplies clearly labeled
 * sample previews without calling Gemini or embedding any API key. Enable Firebase to
 * swap this binding for a Firebase AI Logic implementation.
 */
interface AiRepository {
    val isFirebaseConnected: Boolean
    val statusBannerText: String

    suspend fun enhancePrompt(
        rawPrompt: String,
        mode: MotionMode,
        style: AnimationStyle
    ): Result<AiEnhancedPromptResult>

    suspend fun generateVideoPreview(
        request: GenerationRequest,
        onProgress: suspend (GenerationProgress) -> Unit
    ): Result<VideoGenerationResult>
}

class PlaceholderAiRepository : AiRepository {
    override val isFirebaseConnected: Boolean = false
    override val statusBannerText: String =
        "Sample preview mode — AI video & prompt generation require Firebase to connect Gemini."

    override suspend fun enhancePrompt(
        rawPrompt: String,
        mode: MotionMode,
        style: AnimationStyle
    ): Result<AiEnhancedPromptResult> {
        delay(550)
        val base = rawPrompt.trim().ifBlank { mode.promptHint }
        val cameraCue = when (mode) {
            MotionMode.CINEMATIC_CAMERA -> "slow 35mm gimbal push-in with subtle foreground parallax"
            MotionMode.FACE_MOVEMENT -> "locked portrait framing with lifelike micro-expressions and natural blinks"
            MotionMode.BODY_MOVEMENT -> "fluid tracking shot following authentic full-body momentum"
            MotionMode.TALKING_PHOTO -> "soft key-light closeup preserving facial identity and speech rhythm"
            MotionMode.SMILE_EXPRESSION -> "warm studio glow easing into a genuine, unforced smile"
            MotionMode.BACKGROUND_ANIM -> "steady subject focus while sky, mist, and ambient reflections drift softly"
            MotionMode.PORTRAIT_ANIM -> "editorial rim lighting sweeping gently across the silhouette"
            MotionMode.AI_ANIMATION -> "stylized motion curves with luminous rim highlights"
            MotionMode.IMAGE_TO_VIDEO -> "balanced handheld drift bringing natural life to the entire frame"
        }
        val styleCue = when (style) {
            AnimationStyle.REALISTIC -> "photorealistic skin texture, natural depth of field, filmic motion blur"
            AnimationStyle.CINEMATIC -> "anamorphic lens sheen, teal-violet shadow contrast, balanced color grading"
            AnimationStyle.ANIME -> "crisp cel-lit highlights, drifting light motes, expressive twilight palette"
            AnimationStyle.THREE_D -> "volumetric softbox shading, smooth 3D camera arc, tactile depth layering"
        }
        return Result.success(
            AiEnhancedPromptResult(
                enhancedPrompt = "[Sample Preview] $base — Directed with $cameraCue, $styleCue.",
                directorNotes = "[Sample Preview] Connect Firebase AI Logic to unlock live Gemini prompt enhancement and multimodal scene direction.",
                isSamplePreview = true
            )
        )
    }

    override suspend fun generateVideoPreview(
        request: GenerationRequest,
        onProgress: suspend (GenerationProgress) -> Unit
    ): Result<VideoGenerationResult> {
        val stages = listOf(
            GenerationProgress(
                "Preparing source photo",
                "Checking ${request.aspectRatio.label} framing and resolution…",
                0.18f
            ),
            GenerationProgress(
                "Planning ${request.motionMode.label}",
                "Building sample camera path for ${request.style.label} style…",
                0.45f
            ),
            GenerationProgress(
                "Composing motion preview",
                "Applying ${request.motionIntensity.label.lowercase()} intensity kinetic choreography…",
                0.76f
            ),
            GenerationProgress(
                "Finalizing ${request.quality.label} preview",
                "Packaging ${request.duration.label} interactive motion preview…",
                0.96f
            )
        )
        for (stage in stages) {
            onProgress(stage)
            delay(500)
        }
        onProgress(GenerationProgress("Preview ready", "Opening interactive player…", 1f))
        val enhanced = enhancePrompt(request.prompt, request.motionMode, request.style).getOrNull()
        return Result.success(
            VideoGenerationResult(
                enhancedPrompt = enhanced?.enhancedPrompt
                    ?: "[Sample Preview] ${request.prompt}",
                directorNotes = "[Sample Preview] Interactive motion preview rendered locally on your photo. Enable Firebase to connect cloud AI generation.",
                isSamplePreview = true
            )
        )
    }
}
