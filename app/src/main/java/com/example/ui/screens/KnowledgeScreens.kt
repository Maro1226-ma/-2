package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookCategory
import com.example.data.EncyclopediaContent
import com.example.data.FreeBooksCatalog
import com.example.data.StoryEntry
import com.example.data.TajweedBooksAndLetters
import com.example.ui.components.FreeBookLibraryView
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

@Composable
fun SeerahScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val noorColors = LocalNoorColors.current
    val seerahBooks = remember { FreeBooksCatalog.booksByCategory(BookCategory.SEERAH) }
    var activeTab by remember { mutableIntStateOf(0) } // 0=الكتب الكاملة PDF, 1=مراحل السيرة

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "كتب السيرة النبوية الكاملة",
            subtitle = "${seerahBooks.size} كتب أصلية كاملة PDF • مجانية أوفلاين بعد التحميل",
            onBack = onBack
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                label = { Text("الكتب الكاملة PDF (${seerahBooks.size})") },
                modifier = Modifier.testTag("seerah_tab_books")
            )
            FilterChip(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                label = { Text("مراحل السيرة الزمنية") },
                modifier = Modifier.testTag("seerah_tab_timeline")
            )
        }

        if (activeTab == 0) {
            FreeBookLibraryView(
                books = seerahBooks,
                headerContent = {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = noorColors.goldContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "جميع كتب السيرة هنا هي النسخ الأصلية الكاملة بصيغة PDF (بدون ملخصات) — حمّلها مجاناً واقرأها بدون إنترنت داخل التطبيق.",
                            style = MaterialTheme.typography.bodySmall,
                            color = noorColors.onGoldContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(EncyclopediaContent.seerahTimeline, key = { it.id }) { stage ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(50), color = noorColors.goldContainer) {
                                Text(
                                    text = stage.eraAr,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = noorColors.onGoldContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = stage.title,
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily, fontSize = 22.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(stage.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    text = "العبرة: ${stage.lessons}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TajweedScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val noorColors = LocalNoorColors.current
    val tajweedBooks = remember { FreeBooksCatalog.tajweedBooks }
    var activeTab by remember { mutableIntStateOf(0) } // 0=الأحكام, 1=الحروف الـ28, 2=الكتب الـ4 المجانية

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "تعليم التجويد الكامل",
            subtitle = "الأحكام • الحروف الـ28 • ${tajweedBooks.size} كتب مجانية للتحميل",
            onBack = onBack
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                label = { Text("أحكام التجويد") },
                modifier = Modifier.testTag("tajweed_tab_rules")
            )
            FilterChip(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                label = { Text("الحروف الـ28 ومخارجها") },
                modifier = Modifier.testTag("tajweed_tab_letters")
            )
            FilterChip(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                label = { Text("كتب التجويد (${tajweedBooks.size})") },
                modifier = Modifier.testTag("tajweed_tab_books")
            )
        }

        if (activeTab == 2) {
            FreeBookLibraryView(
                books = tajweedBooks,
                headerContent = {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = noorColors.goldContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "نسخ أصلية كاملة بصيغة PDF: تحفة الأطفال • المقدمة الجزرية • هداية المستفيد في أحكام التجويد • البرهان في تجويد القرآن — مجانية وتعمل أوفلاين بعد التحميل.",
                            style = MaterialTheme.typography.bodySmall,
                            color = noorColors.onGoldContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    0 -> items(EncyclopediaContent.tajweedLessons, key = { it.id }) { lesson ->
                        var expanded by remember { mutableStateOf(true) }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .clickable { expanded = !expanded }
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            lesson.title,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(lesson.subtitle, style = MaterialTheme.typography.labelSmall, color = noorColors.gold)
                                    }
                                    Icon(
                                        if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (expanded) "إخفاء" else "عرض"
                                    )
                                }

                                AnimatedVisibility(visible = expanded) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(lesson.ruleSummary, style = MaterialTheme.typography.bodyMedium)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            lesson.letters.forEach { ch ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        ch,
                                                        style = MaterialTheme.typography.titleSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontFamily = AmiriFontFamily
                                                        ),
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                            }
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        lesson.examples.forEach { (ayah, note) ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    ayah,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, fontSize = 20.sp),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> items(TajweedBooksAndLetters.all28Letters, key = { it.letter }) { ch ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ch.letter,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(ch.nameAr, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                        Surface(shape = RoundedCornerShape(50), color = noorColors.goldContainer) {
                                            Text(
                                                text = ch.makhrajArea,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = noorColors.onGoldContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(ch.makhrajDetail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text("الصفات: ${ch.sifaat}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        "مثال قرآني: ${ch.example}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily, fontSize = 18.sp),
                                        color = noorColors.gold
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
fun QuranicBooksScreen(
    onOpenQuran: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quranicBooks = remember { FreeBooksCatalog.quranicBooks }
    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "الكتب القرآنية والتفسير",
            subtitle = "${quranicBooks.size} كتاباً أصلياً كاملاً PDF • مجاني أوفلاين بعد التحميل",
            onBack = onBack
        )
        FreeBookLibraryView(
            books = quranicBooks,
            headerContent = {
                Button(
                    onClick = onOpenQuran,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_quran_from_books"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("افتح المصحف والتفسير الميسّر المباشر")
                }
            },
            modifier = Modifier
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun StoriesScreen(
    onBack: () -> Unit,
    stories: List<StoryEntry> = EncyclopediaContent.storiesList,
    modifier: Modifier = Modifier
) {
    val noorColors = LocalNoorColors.current
    val cats = remember(stories) { listOf("الكل") + stories.map { it.category }.distinct() }
    var selectedCat by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }
    var visibleCount by remember(selectedCat, searchQuery) { mutableIntStateOf(50) }

    val filtered = remember(stories, selectedCat, searchQuery) {
        val q = searchQuery.trim()
        stories.filter { st ->
            val matchCat = selectedCat == "الكل" || st.category == selectedCat
            val matchQ = q.isEmpty() ||
                st.title.contains(q) ||
                st.story.contains(q) ||
                st.moral.contains(q)
            matchCat && matchQ
        }
    }
    val pageItems = remember(filtered, visibleCount) { filtered.take(visibleCount) }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "قصص وعبر",
            subtitle = "${stories.size} قصة و${stories.size} عبرة مجانية أوفلاين",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث في القصص أو العبر المستفادة…") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "بحث") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stories_search_input")
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cats.forEach { c ->
                        FilterChip(
                            selected = selectedCat == c,
                            onClick = { selectedCat = c },
                            label = { Text(c) }
                        )
                    }
                }
            }
            item {
                Text(
                    text = "النتائج: ${filtered.size} قصة وعبرة (يُعرض ${pageItems.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(pageItems, key = { it.id }) { st ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(st.category, style = MaterialTheme.typography.labelSmall, color = noorColors.gold)
                        Text(
                            st.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily, fontSize = 22.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(st.story, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp))
                        Surface(shape = RoundedCornerShape(12.dp), color = noorColors.goldContainer.copy(alpha = 0.6f)) {
                            Text(
                                "العبرة المستفادة: ${st.moral}",
                                style = MaterialTheme.typography.bodySmall,
                                color = noorColors.onGoldContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
            if (visibleCount < filtered.size) {
                item {
                    OutlinedButton(
                        onClick = { visibleCount += 50 },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("عرض المزيد (${filtered.size - visibleCount} قصة متبقية)")
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
fun FiqhBookScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val noorColors = LocalNoorColors.current
    val fiqhBooks = remember { FreeBooksCatalog.booksByCategory(BookCategory.FIQH) }
    var activeTab by remember { mutableIntStateOf(0) } // 0=الكتب الكاملة PDF (13), 1=مرجع الأبواب

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "كتب الفقه الإسلامي الكاملة",
            subtitle = "${fiqhBooks.size} كتاباً أصلياً كاملاً PDF • مجاني أوفلاين بعد التحميل",
            onBack = onBack
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                label = { Text("الكتب الكاملة PDF (${fiqhBooks.size})") },
                modifier = Modifier.testTag("fiqh_tab_books")
            )
            FilterChip(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                label = { Text("مرجع الأبواب الفقهية") },
                modifier = Modifier.testTag("fiqh_tab_summary")
            )
        }

        if (activeTab == 0) {
            FreeBookLibraryView(
                books = fiqhBooks,
                headerContent = {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = noorColors.goldContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "جميع كتب الفقه هنا هي النسخ الأصلية الكاملة بصيغة PDF (بدون ملخصات) — قابلة للتحميل المجاني والقراءة الكاملة أوفلاين داخل التطبيق.",
                            style = MaterialTheme.typography.bodySmall,
                            color = noorColors.onGoldContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(EncyclopediaContent.fiqhChapters, key = { it.id }) { chapter ->
                    var expanded by remember { mutableStateOf(chapter.id == "fq1") }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .clickable { expanded = !expanded }
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        chapter.title,
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily, fontSize = 22.sp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(chapter.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(
                                    if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (expanded) "إخفاء" else "عرض"
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    chapter.sections.forEach { (secTitle, secBody) ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    secTitle,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(secBody, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}
