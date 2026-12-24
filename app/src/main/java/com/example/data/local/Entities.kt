package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val role: String = "USER",
    val planId: String = "Free",
    val creditsBalance: Int = 40,
    val lastDailyClaimMillis: Long = 0L,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "generated_videos")
data class GeneratedVideoEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val prompt: String,
    val enhancedPrompt: String,
    val directorNotes: String,
    /** Either absolute path to a copied local file or "drawable:<resource_name>" for bundled samples. */
    val sourceImageRef: String,
    val motionMode: String,
    val style: String,
    val motionIntensity: String,
    val durationSeconds: Int,
    val aspectRatio: String,
    val quality: String,
    val creditsCost: Int,
    val status: String = "SAMPLE_PREVIEW",
    val savedToGallery: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "credit_transactions")
data class CreditTransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val delta: Int,
    val reason: String,
    val balanceAfter: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "api_integrations")
data class ApiIntegrationEntity(
    @PrimaryKey val id: String,
    val providerName: String,
    val endpointUrl: String,
    val modeLabel: String,
    val enabled: Boolean,
    val lastUpdatedAt: Long = System.currentTimeMillis()
)
