package com.example.data

/**
 * Additional well-known authentic, weak, and fabricated narrations
 * combined with the curated list in EncyclopediaContent and the cached
 * full Sahih al-Bukhari & Sahih Muslim databases (1,000s of Sahih hadiths).
 */
object ExpandedHadithChecks {
    val entries: List<HadithCheckEntry> = listOf(
        HadithCheckEntry(
            "hc27",
            "إنما الأعمال بالنيات وإنما لكل امرئ ما نوى",
            "الاعمال بالنيات",
            HadithAuthenticityStatus.SAHIH,
            "أصل عظيم من أصول الإسلام متفق على صحته.",
            "متفق عليه (البخاري 1، مسلم 1907)"
        ),
        HadithCheckEntry(
            "hc28",
            "الدين النصيحة",
            "الدين النصيحة",
            HadithAuthenticityStatus.SAHIH,
            "حديث صحيح ثابت في صحيح مسلم عن تميم الداري رضي الله عنه.",
            "صحيح مسلم (55)"
        ),
        HadithCheckEntry(
            "hc29",
            "من كان يؤمن بالله واليوم الآخر فليقل خيراً أو ليصمت",
            "فليقل خيرا او ليصمت",
            HadithAuthenticityStatus.SAHIH,
            "حديث صحيح يجمع آداب اللسان وإكرام الجار والضيف.",
            "متفق عليه (البخاري 6018، مسلم 47)"
        ),
        HadithCheckEntry(
            "hc30",
            "لا يؤمن أحدكم حتى يحب لأخيه ما يحب لنفسه",
            "يحب لاخيه ما يحب لنفسه",
            HadithAuthenticityStatus.SAHIH,
            "أصل نبوي في الأخوة وسلامة الصدر من الحسد.",
            "متفق عليه (البخاري 13، مسلم 45)"
        ),
        HadithCheckEntry(
            "hc31",
            "من حسن إسلام المرء تركه ما لا يعنيه",
            "تركه ما لا يعنيه",
            HadithAuthenticityStatus.HASAN,
            "حديث حسن من جوامع الكلم النبوي رواه الترمذي وابن ماجه.",
            "حسن (سنن الترمذي 2317)"
        ),
        HadithCheckEntry(
            "hc32",
            "اتق الله حيثما كنت وأتبع السيئة الحسنة تمحها وخالق الناس بخلق حسن",
            "اتق الله حيثما كنت خالق الناس",
            HadithAuthenticityStatus.HASAN,
            "وصية نبوية جامعة لمعاذ بن جبل وأبي ذر رضي الله عنهما.",
            "حسن صحيح (سنن الترمذي 1987)"
        ),
        HadithCheckEntry(
            "hc33",
            "لا ضرر ولا ضرار",
            "لا ضرر ولا ضرار",
            HadithAuthenticityStatus.SAHIH,
            "قاعدة فقهية كبرى ثابتة بمجموع طرقها.",
            "صحيح لغيره (ابن ماجه 2340 وأحمد)"
        ),
        HadithCheckEntry(
            "hc34",
            "النظافة من الإيمان",
            "النظافة من الايمان",
            HadithAuthenticityStatus.DAIF,
            "ضعيف بهذا اللفظ؛ والصحيح الثابت في مسلم: (الطهور شطر الإيمان).",
            "ضعيف بهذا اللفظ؛ والصحيح: الطهور شطر الإيمان (مسلم 223)"
        ),
        HadithCheckEntry(
            "hc35",
            "اختلاف أمتي رحمة",
            "اختلاف امتي رحمة",
            HadithAuthenticityStatus.FABRICATED,
            "لا أصل له عن النبي ﷺ عند المحدثين كالألباني والسبكي وغيرهما.",
            "لا أصل له (سلسلة الأحاديث الضعيفة)"
        ),
        HadithCheckEntry(
            "hc36",
            "من عرف نفسه فقد عرف ربه",
            "من عرف نفسه عرف ربه",
            HadithAuthenticityStatus.FABRICATED,
            "موضوع/لا أصل له مرفوعاً إلى النبي ﷺ وإن كان يُذكر قولاً لبعض السلف.",
            "لا أصل له (ابن تيمية والألباني)"
        ),
        HadithCheckEntry(
            "hc37",
            "المعدة بيت الداء والحمية رأس الدواء",
            "المعدة بيت الداء",
            HadithAuthenticityStatus.FABRICATED,
            "قول مأثور عن الحارث بن كلدة طبيب العرب وليس حديثاً نبوياً.",
            "ليس بحديث (مقولات طبية عربية)"
        ),
        HadithCheckEntry(
            "hc38",
            "ما نقصت صدقة من مال",
            "ما نقصت صدقة من مال",
            HadithAuthenticityStatus.SAHIH,
            "حديث صحيح في فضل الصدقة والعفو والتواضع.",
            "صحيح مسلم (2588)"
        ),
        HadithCheckEntry(
            "hc39",
            "الكلمة الطيبة صدقة",
            "الكلمة الطيبة صدقة",
            HadithAuthenticityStatus.SAHIH,
            "حديث صحيح يفتح باب الصدقة للجميع بالكلام الحسن.",
            "متفق عليه (البخاري 2989، مسلم 1009)"
        ),
        HadithCheckEntry(
            "hc40",
            "خيركم من تعلم القرآن وعلمه",
            "خيركم من تعلم القران وعلمه",
            HadithAuthenticityStatus.SAHIH,
            "حديث صحيح في صحيح البخاري عن عثمان بن عفان رضي الله عنه.",
            "صحيح البخاري (5027)"
        ),
        HadithCheckEntry(
            "hc41",
            "من سلك طريقاً يلتمس فيه علماً سهل الله له به طريقاً إلى الجنة",
            "من سلك طريقا يلتمس فيه علما",
            HadithAuthenticityStatus.SAHIH,
            "حديث صحيح في فضل طلب العلم النافع.",
            "صحيح مسلم (2699)"
        ),
        HadithCheckEntry(
            "hc42",
            "الدعاء هو العبادة",
            "الدعاء هو العبادة",
            HadithAuthenticityStatus.SAHIH,
            "حديث صحيح رواه أبو داود والترمذي عن النعمان بن بشير.",
            "صحيح (سنن أبي داود 1479، الترمذي 2969)"
        ),
        HadithCheckEntry(
            "hc43",
            "تبسمك في وجه أخيك لك صدقة",
            "تبسمك في وجه اخيك صدقة",
            HadithAuthenticityStatus.SAHIH,
            "حديث صحيح رواه الترمذي وحسنه وصححه الألباني.",
            "صحيح لغيره (سنن الترمذي 1956)"
        ),
        HadithCheckEntry(
            "hc44",
            "يسّروا ولا تعسّروا وبشّروا ولا تنفّروا",
            "يسروا ولا تعسروا بشروا ولا تنفروا",
            HadithAuthenticityStatus.SAHIH,
            "منهج نبوي شامل في الدعوة والتعليم.",
            "متفق عليه (البخاري 69، مسلم 1734)"
        ),
        HadithCheckEntry(
            "hc45",
            "الراحمون يرحمهم الرحمن",
            "الراحمون يرحمهم الرحمن",
            HadithAuthenticityStatus.SAHIH,
            "حديث صحيح رواه الترمذي وأبو داود عن عبد الله بن عمرو.",
            "صحيح (سنن الترمذي 1924)"
        ),
        HadithCheckEntry(
            "hc46",
            "خير الناس أنفعهم للناس",
            "خير الناس انفعهم للناس",
            HadithAuthenticityStatus.HASAN,
            "حديث حسن بمجموع طرقه رواه الطبراني وغيره.",
            "حسن (صححه الألباني في صحيح الجامع 3289)"
        ),
        HadithCheckEntry(
            "hc47",
            "أحب الأعمال إلى الله أدومها وإن قل",
            "احب الاعمال ادومها وان قل",
            HadithAuthenticityStatus.SAHIH,
            "قاعدة نبوية في الثبات والاستمرارية في الطاعة.",
            "متفق عليه (البخاري 6464، مسلم 783)"
        ),
        HadithCheckEntry(
            "hc48",
            "لا تغضب",
            "لا تغضب",
            HadithAuthenticityStatus.SAHIH,
            "وصية نبوية مختصرة رددها النبي ﷺ مراراً لعظيم أثرها.",
            "صحيح البخاري (6116)"
        ),
        HadithCheckEntry(
            "hc49",
            "المسلم من سلم المسلمون من لسانه ويده",
            "المسلم من سلم المسلمون",
            HadithAuthenticityStatus.SAHIH,
            "حديث صحيح متفق عليه في جوهر الأخلاق العملية.",
            "متفق عليه (البخاري 10، مسلم 40)"
        ),
        HadithCheckEntry(
            "hc50",
            "من صلّى عليّ صلاةً صلّى الله عليه بها عشراً",
            "من صلى علي صلاة صلى الله عليه عشرا",
            HadithAuthenticityStatus.SAHIH,
            "حديث صحيح في فضل الصلاة على النبي ﷺ.",
            "صحيح مسلم (408)"
        )
    )
}
