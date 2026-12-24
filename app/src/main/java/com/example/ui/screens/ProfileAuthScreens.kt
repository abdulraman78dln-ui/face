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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.ApiIntegrationEntity
import com.example.data.local.UserAccountEntity
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CyanGlint
import com.example.ui.theme.DiagonalBrandBrush
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.RoseError
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    user: UserAccountEntity?,
    integrations: List<ApiIntegrationEntity>,
    onOpenAuth: () -> Unit,
    onOpenAdmin: () -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateIntegration: (ApiIntegrationEntity, String, Boolean) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditName by remember { mutableStateOf(false) }
    var editingIntegration by remember { mutableStateOf<ApiIntegrationEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Profile & Settings", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text("Account, security, and AI API integration controls", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }

        item {
            FirebaseNoticeBanner(
                text = "Local account mode — Cloud sync, Google Sign-In, and live Gemini AI require Firebase."
            )
        }

        if (user == null) {
            item {
                GlassCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = SoftViolet, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("You are signed out", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text("Sign in or create a local creator account to claim credits and save videos.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(16.dp))
                        GradientButton(
                            text = "Sign In / Sign Up",
                            icon = Icons.Filled.Login,
                            onClick = onOpenAuth,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "profile_open_auth_button"
                        )
                    }
                }
            }
        } else {
            item {
                GlassCard(borderColor = ElectricViolet.copy(alpha = 0.45f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(DiagonalBrandBrush),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.name.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(user.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge("${user.planId} Plan", CyanGlint)
                                StatusBadge(user.role, ElectricViolet)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showEditName = true },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Profile")
                        }
                        OutlinedButton(
                            onClick = onOpenAuth,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Text("Switch Account")
                        }
                    }
                }
            }

            // Admin Dashboard Access
            item {
                GlassCard(
                    onClick = onOpenAdmin,
                    borderColor = CyanGlint.copy(alpha = 0.45f),
                    modifier = Modifier.testTag("open_admin_dashboard_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CyanGlint.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CyanGlint)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Admin Dashboard", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Manage users, credits, videos, subscriptions & stats", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        StatusBadge(
                            if (user.role == "ADMIN") "OPEN" else "PREVIEW",
                            CyanGlint
                        )
                    }
                }
            }
        }

        // API Integration Settings
        item {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Api, contentDescription = null, tint = SoftViolet, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("API Integration Settings", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
            Text(
                "Secret API keys are never stored inside client code.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        items(integrations, key = { it.id }) { item ->
            GlassCard(
                onClick = { editingIntegration = item }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(item.providerName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Spacer(Modifier.height(2.dp))
                        Text(item.endpointUrl, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    StatusBadge(item.modeLabel, if (item.enabled) CyanGlint else ElectricViolet)
                }
            }
        }

        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = SoftViolet, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Security & Storage", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Passwords are stored locally with salted SHA-256 hashing. Uploaded photos use the zero-permission Android Photo Picker and stay inside private app storage.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        if (user != null) {
            item {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sign_out_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, RoseError.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Filled.Logout, contentDescription = null, tint = RoseError, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", color = RoseError)
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showEditName && user != null) {
        var nameInput by remember { mutableStateOf(user.name) }
        AlertDialog(
            onDismissRequest = { showEditName = false },
            containerColor = ObsidianSurfaceHigh,
            title = { Text("Edit Display Name", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    colors = darkFieldColors()
                )
            },
            confirmButton = {
                TextButton(onClick = { onUpdateName(nameInput); showEditName = false }) {
                    Text("Save", color = CyanGlint)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditName = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    editingIntegration?.let { item ->
        var endpoint by remember(item) { mutableStateOf(item.endpointUrl) }
        var enabled by remember(item) { mutableStateOf(item.enabled) }
        AlertDialog(
            onDismissRequest = { editingIntegration = null },
            containerColor = ObsidianSurfaceHigh,
            title = { Text(item.providerName, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Configure your server-side webhook endpoint only. Never paste private API keys into the Android app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = endpoint,
                        onValueChange = { endpoint = it },
                        label = { Text("Endpoint URL") },
                        singleLine = true,
                        colors = darkFieldColors()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Enable Endpoint", color = TextPrimary)
                        Switch(
                            checked = enabled,
                            onCheckedChange = { enabled = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = ElectricViolet)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onUpdateIntegration(item, endpoint, enabled); editingIntegration = null }) {
                    Text("Save", color = CyanGlint)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingIntegration = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
fun AuthScreen(
    onSignIn: (String, String, () -> Unit, (String) -> Unit) -> Unit,
    onSignUp: (String, String, String, () -> Unit, (String) -> Unit) -> Unit,
    onResetPassword: (String, String, () -> Unit, (String) -> Unit) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0=Login, 1=Sign Up, 2=Forgot
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("maya@photomotion.local") }
    var password by remember { mutableStateOf("demo1234") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showGoogleInfo by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(DiagonalBrandBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.MovieCreation, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("PhotoMotion AI", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Text("Creator Studio Account (Local Mode)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        item {
            FirebaseNoticeBanner(
                text = "Local account storage is active. Google Sign-In and cloud sync require Firebase setup."
            )
        }

        item {
            TabRow(
                selectedTabIndex = tabIndex,
                containerColor = ObsidianSurfaceHigh,
                contentColor = TextPrimary,
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0; errorMsg = null }, text = { Text("Login") })
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1; errorMsg = null }, text = { Text("Sign Up") })
                Tab(selected = tabIndex == 2, onClick = { tabIndex = 2; errorMsg = null }, text = { Text("Reset") })
            }
        }

        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (tabIndex == 1) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("auth_name_input"),
                            colors = darkFieldColors()
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
                        colors = darkFieldColors()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (tabIndex == 2) "New Password" else "Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
                        colors = darkFieldColors()
                    )

                    if (errorMsg != null) {
                        Text(errorMsg.orEmpty(), color = RoseError, style = MaterialTheme.typography.bodySmall)
                    }

                    GradientButton(
                        text = when (tabIndex) {
                            0 -> "Sign In"
                            1 -> "Create Free Account (+40 Credits)"
                            else -> "Update Password"
                        },
                        onClick = {
                            errorMsg = null
                            when (tabIndex) {
                                0 -> onSignIn(email, password, onBack) { errorMsg = it }
                                1 -> onSignUp(name, email, password, onBack) { errorMsg = it }
                                else -> onResetPassword(email, password, { tabIndex = 0 }) { errorMsg = it }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "auth_submit_button"
                    )

                    OutlinedButton(
                        onClick = { showGoogleInfo = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Text("Continue with Google (Requires Firebase)", color = SoftViolet)
                    }
                }
            }
        }

        item {
            Text(
                text = "Demo Admin: maya@photomotion.local / demo1234",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Back to Studio", color = SoftViolet)
            }
        }
    }

    if (showGoogleInfo) {
        AlertDialog(
            onDismissRequest = { showGoogleInfo = false },
            containerColor = ObsidianSurfaceHigh,
            title = { Text("Google Sign-In Requires Firebase", color = TextPrimary) },
            text = {
                Text(
                    "Firebase setup was declined, so live Google OAuth cannot run right now. Use local email/password login or enable Firebase to connect Google Sign-In.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showGoogleInfo = false }) { Text("Got It", color = CyanGlint) }
            }
        )
    }
}
