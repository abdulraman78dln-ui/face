package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnimationStyle
import com.example.data.AspectRatioOption
import com.example.data.DEFAULT_PROMPT_PRESETS
import com.example.data.MotionIntensity
import com.example.data.MotionMode
import com.example.data.VideoDuration
import com.example.data.VideoQuality
import com.example.ui.CreateDraftState
import com.example.ui.components.CreditPill
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioPhoto
import com.example.ui.theme.CyanGlint
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LuminousBlue
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.RoseError
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateScreen(
    draft: CreateDraftState,
    creditsBalance: Int,
    aiStatusNotice: String,
    onPhotoPicked: (android.net.Uri) -> Unit,
    onUseSamplePhoto: (String, String, MotionMode) -> Unit,
    onRemovePhoto: () -> Unit,
    onTitleChange: (String) -> Unit,
    onPromptChange: (String) -> Unit,
    onModeChange: (MotionMode) -> Unit,
    onDurationChange: (VideoDuration) -> Unit,
    onRatioChange: (AspectRatioOption) -> Unit,
    onQualityChange: (VideoQuality) -> Unit,
    onStyleChange: (AnimationStyle) -> Unit,
    onIntensityChange: (MotionIntensity) -> Unit,
    onApplyPreset: (String, MotionMode, AnimationStyle) -> Unit,
    onEnhancePrompt: () -> Unit,
    onGenerateClick: () -> Unit,
    onCancelGeneration: () -> Unit,
    onCreditsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPhotoPicked(uri)
    }

    fun launchPicker() {
        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Box(modifier = modifier.fillMaxSize().background(ObsidianBg)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Video Generator",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Upload a photo and customize motion settings",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    CreditPill(credits = creditsBalance, onClick = onCreditsClick)
                }
            }

            item {
                FirebaseNoticeBanner(text = aiStatusNotice)
            }

            // Photo Upload Zone
            item {
                GlassCard(
                    borderColor = if (draft.sourceImageRef.isNotBlank()) ElectricViolet.copy(alpha = 0.55f) else GlassBorder
                ) {
                    Text(
                        text = "1. Source Photo",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Supports JPG, JPEG, PNG, and WEBP (up to 20 MB)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(12.dp))

                    if (draft.sourceImageRef.isBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            ElectricViolet.copy(alpha = 0.12f),
                                            LuminousBlue.copy(alpha = 0.10f)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = ElectricViolet.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { launchPicker() }
                                .testTag("create_upload_zone"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(ElectricViolet.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.UploadFile,
                                        contentDescription = "Upload photo",
                                        tint = SoftViolet,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Tap to choose a photo from device",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Uses Android Photo Picker (no broad storage permission)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Or start with a built-in sample photo:",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickSampleThumb(
                                ref = "drawable:img_sample_portrait",
                                label = "Portrait",
                                modifier = Modifier.weight(1f)
                            ) {
                                onUseSamplePhoto(
                                    "drawable:img_sample_portrait",
                                    "Make this person smile warmly with subtle head tilt and soft rim light.",
                                    MotionMode.SMILE_EXPRESSION
                                )
                            }
                            QuickSampleThumb(
                                ref = "drawable:img_sample_city",
                                label = "City",
                                modifier = Modifier.weight(1f)
                            ) {
                                onUseSamplePhoto(
                                    "drawable:img_sample_city",
                                    "Make this photo look like a cinematic movie scene with slow push-in.",
                                    MotionMode.CINEMATIC_CAMERA
                                )
                            }
                            QuickSampleThumb(
                                ref = "drawable:img_sample_anime",
                                label = "Anime",
                                modifier = Modifier.weight(1f)
                            ) {
                                onUseSamplePhoto(
                                    "drawable:img_sample_anime",
                                    "Animate drifting clouds and floating firefly sparks over the skyline.",
                                    MotionMode.BACKGROUND_ANIM
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ObsidianBg)
                        ) {
                            StudioPhoto(
                                sourceRef = draft.sourceImageRef,
                                contentDescription = "Selected photo preview",
                                modifier = Modifier.fillMaxSize()
                            )
                            StatusBadge(
                                label = "READY",
                                color = CyanGlint,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { launchPicker() },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("replace_photo_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GlassBorder)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Replace")
                            }
                            OutlinedButton(
                                onClick = onRemovePhoto,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("remove_photo_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, RoseError.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = null,
                                    tint = RoseError,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Remove", color = RoseError)
                            }
                        }
                    }
                }
            }

            // Motion Mode selector
            item {
                GlassCard {
                    Text(
                        text = "2. Motion Mode",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MotionMode.entries) { mode ->
                            val selected = draft.motionMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onModeChange(mode) },
                                label = { Text(mode.label, maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricViolet.copy(alpha = 0.25f),
                                    selectedLabelColor = SoftViolet,
                                    containerColor = ObsidianSurfaceHigh,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = GlassBorder,
                                    selectedBorderColor = ElectricViolet
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = draft.motionMode.shortDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftViolet
                    )
                }
            }

            // AI Prompt Box
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "3. AI Prompt Box",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !draft.isEnhancingPrompt, onClick = onEnhancePrompt)
                                .testTag("enhance_prompt_button"),
                            color = Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(vertical = 6.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ElectricViolet.copy(alpha = 0.20f))
                                    .border(1.dp, ElectricViolet.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (draft.isEnhancingPrompt) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = SoftViolet
                                    )
                                } else {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = SoftViolet,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Enhance",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftViolet
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = draft.title,
                        onValueChange = onTitleChange,
                        label = { Text("Clip title (optional)") },
                        placeholder = { Text("e.g. Sunset Portrait Walk") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("video_title_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = darkFieldColors()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draft.prompt,
                        onValueChange = onPromptChange,
                        label = { Text("Describe the motion you want") },
                        placeholder = { Text("Make this person smile, dance, or walk like a movie scene...") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth().testTag("prompt_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = darkFieldColors()
                    )
                    AnimatedVisibility(visible = draft.enhancedPromptNotes != null) {
                        Text(
                            text = draft.enhancedPromptNotes.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFDE68A),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Quick Prompts",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DEFAULT_PROMPT_PRESETS.forEach { preset ->
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        onApplyPreset(preset.prompt, preset.mode, preset.style)
                                    },
                                color = Color.Transparent
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(vertical = 6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(ObsidianSurfaceHigh)
                                        .border(1.dp, GlassBorder, RoundedCornerShape(50))
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Video Customization
            item {
                GlassCard {
                    Text(
                        text = "4. Video Customization",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(12.dp))

                    CustomizationGroup(
                        label = "Duration",
                        options = VideoDuration.entries.map { it to it.label },
                        selected = draft.duration,
                        onSelect = onDurationChange
                    )
                    Spacer(Modifier.height(12.dp))
                    CustomizationGroup(
                        label = "Aspect Ratio",
                        options = AspectRatioOption.entries.map { it to "${it.label} (${it.subtitle})" },
                        selected = draft.aspectRatio,
                        onSelect = onRatioChange
                    )
                    Spacer(Modifier.height(12.dp))
                    CustomizationGroup(
                        label = "Quality",
                        options = VideoQuality.entries.map { it to it.label },
                        selected = draft.quality,
                        onSelect = onQualityChange
                    )
                    Spacer(Modifier.height(12.dp))
                    CustomizationGroup(
                        label = "Animation Style",
                        options = AnimationStyle.entries.map { it to it.label },
                        selected = draft.style,
                        onSelect = onStyleChange
                    )
                    Spacer(Modifier.height(12.dp))
                    CustomizationGroup(
                        label = "Motion Intensity",
                        options = MotionIntensity.entries.map { it to it.label },
                        selected = draft.motionIntensity,
                        onSelect = onIntensityChange
                    )
                }
            }

            // Error display
            if (draft.errorMessage != null) {
                item {
                    Surface(
                        color = RoseError.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, RoseError.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = draft.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFECDD3),
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Generate CTA + cost summary
            item {
                GlassCard(
                    borderColor = ElectricViolet.copy(alpha = 0.4f),
                    backgroundColor = ObsidianSurfaceHigh
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Estimated Cost",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = CyanGlint, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${draft.estimatedCost} credits",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "Balance: $creditsBalance",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (creditsBalance >= draft.estimatedCost) CyanGlint else RoseError
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    GradientButton(
                        text = if (draft.isGenerating) "Generating Preview…" else "Generate Sample Video Preview",
                        icon = Icons.Filled.AutoAwesome,
                        enabled = !draft.isGenerating,
                        onClick = onGenerateClick,
                        testTag = "generate_video_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item { Spacer(Modifier.height(18.dp)) }
        }

        // Full-screen generation progress overlay
        if (draft.isGenerating) {
            val progress = draft.generationProgress
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBg.copy(alpha = 0.88f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    borderColor = ElectricViolet
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(
                            color = ElectricViolet,
                            trackColor = ObsidianSurfaceHigh,
                            modifier = Modifier.size(56.dp),
                            strokeWidth = 5.dp
                        )
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = progress?.stageTitle ?: "Preparing preview…",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = progress?.stageDetail ?: "Building sample motion preview…",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        LinearProgressIndicator(
                            progress = { progress?.progress ?: 0.1f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = CyanGlint,
                            trackColor = ObsidianSurfaceHigh
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${((progress?.progress ?: 0f) * 100).toInt()}% • Sample preview mode",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftViolet
                        )
                        Spacer(Modifier.height(12.dp))
                        TextButton(
                            onClick = onCancelGeneration,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cancel", color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSampleThumb(
    ref: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StudioPhoto(
            sourceRef = ref,
            contentDescription = "$label sample",
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> CustomizationGroup(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { (value, title) ->
                val isSelected = value == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(value) },
                    label = { Text(title, maxLines = 1) },
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricViolet.copy(alpha = 0.28f),
                        selectedLabelColor = TextPrimary,
                        containerColor = ObsidianSurfaceHigh,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = GlassBorder,
                        selectedBorderColor = ElectricViolet
                    )
                )
            }
        }
    }
}

@Composable
fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricViolet,
    unfocusedBorderColor = GlassBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = SoftViolet,
    unfocusedLabelColor = TextSecondary,
    cursorColor = CyanGlint,
    focusedContainerColor = ObsidianSurfaceHigh,
    unfocusedContainerColor = ObsidianBg.copy(alpha = 0.6f)
)
