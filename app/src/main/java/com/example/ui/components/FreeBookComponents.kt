package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BookLibraryManager
import com.example.data.FreeBookEntry
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import kotlinx.coroutines.launch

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
    var downloadedIds by remember { mutableStateOf(BookLibraryManager.getDownloadedIds(context)) }
    var downloadingId by remember { mutableStateOf<String?>(null) }
    var readerBook by remember { mutableStateOf<FreeBookEntry?>(null) }

    val bookIdsSet = remember(books) { books.map { it.id }.toSet() }
    val downloadedCount = remember(downloadedIds, bookIdsSet) {
        downloadedIds.count { it in bookIdsSet }
    }

    val filtered = remember(books, searchQuery, onlyDownloaded, downloadedIds) {
        val q = searchQuery.trim()
        books.filter { book ->
            val matchDl = !onlyDownloaded || book.id in downloadedIds
            val matchQ = q.isEmpty() ||
                book.title.contains(q) ||
                book.author.contains(q) ||
                book.description.contains(q)
            matchDl && matchQ
        }
    }

    readerBook?.let { currentBook ->
        FreeBookReaderDialog(
            book = currentBook,
            isOfflineCopy = currentBook.id in downloadedIds,
            onDismiss = { readerBook = null },
            onDeleteOffline = {
                scope.launch {
                    BookLibraryManager.deleteBook(context, currentBook.id)
                    downloadedIds = BookLibraryManager.getDownloadedIds(context)
                    readerBook = null
                }
            }
        )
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
                    label = { Text("المحمّلة أوفلاين ($downloadedCount)") }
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
                            "لم تقم بتحميل أي كتاب في هذا القسم بعد. اضغط على «تحميل مجاني» لحفظ الكتاب للقراءة بدون إنترنت."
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
                val isDownloaded = book.id in downloadedIds
                val isDownloading = downloadingId == book.id
                val sizeKb = remember(isDownloaded, book.id) {
                    if (isDownloaded) BookLibraryManager.getFileSizeKb(context, book.id) else 0
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("free_book_card_${book.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (isDownloaded) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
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
                                    text = book.levelTag,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = noorColors.onGoldContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (isDownloaded) {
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
                                            text = "أوفلاين ✓ ($sizeKb ك.ب)",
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
                            text = "${book.author} • ${book.pagesHint}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = book.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isDownloaded) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            val offline = BookLibraryManager.readOfflineBook(context, book.id)
                                            readerBook = offline ?: book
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
                                            BookLibraryManager.deleteBook(context, book.id)
                                            downloadedIds = BookLibraryManager.getDownloadedIds(context)
                                        }
                                    },
                                    modifier = Modifier.testTag("delete_book_${book.id}")
                                ) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = "حذف النسخة المحملة",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            } else {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            downloadingId = book.id
                                            BookLibraryManager.downloadBookOffline(context, book)
                                            downloadedIds = BookLibraryManager.getDownloadedIds(context)
                                            downloadingId = null
                                        }
                                    },
                                    enabled = !isDownloading,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("download_book_${book.id}")
                                ) {
                                    if (isDownloading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    } else {
                                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text("تحميل مجاني أوفلاين")
                                    }
                                }
                                OutlinedButton(
                                    onClick = { readerBook = book },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("preview_book_${book.id}")
                                ) {
                                    Text("تصفح")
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

@Composable
fun FreeBookReaderDialog(
    book: FreeBookEntry,
    isOfflineCopy: Boolean,
    onDismiss: () -> Unit,
    onDeleteOffline: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val noorColors = LocalNoorColors.current
    var fontSizeSp by remember { mutableFloatStateOf(18f) }
    var search by remember { mutableStateOf("") }
    var activeBook by remember(book.id) { mutableStateOf(book) }

    LaunchedEffect(book.id, isOfflineCopy) {
        if (isOfflineCopy) {
            BookLibraryManager.readOfflineBook(context, book.id)?.let { activeBook = it }
        }
    }

    val filteredChapters = remember(activeBook, search) {
        val q = search.trim()
        if (q.isEmpty()) activeBook.chapters
        else activeBook.chapters.filter { it.title.contains(q) || it.body.contains(q) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق القارئ")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeBook.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isOfflineCopy) "نسخة محفوظة أوفلاين • ${activeBook.author}" else activeBook.author,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(14f) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخط")
                        }
                        IconButton(onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(28f) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "تكبير الخط")
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text("ابحث داخل أبواب الكتاب…") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    items(filteredChapters) { chapter ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = chapter.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (fontSizeSp + 3f).sp
                                        ),
                                        color = noorColors.gold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            shareArabicText(
                                                context,
                                                "${activeBook.title} — ${chapter.title}\n\n${chapter.body}",
                                                activeBook.title
                                            )
                                        }
                                    ) {
                                        Icon(
                                            Icons.Outlined.Share,
                                            contentDescription = "مشاركة الفصل",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Text(
                                    text = chapter.body,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = fontSizeSp.sp,
                                        lineHeight = (fontSizeSp * 1.85f).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (isOfflineCopy && onDeleteOffline != null) {
                        item {
                            OutlinedButton(
                                onClick = onDeleteOffline,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("حذف النسخة المحملة من الجهاز")
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}
