package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.PasswordHasher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserAccountEntity::class,
        GeneratedVideoEntity::class,
        CreditTransactionEntity::class,
        ApiIntegrationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userAccountDao(): UserAccountDao
    abstract fun generatedVideoDao(): GeneratedVideoDao
    abstract fun creditTransactionDao(): CreditTransactionDao
    abstract fun apiIntegrationDao(): ApiIntegrationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "photomotion_ai.db"
                ).build().also { db ->
                    INSTANCE = db
                    CoroutineScope(Dispatchers.IO).launch {
                        seedIfEmpty(db)
                    }
                }
            }
        }

        private suspend fun seedIfEmpty(db: AppDatabase) {
            if (db.userAccountDao().countUsers() > 0) return

            val now = System.currentTimeMillis()
            val demoSalt = PasswordHasher.generateSalt()
            val demoUser = UserAccountEntity(
                id = "user_demo_creator",
                name = "Maya Lin",
                email = "maya@photomotion.local",
                passwordHash = PasswordHasher.hashPassword("demo1234", demoSalt),
                passwordSalt = demoSalt,
                role = "ADMIN",
                planId = "Pro",
                creditsBalance = 185,
                lastDailyClaimMillis = 0L,
                active = true,
                createdAt = now - 86_400_000L * 14
            )
            val starterSalt = PasswordHasher.generateSalt()
            val secondUser = UserAccountEntity(
                id = "user_alex_rivera",
                name = "Alex Rivera",
                email = "alex@photomotion.local",
                passwordHash = PasswordHasher.hashPassword("alex1234", starterSalt),
                passwordSalt = starterSalt,
                role = "USER",
                planId = "Free",
                creditsBalance = 40,
                lastDailyClaimMillis = now - 86_400_000L,
                active = true,
                createdAt = now - 86_400_000L * 5
            )
            val studioSalt = PasswordHasher.generateSalt()
            val thirdUser = UserAccountEntity(
                id = "user_sara_chen",
                name = "Sara Chen",
                email = "sara@photomotion.local",
                passwordHash = PasswordHasher.hashPassword("sara1234", studioSalt),
                passwordSalt = studioSalt,
                role = "USER",
                planId = "Studio",
                creditsBalance = 1120,
                lastDailyClaimMillis = now,
                active = true,
                createdAt = now - 86_400_000L * 21
            )
            db.userAccountDao().insertUser(demoUser)
            db.userAccountDao().insertUser(secondUser)
            db.userAccountDao().insertUser(thirdUser)

            val samples = listOf(
                GeneratedVideoEntity(
                    id = "sample_city_01",
                    userId = demoUser.id,
                    title = "Neon Rain Avenue",
                    prompt = "Make this photo cinematic with slow camera push-in and shimmering violet reflections.",
                    enhancedPrompt = "[Sample Preview] Slow 35mm gimbal push-in over wet futuristic asphalt, anamorphic lens flare, drifting atmospheric mist.",
                    directorNotes = "[Sample Preview] Built-in studio showcase. Upload your own photo to test interactive motion previews.",
                    sourceImageRef = "drawable:img_sample_city",
                    motionMode = "Cinematic Camera",
                    style = "Cinematic",
                    motionIntensity = "Medium",
                    durationSeconds = 10,
                    aspectRatio = "16:9",
                    quality = "1080p",
                    creditsCost = 17,
                    status = "SAMPLE_PREVIEW",
                    savedToGallery = true,
                    createdAt = now - 3_600_000L * 4
                ),
                GeneratedVideoEntity(
                    id = "sample_portrait_02",
                    userId = demoUser.id,
                    title = "Studio Smile Portrait",
                    prompt = "Make this person smile warmly with subtle head movement and soft blue rim light.",
                    enhancedPrompt = "[Sample Preview] Editorial portrait micro-motion with gentle breathing, natural blink rhythm, and warm studio glow.",
                    directorNotes = "[Sample Preview] Connect Firebase AI Logic to run live Gemini-powered generation.",
                    sourceImageRef = "drawable:img_sample_portrait",
                    motionMode = "Smile & Mood",
                    style = "Realistic",
                    motionIntensity = "Low",
                    durationSeconds = 5,
                    aspectRatio = "9:16",
                    quality = "720p",
                    creditsCost = 8,
                    status = "SAMPLE_PREVIEW",
                    savedToGallery = true,
                    createdAt = now - 3_600_000L * 18
                ),
                GeneratedVideoEntity(
                    id = "sample_anime_03",
                    userId = demoUser.id,
                    title = "Twilight Observatory",
                    prompt = "Animate drifting clouds and floating firefly sparks overlooking the twilight city.",
                    enhancedPrompt = "[Sample Preview] Crisp cel-lit skyline with sweeping clouds, gentle parallax depth, and floating glowing embers.",
                    directorNotes = "[Sample Preview] Connect Firebase AI Logic to generate real cloud AI video output.",
                    sourceImageRef = "drawable:img_sample_anime",
                    motionMode = "Background Motion",
                    style = "Anime",
                    motionIntensity = "High",
                    durationSeconds = 15,
                    aspectRatio = "1:1",
                    quality = "1080p",
                    creditsCost = 21,
                    status = "SAMPLE_PREVIEW",
                    savedToGallery = true,
                    createdAt = now - 86_400_000L * 2
                )
            )
            samples.forEach { db.generatedVideoDao().insertVideo(it) }

            db.creditTransactionDao().insertTransaction(
                CreditTransactionEntity(
                    id = "tx_welcome_01",
                    userId = demoUser.id,
                    delta = 200,
                    reason = "Starter Pro bundle (Local demo)",
                    balanceAfter = 200,
                    createdAt = now - 86_400_000L * 10
                )
            )
            db.creditTransactionDao().insertTransaction(
                CreditTransactionEntity(
                    id = "tx_gen_02",
                    userId = demoUser.id,
                    delta = -15,
                    reason = "Generated sample: Neon Rain Avenue",
                    balanceAfter = 185,
                    createdAt = now - 3_600_000L * 4
                )
            )

            db.apiIntegrationDao().upsertIntegration(
                ApiIntegrationEntity(
                    id = "firebase_ai_logic",
                    providerName = "Firebase AI Logic (Gemini)",
                    endpointUrl = "Not provisioned — enable Firebase setup",
                    modeLabel = "Pending Setup",
                    enabled = false,
                    lastUpdatedAt = now
                )
            )
            db.apiIntegrationDao().upsertIntegration(
                ApiIntegrationEntity(
                    id = "image_to_video_cloud",
                    providerName = "Cloud Image-to-Video Webhook",
                    endpointUrl = "Server-side only (no secret keys in client)",
                    modeLabel = "Sample Preview",
                    enabled = false,
                    lastUpdatedAt = now
                )
            )
        }
    }
}
