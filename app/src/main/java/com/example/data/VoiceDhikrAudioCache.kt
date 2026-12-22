package com.example.data

import android.content.Context
import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Downloads and permanently caches authentic MALE Quran reciter audio MP3s from
 * EveryAyah.com for Voice Dhikr Quranic verses/duas so playback uses the exact
 * reciter selected by the user — never a female TTS voice.
 */
object VoiceDhikrAudioCache {
    private const val TAG = "VoiceDhikrAudioCache"
    private const val CACHE_DIR_NAME = "dhikr_reciter_cache"
    private const val MIN_VALID_BYTES = 4_000L
    private val activePrefetchReciter = AtomicReference<String?>(null)

    private val client: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun cacheFileFor(context: Context, reciter: VoiceDhikrReciter, ayahFile: String): File {
        val dir = File(context.applicationContext.filesDir, CACHE_DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "reciter_${reciter.id}_$ayahFile")
    }

    fun urlFor(reciter: VoiceDhikrReciter, ayahFile: String): String {
        return "https://everyayah.com/data/${reciter.everyAyahFolder}/$ayahFile"
    }

    fun getCachedFileOrNull(context: Context, reciterId: String, ayahFile: String): File? {
        if (ayahFile.isBlank()) return null
        val reciter = VoiceDhikrCatalog.findReciterById(reciterId)
        val file = cacheFileFor(context, reciter, ayahFile)
        return if (file.exists() && file.length() >= MIN_VALID_BYTES) file else null
    }

    fun downloadOrGetCached(context: Context, reciterId: String, ayahFile: String): File? {
        if (ayahFile.isBlank()) return null
        val reciter = VoiceDhikrCatalog.findReciterById(reciterId)
        val target = cacheFileFor(context, reciter, ayahFile)
        if (target.exists() && target.length() >= MIN_VALID_BYTES) {
            return target
        }

        val url = urlFor(reciter, ayahFile)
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
                    Log.w(TAG, "Reciter dhikr download HTTP ${response.code} for $url")
                    return null
                }
                val contentType = response.header("Content-Type").orEmpty().lowercase()
                if (contentType.contains("text/html") || contentType.contains("application/json")) {
                    return null
                }
                val bytes = response.body?.bytes() ?: return null
                if (bytes.size < MIN_VALID_BYTES || bytes[0] == '<'.code.toByte()) {
                    return null
                }
                tmp.writeBytes(bytes)
            }
            if (target.exists()) target.delete()
            tmp.renameTo(target)
            target
        } catch (e: Exception) {
            Log.w(TAG, "Reciter dhikr download failed for $url: ${e.message}")
            runCatching { tmp.delete() }
            null
        }
    }

    fun prefetchForReciter(context: Context, reciterId: String) {
        val reciter = VoiceDhikrCatalog.findReciterById(reciterId)
        if (!activePrefetchReciter.compareAndSet(null, reciter.id)) {
            if (activePrefetchReciter.get() == reciter.id) return
        }
        val appCtx = context.applicationContext
        Thread {
            try {
                VoiceDhikrCatalog.phrases.forEach { phrase ->
                    if (phrase.ayahFile.isNotBlank() &&
                        getCachedFileOrNull(appCtx, reciter.id, phrase.ayahFile) == null
                    ) {
                        downloadOrGetCached(appCtx, reciter.id, phrase.ayahFile)
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Reciter prefetch failed: ${e.message}")
            } finally {
                activePrefetchReciter.set(null)
            }
        }.start()
    }
}
