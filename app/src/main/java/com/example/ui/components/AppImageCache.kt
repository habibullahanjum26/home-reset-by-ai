package com.example.ui.components

import android.app.ActivityManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.LocalHomeResetColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Memory-bounded, strictly lazy off-main-thread bitmap cache.
 * - Uses LruCache (max 2 entries on low-RAM devices, 4 on normal devices) so RAM stays tiny.
 * - Decodes WebP artwork on Dispatchers.IO using RGB_565 (half the RAM of ARGB_8888) ONLY when visible.
 * - Clears immediately on Android onTrimMemory() signals to keep low-RAM phones stable.
 */
object AppImageCache {
    @Volatile
    private var cache: LruCache<Int, ImageBitmap>? = null

    @Volatile
    private var lowRamCached: Boolean? = null

    fun isLowRamDevice(context: Context): Boolean {
        lowRamCached?.let { return it }
        val am = context.applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val heapMb = Runtime.getRuntime().maxMemory() / (1024L * 1024L)
        val detected = (am?.isLowRamDevice == true) || heapMb <= 192L
        lowRamCached = detected
        return detected
    }

    private fun getCache(context: Context): LruCache<Int, ImageBitmap> {
        return cache ?: synchronized(this) {
            cache ?: run {
                val maxEntries = if (isLowRamDevice(context)) 2 else 4
                LruCache<Int, ImageBitmap>(maxEntries).also { cache = it }
            }
        }
    }

    fun get(context: Context, @DrawableRes resId: Int): ImageBitmap? =
        getCache(context).get(resId)

    suspend fun loadOrGet(
        context: Context,
        @DrawableRes resId: Int,
        downsampleOnLowRam: Boolean = false
    ): ImageBitmap? {
        val lru = getCache(context)
        lru.get(resId)?.let { return it }
        return withContext(Dispatchers.IO) {
            lru.get(resId)?.let { return@withContext it }
            val sampleSize = if (downsampleOnLowRam && isLowRamDevice(context)) 2 else 1
            decodeResourceSafe(context.applicationContext, resId, sampleSize)?.also { bmp ->
                lru.put(resId, bmp)
            }
        }
    }

    fun trimMemory(level: Int) {
        val lru = cache ?: return
        when {
            level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW -> lru.evictAll()
            level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> lru.trimToSize(1)
        }
    }

    fun clearAll() {
        cache?.evictAll()
    }

    private fun decodeResourceSafe(
        context: Context,
        @DrawableRes resId: Int,
        sampleSize: Int
    ): ImageBitmap? {
        return runCatching {
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.RGB_565
                inScaled = false
                inSampleSize = sampleSize
            }
            BitmapFactory.decodeResource(context.resources, resId, opts)?.asImageBitmap()
        }.getOrNull()
    }
}

@Composable
fun EditorialCachedImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    isThumbnail: Boolean = false
) {
    val context = LocalContext.current
    val ext = LocalHomeResetColors.current
    val cached = AppImageCache.get(context, resId)

    val bitmap by produceState(initialValue = cached, key1 = resId) {
        if (value == null) {
            value = AppImageCache.loadOrGet(
                context = context,
                resId = resId,
                downsampleOnLowRam = isThumbnail
            )
        }
    }

    val readyBitmap = bitmap
    if (readyBitmap != null) {
        Image(
            bitmap = readyBitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.background(ext.linenSurface))
    }
}
