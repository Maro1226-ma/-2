package com.example.data

import android.content.Context
import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * Downloads and caches Adhan MP3 files using OkHttp (proper redirects, User-Agent,
 * timeouts) so Adhan playback works reliably even without live streaming support
 * or while the device is locked / offline.
 */
object AdhanAudioCache {
    private const val TAG = "AdhanAudioCache"
    private const val CACHE_DIR_NAME = "adhan_audio_cache"
    private const val MIN_VALID_BYTES = 8_000L

    private val client: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun cacheFileFor(context: Context, url: String): File {
        val dir = File(context.applicationContext.filesDir, CACHE_DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(url.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(24)
        return File(dir, "adhan_$digest.mp3")
    }

    fun getCachedFileOrNull(context: Context, url: String): File? {
        if (url.isBlank()) return null
        val file = cacheFileFor(context, url)
        return if (file.exists() && file.length() >= MIN_VALID_BYTES) file else null
    }

    fun downloadOrGetCached(context: Context, url: String): File? {
        if (url.isBlank() || !url.startsWith("https://")) return null
        val target = cacheFileFor(context, url)
        if (target.exists() && target.length() >= MIN_VALID_BYTES) {
            return target
        }
        val tmp = File(target.parentFile, "${target.name}.tmp")
        return try {
            val request = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"
                )
                .header("Accept", "audio/mpeg,audio/*;q=0.9,*/*;q=0.8")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "Adhan download HTTP ${response.code} for $url")
                    return null
                }
                val body = response.body ?: return null
                tmp.outputStream().use { out ->
                    body.byteStream().copyTo(out)
                }
            }
            if (tmp.length() >= MIN_VALID_BYTES) {
                if (target.exists()) target.delete()
                tmp.renameTo(target)
                target
            } else {
                tmp.delete()
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "Adhan download failed for $url: ${e.message}")
            runCatching { tmp.delete() }
            null
        }
    }

    fun prefetchInBackground(context: Context, url: String) {
        if (url.isBlank() || !url.startsWith("https://")) return
        val appCtx = context.applicationContext
        Thread {
            downloadOrGetCached(appCtx, url)
        }.start()
    }
}
