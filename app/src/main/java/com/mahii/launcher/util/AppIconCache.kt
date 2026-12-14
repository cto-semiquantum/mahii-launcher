package com.mahii.launcher.util

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

object AppIconCache {

    // Bounded to ~12 MB (or 1/16th of max VM heap, whichever is smaller)
    private val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
    private val cacheSizeKb = minOf(12 * 1024, maxMemoryKb / 16).coerceAtLeast(2 * 1024)

    private val cache = object : LruCache<String, ImageBitmap>(cacheSizeKb) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            // ARGB_8888 = 4 bytes per pixel
            return (value.width * value.height * 4) / 1024
        }
    }

    fun getOrLoad(key: String, drawable: Drawable): ImageBitmap {
        cache.get(key)?.let { return it }
        val bitmap = drawable.toBitmap(width = 128, height = 128, config = Bitmap.Config.ARGB_8888)
            .asImageBitmap()
        cache.put(key, bitmap)
        return bitmap
    }
}
