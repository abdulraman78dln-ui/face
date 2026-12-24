package com.example.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object MediaStorageHelper {
    private val ALLOWED_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp")
    private const val MAX_FILE_BYTES = 20L * 1024L * 1024L

    suspend fun copyPickedImageToInternal(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val mime = resolver.getType(uri).orEmpty().lowercase()
                val extFromMime = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.lowercase()
                val safeExt = when {
                    extFromMime in ALLOWED_EXTENSIONS -> extFromMime!!
                    mime.contains("jpeg") || mime.contains("jpg") -> "jpg"
                    mime.contains("png") -> "png"
                    mime.contains("webp") -> "webp"
                    else -> "jpg"
                }

                val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
                val dest = File(photosDir, "photo_${UUID.randomUUID()}.$safeExt")
                var bytesCopied = 0L
                resolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            bytesCopied += read
                            if (bytesCopied > MAX_FILE_BYTES) {
                                output.close()
                                dest.delete()
                                return@withContext Result.failure(
                                    IllegalArgumentException("Image exceeds 20 MB limit. Choose a smaller photo.")
                                )
                            }
                            output.write(buffer, 0, read)
                        }
                    }
                } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected photo."))

                if (bytesCopied == 0L) {
                    dest.delete()
                    return@withContext Result.failure(IllegalStateException("Selected photo file appears empty."))
                }
                Result.success(dest.absolutePath)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun resolveDrawableResId(ref: String): Int? {
        if (!ref.startsWith("drawable:")) return null
        return when (ref.removePrefix("drawable:")) {
            "img_sample_portrait" -> R.drawable.img_sample_portrait_1798082487996
            "img_sample_city" -> R.drawable.img_sample_city_1798082488742
            "img_sample_anime" -> R.drawable.img_sample_anime_1798082489830
            "img_hero_studio" -> R.drawable.img_hero_studio_1798082487255
            else -> R.drawable.img_sample_city_1798082488742
        }
    }

    suspend fun loadBitmap(context: Context, ref: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val resId = resolveDrawableResId(ref)
            if (resId != null) {
                BitmapFactory.decodeResource(context.resources, resId)
            } else {
                val file = File(ref)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun renderWatermarkedSnapshot(
        source: Bitmap,
        title: String,
        styleLabel: String,
        ratioLabel: String
    ): Bitmap {
        val targetW = when (ratioLabel) {
            "9:16" -> 720
            "16:9" -> 1280
            else -> 960
        }
        val targetH = when (ratioLabel) {
            "9:16" -> 1280
            "16:9" -> 720
            else -> 960
        }
        val output = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val srcRatio = source.width.toFloat() / source.height.coerceAtLeast(1)
        val dstRatio = targetW.toFloat() / targetH
        val srcRect = if (srcRatio > dstRatio) {
            val newW = (source.height * dstRatio).toInt()
            val left = (source.width - newW) / 2
            Rect(left, 0, left + newW, source.height)
        } else {
            val newH = (source.width / dstRatio).toInt()
            val top = (source.height - newH) / 2
            Rect(0, top, source.width, top + newH)
        }
        canvas.drawBitmap(source, srcRect, Rect(0, 0, targetW, targetH), Paint(Paint.FILTER_BITMAP_FLAG))

        val overlayPaint = Paint().apply {
            shader = LinearGradient(
                0f, targetH * 0.65f, 0f, targetH.toFloat(),
                0x00090B14, 0xCC090B14.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, targetH * 0.65f, targetW.toFloat(), targetH.toFloat(), overlayPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF8FAFC.toInt()
            textSize = targetW * 0.036f
            isFakeBoldText = true
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFC4B5FD.toInt()
            textSize = targetW * 0.025f
        }
        canvas.drawText(title, targetW * 0.05f, targetH - targetH * 0.07f, labelPaint)
        canvas.drawText("PhotoMotion AI • $styleLabel • Sample Frame", targetW * 0.05f, targetH - targetH * 0.035f, subPaint)
        return output
    }

    suspend fun saveSnapshotToGallery(
        context: Context,
        sourceRef: String,
        title: String,
        styleLabel: String,
        ratioLabel: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val source = loadBitmap(context, sourceRef)
                ?: return@withContext Result.failure(IllegalStateException("Source image not found."))
            val rendered = renderWatermarkedSnapshot(source, title, styleLabel, ratioLabel)
            val fileName = "PhotoMotion_${System.currentTimeMillis()}.jpg"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PhotoMotionAI")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext Result.failure(IllegalStateException("Unable to create gallery entry."))

            resolver.openOutputStream(uri)?.use { out ->
                rendered.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            Result.success("Saved preview frame to Pictures/PhotoMotionAI/$fileName")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createShareIntent(
        context: Context,
        sourceRef: String,
        title: String,
        prompt: String,
        styleLabel: String,
        ratioLabel: String
    ): Result<Intent> = withContext(Dispatchers.IO) {
        try {
            val source = loadBitmap(context, sourceRef)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                if (source != null) {
                    val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
                    val file = File(exportDir, "share_${System.currentTimeMillis()}.jpg")
                    val rendered = renderWatermarkedSnapshot(source, title, styleLabel, ratioLabel)
                    FileOutputStream(file).use { rendered.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    type = "image/jpeg"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } else {
                    type = "text/plain"
                }
                putExtra(
                    Intent.EXTRA_TEXT,
                    "$title — Created with PhotoMotion AI ($styleLabel, $ratioLabel)\nPrompt: $prompt"
                )
            }
            Result.success(Intent.createChooser(shareIntent, "Share PhotoMotion Preview"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
