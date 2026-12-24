package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppStats
import com.example.data.SubscriptionPlan
import com.example.data.local.GeneratedVideoEntity
import com.example.data.local.UserAccountEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioPhoto
import com.example.ui.theme.CyanGlint
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.RoseError
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminDashboardScreen(
    stats: AppStats,
    users: List<UserAccountEntity>,
    videos: List<GeneratedVideoEntity>,
    onBack: () -> Unit,
    onAdjustCredits: (String, Int, String) -> Unit,
    onToggleUserActive: (UserAccountEntity) -> Unit,
    onToggleUserRole: (UserAccountEntity) -> Unit,
    onDeleteVideo: (String) -> Unit,
    onOpenVideo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var adjustTargetUser by remember { mutableStateOf<UserAccountEntity?>(null) }

    Column(modifier = modifier.fillMaxSize().background(ObsidianBg)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Admin Dashboard", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text("Live local database analytics & controls", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        // App Statistics 2x2 Grid
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Users", "${stats.totalUsers}", "${stats.activeUsers} active", CyanGlint, Modifier.weight(1f))
                StatTile("Videos", "${stats.totalVideos}", "${stats.savedVideos} saved", ElectricViolet, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Credits Pool", "${stats.totalCreditsBalance}", "across accounts", EmeraldSuccess, Modifier.weight(1f))
                StatTile("Paid Plans", "${stats.paidSubscribers}", "Pro & Studio", SoftViolet, Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(14.dp))
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianSurfaceHigh,
            contentColor = TextPrimary,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Users") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Videos") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Plans") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    items(users, key = { it.id }) { user ->
                        GlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(user.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(user.role, if (user.role == "ADMIN") CyanGlint else ElectricViolet)
                                    StatusBadge(
                                        if (user.active) "ACTIVE" else "PAUSED",
                                        if (user.active) EmeraldSuccess else RoseError
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${user.planId} • ${user.creditsBalance} credits",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SoftViolet
                                )
                                Row {
                                    IconButton(onClick = { onAdjustCredits(user.id, -10, "Quick adjust -10") }) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Subtract 10 credits", tint = RoseError)
                                    }
                                    IconButton(onClick = { onAdjustCredits(user.id, 25, "Quick bonus +25") }) {
                                        Icon(Icons.Filled.Add, contentDescription = "Add 25 credits", tint = EmeraldSuccess)
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { adjustTargetUser = user },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, GlassBorder)
                                ) { Text("Credits", maxLines = 1) }
                                OutlinedButton(
                                    onClick = { onToggleUserRole(user) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, GlassBorder)
                                ) { Text("Role", maxLines = 1) }
                                OutlinedButton(
                                    onClick = { onToggleUserActive(user) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (user.active) RoseError.copy(alpha = 0.5f) else EmeraldSuccess.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        if (user.active) "Pause" else "Enable",
                                        color = if (user.active) RoseError else EmeraldSuccess,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    items(videos, key = { it.id }) { video ->
                        GlassCard(onClick = { onOpenVideo(video.id) }) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                StudioPhoto(
                                    sourceRef = video.sourceImageRef,
                                    contentDescription = video.title,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(video.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${video.style} • ${video.durationSeconds}s • ${video.quality}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text("${video.creditsCost} credits • ${video.motionMode}", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                                }
                                IconButton(onClick = { onDeleteVideo(video.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete video", tint = RoseError)
                                }
                            }
                        }
                    }
                }
                2 -> {
                    items(SubscriptionPlan.entries) { plan ->
                        val subscribers = users.count { it.planId == plan.id }
                        GlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(plan.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text("${plan.monthlyPrice}/mo • ${plan.monthlyCredits} credits • ${plan.maxQuality}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                StatusBadge("$subscribers users", CyanGlint)
                            }
                        }
                    }
                }
            }
        }
    }

    adjustTargetUser?.let { target ->
        var amountStr by remember(target) { mutableStateOf("50") }
        var note by remember(target) { mutableStateOf("Manual adjustment") }
        AlertDialog(
            onDismissRequest = { adjustTargetUser = null },
            containerColor = ObsidianSurfaceHigh,
            title = { Text("Adjust credits for ${target.name}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Credit Delta (e.g. 50 or -20)") },
                        singleLine = true,
                        colors = darkFieldColors()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Reason") },
                        singleLine = true,
                        colors = darkFieldColors()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val delta = amountStr.toIntOrNull() ?: 0
                        if (delta != 0) onAdjustCredits(target.id, delta, note)
                        adjustTargetUser = null
                    }
                ) { Text("Apply", color = CyanGlint) }
            },
            dismissButton = {
                TextButton(onClick = { adjustTargetUser = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    sub: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, contentPadding = 14.dp) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.Bold)
        Text(sub, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
