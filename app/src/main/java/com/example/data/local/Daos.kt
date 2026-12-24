package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_accounts ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    fun observeUserById(id: String): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccountEntity?

    @Query("SELECT COUNT(*) FROM user_accounts")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccountEntity)

    @Update
    suspend fun updateUser(user: UserAccountEntity)

    @Query("UPDATE user_accounts SET creditsBalance = :newBalance WHERE id = :userId")
    suspend fun updateCredits(userId: String, newBalance: Int)

    @Query("UPDATE user_accounts SET creditsBalance = :newBalance, lastDailyClaimMillis = :claimTime WHERE id = :userId")
    suspend fun updateDailyClaim(userId: String, newBalance: Int, claimTime: Long)

    @Query("UPDATE user_accounts SET planId = :planId, creditsBalance = :newBalance WHERE id = :userId")
    suspend fun updatePlanAndCredits(userId: String, planId: String, newBalance: Int)

    @Query("UPDATE user_accounts SET role = :role WHERE id = :userId")
    suspend fun updateRole(userId: String, role: String)

    @Query("UPDATE user_accounts SET active = :active WHERE id = :userId")
    suspend fun updateActiveStatus(userId: String, active: Boolean)

    @Query("UPDATE user_accounts SET name = :name WHERE id = :userId")
    suspend fun updateName(userId: String, name: String)

    @Query("UPDATE user_accounts SET passwordHash = :hash, passwordSalt = :salt WHERE id = :userId")
    suspend fun updatePassword(userId: String, hash: String, salt: String)
}

@Dao
interface GeneratedVideoDao {
    @Query("SELECT * FROM generated_videos WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeVideosForUser(userId: String): Flow<List<GeneratedVideoEntity>>

    @Query("SELECT * FROM generated_videos ORDER BY createdAt DESC")
    fun observeAllVideos(): Flow<List<GeneratedVideoEntity>>

    @Query("SELECT * FROM generated_videos WHERE id = :videoId LIMIT 1")
    fun observeVideoById(videoId: String): Flow<GeneratedVideoEntity?>

    @Query("SELECT * FROM generated_videos WHERE id = :videoId LIMIT 1")
    suspend fun getVideoById(videoId: String): GeneratedVideoEntity?

    @Query("SELECT COUNT(*) FROM generated_videos")
    suspend fun countVideos(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: GeneratedVideoEntity)

    @Query("UPDATE generated_videos SET savedToGallery = :saved WHERE id = :videoId")
    suspend fun updateSavedState(videoId: String, saved: Boolean)

    @Query("DELETE FROM generated_videos WHERE id = :videoId")
    suspend fun deleteVideoById(videoId: String)
}

@Dao
interface CreditTransactionDao {
    @Query("SELECT * FROM credit_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeTransactionsForUser(userId: String): Flow<List<CreditTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: CreditTransactionEntity)
}

@Dao
interface ApiIntegrationDao {
    @Query("SELECT * FROM api_integrations ORDER BY providerName ASC")
    fun observeAllIntegrations(): Flow<List<ApiIntegrationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIntegration(integration: ApiIntegrationEntity)
}
