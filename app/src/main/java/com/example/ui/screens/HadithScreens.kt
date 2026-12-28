package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EncyclopediaContent
import com.example.data.HadithAuthenticityStatus
import com.example.ui.NoorUiState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.shareArabicText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

@Composable
fun HadithCheckerScreen(
    onBack: () -> Unit,
    state: NoorUiState = NoorUiState(),
    onDownloadFullBook: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val noorColors = LocalNoorColors.current
    var query by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<HadithAuthenticityStatus?>(null) }
    var visibleCount by remember(query, selectedStatus) { mutableStateOf(50) }

    val allEntries = remember(state.checkerSahihEntries) {
        EncyclopediaContent.hadithChecks +
            com.example.data.ExpandedHadithChecks.entries +
            state.checkerSahihEntries
    }

    val filtered = remember(allEntries, query, selectedStatus) {
        val q = query.trim()
        allEntries.filter { entry ->
            (selectedStatus == null || entry.status == selectedStatus) &&
                (q.isEmpty() || entry.narration.contains(q) || entry.keywords.contains(q) || entry.explanation.contains(q) || entry.source.contains(q))
        }
    }
    val pageItems = remember(filtered, visibleCount) { filtered.take(visibleCount) }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "التحقق من صحة الحديث",
            subtitle = "قاعدة فحص: ${allEntries.size} حديثاً (صحيح • حسن • ضعيف • موضوع)",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!state.isBukhariFullCached || !state.isMuslimFullCached) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = noorColors.goldContainer.copy(alpha = 0.55f)),
                        border = BorderStroke(1.dp, noorColors.gold.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "وسّع الفاحص لأكثر من 10,000+ حديث صحيح أوفلاين",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "حمّل صحيح البخاري وصحيح مسلم مجاناً لمره واحدة ليتم البحث في جميع أحاديثهما هنا تلقائياً بدون إنترنت.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (!state.isBukhariFullCached) {
                                    androidx.compose.material3.Button(
                                        onClick = { onDownloadFullBook("bukhari") },
                                        enabled = !state.isDownloadingFullBook,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        if (state.isDownloadingFullBook) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                        } else {
                                            Text("تحميل البخاري")
                                        }
                                    }
                                }
                                if (!state.isMuslimFullCached) {
                                    androidx.compose.material3.Button(
                                        onClick = { onDownloadFullBook("muslim") },
                                        enabled = !state.isDownloadingFullBook,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        if (state.isDownloadingFullBook) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                        } else {
                                            Text("تحميل مسلم")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث عن لفظ الحديث أو رقم الحديث أو المصدر…") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedStatus == null,
                        onClick = { selectedStatus = null },
                        label = { Text("الكل (${allEntries.size})") }
                    )
                    HadithAuthenticityStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.labelAr) }
                        )
                    }
                }
            }

            item {
                Text(
                    text = "النتائج: ${filtered.size} حديثاً (يُعرض ${pageItems.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "لم يُعثر على هذه الرواية في قاعدة الفحص الموثقة. حمّل صحيح البخاري ومسلم أعلاه أو راجع موقع الدرر السنية للتثبت من السند.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(pageItems, key = { it.id }) { entry ->
                    val badgeColor = when (entry.status) {
                        HadithAuthenticityStatus.SAHIH -> Color(0xFF0D7A52)
                        HadithAuthenticityStatus.HASAN -> Color(0xFF1F6E8C)
                        HadithAuthenticityStatus.DAIF -> Color(0xFFC47A1D)
                        HadithAuthenticityStatus.FABRICATED -> Color(0xFFB3261E)
                        HadithAuthenticityStatus.ISRAILIYYAT -> Color(0xFF7A3E9D)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, badgeColor.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = badgeColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = entry.status.labelAr,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = badgeColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = "«${entry.narration}»",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, fontSize = 21.sp, lineHeight = 36.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(entry.explanation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(entry.source, style = MaterialTheme.typography.labelSmall, color = badgeColor)
                        }
                    }
                }
                if (visibleCount < filtered.size) {
                    item {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { visibleCount += 50 },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("عرض المزيد (${filtered.size - visibleCount} حديثاً متبقياً)")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
fun BukhariScreen(
    state: NoorUiState,
    onSelectSection: (Int, String) -> Unit,
    onBack: () -> Unit,
    onSelectBook: (String) -> Unit = {},
    onDownloadFullBook: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val noorColors = LocalNoorColors.current
    var search by remember { mutableStateOf("") }
    var visibleCount by remember(state.selectedHadithBook, state.selectedBukhariSection, search) {
        mutableStateOf(50)
    }

    val isMuslim = state.selectedHadithBook == "muslim"
    val bookLabel = if (isMuslim) "صحيح مسلم" else "صحيح البخاري"
    val isFullCached = if (isMuslim) state.isMuslimFullCached else state.isBukhariFullCached

    val filtered = remember(state.bukhariHadiths, search) {
        val q = search.trim()
        if (q.isEmpty()) state.bukhariHadiths
        else state.bukhariHadiths.filter {
            it.arabicText.contains(q) || it.bookName.contains(q) || it.number.toString() == q
        }
    }
    val pageItems = remember(filtered, visibleCount) {
        filtered.take(visibleCount)
    }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "صحيح البخاري ومسلم",
            subtitle = "$bookLabel • ${state.bukhariHadiths.size} حديثاً معروضاً",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Book switcher: Sahih al-Bukhari vs Sahih Muslim
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isMuslim,
                        onClick = { onSelectBook("bukhari") },
                        label = {
                            Text(if (state.isBukhariFullCached) "صحيح البخاري (كامل ✓)" else "صحيح البخاري")
                        },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = isMuslim,
                        onClick = { onSelectBook("muslim") },
                        label = {
                            Text(if (state.isMuslimFullCached) "صحيح مسلم (كامل ✓)" else "صحيح مسلم")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Full offline download banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFullCached) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            noorColors.goldContainer.copy(alpha = 0.55f)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isFullCached) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        else noorColors.gold.copy(alpha = 0.45f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isFullCached) "$bookLabel محفوظ كاملاً بدون إنترنت" else "تحميل $bookLabel كاملاً (مجاناً)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isFullCached) "تصفح وابحث في جميع الأحاديث في أي وقت أوفلاين"
                                else "يحفظ الكتاب كاملاً بآلاف الأحاديث على جهازك مرة واحدة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                        androidx.compose.material3.Button(
                            onClick = {
                                if (isFullCached) onSelectSection(-1, bookLabel)
                                else onDownloadFullBook(state.selectedHadithBook)
                            },
                            enabled = !state.isDownloadingFullBook,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (state.isDownloadingFullBook) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text(if (isFullCached) "فتح الكامل" else "تحميل")
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("ابحث في نص الحديث أو الكتاب أو الرقم…") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!isMuslim) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isFullCached) {
                            FilterChip(
                                selected = state.selectedBukhariSection == -1,
                                onClick = { onSelectSection(-1, "صحيح البخاري") },
                                label = { Text("الكتاب الكامل") }
                            )
                        }
                        FilterChip(
                            selected = state.selectedBukhariSection == 0,
                            onClick = { onSelectSection(0, "مختارات البخاري") },
                            label = { Text("مختارات (أوفلاين)") }
                        )
                        EncyclopediaContent.bukhariBooks.forEach { book ->
                            FilterChip(
                                selected = state.selectedBukhariSection == book.sectionNumber,
                                onClick = { onSelectSection(book.sectionNumber, book.titleAr) },
                                label = { Text(book.titleAr) }
                            )
                        }
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isFullCached) {
                            FilterChip(
                                selected = state.selectedBukhariSection == -1,
                                onClick = { onSelectSection(-1, "صحيح مسلم") },
                                label = { Text("الكتاب الكامل") }
                            )
                        }
                        val muslimSections = listOf(
                            1 to "كتاب الإيمان",
                            2 to "كتاب الطهارة",
                            4 to "كتاب الصلاة",
                            12 to "كتاب الزكاة",
                            13 to "كتاب الصيام",
                            15 to "كتاب الحج",
                            45 to "كتاب البر والصلة",
                            48 to "كتاب الذكر والدعاء"
                        )
                        muslimSections.forEach { (num, title) ->
                            FilterChip(
                                selected = state.selectedBukhariSection == num,
                                onClick = { onSelectSection(num, title) },
                                label = { Text(title) }
                            )
                        }
                    }
                }
            }

            if (state.isLoadingBukhari) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = if (state.isDownloadingFullBook) "جاري تنزيل الكتاب كاملاً، قد يستغرق لحظات..." else "جاري التحميل...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                if (state.bukhariError != null) {
                    item {
                        Text(state.bukhariError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
                item {
                    Text(
                        text = "النتائج: ${filtered.size} حديثاً (يُعرض ${pageItems.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(pageItems, key = { "${state.selectedHadithBook}_${it.number}_${it.arabicText.hashCode()}" }) { h ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(50), color = noorColors.goldContainer) {
                                    Text(
                                        text = "حديث #${h.number} • ${h.bookName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = noorColors.onGoldContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        shareArabicText(context, "${h.arabicText}\n($bookLabel - ${h.number})", "حديث شريف")
                                    }
                                ) {
                                    Icon(Icons.Outlined.Share, contentDescription = "مشاركة", modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = h.arabicText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 36.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                if (visibleCount < filtered.size) {
                    item {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { visibleCount += 50 },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("عرض المزيد (${filtered.size - visibleCount} حديثاً متبقياً)")
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}
