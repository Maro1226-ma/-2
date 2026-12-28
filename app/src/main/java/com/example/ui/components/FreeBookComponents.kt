package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookLibraryManager
import com.example.data.DownloadProgress
import com.example.data.DownloadedPdfVolume
import com.example.data.FreeBookEntry
import com.example.data.RemotePdfVolume
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun FreeBookLibraryView(
    books: List<FreeBookEntry>,
    headerContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val noorColors = LocalNoorColors.current

    var searchQuery by remember { mutableStateOf("") }
    var onlyDownloaded by remember { mutableStateOf(false) }
    var downloadedCounts by remember(books) {
        mutableStateOf(BookLibraryManager.getAllDownloadedBookCounts(context, books))
    }

    var resolvingBookId by remember { mutableStateOf<String?>(null) }
    var activeDownloadBookId by remember { mutableStateOf<String?>(null) }
    var activeDownloadLabel by remember { mutableStateOf("") }
    var activeProgress by remember { mutableStateOf<DownloadProgress?>(null) }
    var activeDownloadJob by remember { mutableStateOf<Job?>(null) }
    var errorBanner by remember { mutableStateOf<String?>(null) }

    // Volume picker modal when a book has multiple PDF volumes on Archive.org
    var volumePickerBook by remember { mutableStateOf<FreeBookEntry?>(null) }
    var volumePickerList by remember { mutableStateOf<List<RemotePdfVolume>>(emptyList()) }

    // Active offline PDF reader
    var readerBook by remember { mutableStateOf<FreeBookEntry?>(null) }
    var readerVolume by remember { mutableStateOf<DownloadedPdfVolume?>(null) }

    fun refreshCounts() {
        downloadedCounts = BookLibraryManager.getAllDownloadedBookCounts(context, books)
    }

    fun startVolumeDownload(book: FreeBookEntry, volume: RemotePdfVolume) {
        activeDownloadJob?.cancel()
        errorBanner = null
        activeDownloadBookId = book.id
        activeDownloadLabel = volume.displayTitle
        activeProgress = DownloadProgress(0L, volume.sizeBytes)
        activeDownloadJob = scope.launch {
            val res = BookLibraryManager.downloadVolume(context, book.id, volume) { p ->
                activeProgress = p
            }
            activeDownloadBookId = null
            activeProgress = null
            activeDownloadLabel = ""
            res.onSuccess { saved ->
                refreshCounts()
                // Open automatically right after download if it's a single-volume book
                if (volumePickerBook == null) {
                    readerBook = book
                    readerVolume = saved
                }
            }.onFailure { err ->
                errorBanner = "تعذّر تحميل «${book.title}»: ${err.message ?: "تحقق من اتصال الإنترنت."}"
            }
        }
    }

    // Active PDF viewer dialog
    if (readerBook != null && readerVolume != null) {
        val currentBook = readerBook!!
        val currentVol = readerVolume!!
        PdfBookViewerDialog(
            bookTitle = currentBook.title,
            volume = currentVol,
            onDismiss = {
                readerBook = null
                readerVolume = null
            },
            onDeleteVolume = {
                scope.launch {
                    BookLibraryManager.deleteVolume(context, currentBook.id, currentVol.volumeIndex)
                    refreshCounts()
                    readerBook = null
                    readerVolume = null
                }
            }
        )
    }

    // Multi-volume picker dialog (for reading downloaded volumes or downloading new volumes)
    volumePickerBook?.let { book ->
        val downloadedNow = remember(book.id, downloadedCounts) {
            BookLibraryManager.getDownloadedVolumes(context, book.id)
        }
        AlertDialog(
            onDismissRequest = { volumePickerBook = null },
            title = {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold)
                )
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        Text(
                            text = "اختر الجزء للتحميل أو القراءة أوفلاين (نسخ PDF أصلية كاملة):",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (volumePickerList.isEmpty()) {
                        items(downloadedNow, key = { "dl_${it.volumeIndex}" }) { dv ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dv.displayTitle, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("أوفلاين ✓ • ${dv.sizeLabel}", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Button(onClick = {
                                        volumePickerBook = null
                                        readerBook = book
                                        readerVolume = dv
                                    }) { Text("قراءة") }
                                }
                            }
                        }
                    } else {
                        items(volumePickerList, key = { "${it.archiveId}_${it.volumeIndex}" }) { rv ->
                            val localMatch = downloadedNow.firstOrNull { it.volumeIndex == rv.volumeIndex }
                            val isThisDownloading = activeDownloadBookId == book.id && activeDownloadLabel == rv.displayTitle
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (localMatch != null) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rv.displayTitle, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                            Text(
                                                text = if (localMatch != null) "أوفلاين ✓ • ${localMatch.sizeLabel}" else rv.sizeLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (localMatch != null) {
                                            Button(onClick = {
                                                volumePickerBook = null
                                                readerBook = book
                                                readerVolume = localMatch
                                            }) { Text("قراءة") }
                                        } else {
                                            Button(
                                                enabled = activeDownloadBookId == null,
                                                onClick = { startVolumeDownload(book, rv) }
                                            ) { Text("تحميل") }
                                        }
                                    }
                                    if (isThisDownloading) {
                                        val p = activeProgress
                                        if (p != null && p.percent >= 0) {
                                            LinearProgressIndicator(progress = { p.percent / 100f }, modifier = Modifier.fillMaxWidth())
                                        } else {
                                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { volumePickerBook = null }) { Text("إغلاق") }
            }
        )
    }

    val filtered = remember(books, searchQuery, onlyDownloaded, downloadedCounts) {
        val q = searchQuery.trim()
        books.filter { book ->
            val matchDl = !onlyDownloaded || (downloadedCounts[book.id] ?: 0) > 0
            val matchQ = q.isEmpty() ||
                book.title.contains(q) ||
                book.author.contains(q) ||
                book.description.contains(q)
            matchDl && matchQ
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (headerContent != null) {
            item { headerContent() }
        }

        if (errorBanner != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorBanner.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث في عنوان الكتاب أو المؤلف…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "بحث") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("free_books_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !onlyDownloaded,
                    onClick = { onlyDownloaded = false },
                    label = { Text("الكل (${books.size})") }
                )
                FilterChip(
                    selected = onlyDownloaded,
                    onClick = { onlyDownloaded = true },
                    label = { Text("المحمّلة أوفلاين (${downloadedCounts.size})") }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Text(
                        text = if (onlyDownloaded) {
                            "لم تقم بتحميل أي كتاب كامل في هذا القسم بعد. اضغط على «تحميل الكتاب الكامل PDF» لحفظ النسخة الأصلية على جهازك."
                        } else {
                            "لا توجد نتائج مطابقة للبحث."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { book ->
                val dlCount = downloadedCounts[book.id] ?: 0
                val isResolving = resolvingBookId == book.id
                val isDownloading = activeDownloadBookId == book.id
                val sizeLabel = remember(dlCount, book.id) {
                    if (dlCount > 0) BookLibraryManager.getTotalSizeLabel(context, book.id) else ""
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("free_book_card_${book.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (dlCount > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = noorColors.goldContainer
                            ) {
                                Text(
                                    text = book.editionLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = noorColors.onGoldContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (dlCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Outlined.CheckCircle,
                                            contentDescription = "محمل",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (dlCount == 1) "أوفلاين ✓ ($sizeLabel)" else "$dlCount مجلدات ($sizeLabel)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "المؤلف: ${book.author}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = book.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (isDownloading) {
                            val p = activeProgress
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (p != null && p.percent >= 0) {
                                    LinearProgressIndicator(
                                        progress = { p.percent / 100f },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    val dlMb = String.format(Locale.US, "%.1f", p.downloadedBytes / (1024.0 * 1024.0))
                                    val totMb = String.format(Locale.US, "%.1f", p.totalBytes / (1024.0 * 1024.0))
                                    Text(
                                        text = "جاري تنزيل الكتاب الكامل: ${p.percent}% ($dlMb / $totMb م.ب)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                    Text(
                                        text = "جاري تنزيل ملف PDF الكامل…",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                TextButton(onClick = {
                                    activeDownloadJob?.cancel()
                                    activeDownloadBookId = null
                                    activeProgress = null
                                }) {
                                    Text("إلغاء التنزيل")
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (dlCount > 0) {
                                Button(
                                    onClick = {
                                        val vols = BookLibraryManager.getDownloadedVolumes(context, book.id)
                                        if (vols.size == 1) {
                                            readerBook = book
                                            readerVolume = vols.first()
                                        } else {
                                            volumePickerList = emptyList()
                                            volumePickerBook = book
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("read_book_${book.id}")
                                ) {
                                    Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("قراءة أوفلاين")
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            resolvingBookId = book.id
                                            BookLibraryManager.resolvePdfVolumes(book)
                                                .onSuccess { vols ->
                                                    volumePickerList = vols
                                                    volumePickerBook = book
                                                }
                                                .onFailure {
                                                    errorBanner = "تعذّر جلب بقية الأجزاء حالياً."
                                                }
                                            resolvingBookId = null
                                        }
                                    },
                                    enabled = !isResolving
                                ) {
                                    Icon(Icons.Outlined.Download, contentDescription = "إدارة وتحميل الأجزاء")
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            BookLibraryManager.deleteAllVolumes(context, book.id)
                                            refreshCounts()
                                        }
                                    },
                                    modifier = Modifier.testTag("delete_book_${book.id}")
                                ) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = "حذف الكتاب المحمل",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            } else {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            errorBanner = null
                                            resolvingBookId = book.id
                                            BookLibraryManager.resolvePdfVolumes(book)
                                                .onSuccess { vols ->
                                                    if (vols.size == 1) {
                                                        startVolumeDownload(book, vols.first())
                                                    } else {
                                                        volumePickerList = vols
                                                        volumePickerBook = book
                                                    }
                                                }
                                                .onFailure { err ->
                                                    errorBanner = "تعذّر الوصول لملف «${book.title}»: ${err.message ?: "تحقق من الإنترنت."}"
                                                }
                                            resolvingBookId = null
                                        }
                                    },
                                    enabled = !isResolving && !isDownloading && activeDownloadBookId == null,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("download_book_${book.id}")
                                ) {
                                    if (isResolving) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    } else {
                                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text("تحميل الكتاب الكامل PDF")
                                    }
                                }
                                OutlinedButton(
                                    onClick = { BookLibraryManager.openUrl(context, book.sourcePageUrl) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("source_book_${book.id}")
                                ) {
                                    Icon(Icons.Outlined.OpenInNew, contentDescription = "فتح صفحة المصدر", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
