package com.example.data

enum class MotionMode(val label: String, val shortDesc: String, val promptHint: String) {
    IMAGE_TO_VIDEO(
        "Image to Video",
        "Natural full-scene motion",
        "Smoothly bring this photo to life with realistic ambient motion."
    ),
    AI_ANIMATION(
        "AI Animation",
        "Expressive stylized movement",
        "Animate the scene with fluid cinematic energy and glowing light."
    ),
    FACE_MOVEMENT(
        "Face Movement",
        "Subtle realistic head & eye motion",
        "Add gentle realistic blinking, slight head tilt, and soft breathing."
    ),
    BODY_MOVEMENT(
        "Body Movement",
        "Natural posture & walk cycle",
        "Make this person walk naturally forward with confident posture."
    ),
    TALKING_PHOTO(
        "Talking Photo",
        "Natural lip & expression sync",
        "Animate subtle talking expressions and expressive eye contact."
    ),
    CINEMATIC_CAMERA(
        "Cinematic Camera",
        "Dolly zoom, pan & parallax",
        "Slow dramatic camera push-in with depth parallax like a movie scene."
    ),
    SMILE_EXPRESSION(
        "Smile & Mood",
        "Warm smile & facial emotion",
        "Make this person smile warmly and look naturally toward the camera."
    ),
    BACKGROUND_ANIM(
        "Background Motion",
        "Sky, clouds, lights & bokeh",
        "Animate drifting clouds, shimmering reflections, and glowing bokeh."
    ),
    PORTRAIT_ANIM(
        "Portrait Living",
        "Studio portrait micro-motion",
        "Give this portrait lifelike studio presence with soft light sweeps."
    )
}

enum class VideoDuration(val seconds: Int, val label: String, val creditMultiplier: Int) {
    FIVE(5, "5s", 0),
    TEN(10, "10s", 4),
    FIFTEEN(15, "15s", 8)
}

enum class AspectRatioOption(val label: String, val ratioValue: Float, val subtitle: String) {
    PORTRAIT_9_16("9:16", 9f / 16f, "Reels / TikTok"),
    LANDSCAPE_16_9("16:9", 16f / 9f, "YouTube / Wide"),
    SQUARE_1_1("1:1", 1f, "Feed / Post")
}

enum class VideoQuality(val label: String, val creditAddon: Int) {
    SD_480("480p", 0),
    HD_720("720p", 3),
    FHD_1080("1080p", 6)
}

enum class AnimationStyle(val label: String, val creditAddon: Int) {
    REALISTIC("Realistic", 0),
    CINEMATIC("Cinematic", 2),
    ANIME("Anime", 2),
    THREE_D("3D", 4)
}

enum class MotionIntensity(val label: String, val amplitude: Float) {
    LOW("Low", 0.45f),
    MEDIUM("Medium", 0.85f),
    HIGH("High", 1.35f)
}

enum class SubscriptionPlan(
    val id: String,
    val displayName: String,
    val monthlyPrice: String,
    val yearlyPrice: String,
    val monthlyCredits: Int,
    val maxQuality: String,
    val highlights: List<String>
) {
    FREE(
        id = "Free",
        displayName = "Free Starter",
        monthlyPrice = "$0",
        yearlyPrice = "$0",
        monthlyCredits = 40,
        maxQuality = "720p",
        highlights = listOf(
            "40 welcome credits",
            "15 daily free credits",
            "5s & 10s exports",
            "Standard queue"
        )
    ),
    PRO(
        id = "Pro",
        displayName = "Pro Creator",
        monthlyPrice = "$19",
        yearlyPrice = "$15",
        monthlyCredits = 450,
        maxQuality = "1080p",
        highlights = listOf(
            "450 credits every month",
            "All 9 AI motion modes",
            "Up to 15s & 1080p HD",
            "Priority rendering & no watermark"
        )
    ),
    STUDIO(
        id = "Studio",
        displayName = "Studio Unlimited",
        monthlyPrice = "$49",
        yearlyPrice = "$39",
        monthlyCredits = 1600,
        maxQuality = "1080p Pro",
        highlights = listOf(
            "1,600 credits every month",
            "Commercial usage license",
            "Batch export & API access",
            "Dedicated admin & team controls"
        )
    )
}

enum class UserRole(val key: String) {
    USER("USER"),
    ADMIN("ADMIN")
}

object CreditCalculator {
    private const val BASE_COST = 5

    fun calculate(
        duration: VideoDuration,
        quality: VideoQuality,
        style: AnimationStyle
    ): Int = BASE_COST + duration.creditMultiplier + quality.creditAddon + style.creditAddon
}

data class PromptPreset(
    val label: String,
    val prompt: String,
    val mode: MotionMode,
    val style: AnimationStyle
)

val DEFAULT_PROMPT_PRESETS = listOf(
    PromptPreset(
        "Dance Groove",
        "Make this photo dance with upbeat energetic movement and vibrant rim lights.",
        MotionMode.BODY_MOVEMENT,
        AnimationStyle.CINEMATIC
    ),
    PromptPreset(
        "Warm Smile",
        "Make this person smile warmly with natural eye blinks and soft golden light.",
        MotionMode.SMILE_EXPRESSION,
        AnimationStyle.REALISTIC
    ),
    PromptPreset(
        "Cinematic Push",
        "Make this photo cinematic with slow camera push-in, floating dust motes, and anamorphic glow.",
        MotionMode.CINEMATIC_CAMERA,
        AnimationStyle.CINEMATIC
    ),
    PromptPreset(
        "Natural Walk",
        "Make this person walk naturally toward the camera with subtle background parallax.",
        MotionMode.BODY_MOVEMENT,
        AnimationStyle.REALISTIC
    ),
    PromptPreset(
        "Movie Scene",
        "Make this photo look like a blockbuster movie scene with moody atmosphere and dramatic panning.",
        MotionMode.AI_ANIMATION,
        AnimationStyle.CINEMATIC
    ),
    PromptPreset(
        "Talking Portrait",
        "Make this portrait come alive talking naturally with expressive eyebrows and smooth lighting.",
        MotionMode.TALKING_PHOTO,
        AnimationStyle.REALISTIC
    )
)

data class GenerationRequest(
    val sourceImageRef: String,
    val title: String,
    val prompt: String,
    val motionMode: MotionMode,
    val duration: VideoDuration,
    val aspectRatio: AspectRatioOption,
    val quality: VideoQuality,
    val style: AnimationStyle,
    val motionIntensity: MotionIntensity
)

data class GenerationProgress(
    val stageTitle: String,
    val stageDetail: String,
    val progress: Float
)

data class AiEnhancedPromptResult(
    val enhancedPrompt: String,
    val directorNotes: String,
    val isSamplePreview: Boolean = true
)

data class VideoGenerationResult(
    val enhancedPrompt: String,
    val directorNotes: String,
    val isSamplePreview: Boolean = true
)

data class AppStats(
    val totalUsers: Int = 0,
    val activeUsers: Int = 0,
    val totalVideos: Int = 0,
    val totalCreditsBalance: Int = 0,
    val paidSubscribers: Int = 0,
    val savedVideos: Int = 0
)
