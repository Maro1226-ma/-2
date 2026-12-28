package com.example.data

enum class BookCategory(val labelAr: String) {
    QURANIC("علوم القرآن والتفسير"),
    TAJWEED("التجويد"),
    SEERAH("السيرة النبوية"),
    FIQH("الفقه الإسلامي")
}

/**
 * Full original free Islamic book entry backed by verified Internet Archive PDF collections.
 * Zero summaries — downloads the complete original PDF book for offline reading inside the app.
 */
data class FreeBookEntry(
    val id: String,
    val category: BookCategory,
    val title: String,
    val author: String,
    val editionLabel: String,
    val archiveId: String,
    val fallbackArchiveIds: List<String> = emptyList(),
    val description: String
) {
    val sourcePageUrl: String
        get() = "https://archive.org/details/$archiveId"

    val allArchiveIds: List<String>
        get() = listOf(archiveId) + fallbackArchiveIds
}

object FreeBooksCatalog {

    val tajweedBooks: List<FreeBookEntry> = listOf(
        FreeBookEntry(
            id = "tj_tuhfa",
            category = BookCategory.TAJWEED,
            title = "تحفة الأطفال والغلمان في تجويد القرآن",
            author = "الإمام سليمان الجمزوري (ت 1208 هـ)",
            editionLabel = "النسخة الأصلية الكاملة PDF",
            archiveId = "20191128_20191128_1019",
            fallbackArchiveIds = listOf("sa71mir_gmail_20151124", "20191010_20191010_0622", "ozkorallh"),
            description = "المتن الكامل الأصلي لمنظومة تحفة الأطفال مع ضبط الألفاظ والتشكيل."
        ),
        FreeBookEntry(
            id = "tj_jazariyyah",
            category = BookCategory.TAJWEED,
            title = "المقدمة الجزرية (فيما على قارئ القرآن أن يعلمه)",
            author = "الإمام محمد بن الجزري (ت 833 هـ)",
            editionLabel = "النسخة الأصلية الكاملة PDF",
            archiveId = "0703aljazariyyahalqasim",
            fallbackArchiveIds = listOf("Jazria-intro", "nono_971", "sa71mir_gmail_201906"),
            description = "المتن الكامل المحقق للمقدمة الجزرية في مخارج الحروف وصفاتها والتجويد."
        ),
        FreeBookEntry(
            id = "tj_hidayah",
            category = BookCategory.TAJWEED,
            title = "هداية المستفيد في أحكام التجويد",
            author = "الشيخ محمد المحمود",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "20211029_20211029_1751",
            fallbackArchiveIds = listOf("AAskZad-1137741", "Hidayatul-Mustafid"),
            description = "الكتاب الكامل الأصلي في أحكام التجويد بأسلوب السؤال والجواب."
        ),
        FreeBookEntry(
            id = "tj_burhan",
            category = BookCategory.TAJWEED,
            title = "البرهان في تجويد القرآن",
            author = "الشيخ محمد الصادق قمحاوي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "20200128_20200128_0808",
            fallbackArchiveIds = listOf("fresh_soul2030_yahoo_20170307", "ar_albrhan_fi_tjouid_alkran_wrsalah_fi_fdhaal_alkran"),
            description = "النسخة الكاملة الأصلية لكتاب البرهان في تجويد القرآن ورسالة في فضائل القرآن."
        )
    )

    val quranicBooks: List<FreeBookEntry> = listOf(
        FreeBookEntry(
            id = "qb_muyassar",
            category = BookCategory.QURANIC,
            title = "التفسير الميسّر (مجمع الملك فهد)",
            author = "نخبة من علماء التفسير",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "general-00005",
            fallbackArchiveIds = listOf("20240725_20240725_0347", "000072_201807"),
            description = "النسخة الرسمية الكاملة للتفسير الميسّر الصادر عن مجمع الملك فهد لطباعة المصحف الشريف."
        ),
        FreeBookEntry(
            id = "qb_ibn_kathir",
            category = BookCategory.QURANIC,
            title = "تفسير القرآن العظيم (تفسير ابن كثير)",
            author = "الحافظ ابن كثير الدمشقي",
            editionLabel = "مجلدات كاملة PDF",
            archiveId = "20220308_20220308_2247",
            fallbackArchiveIds = listOf("20200104_20200104_0756", "mtfibnkthir"),
            description = "الكتاب الأصلي الكامل لتفسير ابن كثير — يمكنك تحميل المجلدات مجاناً والقراءة أوفلاين."
        ),
        FreeBookEntry(
            id = "qb_saadi",
            category = BookCategory.QURANIC,
            title = "تيسير الكريم الرحمن في تفسير كلام المنان (السعدي)",
            author = "الشيخ عبد الرحمن بن ناصر السعدي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "tafsir-sa3di-ibn-jawzi",
            fallbackArchiveIds = listOf("tafsir-sa3di-maktabat-3ubaykan", "krusalafysiar_gmail_20150224", "tafsir-sa3di-dar-hadith"),
            description = "التفسير الكامل للشيخ عبد الرحمن السعدي طبعة دار ابن الجوزي / العبيكان."
        ),
        FreeBookEntry(
            id = "qb_qurtubi",
            category = BookCategory.QURANIC,
            title = "الجامع لأحكام القرآن (تفسير القرطبي)",
            author = "الإمام أبو عبد الله القرطبي",
            editionLabel = "الكتاب الكامل PDF",
            archiveId = "QortpyOneFile",
            fallbackArchiveIds = listOf("20230813_20230813_1819", "20191231_20191231_1313"),
            description = "الموسوعة الكاملة لتفسير آيات الأحكام للإمام القرطبي — طبعة دار الكتب المصرية."
        ),
        FreeBookEntry(
            id = "qb_tabari",
            category = BookCategory.QURANIC,
            title = "جامع البيان عن تأويل آي القرآن (تفسير الطبري)",
            author = "الإمام ابن جرير الطبري",
            editionLabel = "مجلدات كاملة PDF",
            archiveId = "waqtaftab",
            fallbackArchiveIds = listOf("tafseer-altabari_darul-hadith", "tafsir-al-tabari"),
            description = "المرجع الأصلي الكامل في التفسير بالمأثور بتحقيق أحمد محمد شاكر / دار الحديث."
        ),
        FreeBookEntry(
            id = "qb_jalalayn",
            category = BookCategory.QURANIC,
            title = "تفسير الجلالين",
            author = "جلال الدين المحلي وجلال الدين السيوطي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "tglalen",
            fallbackArchiveIds = listOf("Tafsir_Jalalein", "000170_201807", "tafsir-jalalin"),
            description = "النسخة الكاملة لتفسير الجلالين على هامش المصحف الشريف ومذيّلاً بأسباب النزول."
        ),
        FreeBookEntry(
            id = "qb_safwah",
            category = BookCategory.QURANIC,
            title = "صفوة التفاسير",
            author = "الشيخ محمد علي الصابوني",
            editionLabel = "مجلدات كاملة PDF",
            archiveId = "sftafasir",
            fallbackArchiveIds = listOf("satfasir3", "sfwattfsr", "01_20230124"),
            description = "النسخة الأصلية الكاملة لموسوعة صفوة التفاسير للشيخ محمد علي الصابوني."
        ),
        FreeBookEntry(
            id = "qb_tibyan",
            category = BookCategory.QURANIC,
            title = "التبيان في آداب حملة القرآن",
            author = "الإمام يحيى بن شرف النووي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "altabyan_fi_adab_hamlat_alquran",
            fallbackArchiveIds = listOf("attbyan-aadab.alqran", "20240603_20240603_0338"),
            description = "الكتاب الكامل للإمام النووي في آداب قارئ القرآن وحافظه ومعلمه."
        ),
        FreeBookEntry(
            id = "qb_itqan",
            category = BookCategory.QURANIC,
            title = "الإتقان في علوم القرآن",
            author = "الإمام جلال الدين السيوطي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "1_20200131_202001",
            fallbackArchiveIds = listOf("20250816_20250816_1144", "sa71mir_gmail_20160606"),
            description = "الطبعة الكاملة المحققة للإتقان في علوم القرآن — طبعة مجمع الملك فهد."
        ),
        FreeBookEntry(
            id = "qb_asbab",
            category = BookCategory.QURANIC,
            title = "أسباب النزول",
            author = "الإمام أبو الحسن الواحدي النيسابوري",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "asbab_nozol",
            fallbackArchiveIds = listOf("asbab-nozol", "ESBABUNNUZULILQURANAlijjB.AhmedB.MuhammedB.AlijjElWahidi"),
            description = "الكتاب الكامل المحقق في أسباب نزول الآيات القرآنية."
        ),
        FreeBookEntry(
            id = "qb_burhan_ulum",
            category = BookCategory.QURANIC,
            title = "البرهان في علوم القرآن",
            author = "الإمام بدر الدين الزركشي",
            editionLabel = "مجلدات كاملة PDF",
            archiveId = "BurhanQuran",
            fallbackArchiveIds = listOf("20200118_20200118_1147", "sa71mir_gmail_20160529"),
            description = "الموسوعة الأصلية الكاملة للزركشي في علوم القرآن الكريم."
        ),
        FreeBookEntry(
            id = "qb_manahil",
            category = BookCategory.QURANIC,
            title = "مناهل العرفان في علوم القرآن",
            author = "الشيخ محمد عبد العظيم الزرقاني",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "1.1_20251024_20251024_1728",
            fallbackArchiveIds = listOf("alquran-02-02_201811"),
            description = "الكتاب الكامل الأصلي في علوم القرآن ومباحثه وتوثيق النص القرآني."
        ),
        FreeBookEntry(
            id = "qb_gharib",
            category = BookCategory.QURANIC,
            title = "السراج في بيان غريب القرآن",
            author = "الشيخ محمد بن عبد العزيز الخضيري",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "Alsiraj_Fi_Bayan_Ghurayb_alquran",
            fallbackArchiveIds = listOf("FP93014"),
            description = "النسخة الكاملة لبيان غريب ألفاظ القرآن الكريم مرتباً حسب السور والصفحات."
        ),
        FreeBookEntry(
            id = "qb_fadail",
            category = BookCategory.QURANIC,
            title = "فضائل القرآن",
            author = "الحافظ ابن كثير الدمشقي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "fadael_katheer",
            fallbackArchiveIds = listOf("fadail-al9oran-ibn-kathir", "abnkthyr"),
            description = "الكتاب الكامل لفضائل القرآن وتلاوته وحفظه للحافظ ابن كثير."
        ),
        FreeBookEntry(
            id = "qb_qawaid",
            category = BookCategory.QURANIC,
            title = "القواعد الحسان لتفسير القرآن",
            author = "الشيخ عبد الرحمن بن ناصر السعدي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "20230201_20230201_1516",
            fallbackArchiveIds = listOf("rulesTheQuran"),
            description = "النسخة الأصلية الكاملة لقواعد فهم وتفسير القرآن الكريم للسعدي."
        ),
        FreeBookEntry(
            id = "qb_tadabbur",
            category = BookCategory.QURANIC,
            title = "قواعد التدبر الأمثل لكتاب الله عز وجل",
            author = "عبد الرحمن حسن حبنكة الميداني",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "qawaed_tadabor",
            description = "الكتاب الأصلي الكامل لقواعد التدبر الأمثل لآيات القرآن الكريم."
        )
    )

    val allBooks: List<FreeBookEntry>
        get() = quranicBooks + tajweedBooks + FreeBooksSeerahFiqhData.seerahBooks + FreeBooksSeerahFiqhData.fiqhBooks

    fun booksByCategory(category: BookCategory): List<FreeBookEntry> = when (category) {
        BookCategory.QURANIC -> quranicBooks
        BookCategory.TAJWEED -> tajweedBooks
        BookCategory.SEERAH -> FreeBooksSeerahFiqhData.seerahBooks
        BookCategory.FIQH -> FreeBooksSeerahFiqhData.fiqhBooks
    }
}
