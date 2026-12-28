package com.example.data

import java.util.Locale

data class HizbRange(
    val number: Int,          // 1..60
    val juz: Int,             // 1..30
    val titleAr: String,
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int
)

/**
 * Standard Hafs/Uthmani 60 Hizb boundaries covering the entire Holy Quran (1..60).
 * Pairs with EveryAyah.com ayah MP3s and api.alquran.cloud Surah JSON caches.
 */
object QuranHizbData {

    val surahAyahCounts: IntArray = intArrayOf(
        0,
        7, 286, 200, 176, 120, 165, 206, 75, 129, 109,
        123, 111, 43, 52, 99, 128, 111, 110, 98, 135,
        112, 78, 118, 64, 77, 227, 93, 88, 69, 60,
        34, 30, 73, 54, 45, 83, 182, 88, 75, 85,
        54, 53, 89, 59, 37, 35, 38, 29, 18, 45,
        60, 49, 62, 55, 78, 96, 29, 22, 24, 13,
        14, 11, 11, 18, 12, 12, 30, 52, 52, 44,
        28, 28, 20, 56, 40, 31, 50, 40, 46, 42,
        29, 19, 36, 25, 22, 17, 19, 26, 30, 20,
        15, 21, 11, 8, 8, 19, 5, 8, 8, 11,
        11, 8, 3, 9, 5, 4, 7, 3, 6, 3,
        5, 4, 5, 6
    )

    val allHizbs: List<HizbRange> = listOf(
        HizbRange(1, 1, "الحزب 1 • الفاتحة — البقرة 74", 1, 1, 2, 74),
        HizbRange(2, 1, "الحزب 2 • البقرة 75–141", 2, 75, 2, 141),
        HizbRange(3, 2, "الحزب 3 • البقرة 142–202", 2, 142, 2, 202),
        HizbRange(4, 2, "الحزب 4 • البقرة 203–252", 2, 203, 2, 252),
        HizbRange(5, 3, "الحزب 5 • البقرة 253 — آل عمران 14", 2, 253, 3, 14),
        HizbRange(6, 3, "الحزب 6 • آل عمران 15–92", 3, 15, 3, 92),
        HizbRange(7, 4, "الحزب 7 • آل عمران 93–170", 3, 93, 3, 170),
        HizbRange(8, 4, "الحزب 8 • آل عمران 171 — النساء 23", 3, 171, 4, 23),
        HizbRange(9, 5, "الحزب 9 • النساء 24–87", 4, 24, 4, 87),
        HizbRange(10, 5, "الحزب 10 • النساء 88–147", 4, 88, 4, 147),
        HizbRange(11, 6, "الحزب 11 • النساء 148 — المائدة 26", 4, 148, 5, 26),
        HizbRange(12, 6, "الحزب 12 • المائدة 27–81", 5, 27, 5, 81),
        HizbRange(13, 7, "الحزب 13 • المائدة 82 — الأنعام 35", 5, 82, 6, 35),
        HizbRange(14, 7, "الحزب 14 • الأنعام 36–110", 6, 36, 6, 110),
        HizbRange(15, 8, "الحزب 15 • الأنعام 111–165", 6, 111, 6, 165),
        HizbRange(16, 8, "الحزب 16 • الأعراف 1–87", 7, 1, 7, 87),
        HizbRange(17, 9, "الحزب 17 • الأعراف 88–170", 7, 88, 7, 170),
        HizbRange(18, 9, "الحزب 18 • الأعراف 171 — الأنفال 40", 7, 171, 8, 40),
        HizbRange(19, 10, "الحزب 19 • الأنفال 41 — التوبة 33", 8, 41, 9, 33),
        HizbRange(20, 10, "الحزب 20 • التوبة 34–92", 9, 34, 9, 92),
        HizbRange(21, 11, "الحزب 21 • التوبة 93 — يونس 25", 9, 93, 10, 25),
        HizbRange(22, 11, "الحزب 22 • يونس 26 — هود 5", 10, 26, 11, 5),
        HizbRange(23, 12, "الحزب 23 • هود 6–83", 11, 6, 11, 83),
        HizbRange(24, 12, "الحزب 24 • هود 84 — يوسف 52", 11, 84, 12, 52),
        HizbRange(25, 13, "الحزب 25 • يوسف 53 — الرعد 18", 12, 53, 13, 18),
        HizbRange(26, 13, "الحزب 26 • الرعد 19 — إبراهيم 52", 13, 19, 14, 52),
        HizbRange(27, 14, "الحزب 27 • الحجر 1 — النحل 50", 15, 1, 16, 50),
        HizbRange(28, 14, "الحزب 28 • النحل 51–128", 16, 51, 16, 128),
        HizbRange(29, 15, "الحزب 29 • الإسراء 1–98", 17, 1, 17, 98),
        HizbRange(30, 15, "الحزب 30 • الإسراء 99 — الكهف 74", 17, 99, 18, 74),
        HizbRange(31, 16, "الحزب 31 • الكهف 75 — مريم 98", 18, 75, 19, 98),
        HizbRange(32, 16, "الحزب 32 • طه 1–135", 20, 1, 20, 135),
        HizbRange(33, 17, "الحزب 33 • الأنبياء 1–112", 21, 1, 21, 112),
        HizbRange(34, 17, "الحزب 34 • الحج 1–78", 22, 1, 22, 78),
        HizbRange(35, 18, "الحزب 35 • المؤمنون 1 — النور 20", 23, 1, 24, 20),
        HizbRange(36, 18, "الحزب 36 • النور 21 — الفرقان 20", 24, 21, 25, 20),
        HizbRange(37, 19, "الحزب 37 • الفرقان 21 — الشعراء 110", 25, 21, 26, 110),
        HizbRange(38, 19, "الحزب 38 • الشعراء 111 — النمل 55", 26, 111, 27, 55),
        HizbRange(39, 20, "الحزب 39 • النمل 56 — القصص 50", 27, 56, 28, 50),
        HizbRange(40, 20, "الحزب 40 • القصص 51 — العنكبوت 45", 28, 51, 29, 45),
        HizbRange(41, 21, "الحزب 41 • العنكبوت 46 — لقمان 21", 29, 46, 31, 21),
        HizbRange(42, 21, "الحزب 42 • لقمان 22 — الأحزاب 30", 31, 22, 33, 30),
        HizbRange(43, 22, "الحزب 43 • الأحزاب 31 — سبأ 23", 33, 31, 34, 23),
        HizbRange(44, 22, "الحزب 44 • سبأ 24 — يس 27", 34, 24, 36, 27),
        HizbRange(45, 23, "الحزب 45 • يس 28 — الصافات 144", 36, 28, 37, 144),
        HizbRange(46, 23, "الحزب 46 • الصافات 145 — الزمر 31", 37, 145, 39, 31),
        HizbRange(47, 24, "الحزب 47 • الزمر 32 — غافر 40", 39, 32, 40, 40),
        HizbRange(48, 24, "الحزب 48 • غافر 41 — فصلت 46", 40, 41, 41, 46),
        HizbRange(49, 25, "الحزب 49 • فصلت 47 — الزخرف 23", 41, 47, 43, 23),
        HizbRange(50, 25, "الحزب 50 • الزخرف 24 — الجاثية 37", 43, 24, 45, 37),
        HizbRange(51, 26, "الحزب 51 • الأحقاف 1 — الفتح 17", 46, 1, 48, 17),
        HizbRange(52, 26, "الحزب 52 • الفتح 18 — الذاريات 30", 48, 18, 51, 30),
        HizbRange(53, 27, "الحزب 53 • الذاريات 31 — القمر 55", 51, 31, 54, 55),
        HizbRange(54, 27, "الحزب 54 • الرحمن 1 — الحديد 29", 55, 1, 57, 29),
        HizbRange(55, 28, "الحزب 55 • المجادلة 1 — الصف 14", 58, 1, 61, 14),
        HizbRange(56, 28, "الحزب 56 • الجمعة 1 — التحريم 12", 62, 1, 66, 12),
        HizbRange(57, 29, "الحزب 57 • الملك 1 — نوح 28", 67, 1, 71, 28),
        HizbRange(58, 29, "الحزب 58 • الجن 1 — المرسلات 50", 72, 1, 77, 50),
        HizbRange(59, 30, "الحزب 59 • النبأ 1 — الطارق 17", 78, 1, 86, 17),
        HizbRange(60, 30, "الحزب 60 • الأعلى 1 — الناس 6", 87, 1, 114, 6)
    )

    fun getHizb(number: Int): HizbRange =
        allHizbs.firstOrNull { it.number == number } ?: allHizbs.first()

    /** Lists every (surah, ayah) pair belonging to this Hizb in order. */
    fun ayahCoordsForHizb(hizb: HizbRange): List<Pair<Int, Int>> {
        val result = ArrayList<Pair<Int, Int>>(160)
        for (surah in hizb.startSurah..hizb.endSurah) {
            val maxAyah = surahAyahCounts.getOrElse(surah) { 0 }
            if (maxAyah <= 0) continue
            val from = if (surah == hizb.startSurah) hizb.startAyah else 1
            val to = if (surah == hizb.endSurah) hizb.endAyah.coerceAtMost(maxAyah) else maxAyah
            for (ayah in from..to) {
                result.add(surah to ayah)
            }
        }
        return result
    }

    fun surahNumbersForHizb(hizb: HizbRange): List<Int> =
        (hizb.startSurah..hizb.endSurah).toList()

    fun ayahFileName(surah: Int, ayah: Int): String =
        String.format(Locale.US, "%03d%03d.mp3", surah, ayah)
}
