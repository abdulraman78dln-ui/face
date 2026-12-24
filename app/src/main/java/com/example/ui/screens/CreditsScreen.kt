package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SubscriptionPlan
import com.example.data.local.CreditTransactionEntity
import com.example.data.local.UserAccountEntity
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CyanGlint
import com.example.ui.theme.DiagonalBrandBrush
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.RoseError
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CreditsScreen(
    user: UserAccountEntity?,
    transactions: List<CreditTransactionEntity>,
    canClaimDaily: Boolean,
    onClaimDaily: () -> Unit,
    onSelectPlan: (SubscriptionPlan) -> Unit,
    modifier: Modifier = Modifier
) {
    var annualBilling by remember { mutableStateOf(true) }
    var pendingPlan by remember { mutableStateOf<SubscriptionPlan?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Credits & Plans", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text("Manage credits, daily rewards, and creator subscriptions", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }

        // Balance Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(DiagonalBrandBrush)
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Available Balance", style = MaterialTheme.typography.labelLarge, color = TextPrimary.copy(alpha = 0.85f))
                        StatusBadge("${user?.planId ?: "Free"} Plan", TextPrimary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = CyanGlint, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${user?.creditsBalance ?: 0}",
                            style = MaterialTheme.typography.displaySmall,
                            color = TextPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("credits", style = MaterialTheme.typography.titleMedium, color = TextPrimary.copy(alpha = 0.8f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "New accounts receive 40 welcome credits + 15 free daily credits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Daily Free Credits Card
        item {
            GlassCard(
                borderColor = if (canClaimDaily) EmeraldSuccess.copy(alpha = 0.5f) else GlassBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            Icons.Filled.CardGiftcard,
                            contentDescription = null,
                            tint = if (canClaimDaily) EmeraldSuccess else TextSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Daily Free Credits", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                if (canClaimDaily) "+15 credits available right now" else "Already claimed today — resets in 24h",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    if (canClaimDaily) {
                        GradientButton(
                            text = "Claim +15",
                            onClick = onClaimDaily,
                            testTag = "claim_daily_credits_button"
                        )
                    } else {
                        StatusBadge("Claimed", TextSecondary)
                    }
                }
            }
        }

        item {
            FirebaseNoticeBanner(
                text = "Payment-ready plan preview — activating a plan updates local credits without charging a card."
            )
        }

        // Subscription Plans Header + Billing Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Subscription Plans", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (annualBilling) "Annual (-20%)" else "Monthly",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (annualBilling) CyanGlint else TextSecondary
                    )
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = annualBilling,
                        onCheckedChange = { annualBilling = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = ElectricViolet)
                    )
                }
            }
        }

        items(SubscriptionPlan.entries) { plan ->
            val isCurrent = user?.planId == plan.id
            GlassCard(
                borderColor = when {
                    isCurrent -> CyanGlint
                    plan == SubscriptionPlan.PRO -> ElectricViolet.copy(alpha = 0.7f)
                    else -> GlassBorder
                },
                backgroundColor = if (plan == SubscriptionPlan.PRO) ObsidianSurfaceHigh else ObsidianSurface
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = if (plan == SubscriptionPlan.STUDIO) CyanGlint else SoftViolet
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(plan.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    if (isCurrent) {
                        StatusBadge("CURRENT", CyanGlint)
                    } else if (plan == SubscriptionPlan.PRO) {
                        StatusBadge("POPULAR", ElectricViolet)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = if (annualBilling) plan.yearlyPrice else plan.monthlyPrice,
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = " / month",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                plan.highlights.forEach { bullet ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 3.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(bullet, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (isCurrent) {
                    OutlinedButton(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Active Plan") }
                } else {
                    GradientButton(
                        text = if (plan == SubscriptionPlan.FREE) "Switch to Free" else "Select ${plan.id}",
                        onClick = { pendingPlan = plan },
                        testTag = "plan_select_${plan.id.lowercase()}",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Transaction Ledger
        item {
            Spacer(Modifier.height(4.dp))
            Text("Credit History", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        }

        if (transactions.isEmpty()) {
            item {
                GlassCard {
                    Text("No credit transactions yet.", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            items(transactions.take(20), key = { it.id }) { tx ->
                TransactionRow(tx)
            }
        }

        item { Spacer(Modifier.height(18.dp)) }
    }

    pendingPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { pendingPlan = null },
            containerColor = ObsidianSurfaceHigh,
            title = { Text("Activate ${plan.displayName}?", color = TextPrimary) },
            text = {
                Text(
                    "Billing integration preview: no payment will be charged. ${if (plan.monthlyCredits > 0 && plan != SubscriptionPlan.FREE) "${plan.monthlyCredits} credits will be added to your local balance." else "Your plan tier will update locally."}",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelectPlan(plan)
                        pendingPlan = null
                    }
                ) { Text("Confirm", color = CyanGlint) }
            },
            dismissButton = {
                TextButton(onClick = { pendingPlan = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun TransactionRow(tx: CreditTransactionEntity) {
    val dateLabel = remember(tx.createdAt) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(tx.createdAt))
    }
    GlassCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(tx.reason, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text("$dateLabel • Balance: ${tx.balanceAfter}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Text(
                text = if (tx.delta >= 0) "+${tx.delta}" else "${tx.delta}",
                style = MaterialTheme.typography.titleMedium,
                color = if (tx.delta >= 0) EmeraldSuccess else RoseError,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
