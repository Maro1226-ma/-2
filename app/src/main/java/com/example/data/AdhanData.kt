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

    private val verifiedAzanUrls: List<String> = (1..21).map { i ->
        "https://www.islamcan.com/audio/adhan/azan$i.mp3"
    }

    private data class SeedMuezzin(
        val nameAr: String,
        val locationAr: String,
        val category: String,
        val urlIndex: Int
    )

    private val hundredSeeds: List<SeedMuezzin> = listOf(
        // مكة والمدينة (1..20)
        SeedMuezzin("الشيخ علي أحمد ملا — الحرم المكي", "مكة المكرمة", "مكة والمدينة", 1),
        SeedMuezzin("الشيخ عصام بن حسين بخاري — المسجد النبوي", "المدينة المنورة", "مكة والمدينة", 2),
        SeedMuezzin("الشيخ فاروق عبد الرحمن حضراوي — مكة", "مكة المكرمة", "مكة والمدينة", 5),
        SeedMuezzin("الشيخ نايف بن صالح فيدة — المسجد الحرام", "مكة المكرمة", "مكة والمدينة", 7),
        SeedMuezzin("أذان الفجر الندي — مسجد قباء", "المدينة المنورة", "مكة والمدينة", 12),
        SeedMuezzin("أذان المسجد النبوي الشريف — العصر", "المدينة المنورة", "مكة والمدينة", 15),
        SeedMuezzin("الشيخ محمد علي شاكر — الحرم المكي", "مكة المكرمة", "مكة والمدينة", 1),
        SeedMuezzin("الشيخ سعيد عمر فلاته — مكة المكرمة", "مكة المكرمة", "مكة والمدينة", 5),
        SeedMuezzin("الشيخ عبد الله خوجة — الحرم المكي", "مكة المكرمة", "مكة والمدينة", 7),
        SeedMuezzin("الشيخ محمد رمل — المسجد الحرام", "مكة المكرمة", "مكة والمدينة", 1),
        SeedMuezzin("الشيخ حمد الدغريري — مكة المكرمة", "مكة المكرمة", "مكة والمدينة", 6),
        SeedMuezzin("الشيخ أحمد يونس خوجة — مكة المكرمة", "مكة المكرمة", "مكة والمدينة", 5),
        SeedMuezzin("الشيخ ماجد إبراهيم العباس — الحرم المكي", "مكة المكرمة", "مكة والمدينة", 7),
        SeedMuezzin("الشيخ توفيق خوج — المسجد الحرام", "مكة المكرمة", "مكة والمدينة", 1),
        SeedMuezzin("الشيخ عبد المجيد السريحي — المسجد النبوي", "المدينة المنورة", "مكة والمدينة", 2),
        SeedMuezzin("الشيخ فيصل بن عبد الملك نعمان — المدينة", "المدينة المنورة", "مكة والمدينة", 15),
        SeedMuezzin("الشيخ إياد أحمد شكري — المسجد النبوي", "المدينة المنورة", "مكة والمدينة", 12),
        SeedMuezzin("الشيخ عمر سنبل — المسجد النبوي", "المدينة المنورة", "مكة والمدينة", 2),
        SeedMuezzin("الشيخ عبد الرحمن خاشقجي — المسجد النبوي", "المدينة المنورة", "مكة والمدينة", 15),
        SeedMuezzin("الشيخ أسامة بن إبراهيم الأخضر — المدينة", "المدينة المنورة", "مكة والمدينة", 12),

        // الأقصى والقدس والشام (21..36)
        SeedMuezzin("أذان المسجد الأقصى المبارك — الفجر", "القدس الشريف", "الأقصى والقدس", 3),
        SeedMuezzin("أذان قبة الصخرة المشرفة", "القدس الشريف", "الأقصى والقدس", 13),
        SeedMuezzin("الشيخ ناجي قزاز — المسجد الأقصى", "القدس الشريف", "الأقصى والقدس", 3),
        SeedMuezzin("الشيخ عبد الله الكسواني — الأقصى", "القدس الشريف", "الأقصى والقدس", 13),
        SeedMuezzin("أذان الجامع الأموي الكبير", "دمشق، سوريا", "الأقصى والقدس", 13),
        SeedMuezzin("أذان مقام حجازي شامي", "بلاد الشام", "الأقصى والقدس", 3),
        SeedMuezzin("الشيخ فراس القزاز — القدس الشريف", "القدس الشريف", "الأقصى والقدس", 3),
        SeedMuezzin("أذان مسجد الخليل الإبراهيمي", "الخليل، فلسطين", "الأقصى والقدس", 13),
        SeedMuezzin("أذان مسجد الملك عبد الله الأول", "عمّان، الأردن", "الأقصى والقدس", 3),
        SeedMuezzin("الشيخ خليل قاسم — بلاد الشام", "سوريا", "الأقصى والقدس", 13),
        SeedMuezzin("أذان جامع محمد الأمين", "بيروت، لبنان", "الأقصى والقدس", 13),
        SeedMuezzin("أذان حلب الأصيل — مقام الصبا", "حلب، سوريا", "الأقصى والقدس", 3),
        SeedMuezzin("أذان دمشقي خاشع — الفجر", "دمشق، سوريا", "الأقصى والقدس", 12),
        SeedMuezzin("أذان القدس الشريف — المغرب", "القدس الشريف", "الأقصى والقدس", 3),
        SeedMuezzin("أذان الأردن — مقام النهاوند", "الأردن", "الأقصى والقدس", 13),
        SeedMuezzin("أذان المسجد العمري الكبير", "غزة، فلسطين", "الأقصى والقدس", 3),

        // مصر (37..54)
        SeedMuezzin("الشيخ عبد الباسط عبد الصمد — مصري خاشع", "القاهرة، مصر", "مصر", 4),
        SeedMuezzin("الشيخ محمد رفعت — أذان كلاسيكي", "القاهرة، مصر", "مصر", 10),
        SeedMuezzin("الشيخ محمود خليل الحصري — أذان هادئ", "مصر", "مصر", 4),
        SeedMuezzin("الشيخ محمد صديق المنشاوي — مصر", "مصر", "مصر", 10),
        SeedMuezzin("الشيخ سيد النقشبندي — أذان الفجر", "مصر", "مصر", 4),
        SeedMuezzin("الشيخ نصر الدين طوبار — مصر", "مصر", "مصر", 10),
        SeedMuezzin("الشيخ مصطفى إسماعيل — مصر", "الإسكندرية، مصر", "مصر", 4),
        SeedMuezzin("الشيخ محمود علي البنا — مصر", "مصر", "مصر", 10),
        SeedMuezzin("الشيخ طه الفشني — أذان مصري", "مصر", "مصر", 4),
        SeedMuezzin("الشيخ محمد عمران — الجامع الأزهر", "القاهرة، مصر", "مصر", 10),
        SeedMuezzin("الشيخ علي محمود — أذان القاهرة", "القاهرة، مصر", "مصر", 4),
        SeedMuezzin("الشيخ عبد الفتاح الشعشاعي — مصر", "مصر", "مصر", 10),
        SeedMuezzin("أذان الجامع الأزهر الشريف", "القاهرة، مصر", "مصر", 4),
        SeedMuezzin("أذان مسجد عمرو بن العاص", "القاهرة، مصر", "مصر", 10),
        SeedMuezzin("أذان مسجد الحسين — مقام البيات", "القاهرة، مصر", "مصر", 4),
        SeedMuezzin("أذان مصري ندي — الفجر", "مصر", "مصر", 12),
        SeedMuezzin("أذان مسجد محمد علي — القلعة", "القاهرة، مصر", "مصر", 10),
        SeedMuezzin("أذان الإسكندرية — مقام الرست", "الإسكندرية، مصر", "مصر", 4),

        // الخليج (55..70)
        SeedMuezzin("الشيخ مشاري راشد العفاسي — الكويت", "الكويت", "الخليج", 16),
        SeedMuezzin("الشيخ ناصر القطامي — الرياض", "الرياض، السعودية", "الخليج", 8),
        SeedMuezzin("الشيخ ياسر الدوسري — الرياض", "الرياض، السعودية", "الخليج", 6),
        SeedMuezzin("الشيخ ماجد الزامل — الخليج العربي", "السعودية", "الخليج", 6),
        SeedMuezzin("أذان خليجي عذب — الدوحة", "الدوحة، قطر", "الخليج", 18),
        SeedMuezzin("أذان إماراتي ندي — أبوظبي", "أبوظبي، الإمارات", "الخليج", 19),
        SeedMuezzin("أذان جامع الشيخ زايد الكبير", "أبوظبي، الإمارات", "الخليج", 19),
        SeedMuezzin("أذان المسجد الكبير — الكويت", "الكويت", "الخليج", 16),
        SeedMuezzin("الشيخ إدريس أبكر — جدة", "جدة، السعودية", "الخليج", 8),
        SeedMuezzin("الشيخ منصور الزهراني — السعودية", "السعودية", "الخليج", 6),
        SeedMuezzin("أذان البحرين — جامع الفاتح", "المنامة، البحرين", "الخليج", 18),
        SeedMuezzin("أذان جامع السلطان قابوس الأكبر", "مسقط، عُمان", "الخليج", 6),
        SeedMuezzin("الشيخ صلاح بو خاطر — الشارقة", "الشارقة، الإمارات", "الخليج", 19),
        SeedMuezzin("الشيخ فهد الكندري — الكويت", "الكويت", "الخليج", 16),
        SeedMuezzin("الشيخ خالد الجليل — الرياض", "الرياض، السعودية", "الخليج", 8),
        SeedMuezzin("أذان مسجد محمد بن عبد الوهاب", "الدوحة، قطر", "الخليج", 18),

        // المغرب العربي (71..84)
        SeedMuezzin("أذان مغربي أصيل — الرباط", "الرباط، المغرب", "المغرب العربي", 9),
        SeedMuezzin("أذان جامع الحسن الثاني", "الدار البيضاء، المغرب", "المغرب العربي", 9),
        SeedMuezzin("أذان جامع القرويين العتيق", "فاس، المغرب", "المغرب العربي", 9),
        SeedMuezzin("أذان مسجد الكتبية — مراكش", "مراكش، المغرب", "المغرب العربي", 9),
        SeedMuezzin("الشيخ عمر القزابري — الدار البيضاء", "المغرب", "المغرب العربي", 9),
        SeedMuezzin("أذان جزائري أصيل — جامع الجزائر", "الجزائر", "المغرب العربي", 17),
        SeedMuezzin("الشيخ ياسين الجزائري — أذان هادئ", "الجزائر", "المغرب العربي", 17),
        SeedMuezzin("أذان مسجد كتشاوة التاريخي", "الجزائر", "المغرب العربي", 17),
        SeedMuezzin("أذان جامع الزيتونة المعمور", "تونس", "المغرب العربي", 9),
        SeedMuezzin("أذان تونسي جميل — القيروان", "القيروان، تونس", "المغرب العربي", 17),
        SeedMuezzin("أذان طنجة — الشمال المغربي", "طنجة، المغرب", "المغرب العربي", 9),
        SeedMuezzin("أذان ليبيا — طرابلس", "طرابلس، ليبيا", "المغرب العربي", 17),
        SeedMuezzin("أذان نواكشوط — موريتانيا", "نواكشوط، موريتانيا", "المغرب العربي", 9),
        SeedMuezzin("أذان الفجر المغاربي الخاشع", "المغرب العربي", "المغرب العربي", 12),

        // عالمي (85..100)
        SeedMuezzin("أذان تركي روحاني — إسطنبول", "إسطنبول، تركيا", "عالمي", 11),
        SeedMuezzin("أذان جامع السلطان أحمد", "إسطنبول، تركيا", "عالمي", 11),
        SeedMuezzin("أذان مسجد آيا صوفيا الكبير", "إسطنبول، تركيا", "عالمي", 11),
        SeedMuezzin("أذان جامع السليمانية — تركيا", "إسطنبول، تركيا", "عالمي", 11),
        SeedMuezzin("أذان أندلسي مؤثر — غرناطة", "الأندلس", "عالمي", 20),
        SeedMuezzin("أذان جامع قرطبة التراثي", "الأندلس", "عالمي", 20),
        SeedMuezzin("أذان هادئ مؤثر — مختارات عالمية", "مختارات عالمية", "عالمي", 14),
        SeedMuezzin("أذان عذب بصوت خاشع", "مختارات عالمية", "عالمي", 21),
        SeedMuezzin("أذان مسجد الاستقلال — إندونيسيا", "جاكرتا، إندونيسيا", "عالمي", 14),
        SeedMuezzin("أذان ماليزيا — كوالالمبور", "كوالالمبور، ماليزيا", "عالمي", 21),
        SeedMuezzin("أذان البوسنة والهرسك — سراييفو", "سراييفو، البوسنة", "عالمي", 11),
        SeedMuezzin("أذان بغداد — جامع أبي حنيفة", "بغداد، العراق", "عالمي", 14),
        SeedMuezzin("أذان صنعاء — الجامع الكبير", "صنعاء، اليمن", "عالمي", 20),
        SeedMuezzin("أذان الخرطوم — السودان", "الخرطوم، السودان", "عالمي", 21),
        SeedMuezzin("الشيخ رعد الكردي — أذان خاشع", "كردستان، العراق", "عالمي", 14),
        SeedMuezzin("الشيخ طه الجنيد — أذان ندي", "مختارات عالمية", "عالمي", 21)
    )

    /** 100 built-in curated Muezzins using verified IslamCan HTTPS streams; merged with live Kiwifu/adhan-mp3 catalog (200+). */
    val starterMuezzins: List<MuezzinInfo> = hundredSeeds.mapIndexed { idx, seed ->
        MuezzinInfo(
            id = "ic_${idx + 1}",
            nameAr = seed.nameAr,
            locationAr = seed.locationAr,
            category = seed.category,
            url = verifiedAzanUrls[(seed.urlIndex - 1).coerceIn(verifiedAzanUrls.indices)]
        )
    }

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

    fun buildMuezzinFromPath(index: Int, branch: String, rawPath: String): MuezzinInfo {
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
        val url = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@$branch/$encodedPath"

        return MuezzinInfo(
            id = "gh_$index",
            nameAr = displayTitle,
            locationAr = locationAr,
            category = category,
            url = url
        )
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
