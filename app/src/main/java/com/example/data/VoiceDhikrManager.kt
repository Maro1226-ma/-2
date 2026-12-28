package com.example.data

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import java.io.File
import java.io.FileInputStream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar
import java.util.Locale

data class VoiceDhikrReciter(
    val id: String,
    val nameAr: String,
    val subtitleAr: String,
    val everyAyahFolder: String
)

data class VoiceDhikrLanguageOption(
    val code: String,
    val label: String,
    val localeTag: String
)

data class VoiceDhikrPhrase(
    val id: String,
    val shortLabel: String,
    val spokenText: String,
    val ayahFile: String = "",
    val surahRef: String = ""
)

object VoiceDhikrCatalog {
    val reciters: List<VoiceDhikrReciter> = listOf(
        VoiceDhikrReciter(
            id = "alafasy",
            nameAr = "مشاري راشد العفاسي",
            subtitleAr = "صوت خاشع — الكويت",
            everyAyahFolder = "Alafasy_128kbps"
        ),
        VoiceDhikrReciter(
            id = "maher",
            nameAr = "ماهر المعيقلي",
            subtitleAr = "إمام الحرم المكي",
            everyAyahFolder = "MaherAlMuaiqly128kbps"
        ),
        VoiceDhikrReciter(
            id = "yasser",
            nameAr = "ياسر الدوسري",
            subtitleAr = "إمام الحرم المكي",
            everyAyahFolder = "Yasser_Ad-Dussary_128kbps"
        ),
        VoiceDhikrReciter(
            id = "husary",
            nameAr = "محمود خليل الحصري",
            subtitleAr = "ترتيل متقن — مصر",
            everyAyahFolder = "Husary_128kbps"
        ),
        VoiceDhikrReciter(
            id = "abdulbasit",
            nameAr = "عبد الباسط عبد الصمد",
            subtitleAr = "ترتيل أصيل — مصر",
            everyAyahFolder = "Abdul_Basit_Murattal_192kbps"
        )
    )

    fun findReciterById(id: String): VoiceDhikrReciter =
        reciters.firstOrNull { it.id == id } ?: reciters.first()

    val phrases: List<VoiceDhikrPhrase> = listOf(
        VoiceDhikrPhrase(
            id = "salawat",
            shortLabel = "الصلاة على النبي ﷺ",
            spokenText = "إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ يَا أَيُّهَا الَّذِينَ آمَنُوا صَلُّوا عَلَيْهِ وَسَلِّمُوا تَسْلِيمًا",
            ayahFile = "033056.mp3",
            surahRef = "سورة الأحزاب • 56"
        ),
        VoiceDhikrPhrase(
            id = "alhamdulillah",
            shortLabel = "الحمد لله رب العالمين",
            spokenText = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            ayahFile = "001002.mp3",
            surahRef = "سورة الفاتحة • 2"
        ),
        VoiceDhikrPhrase(
            id = "subhanallah",
            shortLabel = "سبحان ربك رب العزة",
            spokenText = "سُبْحَانَ رَبِّكَ رَبِّ الْعِزَّةِ عَمَّا يَصِفُونَ",
            ayahFile = "037180.mp3",
            surahRef = "سورة الصافات • 180"
        ),
        VoiceDhikrPhrase(
            id = "istighfar",
            shortLabel = "رب اغفر لي ولوالدي",
            spokenText = "رَبِّ اغْفِرْ لِي وَلِوَالِدَيَّ وَلِمَنْ دَخَلَ بَيْتِيَ مُؤْمِنًا وَلِلْمُؤْمِنِينَ وَالْمُؤْمِنَاتِ",
            ayahFile = "071028.mp3",
            surahRef = "سورة نوح • 28"
        ),
        VoiceDhikrPhrase(
            id = "hawqala",
            shortLabel = "ربنا آتنا في الدنيا حسنة",
            spokenText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            ayahFile = "002201.mp3",
            surahRef = "سورة البقرة • 201"
        ),
        VoiceDhikrPhrase(
            id = "tahlil",
            shortLabel = "آية الكرسي",
            spokenText = "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ",
            ayahFile = "002255.mp3",
            surahRef = "سورة البقرة • 255"
        ),
        VoiceDhikrPhrase(
            id = "takbir",
            shortLabel = "ربنا لا تزغ قلوبنا",
            spokenText = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِنْ لَدُنْكَ رَحْمَةً إِنَّكَ أَنْتَ الْوَهَّابُ",
            ayahFile = "003008.mp3",
            surahRef = "سورة آل عمران • 8"
        ),
        VoiceDhikrPhrase(
            id = "hasbi",
            shortLabel = "حسبي الله ونعم الوكيل",
            spokenText = "فَإِنْ تَوَلَّوْا فَقُلْ حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            ayahFile = "009129.mp3",
            surahRef = "سورة التوبة • 129"
        ),
        VoiceDhikrPhrase(
            id = "hayy",
            shortLabel = "رب اجعلني مقيم الصلاة",
            spokenText = "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِنْ ذُرِّيَّتِي رَبَّنَا وَتَقَبَّلْ دُعَاءِ",
            ayahFile = "014040.mp3",
            surahRef = "سورة إبراهيم • 40"
        ),
        VoiceDhikrPhrase(
            id = "yunus",
            shortLabel = "دعاء ذي النون",
            spokenText = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            ayahFile = "021087.mp3",
            surahRef = "سورة الأنبياء • 87"
        )
    )

    fun findPhraseByText(text: String): VoiceDhikrPhrase? {
        val cleaned = text.trim()
        return phrases.firstOrNull {
            it.spokenText == cleaned || it.shortLabel == cleaned ||
                (it.ayahFile.isNotBlank() && it.ayahFile == cleaned)
        } ?: frenchTexts.entries.firstOrNull { it.value.second == cleaned }?.let { entry ->
            phrases.firstOrNull { it.id == entry.key }
        } ?: englishTexts.entries.firstOrNull { it.value.second == cleaned }?.let { entry ->
            phrases.firstOrNull { it.id == entry.key }
        }
    }

    val languageOptions: List<VoiceDhikrLanguageOption> = listOf(
        VoiceDhikrLanguageOption("ar", "العربية (القراء)", "ar"),
        VoiceDhikrLanguageOption("fr", "Français", "fr"),
        VoiceDhikrLanguageOption("en", "English", "en")
    )

    private val frenchTexts: Map<String, Pair<String, String>> = mapOf(
        "salawat" to ("Prière sur le Prophète ﷺ" to "Allah et Ses Anges prient sur le Prophète. Ô croyants, priez sur lui et adressez-lui vos salutations"),
        "alhamdulillah" to ("Alhamdulillah" to "Louange à Allah, Seigneur de l'univers"),
        "subhanallah" to ("Subhanallah" to "Gloire à ton Seigneur, le Seigneur de la puissance, au-dessus de ce qu'ils décrivent"),
        "istighfar" to ("Pardon pour mes parents" to "Seigneur, pardonne-moi ainsi qu'à mes parents et aux croyants"),
        "hawqala" to ("Rabbana Atina" to "Seigneur, accorde-nous belle part ici-bas et belle part dans l'au-delà"),
        "tahlil" to ("Ayat al-Kursi" to "Allah, point de divinité à part Lui, le Vivant, Celui qui subsiste par Lui-même"),
        "takbir" to ("Raffermis nos cœurs" to "Seigneur, ne laisse pas dévier nos cœurs après que Tu nous aies guidés"),
        "hasbi" to ("Hasbiyallah" to "Allah me suffit, en Lui je place ma confiance"),
        "hayy" to ("Assiduité dans la prière" to "Seigneur, fais que j'accomplisse assidûment la prière ainsi que ma descendance"),
        "yunus" to ("Invocation de Younous" to "Point de divinité à part Toi, gloire à Toi, j'ai été parmi les injustes")
    )

    private val englishTexts: Map<String, Pair<String, String>> = mapOf(
        "salawat" to ("Blessings on the Prophet ﷺ" to "Allah and His angels send blessings upon the Prophet. Send peace and blessings upon him"),
        "alhamdulillah" to ("Alhamdulillah" to "All praise is due to Allah, Lord of the worlds"),
        "subhanallah" to ("Subhanallah" to "Exalted is your Lord, the Lord of might, above what they describe"),
        "istighfar" to ("Forgive my parents" to "My Lord, forgive me and my parents and the believers"),
        "hawqala" to ("Rabbana Atina" to "Our Lord, grant us good in this world and good in the Hereafter"),
        "tahlil" to ("Ayat al-Kursi" to "Allah, there is no deity except Him, the Ever-Living, the Sustainer"),
        "takbir" to ("Keep our hearts firm" to "Our Lord, let not our hearts deviate after You have guided us"),
        "hasbi" to ("Hasbiyallah" to "Sufficient for me is Allah; in Him I have put my trust"),
        "hayy" to ("Establish prayer" to "My Lord, make me an establisher of prayer and from my descendants"),
        "yunus" to ("Dua of Yunus" to "There is no deity except You; exalted are You, I have been among the wrongdoers")
    )

    val intervalOptions: List<Int> = listOf(5, 10, 15, 30, 60)
    val preAdhanMinuteOptions: List<Int> = listOf(5, 10, 15, 30)

    fun localizedPhrases(languageCode: String): List<VoiceDhikrPhrase> {
        return when (languageCode) {
            "fr" -> phrases.map { p ->
                val tr = frenchTexts[p.id]
                if (tr != null) p.copy(shortLabel = tr.first, spokenText = tr.second) else p
            }
            "en" -> phrases.map { p ->
                val tr = englishTexts[p.id]
                if (tr != null) p.copy(shortLabel = tr.first, spokenText = tr.second) else p
            }
            else -> phrases
        }
    }

    fun resolveActivePhrases(
        selectedIds: Set<String>,
        customText: String,
        languageCode: String = "ar"
    ): List<String> {
        val localized = localizedPhrases(languageCode)
        val list = localized.filter { it.id in selectedIds }.map { it.spokenText }.toMutableList()
        val custom = customText.trim()
        if (custom.isNotEmpty()) {
            list.add(custom)
        }
        if (list.isEmpty()) {
            list.add(localized.first().spokenText)
        }
        return list
    }

    fun fallbackPhraseForText(text: String, preferredLang: String): String {
        val byArabic = phrases.firstOrNull { it.spokenText == text || text.contains(it.shortLabel) }
        if (byArabic != null) {
            return when (preferredLang) {
                "en" -> englishTexts[byArabic.id]?.second ?: frenchTexts[byArabic.id]?.second ?: text
                else -> frenchTexts[byArabic.id]?.second ?: englishTexts[byArabic.id]?.second ?: text
            }
        }
        return text
    }

    data class LocaleResolution(
        val requestedAvailable: Boolean,
        val activeLanguageCode: String
    )

    fun applyExactLocale(engine: TextToSpeech, languageCode: String): Boolean {
        val normalized = when (languageCode) {
            "fr", "en" -> languageCode
            else -> "ar"
        }
        return trySetLanguageOrVoice(engine, normalized)
    }

    fun applyBestLocale(engine: TextToSpeech, languageCode: String): Boolean {
        return applyExactLocale(engine, languageCode)
    }

    fun applyBestLocaleWithFallback(engine: TextToSpeech, languageCode: String): LocaleResolution {
        val normalized = when (languageCode) {
            "fr", "en" -> languageCode
            else -> "ar"
        }
        if (trySetLanguageOrVoice(engine, normalized)) {
            return LocaleResolution(requestedAvailable = true, activeLanguageCode = normalized)
        }
        // For Arabic, NEVER silently switch to English or French!
        if (normalized == "ar") {
            return LocaleResolution(requestedAvailable = false, activeLanguageCode = "ar")
        }
        val fallbacks = listOf("fr", "en").filter { it != normalized }
        for (fb in fallbacks) {
            if (trySetLanguageOrVoice(engine, fb)) {
                return LocaleResolution(requestedAvailable = false, activeLanguageCode = fb)
            }
        }
        runCatching { engine.setLanguage(Locale.getDefault()) }
        return LocaleResolution(
            requestedAvailable = false,
            activeLanguageCode = Locale.getDefault().language.ifBlank { "en" }
        )
    }

    private fun trySetLanguageOrVoice(engine: TextToSpeech, lang: String): Boolean {
        val voices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        val langVoices = voices.filter { it.locale.language.equals(lang, ignoreCase = true) }

        if (langVoices.isNotEmpty()) {
            // Prefer MALE voices explicitly and avoid known female indicators
            val maleHints = listOf("male", "-m", "_m", "naif", "hamed", "tarik", "maged", "omar", "shaheen", "ismail", "bassel", "ahmad", "ahmed", "ali", "ars", "arc", "ard", "arm")
            val femaleHints = listOf("female", "-f", "_f", "laila", "sara", "salma", "fatima", "amira", "zari", "hoda", "arb", "arz", "ara-x-ard-female")
            val preferred = langVoices.sortedByDescending { v ->
                val name = v.name.lowercase()
                var score = 0
                if (!v.isNetworkConnectionRequired) score += 2
                if (maleHints.any { name.contains(it) }) score += 10
                if (femaleHints.any { name.contains(it) }) score -= 12
                score
            }.firstOrNull()
            if (preferred != null) {
                val res = runCatching { engine.setVoice(preferred) }.getOrDefault(TextToSpeech.ERROR)
                if (res == TextToSpeech.SUCCESS) return true
            }
        }

        val candidateTags = when (lang) {
            "ar" -> listOf("ar-SA", "ar-MA", "ar-EG", "ar-AE", "ar-DZ", "ar-TN", "ar-JO", "ar")
            "fr" -> listOf("fr-FR", "fr-MA", "fr")
            else -> listOf("en-US", "en-GB", "en")
        }
        for (tag in candidateTags) {
            val locale = Locale.forLanguageTag(tag)
            val res = runCatching { engine.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                return true
            }
        }
        return false
    }

    fun isMaleVoiceActive(engine: TextToSpeech): Boolean {
        val name = runCatching { engine.voice?.name?.lowercase().orEmpty() }.getOrDefault("")
        if (name.isBlank()) return false
        val maleHints = listOf("male", "-m", "_m", "naif", "hamed", "tarik", "maged", "omar", "shaheen", "ismail", "bassel")
        val femaleHints = listOf("female", "-f", "_f", "laila", "sara", "salma", "fatima", "amira", "zari", "hoda")
        return maleHints.any { name.contains(it) } && femaleHints.none { name.contains(it) }
    }
}

data class VoiceTtsState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val error: String? = null,
    val needsArabicVoicePack: Boolean = false
)

class VoiceDhikrSpeaker(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var focusRequest: AudioFocusRequest? = null
    private val _state = MutableStateFlow(VoiceTtsState())
    val state: StateFlow<VoiceTtsState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var activePlayToken = 0
    private var triedGoogleEngineFallback = false
    private var pendingText: String? = null
    private var pendingRate: Float = 0.95f
    private var currentLanguage: String = "ar"
    private var currentReciterId: String = "alafasy"

    private val speechAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    init {
        initEngine(enginePackage = null)
        VoiceDhikrAudioCache.prefetchForReciter(appContext, currentReciterId)
    }

    private fun initEngine(enginePackage: String?) {
        val listener = TextToSpeech.OnInitListener { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts
                if (engine != null) {
                    runCatching { engine.setAudioAttributes(speechAttributes) }
                    val exactOk = VoiceDhikrCatalog.applyExactLocale(engine, currentLanguage)
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _state.update { it.copy(isSpeaking = true) }
                        }

                        override fun onDone(utteranceId: String?) {
                            abandonFocus()
                            _state.update { it.copy(isSpeaking = false) }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            abandonFocus()
                            _state.update {
                                it.copy(
                                    isSpeaking = false,
                                    error = "تعذّر نطق الذكر بهذا الصوت، جرّب تثبيت حزمة الصوت من إعدادات الهاتف."
                                )
                            }
                        }
                    })
                    _state.value = VoiceTtsState(
                        isReady = true,
                        isSpeaking = false,
                        error = null,
                        needsArabicVoicePack = currentLanguage == "ar" && !exactOk
                    )
                    pendingText?.let { queued ->
                        pendingText = null
                        speak(queued, pendingRate, currentLanguage)
                    }
                }
            } else if (!triedGoogleEngineFallback && enginePackage == null) {
                triedGoogleEngineFallback = true
                runCatching { tts?.shutdown() }
                tts = null
                initEngine("com.google.android.tts")
            } else {
                _state.value = VoiceTtsState(
                    isReady = false,
                    isSpeaking = false,
                    error = if (currentLanguage == "ar") null else "محرك النطق الصوتي غير متوفر حالياً.",
                    needsArabicVoicePack = currentLanguage == "ar"
                )
            }
        }
        tts = try {
            if (enginePackage != null) {
                TextToSpeech(appContext, listener, enginePackage)
            } else {
                TextToSpeech(appContext, listener)
            }
        } catch (_: Exception) {
            if (!triedGoogleEngineFallback && enginePackage == null) {
                triedGoogleEngineFallback = true
                runCatching { TextToSpeech(appContext, listener, "com.google.android.tts") }.getOrNull()
            } else {
                null
            }
        }
    }

    fun setLanguage(languageCode: String) {
        currentLanguage = languageCode
        if (languageCode == "ar") {
            VoiceDhikrAudioCache.prefetchForReciter(appContext, currentReciterId)
        }
        val engine = tts
        if (engine != null && _state.value.isReady) {
            val ok = VoiceDhikrCatalog.applyExactLocale(engine, languageCode)
            _state.update {
                it.copy(
                    error = null,
                    needsArabicVoicePack = languageCode == "ar" && !ok
                )
            }
        } else {
            _state.update { it.copy(error = null) }
        }
    }

    fun setReciter(reciterId: String) {
        val resolved = VoiceDhikrCatalog.findReciterById(reciterId).id
        currentReciterId = resolved
        if (currentLanguage == "ar") {
            VoiceDhikrAudioCache.prefetchForReciter(appContext, resolved)
        }
    }

    private fun requestFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(speechAttributes)
                .build()
            focusRequest = req
            runCatching { am.requestAudioFocus(req) }
        } else {
            @Suppress("DEPRECATION")
            runCatching {
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        }
    }

    private fun abandonFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { req -> runCatching { am.abandonAudioFocusRequest(req) } }
            focusRequest = null
        } else {
            @Suppress("DEPRECATION")
            runCatching { am.abandonAudioFocus(null) }
        }
    }

    private fun releaseMediaPlayer() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun playMp3File(token: Int, file: File, rate: Float, onFailed: () -> Unit) {
        mainHandler.post {
            if (token != activePlayToken) return@post
            releaseMediaPlayer()
            runCatching { tts?.stop() }
            try {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(speechAttributes)
                    FileInputStream(file).use { fis ->
                        setDataSource(fis.fd)
                    }
                    setOnPreparedListener { player ->
                        if (token != activePlayToken) {
                            runCatching { player.release() }
                            return@setOnPreparedListener
                        }
                        runCatching {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                player.playbackParams = PlaybackParams().setSpeed(rate.coerceIn(0.70f, 1.30f))
                            }
                        }
                        requestFocus()
                        runCatching {
                            player.start()
                            _state.update { it.copy(isSpeaking = true, error = null) }
                        }.onFailure {
                            abandonFocus()
                            onFailed()
                        }
                    }
                    setOnCompletionListener {
                        if (token == activePlayToken) {
                            abandonFocus()
                            releaseMediaPlayer()
                            _state.update { it.copy(isSpeaking = false) }
                        }
                    }
                    setOnErrorListener { _, _, _ ->
                        if (token == activePlayToken) {
                            abandonFocus()
                            releaseMediaPlayer()
                            onFailed()
                        }
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer = mp
            } catch (_: Exception) {
                onFailed()
            }
        }
    }

    fun speak(
        text: String,
        rate: Float = 0.95f,
        languageCode: String = currentLanguage,
        reciterId: String = currentReciterId
    ) {
        currentLanguage = languageCode
        currentReciterId = VoiceDhikrCatalog.findReciterById(reciterId).id
        val token = ++activePlayToken
        releaseMediaPlayer()
        runCatching { tts?.stop() }

        val mediaVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 1
        if (mediaVol == 0) {
            _state.update {
                it.copy(error = "مستوى صوت الوسائط مكتوم (0) — ارفع الصوت على الهاتف لسماع الأذكار.")
            }
        }

        // For Arabic, ALWAYS play the authentic MALE Quran reciter's MP3 from EveryAyah.com
        // (permanently cached offline on device) whenever this phrase matches a preset verse
        // or a direct 6-digit ayah MP3 filename (e.g. "002255.mp3")!
        val matchedPhrase = VoiceDhikrCatalog.findPhraseByText(text)
        val directAyahFile = if (text.trim().matches(Regex("^\\d{6}\\.mp3$"))) text.trim() else null
        val targetAyahFile = directAyahFile ?: matchedPhrase?.ayahFile.orEmpty()
        if (languageCode == "ar" && targetAyahFile.isNotBlank()) {
            val ayahFile = targetAyahFile
            val cached = VoiceDhikrAudioCache.getCachedFileOrNull(appContext, currentReciterId, ayahFile)
            if (cached != null) {
                playMp3File(token, cached, rate) {
                    if (directAyahFile == null) speakViaStrictTts(token, text, rate, "ar", mediaVol)
                }
                return
            }

            _state.update { it.copy(isSpeaking = true, error = null) }
            Thread {
                val downloaded = VoiceDhikrAudioCache.downloadOrGetCached(appContext, currentReciterId, ayahFile)
                if (token != activePlayToken) return@Thread
                if (downloaded != null) {
                    playMp3File(token, downloaded, rate) {
                        if (directAyahFile == null) {
                            mainHandler.post { speakViaStrictTts(token, text, rate, "ar", mediaVol) }
                        }
                    }
                } else {
                    mainHandler.post {
                        _state.update {
                            it.copy(
                                isSpeaking = false,
                                error = "تعذّر تحميل تلاوة القارئ المختار الآن — تحقق من اتصال الإنترنت مرة واحدة وسيُحفظ الصوت تلقائياً."
                            )
                        }
                    }
                }
            }.start()
            return
        }

        speakViaStrictTts(token, text, rate, languageCode, mediaVol)
    }

    private fun speakViaStrictTts(token: Int, text: String, rate: Float, languageCode: String, mediaVol: Int) {
        if (token != activePlayToken) return
        val engine = tts
        if (engine == null || !_state.value.isReady) {
            if (languageCode == "ar") {
                _state.update {
                    it.copy(
                        isSpeaking = false,
                        error = "الأذكار العشرة تعمل بصوت القارئ الذكوري المختار. للنص المخصّص يرجى تفعيل حزمة الصوت العربية من إعدادات الهاتف.",
                        needsArabicVoicePack = true
                    )
                }
                return
            }
            pendingText = text
            pendingRate = rate
            if (engine == null) {
                triedGoogleEngineFallback = false
                initEngine(null)
            }
            return
        }

        val ok = VoiceDhikrCatalog.applyExactLocale(engine, languageCode)
        if (!ok && languageCode == "ar") {
            _state.update {
                it.copy(
                    isSpeaking = false,
                    error = "الأذكار العشرة تعمل بصوت القارئ الذكوري المختار. للنص المخصّص اتبع زر «تثبيت صوت اللغة العربية».",
                    needsArabicVoicePack = true
                )
            }
            return
        }

        runCatching {
            if (!ok) {
                VoiceDhikrCatalog.applyBestLocaleWithFallback(engine, languageCode)
            }
            requestFocus()
            engine.setSpeechRate(rate.coerceIn(0.65f, 1.35f))
            // Apply natural male pitch for Arabic custom TTS when no explicit male voice pack is tagged
            val pitch = if (languageCode == "ar" && !VoiceDhikrCatalog.isMaleVoiceActive(engine)) 0.80f else 1.0f
            engine.setPitch(pitch)
            val params = android.os.Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            val code = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "dhikr_${System.currentTimeMillis()}")
            if (code == TextToSpeech.ERROR) {
                abandonFocus()
                _state.update {
                    it.copy(
                        isSpeaking = false,
                        error = if (languageCode == "ar") {
                            "تعذّر النطق بالنص المخصّص — اختر أحد الأذكار العشرة لسماع صوت القارئ الذكوري المختار."
                        } else {
                            "تعذّر النطق الصوتي — اضغط على «إعدادات الصوت» وتأكد من تفعيل محرّك Google."
                        },
                        needsArabicVoicePack = languageCode == "ar"
                    )
                }
            } else if (mediaVol > 0) {
                _state.update { it.copy(error = null) }
            }
        }.onFailure {
            abandonFocus()
            _state.update { it.copy(isSpeaking = false, error = "تعذّر تشغيل النطق الصوتي.") }
        }
    }

    fun stop() {
        activePlayToken++
        releaseMediaPlayer()
        runCatching { tts?.stop() }
        abandonFocus()
        _state.update { it.copy(isSpeaking = false) }
    }

    fun shutdown() {
        activePlayToken++
        releaseMediaPlayer()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        abandonFocus()
        tts = null
    }
}

object VoiceDhikrScheduler {
    const val CHANNEL_ID = "noor_voice_dhikr_channel"
    const val EXTRA_PHRASE = "extra_phrase"
    private const val REQUEST_CODE = 3001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "الذكر الصوتي الدوري",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات الذكر الدورية كل 10 دقائق أو حسب اختيارك"
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun scheduleNext(context: Context, intervalMinutes: Int, phraseText: String? = null) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, VoiceDhikrReceiver::class.java).apply {
            if (!phraseText.isNullOrBlank()) {
                putExtra(EXTRA_PHRASE, phraseText)
            }
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val intervalMs = intervalMinutes.coerceAtLeast(5) * 60_000L
        val triggerAt = System.currentTimeMillis() + intervalMs
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        runCatching {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        }.onFailure {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun scheduleRepeating(context: Context, intervalMinutes: Int, phraseText: String) {
        scheduleNext(context, intervalMinutes, phraseText)
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, VoiceDhikrReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }
}

class VoiceDhikrReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val bgPrefs = BackgroundAudioPrefs(context)
        if (!bgPrefs.voiceEnabled) return

        val phrase = intent.getStringExtra(VoiceDhikrScheduler.EXTRA_PHRASE)
            ?.takeIf { it.isNotBlank() }
            ?: bgPrefs.nextVoicePhrase()

        val startedService = runCatching {
            val svcIntent = Intent(context, VoiceDhikrService::class.java).apply {
                action = VoiceDhikrService.ACTION_SPEAK_NOW
                putExtra(VoiceDhikrScheduler.EXTRA_PHRASE, phrase)
            }
            androidx.core.content.ContextCompat.startForegroundService(context, svcIntent)
            true
        }.getOrDefault(false)

        // Ensure next alarm is scheduled even if foreground service start was restricted by OS
        VoiceDhikrScheduler.scheduleNext(context, bgPrefs.voiceIntervalMinutes)

        if (!startedService) {
            runCatching {
                VoiceDhikrScheduler.ensureChannel(context)
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pi = PendingIntent.getActivity(
                    context,
                    3002,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val notification = NotificationCompat.Builder(context, VoiceDhikrScheduler.CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_stat_noor)
                    .setColor(0xFF0A4736.toInt())
                    .setContentTitle("تذكير بالذكر")
                    .setContentText(phrase)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(phrase))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setAutoCancel(true)
                    .setContentIntent(pi)
                    .build()
                nm.notify(3002, notification)
            }
        }
    }
}

object AdhanScheduler {
    const val CHANNEL_ID = "noor_adhan_channel"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_MUEZZIN_NAME = "extra_muezzin_name"
    const val EXTRA_MUEZZIN_URL = "extra_muezzin_url"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تنبيهات الأذان",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات دخول وقت الصلاة والأذان"
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun schedulePrayerAdhan(
        context: Context,
        prayerType: PrayerType,
        epochMillis: Long,
        muezzinName: String,
        muezzinUrl: String = ""
    ) {
        if (!prayerType.isObligatory) return
        ensureChannel(context)
        AdhanPlaybackService.ensureAlarmChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val bgPrefs = BackgroundAudioPrefs(context)
        val resolvedUrl = muezzinUrl.ifBlank { bgPrefs.selectedMuezzinUrl }

        val intent = Intent(context, AdhanReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, prayerType.nameAr)
            putExtra(EXTRA_MUEZZIN_NAME, muezzinName)
            putExtra(EXTRA_MUEZZIN_URL, resolvedUrl)
        }
        val reqCode = 2100 + prayerType.ordinal
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        var triggerAt = epochMillis
        if (triggerAt <= System.currentTimeMillis() + 5_000L) {
            triggerAt = Calendar.getInstance().apply {
                timeInMillis = epochMillis
                add(Calendar.DAY_OF_MONTH, 1)
            }.timeInMillis
        }

        val showIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val showPi = PendingIntent.getActivity(
            context,
            2300 + prayerType.ordinal,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        runCatching {
            if (canExact) {
                val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerAt, showPi)
                alarmManager.setAlarmClock(alarmClockInfo, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        }.onFailure {
            runCatching {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }.onFailure {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        }
    }

    fun cancelPrayerAdhan(context: Context, prayerType: PrayerType) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AdhanReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            2100 + prayerType.ordinal,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }
}

class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val bgPrefs = BackgroundAudioPrefs(context)
        val prayer = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER_NAME) ?: "الصلاة"
        val muezzin = intent.getStringExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME)
            ?.takeIf { it.isNotBlank() } ?: bgPrefs.selectedMuezzinName
        val muezzinUrl = intent.getStringExtra(AdhanScheduler.EXTRA_MUEZZIN_URL)
            ?.takeIf { it.isNotBlank() } ?: bgPrefs.selectedMuezzinUrl

        // Reschedule upcoming prayers for tomorrow automatically
        runCatching { bgPrefs.rescheduleAllFromPrefs(context) }

        val startedService = runCatching {
            val svcIntent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = AdhanPlaybackService.ACTION_PLAY_ADHAN
                putExtra(AdhanScheduler.EXTRA_PRAYER_NAME, prayer)
                putExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME, muezzin)
                putExtra(AdhanScheduler.EXTRA_MUEZZIN_URL, muezzinUrl)
            }
            androidx.core.content.ContextCompat.startForegroundService(context, svcIntent)
            true
        }.getOrDefault(false)

        if (!startedService) {
            runCatching {
                AdhanScheduler.ensureChannel(context)
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                val alarmIntent = Intent(context, com.example.AdhanAlarmActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(AdhanScheduler.EXTRA_PRAYER_NAME, prayer)
                    putExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME, muezzin)
                }
                val pi = PendingIntent.getActivity(
                    context,
                    2200,
                    alarmIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val text = "حان الآن موعد أذان $prayer — $muezzin"
                val notification = NotificationCompat.Builder(context, AdhanScheduler.CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_stat_noor)
                    .setColor(0xFF0A4736.toInt())
                    .setContentTitle("أذان $prayer")
                    .setContentText(text)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setAutoCancel(true)
                    .setContentIntent(pi)
                    .setFullScreenIntent(pi, true)
                    .build()
                nm.notify(2200 + prayer.hashCode().and(0xFF), notification)
            }
        }
    }
}

object PreAdhanScheduler {
    const val CHANNEL_ID = "noor_pre_adhan_channel"
    const val EXTRA_PRAYER_NAME = "extra_pre_prayer_name"
    const val EXTRA_MINUTES_BEFORE = "extra_pre_minutes_before"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تنبيهات اقتراب الأذان",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعار قبل دخول وقت الصلاة بعدد الدقائق الذي تختاره"
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun schedulePreAdhan(
        context: Context,
        prayerType: PrayerType,
        prayerEpochMillis: Long,
        minutesBefore: Int
    ) {
        if (!prayerType.isObligatory) return
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val safeMinutes = minutesBefore.coerceIn(5, 30)
        val offsetMs = safeMinutes * 60_000L

        var triggerAt = prayerEpochMillis - offsetMs
        if (triggerAt <= System.currentTimeMillis() + 5_000L) {
            triggerAt = Calendar.getInstance().apply {
                timeInMillis = prayerEpochMillis
                add(Calendar.DAY_OF_MONTH, 1)
            }.timeInMillis - offsetMs
        }

        val intent = Intent(context, PreAdhanReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, prayerType.nameAr)
            putExtra(EXTRA_MINUTES_BEFORE, safeMinutes)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            2600 + prayerType.ordinal,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        runCatching {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        }.onFailure {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun cancelPreAdhan(context: Context, prayerType: PrayerType) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PreAdhanReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            2600 + prayerType.ordinal,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }
}

class PreAdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val bgPrefs = BackgroundAudioPrefs(context)
        if (!bgPrefs.preAdhanEnabled) return

        val prayer = intent.getStringExtra(PreAdhanScheduler.EXTRA_PRAYER_NAME) ?: "الصلاة"
        val minutes = intent.getIntExtra(PreAdhanScheduler.EXTRA_MINUTES_BEFORE, bgPrefs.preAdhanMinutesBefore)

        runCatching { bgPrefs.rescheduleAllFromPrefs(context) }

        runCatching {
            PreAdhanScheduler.ensureChannel(context)
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                2700 + prayer.hashCode().and(0xFF),
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val message = "اقترب موعد أذان $prayer بعد $minutes دقائق — استعدّ للوضوء والصلاة"
            val notification = NotificationCompat.Builder(context, PreAdhanScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_noor)
                .setColor(0xFF0A4736.toInt())
                .setContentTitle("اقترب أذان $prayer")
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()
            nm.notify(2700 + prayer.hashCode().and(0xFF), notification)
        }
    }
}
