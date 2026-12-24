package com.example.data

import com.example.data.local.ApiIntegrationEntity
import com.example.data.local.AppDatabase
import com.example.data.local.CreditTransactionEntity
import com.example.data.local.GeneratedVideoEntity
import com.example.data.local.UserAccountEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class PhotoMotionRepository(
    private val db: AppDatabase,
    val aiRepository: AiRepository
) {
    private val userDao = db.userAccountDao()
    private val videoDao = db.generatedVideoDao()
    private val txDao = db.creditTransactionDao()
    private val apiDao = db.apiIntegrationDao()

    fun observeAllUsers(): Flow<List<UserAccountEntity>> = userDao.observeAllUsers()

    fun observeUser(userId: String): Flow<UserAccountEntity?> = userDao.observeUserById(userId)

    fun observeVideosForUser(userId: String): Flow<List<GeneratedVideoEntity>> =
        videoDao.observeVideosForUser(userId)

    fun observeAllVideos(): Flow<List<GeneratedVideoEntity>> = videoDao.observeAllVideos()

    fun observeVideoById(videoId: String): Flow<GeneratedVideoEntity?> =
        videoDao.observeVideoById(videoId)

    fun observeTransactionsForUser(userId: String): Flow<List<CreditTransactionEntity>> =
        txDao.observeTransactionsForUser(userId)

    fun observeIntegrations(): Flow<List<ApiIntegrationEntity>> = apiDao.observeAllIntegrations()

    fun observeAppStats(): Flow<AppStats> = combine(
        userDao.observeAllUsers(),
        videoDao.observeAllVideos()
    ) { users, videos ->
        AppStats(
            totalUsers = users.size,
            activeUsers = users.count { it.active },
            totalVideos = videos.size,
            totalCreditsBalance = users.sumOf { it.creditsBalance },
            paidSubscribers = users.count { it.planId != SubscriptionPlan.FREE.id },
            savedVideos = videos.count { it.savedToGallery }
        )
    }

    suspend fun getDefaultDemoUser(): UserAccountEntity? =
        userDao.getUserByEmail("maya@photomotion.local")

    suspend fun signIn(email: String, password: String): Result<UserAccountEntity> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
        }
        val user = userDao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No local account found for that email."))
        if (!user.active) {
            return Result.failure(IllegalStateException("This account is paused by an administrator."))
        }
        if (!PasswordHasher.verify(password, user.passwordSalt, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        return Result.success(user)
    }

    suspend fun signUp(name: String, email: String, password: String): Result<UserAccountEntity> {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter your name."))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Use at least 6 characters for your password."))
        }
        if (userDao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }
        val salt = PasswordHasher.generateSalt()
        val user = UserAccountEntity(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            email = cleanEmail,
            passwordHash = PasswordHasher.hashPassword(password, salt),
            passwordSalt = salt,
            role = UserRole.USER.key,
            planId = SubscriptionPlan.FREE.id,
            creditsBalance = 40,
            lastDailyClaimMillis = 0L,
            active = true
        )
        userDao.insertUser(user)
        txDao.insertTransaction(
            CreditTransactionEntity(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = user.id,
                delta = 40,
                reason = "Welcome free credits",
                balanceAfter = 40
            )
        )
        return Result.success(user)
    }

    suspend fun resetPassword(email: String, newPassword: String): Result<Unit> {
        val user = userDao.getUserByEmail(email.trim())
            ?: return Result.failure(IllegalArgumentException("No account found for that email."))
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(newPassword, salt)
        userDao.updatePassword(user.id, hash, salt)
        return Result.success(Unit)
    }

    suspend fun updateProfileName(userId: String, name: String): Result<Unit> {
        val clean = name.trim()
        if (clean.length < 2) {
            return Result.failure(IllegalArgumentException("Display name must be at least 2 characters."))
        }
        userDao.updateName(userId, clean)
        return Result.success(Unit)
    }

    fun canClaimDailyCredits(user: UserAccountEntity): Boolean {
        val twentyFourHours = 24L * 60L * 60L * 1000L
        return System.currentTimeMillis() - user.lastDailyClaimMillis >= twentyFourHours
    }

    suspend fun claimDailyCredits(userId: String): Result<Int> {
        val user = userDao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("Account not found."))
        if (!canClaimDailyCredits(user)) {
            return Result.failure(IllegalStateException("Daily credits already claimed. Come back tomorrow!"))
        }
        val bonus = 15
        val newBalance = user.creditsBalance + bonus
        userDao.updateDailyClaim(userId, newBalance, System.currentTimeMillis())
        txDao.insertTransaction(
            CreditTransactionEntity(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                delta = bonus,
                reason = "Daily free credits bonus",
                balanceAfter = newBalance
            )
        )
        return Result.success(newBalance)
    }

    suspend fun selectPlan(userId: String, plan: SubscriptionPlan): Result<Int> {
        val user = userDao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("Account not found."))
        val grant = when (plan) {
            SubscriptionPlan.FREE -> 0
            SubscriptionPlan.PRO -> plan.monthlyCredits
            SubscriptionPlan.STUDIO -> plan.monthlyCredits
        }
        val newBalance = user.creditsBalance + grant
        userDao.updatePlanAndCredits(userId, plan.id, newBalance)
        if (grant > 0) {
            txDao.insertTransaction(
                CreditTransactionEntity(
                    id = "tx_${UUID.randomUUID().toString().take(8)}",
                    userId = userId,
                    delta = grant,
                    reason = "${plan.displayName} plan (Billing preview)",
                    balanceAfter = newBalance
                )
            )
        }
        return Result.success(newBalance)
    }

    suspend fun generateAndSaveVideo(
        userId: String,
        request: GenerationRequest,
        onProgress: suspend (GenerationProgress) -> Unit
    ): Result<GeneratedVideoEntity> {
        val user = userDao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("Sign in to generate videos."))
        val cost = CreditCalculator.calculate(request.duration, request.quality, request.style)
        if (user.creditsBalance < cost) {
            return Result.failure(
                IllegalStateException("Insufficient credits ($cost needed, ${user.creditsBalance} available). Claim daily credits or upgrade your plan.")
            )
        }
        if (request.sourceImageRef.isBlank()) {
            return Result.failure(IllegalArgumentException("Please upload a photo before generating."))
        }

        val aiResult = aiRepository.generateVideoPreview(request, onProgress)
            .getOrElse { return Result.failure(it) }

        val newBalance = (user.creditsBalance - cost).coerceAtLeast(0)
        userDao.updateCredits(userId, newBalance)
        val videoId = "vid_${UUID.randomUUID().toString().take(10)}"
        val entity = GeneratedVideoEntity(
            id = videoId,
            userId = userId,
            title = request.title.trim().ifBlank { "${request.motionMode.label} Clip" },
            prompt = request.prompt.trim().ifBlank { request.motionMode.promptHint },
            enhancedPrompt = aiResult.enhancedPrompt,
            directorNotes = aiResult.directorNotes,
            sourceImageRef = request.sourceImageRef,
            motionMode = request.motionMode.label,
            style = request.style.label,
            motionIntensity = request.motionIntensity.label,
            durationSeconds = request.duration.seconds,
            aspectRatio = request.aspectRatio.label,
            quality = request.quality.label,
            creditsCost = cost,
            status = "SAMPLE_PREVIEW",
            savedToGallery = true
        )
        videoDao.insertVideo(entity)
        txDao.insertTransaction(
            CreditTransactionEntity(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                delta = -cost,
                reason = "Generated: ${entity.title} (${entity.durationSeconds}s ${entity.quality})",
                balanceAfter = newBalance
            )
        )
        return Result.success(entity)
    }

    suspend fun toggleSaveToGallery(videoId: String, currentSaved: Boolean) {
        videoDao.updateSavedState(videoId, !currentSaved)
    }

    suspend fun deleteVideo(videoId: String) {
        videoDao.deleteVideoById(videoId)
    }

    suspend fun adminAdjustCredits(targetUserId: String, delta: Int, note: String): Result<Int> {
        val user = userDao.getUserById(targetUserId)
            ?: return Result.failure(IllegalArgumentException("User not found."))
        val updated = (user.creditsBalance + delta).coerceAtLeast(0)
        userDao.updateCredits(targetUserId, updated)
        txDao.insertTransaction(
            CreditTransactionEntity(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = targetUserId,
                delta = delta,
                reason = "Admin: $note",
                balanceAfter = updated
            )
        )
        return Result.success(updated)
    }

    suspend fun adminToggleUserActive(user: UserAccountEntity) {
        userDao.updateActiveStatus(user.id, !user.active)
    }

    suspend fun adminToggleUserRole(user: UserAccountEntity) {
        val next = if (user.role == UserRole.ADMIN.key) UserRole.USER.key else UserRole.ADMIN.key
        userDao.updateRole(user.id, next)
    }

    suspend fun updateApiEndpoint(item: ApiIntegrationEntity, endpoint: String, enabled: Boolean) {
        apiDao.upsertIntegration(
            item.copy(
                endpointUrl = endpoint.trim().ifBlank { item.endpointUrl },
                enabled = enabled,
                lastUpdatedAt = System.currentTimeMillis()
            )
        )
    }
}
