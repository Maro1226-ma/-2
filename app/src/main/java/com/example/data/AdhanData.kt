package com.example.data

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.net.URLEncoder

data class MuezzinInfo(
    val id: String,
    val nameAr: String,
    val locationAr: String,
    val category: String,
    val url: String
)

data class AdhanPlayerState(
    val currentId: String? = null,
    val currentName: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val error: String? = null
)

object AdhanData {

    /**
     * 21 genuinely distinct verified IslamCan HTTPS Adhan recordings (zero duplicate URLs).
     * Merged at runtime with deduplicated GitHub repositories (Kiwifu/adhan-mp3 & abodehq/Athan-MP3).
     */
    val starterMuezzins: List<MuezzinInfo> = listOf(
        MuezzinInfo("ic_1", "أذان الحرم المكي — الشيخ علي ملا", "مكة المكرمة", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan1.mp3"),
        MuezzinInfo("ic_2", "أذان المسجد النبوي الشريف", "المدينة المنورة", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan2.mp3"),
        MuezzinInfo("ic_3", "أذان المسجد الأقصى المبارك", "القدس الشريف", "الأقصى والقدس", "https://www.islamcan.com/audio/adhan/azan3.mp3"),
        MuezzinInfo("ic_4", "أذان مصري خاشع — مقام البيات", "القاهرة، مصر", "مصر", "https://www.islamcan.com/audio/adhan/azan4.mp3"),
        MuezzinInfo("ic_5", "أذان مكة المكرمة — صلاة الظهر", "مكة المكرمة", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan5.mp3"),
        MuezzinInfo("ic_6", "أذان خليجي عذب — الرياض", "الرياض، السعودية", "الخليج", "https://www.islamcan.com/audio/adhan/azan6.mp3"),
        MuezzinInfo("ic_7", "أذان المسجد الحرام — صلاة العصر", "مكة المكرمة", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan7.mp3"),
        MuezzinInfo("ic_8", "أذان هادئ مؤثر — الخليج العربي", "المملكة العربية السعودية", "الخليج", "https://www.islamcan.com/audio/adhan/azan8.mp3"),
        MuezzinInfo("ic_9", "أذان مغربي أصيل", "الرباط، المغرب", "المغرب العربي", "https://www.islamcan.com/audio/adhan/azan9.mp3"),
        MuezzinInfo("ic_10", "أذان القاهرة الكلاسيكي", "القاهرة، مصر", "مصر", "https://www.islamcan.com/audio/adhan/azan10.mp3"),
        MuezzinInfo("ic_11", "أذان تركي روحاني — إسطنبول", "إسطنبول، تركيا", "عالمي", "https://www.islamcan.com/audio/adhan/azan11.mp3"),
        MuezzinInfo("ic_12", "أذان الفجر الندي — مسجد قباء", "المدينة المنورة", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan12.mp3"),
        MuezzinInfo("ic_13", "أذان بلاد الشام — الجامع الأموي", "دمشق، سوريا", "الأقصى والقدس", "https://www.islamcan.com/audio/adhan/azan13.mp3"),
        MuezzinInfo("ic_14", "أذان مؤثر — مختارات عالمية 1", "مختارات عالمية", "عالمي", "https://www.islamcan.com/audio/adhan/azan14.mp3"),
        MuezzinInfo("ic_15", "أذان المسجد النبوي — العصر", "المدينة المنورة", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan15.mp3"),
        MuezzinInfo("ic_16", "أذان الكويت العذب", "الكويت", "الخليج", "https://www.islamcan.com/audio/adhan/azan16.mp3"),
        MuezzinInfo("ic_17", "أذان جزائري أصيل", "الجزائر", "المغرب العربي", "https://www.islamcan.com/audio/adhan/azan17.mp3"),
        MuezzinInfo("ic_18", "أذان الدوحة الندي", "الدوحة، قطر", "الخليج", "https://www.islamcan.com/audio/adhan/azan18.mp3"),
        MuezzinInfo("ic_19", "أذان الإمارات — أبوظبي", "أبوظبي، الإمارات", "الخليج", "https://www.islamcan.com/audio/adhan/azan19.mp3"),
        MuezzinInfo("ic_20", "أذان أندلسي تراثي", "الأندلس", "عالمي", "https://www.islamcan.com/audio/adhan/azan20.mp3"),
        MuezzinInfo("ic_21", "أذان عذب خاشع — مختارات عالمية 2", "مختارات عالمية", "عالمي", "https://www.islamcan.com/audio/adhan/azan21.mp3")
    )

    val categories: List<String> = listOf(
        "الكل",
        "مكة والمدينة",
        "الأقصى والقدس",
        "مصر",
        "الخليج",
        "المغرب العربي",
        "عالمي"
    )

    val adhanText: String = buildString {
        appendLine("اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ")
        appendLine("أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ")
        appendLine("أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ")
        appendLine("حَيَّ عَلَى الصَّلَاةِ، حَيَّ عَلَى الصَّلَاةِ")
        appendLine("حَيَّ عَلَى الْفَلَاحِ، حَيَّ عَلَى الْفَلَاحِ")
        appendLine("(في أذان الفجر: الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ - مرتين)")
        appendLine("اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ")
        append("لَا إِلَهَ إِلَّا اللَّهُ")
    }

    const val duaAfterAdhan: String =
        "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ."

    fun buildMuezzinFromPath(
        index: Int,
        branch: String,
        rawPath: String,
        repoSlug: String = "Kiwifu/adhan-mp3",
        idPrefix: String = "gh"
    ): MuezzinInfo {
        val lower = rawPath.lowercase()
        val fileName = rawPath.substringAfterLast('/').removeSuffix(".mp3").removeSuffix(".MP3")
        val cleanName = fileName
            .replace('_', ' ')
            .replace('-', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()

        val (category, locationAr) = when {
            lower.contains("makk") || lower.contains("mecc") || lower.contains("haram") || lower.contains("mulla") ->
                "مكة والمدينة" to "مكة المكرمة"
            lower.contains("madin") || lower.contains("medin") || lower.contains("nabawi") || lower.contains("bukhari") || lower.contains("bokhari") ->
                "مكة والمدينة" to "المدينة المنورة"
            lower.contains("aqsa") || lower.contains("quds") || lower.contains("jerusal") || lower.contains("palest") || lower.contains("jordan") || lower.contains("syria") || lower.contains("lebanon") ->
                "الأقصى والقدس" to "القدس والشام"
            lower.contains("egypt") || lower.contains("misr") || lower.contains("cairo") || lower.contains("basit") || lower.contains("minsh") || lower.contains("husar") || lower.contains("naqsh") || lower.contains("refaat") || lower.contains("rifaat") || lower.contains("banna") || lower.contains("tobar") ->
                "مصر" to "جمهورية مصر"
            lower.contains("kuwait") || lower.contains("qatar") || lower.contains("uae") || lower.contains("dubai") || lower.contains("saudi") || lower.contains("afasy") || lower.contains("alafasy") || lower.contains("qatami") || lower.contains("dosari") || lower.contains("sudais") || lower.contains("shuraim") || lower.contains("maher") || lower.contains("bahrain") || lower.contains("oman") ->
                "الخليج" to "دول الخليج"
            lower.contains("morocc") || lower.contains("maroc") || lower.contains("alger") || lower.contains("tunis") || lower.contains("libya") || lower.contains("maghrib") ->
                "المغرب العربي" to "المغرب العربي"
            lower.contains("turk") || lower.contains("istanb") ->
                "عالمي" to "تركيا"
            lower.contains("indones") || lower.contains("malay") || lower.contains("brunei") ->
                "عالمي" to "جنوب شرق آسيا"
            else -> "عالمي" to "مؤذن عالمي"
        }

        val folderLabel = rawPath.substringBeforeLast('/', "").substringAfterLast('/').replace('_', ' ').replace('-', ' ').trim()
        val displayTitle = if (folderLabel.isNotBlank() && !cleanName.lowercase().contains(folderLabel.lowercase())) {
            "أذان: $cleanName ($folderLabel)"
        } else {
            "أذان: $cleanName"
        }

        val encodedPath = rawPath.split('/').joinToString("/") { segment ->
            URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
        }
        val url = "https://cdn.jsdelivr.net/gh/$repoSlug@$branch/$encodedPath"

        return MuezzinInfo(
            id = "${idPrefix}_$index",
            nameAr = displayTitle,
            locationAr = locationAr,
            category = category,
            url = url
        )
    }

    /** Deduplicates strictly by normalized audio URL and normalized display name. */
    fun deduplicate(list: List<MuezzinInfo>): List<MuezzinInfo> {
        val seenUrls = HashSet<String>()
        val seenNames = HashSet<String>()
        return list.filter { m ->
            val normUrl = m.url.trim().lowercase().removeSuffix("/")
            val normName = m.nameAr.trim().lowercase().replace(Regex("\\s+"), " ")
            if (normUrl.isEmpty() || !seenUrls.add(normUrl)) return@filter false
            if (!seenNames.add(normName)) return@filter false
            true
        }
    }

    fun findById(list: List<MuezzinInfo>, id: String): MuezzinInfo {
        return list.firstOrNull { it.id == id }
            ?: starterMuezzins.firstOrNull { it.id == id }
            ?: starterMuezzins.first()
    }
}

class AdhanAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private var activeToken = 0
    private val _state = MutableStateFlow(AdhanPlayerState())
    val state: StateFlow<AdhanPlayerState> = _state.asStateFlow()

    fun play(muezzin: MuezzinInfo, context: android.content.Context? = null) {
        if (_state.value.currentId == muezzin.id && (_state.value.isPlaying || _state.value.isBuffering)) {
            stop()
            return
        }
        releaseInternal()
        val token = ++activeToken
        _state.value = AdhanPlayerState(
            currentId = muezzin.id,
            currentName = muezzin.nameAr,
            isPlaying = false,
            isBuffering = true,
            error = null
        )

        val timeoutRunnable = Runnable {
            if (token == activeToken && _state.value.isBuffering && !_state.value.isPlaying) {
                releaseInternal()
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        error = "استغرق تحميل الأذان وقتاً طويلاً، تحقّق من الإنترنت أو جرّب مؤذناً آخر."
                    )
                }
            }
        }
        mainHandler.postDelayed(timeoutRunnable, 14_000L)

        if (context != null) {
            val appCtx = context.applicationContext
            Thread {
                val cachedFile = AdhanAudioCache.downloadOrGetCached(appCtx, muezzin.url)
                mainHandler.post {
                    if (token != activeToken) return@post
                    if (cachedFile != null) {
                        startMediaPlayer(
                            token = token,
                            timeoutRunnable = timeoutRunnable,
                            sourceSetter = { mp ->
                                java.io.FileInputStream(cachedFile).use { fis ->
                                    mp.setDataSource(fis.fd)
                                }
                            }
                        )
                    } else {
                        startMediaPlayer(
                            token = token,
                            timeoutRunnable = timeoutRunnable,
                            sourceSetter = { mp -> mp.setDataSource(muezzin.url) }
                        )
                    }
                }
            }.start()
        } else {
            startMediaPlayer(
                token = token,
                timeoutRunnable = timeoutRunnable,
                sourceSetter = { mp -> mp.setDataSource(muezzin.url) }
            )
        }
    }

    private fun startMediaPlayer(
        token: Int,
        timeoutRunnable: Runnable,
        sourceSetter: (MediaPlayer) -> Unit
    ) {
        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { player ->
                mainHandler.removeCallbacks(timeoutRunnable)
                if (token != activeToken) {
                    runCatching { player.release() }
                    return@setOnPreparedListener
                }
                runCatching {
                    player.start()
                    _state.update { it.copy(isPlaying = true, isBuffering = false, error = null) }
                }.onFailure {
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isBuffering = false,
                            error = "تعذّر بدء تشغيل صوت الأذان."
                        )
                    }
                }
            }
            setOnCompletionListener {
                mainHandler.removeCallbacks(timeoutRunnable)
                if (token == activeToken) {
                    _state.update { it.copy(isPlaying = false, isBuffering = false) }
                }
            }
            setOnErrorListener { _, _, _ ->
                mainHandler.removeCallbacks(timeoutRunnable)
                if (token == activeToken) {
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isBuffering = false,
                            error = "تعذّر تشغيل هذا الأذان الآن، جرّب مؤذناً آخر أو تحقق من الإنترنت."
                        )
                    }
                }
                true
            }
        }
        mediaPlayer = mp
        runCatching {
            sourceSetter(mp)
            mp.prepareAsync()
        }.onFailure {
            mainHandler.removeCallbacks(timeoutRunnable)
            if (token == activeToken) {
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        error = "تعذّر تحميل الملف الصوتي للأذان."
                    )
                }
            }
        }
    }

    fun stop() {
        activeToken++
        mainHandler.removeCallbacksAndMessages(null)
        releaseInternal()
        _state.value = AdhanPlayerState()
    }

    private fun releaseInternal() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.reset() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    fun release() {
        activeToken++
        mainHandler.removeCallbacksAndMessages(null)
        releaseInternal()
    }
}
