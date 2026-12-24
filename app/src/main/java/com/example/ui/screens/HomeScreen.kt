package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoCameraBack
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Mood
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MotionMode
import com.example.data.local.GeneratedVideoEntity
import com.example.data.local.UserAccountEntity
import com.example.ui.components.CreditPill
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioPhoto
import com.example.ui.theme.CyanGlint
import com.example.ui.theme.DiagonalBrandBrush
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LuminousBlue
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    user: UserAccountEntity?,
    recentVideos: List<GeneratedVideoEntity>,
    canClaimDaily: Boolean,
    aiStatusNotice: String,
    onUploadClick: () -> Unit,
    onOpenGeneratorWithMode: (MotionMode) -> Unit,
    onVideoClick: (String) -> Unit,
    onViewGallery: () -> Unit,
    onCreditsClick: () -> Unit,
    onClaimDaily: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Brand Top Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DiagonalBrandBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MovieCreation,
                            contentDescription = "PhotoMotion AI logo",
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "PhotoMotion AI",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (user != null) "Studio • ${user.name}" else "Local preview mode",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CreditPill(
                        credits = user?.creditsBalance ?: 0,
                        onClick = onCreditsClick
                    )
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onProfileClick)
                            .testTag("home_profile_button"),
                        color = ObsidianSurfaceHigh,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "User profile and settings",
                                tint = SoftViolet,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hero Card with Generated Studio Artwork
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 235.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_studio_1798082487255),
                    contentDescription = "PhotoMotion AI hero studio banner",
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.35f),
                                    ObsidianBg.copy(alpha = 0.72f),
                                    ObsidianBg.copy(alpha = 0.96f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatusBadge("AI MOTION STUDIO", CyanGlint)
                    Text(
                        text = "Turn any photo into cinematic motion",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Upload JPG, PNG, or WEBP portraits and scenes to direct camera movement, expressions, and cinematic styles.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD1D5DB)
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GradientButton(
                            text = "Upload Photo",
                            icon = Icons.Filled.AddPhotoAlternate,
                            onClick = onUploadClick,
                            modifier = Modifier.weight(1f),
                            testTag = "home_upload_photo_button"
                        )
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenGeneratorWithMode(MotionMode.CINEMATIC_CAMERA) }
                                .testTag("home_open_studio_button"),
                            color = ObsidianSurface.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = SoftViolet,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Studio",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Firebase notice
        item {
            FirebaseNoticeBanner(text = aiStatusNotice)
        }

        // Daily Free Credits Banner
        if (user != null) {
            item {
                GlassCard(
                    borderColor = if (canClaimDaily) EmeraldSuccess.copy(alpha = 0.45f) else GlassBorder,
                    backgroundColor = if (canClaimDaily) EmeraldSuccess.copy(alpha = 0.08f) else ObsidianSurface,
                    onClick = { if (canClaimDaily) onClaimDaily() else onCreditsClick() },
                    modifier = Modifier.testTag("home_daily_credits_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (canClaimDaily) EmeraldSuccess.copy(alpha = 0.18f)
                                        else ObsidianSurfaceHigh
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CardGiftcard,
                                    contentDescription = null,
                                    tint = if (canClaimDaily) EmeraldSuccess else SoftViolet,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (canClaimDaily) "Claim 15 daily free credits" else "${user.planId} Plan • ${user.creditsBalance} credits",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (canClaimDaily) "Tap to add your daily bonus now" else "Tap to view plans & transaction ledger",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = if (canClaimDaily) EmeraldSuccess else TextSecondary
                        )
                    }
                }
            }
        }

        // Motion Modes Quick Launch Carousel
        item {
            SectionHeader(
                title = "AI Motion Modes",
                actionLabel = "Create",
                onActionClick = onUploadClick
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(MotionMode.entries) { mode ->
                    MotionModeTile(
                        mode = mode,
                        onClick = { onOpenGeneratorWithMode(mode) }
                    )
                }
            }
        }

        // Recent Generated Videos
        item {
            SectionHeader(
                title = "Recent Creations",
                actionLabel = "See All",
                onActionClick = onViewGallery
            )
            Spacer(Modifier.height(10.dp))
            if (recentVideos.isEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VideoCameraBack,
                            contentDescription = null,
                            tint = SoftViolet,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "No motion clips yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Upload your first photo to build an animated preview.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(recentVideos.take(8), key = { it.id }) { video ->
                        RecentVideoCard(
                            video = video,
                            onClick = { onVideoClick(video.id) }
                        )
                    }
                }
            }
        }

        // Bottom breathing space
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun MotionModeTile(
    mode: MotionMode,
    onClick: () -> Unit
) {
    val icon: ImageVector = when (mode) {
        MotionMode.IMAGE_TO_VIDEO -> Icons.Filled.MovieCreation
        MotionMode.AI_ANIMATION -> Icons.Outlined.AutoFixHigh
        MotionMode.FACE_MOVEMENT -> Icons.Outlined.Face
        MotionMode.BODY_MOVEMENT -> Icons.Outlined.DirectionsWalk
        MotionMode.TALKING_PHOTO -> Icons.Outlined.RecordVoiceOver
        MotionMode.CINEMATIC_CAMERA -> Icons.Outlined.CameraAlt
        MotionMode.SMILE_EXPRESSION -> Icons.Outlined.Mood
        MotionMode.BACKGROUND_ANIM -> Icons.Outlined.Wallpaper
        MotionMode.PORTRAIT_ANIM -> Icons.Filled.AutoAwesome
    }
    GlassCard(
        modifier = Modifier
            .width(148.dp)
            .testTag("mode_tile_${mode.name.lowercase()}"),
        contentPadding = 14.dp,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(
                        listOf(ElectricViolet.copy(alpha = 0.25f), LuminousBlue.copy(alpha = 0.25f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = mode.label,
                tint = SoftViolet,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = mode.label,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = mode.shortDesc,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RecentVideoCard(
    video: GeneratedVideoEntity,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(196.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("recent_video_${video.id}"),
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(ObsidianSurfaceHigh)
            ) {
                StudioPhoto(
                    sourceRef = video.sourceImageRef,
                    contentDescription = video.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.72f))
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.65f))
                        .border(1.dp, SoftViolet, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusBadge("${video.durationSeconds}s", CyanGlint)
                    StatusBadge(video.quality, ElectricViolet)
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${video.style} • ${video.aspectRatio}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}
