package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.MediaStorageHelper
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanGlint
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LuminousBlue
import com.example.ui.theme.MagentaSpark
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.PrimaryGradientBrush
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    borderColor: Color = GlassBorder,
    backgroundColor: Color = ObsidianSurface,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickableMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier
            .clip(shape)
            .then(clickableMod),
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .then(tagMod)
            .heightIn(min = 50.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = ObsidianSurfaceHigh
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .background(
                    if (enabled) PrimaryGradientBrush
                    else Brush.horizontalGradient(listOf(ObsidianSurfaceHigh, ObsidianSurfaceHigh))
                )
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) TextPrimary else TextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) TextPrimary else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CreditPill(
    credits: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("credits_pill_button"),
        color = Color.Transparent,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 6.dp)
                .clip(RoundedCornerShape(50))
                .background(ObsidianSurfaceHigh)
                .border(1.dp, ElectricViolet.copy(alpha = 0.5f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = "Credits",
                tint = CyanGlint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$credits",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun FirebaseNoticeBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AmberWarning.copy(alpha = 0.11f))
            .border(1.dp, AmberWarning.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = "Notice",
            tint = AmberWarning,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFFDE68A),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatusBadge(
    label: String,
    color: Color = ElectricViolet,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(alpha = 1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = SoftViolet,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
fun StudioPhoto(
    sourceRef: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val drawableRes = remember(sourceRef) { MediaStorageHelper.resolveDrawableResId(sourceRef) }
    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        AsyncImage(
            model = File(sourceRef),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@Composable
fun MotionPreviewPlayer(
    sourceImageRef: String,
    motionMode: String,
    style: String,
    intensity: String,
    durationSeconds: Int,
    aspectRatioLabel: String,
    qualityLabel: String,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(true) }
    var isLooping by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0f) }

    val safeRatio = remember(aspectRatioLabel) {
        when (aspectRatioLabel) {
            "9:16" -> 9f / 16f
            "1:1" -> 1f
            else -> 16f / 9f
        }
    }
    val amp = remember(intensity) {
        when (intensity) {
            "Low" -> 0.45f
            "High" -> 1.3f
            else -> 0.85f
        }
    }

    LaunchedEffect(isPlaying, isLooping, durationSeconds) {
        val totalMs = (durationSeconds.coerceAtLeast(3) * 1000L)
        val tickMs = 32L
        while (isPlaying) {
            delay(tickMs)
            val next = progress + (tickMs.toFloat() / totalMs)
            if (next >= 1f) {
                if (isLooping) {
                    progress = 0f
                } else {
                    progress = 1f
                    isPlaying = false
                }
            } else {
                progress = next
            }
        }
    }

    val angle = progress * 2f * PI.toFloat()
    val scale = when {
        motionMode.contains("Cinematic", ignoreCase = true) -> 1.05f + 0.14f * amp * progress
        motionMode.contains("Smile", ignoreCase = true) || motionMode.contains("Face", ignoreCase = true) ->
            1.04f + 0.06f * amp * sin(angle * 0.5f)
        motionMode.contains("Body", ignoreCase = true) ->
            1.06f + 0.08f * amp * (0.5f - 0.5f * cos(angle * 2f))
        else -> 1.05f + 0.10f * amp * (0.5f - 0.5f * cos(angle))
    }
    val tx = sin(angle) * 20f * amp
    val ty = cos(angle * 0.8f) * 10f * amp

    val shimmerTransition = rememberInfiniteTransition(label = "preview_glow")
    val glowShift by shimmerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_shift"
    )

    val tintOverlay = remember(style) {
        when (style) {
            "Cinematic" -> Brush.verticalGradient(
                listOf(ElectricViolet.copy(alpha = 0.16f), Color.Transparent, LuminousBlue.copy(alpha = 0.22f))
            )
            "Anime" -> Brush.linearGradient(
                listOf(MagentaSpark.copy(alpha = 0.18f), CyanGlint.copy(alpha = 0.14f))
            )
            "3D" -> Brush.radialGradient(
                listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.45f))
            )
            else -> Brush.verticalGradient(
                listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.25f))
            )
        }
    }

    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF05060C))
                .border(1.dp, GlassBorder, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (aspectRatioLabel == "9:16") 0.62f else 1f)
                    .aspectRatio(safeRatio)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianBg)
                    .clickable { isPlaying = !isPlaying }
            ) {
                StudioPhoto(
                    sourceRef = sourceImageRef,
                    contentDescription = "Animated motion preview",
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = tx
                            translationY = ty
                        }
                )
                Box(modifier = Modifier.fillMaxSize().background(tintOverlay))

                // Subtle animated light particles matching the selected style
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val particleColor = when (style) {
                        "Anime" -> CyanGlint.copy(alpha = 0.45f)
                        "Cinematic" -> SoftViolet.copy(alpha = 0.35f)
                        "3D" -> LuminousBlue.copy(alpha = 0.35f)
                        else -> Color.White.copy(alpha = 0.20f)
                    }
                    for (i in 0..8) {
                        val px = ((i * 0.19f + progress * 0.22f + glowShift * 0.08f) % 1f) * size.width
                        val py = ((i * 0.27f - progress * 0.18f + 1f) % 1f) * size.height
                        drawCircle(
                            color = particleColor,
                            radius = (2.5f + (i % 3) * 1.8f) * amp,
                            center = Offset(px, py)
                        )
                    }
                }

                // Top badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge("SAMPLE PREVIEW", AmberWarning)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusBadge(qualityLabel, CyanGlint)
                        StatusBadge(aspectRatioLabel, ElectricViolet)
                    }
                }

                // Center paused indicator
                if (!isPlaying) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(ObsidianBg.copy(alpha = 0.72f))
                            .border(1.dp, SoftViolet, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Play preview",
                            tint = TextPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Timeline controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (progress >= 0.99f) progress = 0f
                    isPlaying = !isPlaying
                },
                modifier = Modifier.testTag("player_play_pause_button")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = TextPrimary
                )
            }
            Slider(
                value = progress,
                onValueChange = { progress = it },
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = ElectricViolet,
                    activeTrackColor = ElectricViolet,
                    inactiveTrackColor = ObsidianSurfaceHigh
                )
            )
            IconButton(
                onClick = {
                    progress = 0f
                    isPlaying = true
                },
                modifier = Modifier.testTag("player_restart_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Replay,
                    contentDescription = "Restart preview",
                    tint = TextSecondary
                )
            }
            IconButton(
                onClick = { isLooping = !isLooping },
                modifier = Modifier.testTag("player_loop_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Repeat,
                    contentDescription = "Toggle loop",
                    tint = if (isLooping) CyanGlint else TextSecondary
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val currentSec = (progress * durationSeconds).toInt()
            Text(
                text = "0:${currentSec.toString().padStart(2, '0')} / 0:${durationSeconds.toString().padStart(2, '0')}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = SoftViolet,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "$style • $motionMode • $intensity",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftViolet,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
