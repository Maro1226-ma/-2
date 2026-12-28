package com.example.data

/**
 * Full original free Prophetic Biography (Seerah) and Islamic Fiqh books
 * backed by verified Internet Archive PDF collections (zero summaries).
 */
object FreeBooksSeerahFiqhData {

    val seerahBooks: List<FreeBookEntry> = listOf(
        FreeBookEntry(
            id = "sr_raheeq",
            category = BookCategory.SEERAH,
            title = "الرحيق المختوم (بحث في السيرة النبوية)",
            author = "الشيخ صفي الرحمن المباركفوري",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "sealed_nectar",
            fallbackArchiveIds = listOf("20200223_20200223_1246", "20240330_20240330_1352", "061Pdf042."),
            description = "النسخة الكاملة الأصلية لكتاب الرحيق المختوم في السيرة النبوية الشريفة."
        ),
        FreeBookEntry(
            id = "sr_ibn_hisham",
            category = BookCategory.SEERAH,
            title = "السيرة النبوية لابن هشام",
            author = "الإمام أبو محمد عبد الملك بن هشام",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "20200211_20200211_1551",
            fallbackArchiveIds = listOf("asseirah", "sert-ibn-hesham-ibnkatheer-hq", "mr_104"),
            description = "أصل كتب السيرة النبوية — النسخة الكاملة المحققة طبعة دار ابن حزم / ابن كثير."
        ),
        FreeBookEntry(
            id = "sr_shamail",
            category = BookCategory.SEERAH,
            title = "الشمائل المحمدية",
            author = "الإمام أبو عيسى الترمذي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "20200201_20200201_1118",
            fallbackArchiveIds = listOf("20191104_20191104_0915", "Shamaeil_Tirmithi", "Shamael_Nabi_Tirmithi"),
            description = "الكتاب الكامل المحقق في صفات النبي ﷺ الخَلقية والخُلقية وهديه اليومي."
        ),
        FreeBookEntry(
            id = "sr_fiqh_seerah",
            category = BookCategory.SEERAH,
            title = "فقه السيرة",
            author = "الشيخ محمد الغزالي (بتخريج الألباني)",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "20200223_20200223_1200",
            fallbackArchiveIds = listOf("alfirdwsiy2018_gmail_3445_201808"),
            description = "النسخة الكاملة لكتاب فقه السيرة بتخريج الأحاديث — طبعة دار الشروق."
        ),
        FreeBookEntry(
            id = "sr_nur_yaqin",
            category = BookCategory.SEERAH,
            title = "نور اليقين في سيرة سيد المرسلين",
            author = "الشيخ محمد الخضري بك",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "azm101010_gmail_20180328_1509",
            fallbackArchiveIds = listOf("taha_2_201410", "maktabaty2211_yahoo", "20250831_20250831_1216"),
            description = "النسخة الأصلية الكاملة لكتاب نور اليقين طبعة المكتبة العصرية."
        ),
        FreeBookEntry(
            id = "sr_zad_maad",
            category = BookCategory.SEERAH,
            title = "زاد المعاد في هدي خير العباد",
            author = "الإمام ابن قيم الجوزية",
            editionLabel = "مجلدات كاملة PDF",
            archiveId = "zad_elmaad",
            fallbackArchiveIds = listOf("zadalmaad", "05_20210716_202107", "03_20210716_202107"),
            description = "الموسوعة الكاملة لهدي النبي ﷺ وسيرته وفقهه — دار عطاءات العلم / ابن حزم."
        ),
        FreeBookEntry(
            id = "sr_wafa",
            category = BookCategory.SEERAH,
            title = "الوفا بأحوال المصطفى ﷺ",
            author = "الإمام أبو الفرج ابن الجوزي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "p1_20230416",
            fallbackArchiveIds = listOf("alturki22_gmail_20180706", "20220910_20220910_2351", "FP145327"),
            description = "الكتاب الأصلي الكامل لابن الجوزي في أحوال النبي ﷺ وفضائله ومواقفه."
        ),
        FreeBookEntry(
            id = "sr_ibn_kathir",
            category = BookCategory.SEERAH,
            title = "السيرة النبوية لابن كثير",
            author = "الحافظ عماد الدين ابن كثير الدمشقي",
            editionLabel = "مجلدات كاملة PDF",
            archiveId = "20240314_20240314_0415",
            fallbackArchiveIds = listOf("0010169", "bensaoud_gmail_20170321_1500", "fsoul"),
            description = "الكتاب الكامل في السيرة النبوية للحافظ ابن كثير من البداية والنهاية."
        )
    )

    val fiqhBooks: List<FreeBookEntry> = listOf(
        FreeBookEntry(
            id = "fq_muyassar",
            category = BookCategory.FIQH,
            title = "الفقه الميسّر في ضوء الكتاب والسنة",
            author = "نخبة من العلماء",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "20211101_20211101_0844",
            fallbackArchiveIds = listOf("rain_bow2020_yahoo_20181223", "20201022_20201022_0517"),
            description = "النسخة الرسمية الكاملة الملونة لكتاب الفقه الميسّر — مجمع الملك فهد."
        ),
        FreeBookEntry(
            id = "fq_sunnah",
            category = BookCategory.FIQH,
            title = "فقه السنة",
            author = "الشيخ السيد سابق",
            editionLabel = "مجلدات كاملة PDF",
            archiveId = "20191127_20191127_1317",
            fallbackArchiveIds = listOf("20191127_20191127_0750", "WAQ143757", "BBib-Alex-08270"),
            description = "الكتاب الكامل الأصلي لموسوعة فقه السنة للشيخ السيد سابق بأجزائه الكاملة."
        ),
        FreeBookEntry(
            id = "fq_abi_shuja",
            category = BookCategory.FIQH,
            title = "متن أبي شجاع (الغاية والتقريب في الفقه الشافعي)",
            author = "القاضي أحمد بن الحسين الأصفهاني",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "Mhtasr-Abi.Sojaa",
            fallbackArchiveIds = listOf("20230215_20230215_0833", "MatnAbiChedja3", "hgwfhdh_gmail_Hgw"),
            description = "الطبعة الكاملة المحققة لمتن أبي شجاع — دار المنهاج / دار ابن حزم."
        ),
        FreeBookEntry(
            id = "fq_risalah",
            category = BookCategory.FIQH,
            title = "الرسالة لابن أبي زيد القيرواني (الفقه المالكي)",
            author = "الإمام ابن أبي زيد القيرواني",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "feqhmaliki74",
            fallbackArchiveIds = listOf("20220615_20220615_0649", "RissalatIbnAbuZeid", "RissalatteIbnAbiZayd_201611"),
            description = "المتن الكامل الأصلي لرسالة ابن أبي زيد القيرواني في العقيدة والفقه المالكي."
        ),
        FreeBookEntry(
            id = "fq_ibn_ashir",
            category = BookCategory.FIQH,
            title = "المرشد المعين (متن ابن عاشر)",
            author = "الإمام عبد الواحد بن عاشر الفاسي",
            editionLabel = "النسخة الأصلية الكاملة PDF",
            archiveId = "IbnAsherVer3",
            fallbackArchiveIds = listOf("AlmurshidAlmiean", "IbnAsher"),
            description = "النظم الكامل المشكول للمرشد المعين على الضروري من علوم الدين."
        ),
        FreeBookEntry(
            id = "fq_quduri",
            category = BookCategory.FIQH,
            title = "مختصر القدوري (الفقه الحنفي)",
            author = "الإمام أبو الحسين القدوري",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "almukhtasaralquduri_bakdash",
            fallbackArchiveIds = listOf("20200222_20200222_1043", "20200130_20200130_1251", "20211105"),
            description = "الطبعة الكاملة المحققة بتحقيق سائد بكداش — دار البشائر الإسلامية."
        ),
        FreeBookEntry(
            id = "fq_umdah",
            category = BookCategory.FIQH,
            title = "عمدة الفقه (الفقه الحنبلي)",
            author = "الإمام موفق الدين ابن قدامة المقدسي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "OumdatulFiqh",
            fallbackArchiveIds = listOf("amatullah0911_gmail_1"),
            description = "النسخة الأصلية الكاملة لمتن عمدة الفقه لابن قدامة المقدسي."
        ),
        FreeBookEntry(
            id = "fq_manhaj",
            category = BookCategory.FIQH,
            title = "منهج السالكين وتوضيح الفقه في الدين",
            author = "الشيخ عبد الرحمن بن ناصر السعدي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "manhajalsalikin-sa3di-risalah",
            fallbackArchiveIds = listOf("manhajalsalikin-sa3di-dar-alwatan", "20200412_1"),
            description = "الكتاب الكامل مع تخريج الأحاديث — طبعة مؤسسة الرسالة / دار الوطن."
        ),
        FreeBookEntry(
            id = "fq_bidayah",
            category = BookCategory.FIQH,
            title = "بداية المجتهد ونهاية المقتصد",
            author = "الإمام ابن رشد الحفيد",
            editionLabel = "مجلدات كاملة PDF",
            archiveId = "bidayat_almojtahid",
            fallbackArchiveIds = listOf("Bedayat", "20200817_20200817_0152", "1-2_20210209"),
            description = "الموسوعة الأصلية الكاملة في الفقه المقارن للإمام ابن رشد الحفيد."
        ),
        FreeBookEntry(
            id = "fq_riyadh",
            category = BookCategory.FIQH,
            title = "رياض الصالحين",
            author = "الإمام يحيى بن شرف النووي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "rsnawwy",
            fallbackArchiveIds = listOf("20191216_20191216_0616", "20230104_20230104"),
            description = "النسخة الأصلية الكاملة لكتاب رياض الصالحين في الأحاديث والآداب والفقه."
        ),
        FreeBookEntry(
            id = "fq_ibadat",
            category = BookCategory.FIQH,
            title = "فقه العبادات",
            author = "الشيخ محمد بن صالح العثيمين",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "20210828_20210828_0715",
            fallbackArchiveIds = listOf("20201028_20201028_1747", "noor-book.com-3_202407"),
            description = "الكتاب الكامل في أحكام الطهارة والصلاة والزكاة والصيام والحج."
        ),
        FreeBookEntry(
            id = "fq_wajiz",
            category = BookCategory.FIQH,
            title = "الوجيز في فقه السنة والكتاب العزيز",
            author = "الشيخ عبد العظيم بدوي",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "rasgyatrav_gmail",
            fallbackArchiveIds = listOf("20210306_20210306_0612"),
            description = "النسخة الكاملة للوجيز في فقه العبادات والمعاملات والأسرة."
        ),
        FreeBookEntry(
            id = "fq_muwatta",
            category = BookCategory.FIQH,
            title = "الموطأ (الطبعة الملكية المغربية)",
            author = "الإمام مالك بن أنس (برواية يحيى بن يحيى الليثي)",
            editionLabel = "الكتاب الأصلي الكامل PDF",
            archiveId = "muwatta_MoroccanEdition",
            fallbackArchiveIds = listOf("muwatta.maroc", "20220206_20220206_1550", "Muata3Zayid"),
            description = "الموطأ الكامل للإمام مالك بن أنس — نشر المجلس العلمي الأعلى بالمغرب."
        )
    )
}
