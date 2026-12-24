package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.GeneratedVideoEntity
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.MotionPreviewPlayer
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CyanGlint
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.RoseError
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun VideoResultScreen(
    video: GeneratedVideoEntity?,
    aiStatusNotice: String,
    onBack: () -> Unit,
    onDownloadSnapshot: (GeneratedVideoEntity) -> Unit,
    onShare: (GeneratedVideoEntity) -> Unit,
    onRegenerate: (GeneratedVideoEntity) -> Unit,
    onToggleSave: (GeneratedVideoEntity) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize().background(ObsidianBg)) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("result_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Text(
                text = video?.title ?: "Video Result",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (video != null) {
                IconButton(
                    onClick = { onToggleSave(video) },
                    modifier = Modifier.testTag("result_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (video.savedToGallery) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (video.savedToGallery) "Remove from gallery" else "Save to gallery",
                        tint = if (video.savedToGallery) CyanGlint else TextSecondary
                    )
                }
                IconButton(
                    onClick = { onShare(video) },
                    modifier = Modifier.testTag("result_share_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "Share preview", tint = SoftViolet)
                }
            }
        }

        if (video == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Video not found.", color = TextSecondary)
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                MotionPreviewPlayer(
                    sourceImageRef = video.sourceImageRef,
                    motionMode = video.motionMode,
                    style = video.style,
                    intensity = video.motionIntensity,
                    durationSeconds = video.durationSeconds,
                    aspectRatioLabel = video.aspectRatio,
                    qualityLabel = video.quality
                )
            }

            item {
                FirebaseNoticeBanner(text = aiStatusNotice)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GradientButton(
                        text = "Save Frame",
                        icon = Icons.Filled.Download,
                        onClick = { onDownloadSnapshot(video) },
                        modifier = Modifier.weight(1f),
                        testTag = "download_video_button"
                    )
                    OutlinedButton(
                        onClick = { onRegenerate(video) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("regenerate_video_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = SoftViolet, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Regenerate", color = TextPrimary)
                    }
                }
            }

            item {
                GlassCard {
                    Text("Clip Specifications", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SpecColumn("Mode", video.motionMode)
                        SpecColumn("Style", video.style)
                        SpecColumn("Intensity", video.motionIntensity)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SpecColumn("Duration", "${video.durationSeconds} sec")
                        SpecColumn("Ratio", video.aspectRatio)
                        SpecColumn("Quality", video.quality)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge("${video.creditsCost} credits used", ElectricViolet)
                        StatusBadge(
                            if (video.savedToGallery) "Saved to Gallery" else "Unsaved",
                            if (video.savedToGallery) CyanGlint else TextSecondary
                        )
                    }
                }
            }

            item {
                GlassCard {
                    Text("Prompt & AI Director Notes", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Text("Prompt", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                    Text(video.prompt, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Spacer(Modifier.height(10.dp))
                    Text("Enhanced Prompt (Sample)", style = MaterialTheme.typography.labelSmall, color = CyanGlint)
                    Text(video.enhancedPrompt, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    Text("Notes", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                    Text(video.directorNotes, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }

            item {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("delete_video_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, RoseError.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseError)
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Delete Video")
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    if (showDeleteDialog && video != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = ObsidianSurfaceHigh,
            title = { Text("Delete this clip?", color = TextPrimary) },
            text = {
                Text(
                    "\"${video.title}\" will be removed from your local gallery.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(video.id)
                    }
                ) {
                    Text("Delete", color = RoseError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SpecColumn(label: String, value: String) {
    Column(modifier = Modifier.padding(end = 8.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
    }
}
