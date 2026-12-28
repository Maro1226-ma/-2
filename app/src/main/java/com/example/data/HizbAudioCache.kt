package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class HizbAyahItem(
    val surahNumber: Int,
    val surahNameAr: String,
    val ayahNumber: Int,
    val text: String
) {
    val fileName: String get() = QuranHizbData.ayahFileName(surahNumber, ayahNumber)
}

/**
 * Downloads and caches any of the 60 Quran Hizbs locally:
 * - Complete Uthmani text JSONs via IslamicApiRepository (cached offline)
 * - Authentic male reciter ayah MP3s via VoiceDhikrAudioCache (EveryAyah.com)
 */
object HizbAudioCache {

    fun isHizbFullyDownloaded(
        context: Context,
        hizbNumber: Int,
        reciterId: String
    ): Boolean {
        val hizb = QuranHizbData.getHizb(hizbNumber)
        val coords = QuranHizbData.ayahCoordsForHizb(hizb)
        if (coords.isEmpty()) return false
        val apiDir = File(context.applicationContext.filesDir, "islamic_cache")
        val textOk = QuranHizbData.surahNumbersForHizb(hizb).all { s ->
            File(apiDir, "surah_$s.json").let { it.exists() && it.length() > 100 }
        }
        if (!textOk) return false
        return coords.all { (s, a) ->
            VoiceDhikrAudioCache.getCachedFileOrNull(
                context,
                reciterId,
                QuranHizbData.ayahFileName(s, a)
            ) != null
        }
    }

    suspend fun loadHizbText(
        context: Context,
        hizbNumber: Int
    ): Result<List<HizbAyahItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val hizb = QuranHizbData.getHizb(hizbNumber)
            val api = IslamicApiRepository(context.applicationContext)
            val out = mutableListOf<HizbAyahItem>()
            for (s in QuranHizbData.surahNumbersForHizb(hizb)) {
                val detail = api.getSurahDetail(s).getOrThrow()
                val from = if (s == hizb.startSurah) hizb.startAyah else 1
                val to = if (s == hizb.endSurah) hizb.endAyah else detail.meta.ayahCount
                detail.ayahs.filter { it.numberInSurah in from..to }.forEach { a ->
                    out.add(
                        HizbAyahItem(
                            surahNumber = s,
                            surahNameAr = detail.meta.nameAr,
                            ayahNumber = a.numberInSurah,
                            text = a.text
                        )
                    )
                }
            }
            out
        }
    }

    suspend fun downloadHizbForOffline(
        context: Context,
        hizbNumber: Int,
        reciterId: String,
        onProgress: (done: Int, total: Int) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val hizb = QuranHizbData.getHizb(hizbNumber)
            val api = IslamicApiRepository(context.applicationContext)
            // Cache text first
            QuranHizbData.surahNumbersForHizb(hizb).forEach { s ->
                api.getSurahDetail(s).getOrThrow()
            }
            val coords = QuranHizbData.ayahCoordsForHizb(hizb)
            var downloadedCount = 0
            coords.forEachIndexed { idx, (s, a) ->
                val file = VoiceDhikrAudioCache.downloadOrGetCached(
                    context.applicationContext,
                    reciterId,
                    QuranHizbData.ayahFileName(s, a)
                )
                if (file != null) downloadedCount++
                onProgress(idx + 1, coords.size)
            }
            downloadedCount
        }
    }
}
