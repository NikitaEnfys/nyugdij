package com.nikitaenfys.nyugdij.ui.photos

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.max
import kotlin.random.Random

object OfflinePhotoLibrary {
    private const val ASSET_DIRECTORY = "photos"

    private val supportedExtensions = setOf(
        "jpg",
        "jpeg",
        "png",
        "webp",
    )

    private val bitmapCache = object : LruCache<String, Bitmap>(24 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return max(1, value.byteCount / 1024)
        }
    }

    fun photoPaths(context: Context): List<String> {
        return context.assets
            .list(ASSET_DIRECTORY)
            .orEmpty()
            .filter { fileName ->
                fileName.substringAfterLast('.', "")
                    .lowercase() in supportedExtensions
            }
            .sorted()
            .map { "$ASSET_DIRECTORY/$it" }
    }

    fun dailyPhotoPath(
        photos: List<String>,
        date: LocalDate = LocalDate.now(),
    ): String? {
        if (photos.isEmpty()) return null

        val epochDay = date.toEpochDay()
        val cycle = Math.floorDiv(epochDay, photos.size.toLong())
        val dayInCycle = Math.floorMod(epochDay, photos.size.toLong()).toInt()

        val shuffled = photos.shuffled(
            Random((cycle xor 0x4E59554744494AL).hashCode()),
        )

        return shuffled[dayInCycle]
    }

    suspend fun loadBitmap(
        context: Context,
        assetPath: String,
        targetSizePx: Int,
    ): Bitmap? = withContext(Dispatchers.IO) {
        val safeTarget = targetSizePx.coerceAtLeast(64)
        val cacheKey = "$assetPath@$safeTarget"

        bitmapCache.get(cacheKey)?.let { return@withContext it }

        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        runCatching {
            context.assets.open(assetPath).use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            }
        }.getOrNull()

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return@withContext null
        }

        var sampleSize = 1
        while (
            bounds.outWidth / (sampleSize * 2) >= safeTarget &&
            bounds.outHeight / (sampleSize * 2) >= safeTarget
        ) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }

        val bitmap = runCatching {
            context.assets.open(assetPath).use { input ->
                BitmapFactory.decodeStream(input, null, options)
            }
        }.getOrNull()

        if (bitmap != null) {
            bitmapCache.put(cacheKey, bitmap)
        }

        bitmap
    }
}
