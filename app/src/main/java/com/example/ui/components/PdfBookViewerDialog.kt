package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.material3.FilledTonalButton
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BookLibraryManager
import com.example.data.DownloadedPdfVolume
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Full-screen built-in offline PDF book reader using Android's native PdfRenderer.
 * Remembers the last read page per file, supports pinch/button zoom, page jump, and external share/open.
 */
@Composable
fun PdfBookViewerDialog(
    bookTitle: String,
    volume: DownloadedPdfVolume,
    onDismiss: () -> Unit,
    onDeleteVolume: () -> Unit
) {
    val context = LocalContext.current
    val pdfFile = remember(volume.localFileName) { BookLibraryManager.getLocalFile(context, volume) }

    var rendererState by remember { mutableStateOf<PdfRenderer?>(null) }
    var pfdState by remember { mutableStateOf<ParcelFileDescriptor?>(null) }
    var pageCount by remember { mutableIntStateOf(0) }
    var currentPageIndex by remember { mutableIntStateOf(BookLibraryManager.getLastPage(context, volume.localFileName)) }
    var pageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isRendering by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var showJumpDialog by remember { mutableStateOf(false) }

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val nextScale = (scale * zoomChange).coerceIn(1f, 3.5f)
        scale = nextScale
        offset = if (nextScale > 1.01f) offset + panChange else Offset.Zero
    }

    DisposableEffect(pdfFile.absolutePath) {
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        runCatching {
            pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(pfd!!)
            pfdState = pfd
            rendererState = renderer
            pageCount = renderer!!.pageCount
            if (currentPageIndex >= pageCount) currentPageIndex = 0
        }.onFailure { err ->
            errorMessage = "تعذّر فتح ملف الكتاب: ${err.message ?: "قد يكون الملف تالفاً أو محمياً بكلمة مرور."}"
            isRendering = false
        }
        onDispose {
            runCatching { renderer?.close() }
            runCatching { pfd?.close() }
            rendererState = null
            pfdState = null
        }
    }

    LaunchedEffect(rendererState, currentPageIndex) {
        val renderer = rendererState ?: return@LaunchedEffect
        if (currentPageIndex !in 0 until renderer.pageCount) return@LaunchedEffect
        isRendering = true
        scale = 1f
        offset = Offset.Zero
        BookLibraryManager.saveLastPage(context, volume.localFileName, currentPageIndex)

        val bmp = withContext(Dispatchers.IO) {
            runCatching {
                renderer.openPage(currentPageIndex).use { page ->
                    val targetWidth = 1400
                    val ratio = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                    val targetHeight = (targetWidth * ratio).toInt().coerceIn(200, 2600)
                    val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap
                }
            }.getOrNull()
        }
        if (bmp != null) {
            pageBitmap = bmp
        } else {
            errorMessage = "تعذّر عرض هذه الصفحة من الملف."
        }
        isRendering = false
    }

    if (showJumpDialog && pageCount > 0) {
        var input by remember { mutableStateOf((currentPageIndex + 1).toString()) }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("الانتقال إلى صفحة") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter(Char::isDigit) },
                    label = { Text("رقم الصفحة (1 - $pageCount)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = input.toIntOrNull()?.minus(1)
                        if (target != null && target in 0 until pageCount) {
                            currentPageIndex = target
                        }
                        showJumpDialog = false
                    }
                ) {
                    Text("انتقال")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) { Text("إلغاء") }
            }
        )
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
                // Top reader toolbar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق الكتاب")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bookTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${volume.displayTitle} • أوفلاين (${volume.sizeLabel})",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            BookLibraryManager.openPdfExternally(context, pdfFile, bookTitle)
                        }) {
                            Icon(Icons.Outlined.OpenInNew, contentDescription = "فتح في تطبيق PDF خارجي")
                        }
                        IconButton(onClick = onDeleteVolume) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = "حذف الكتاب المحمل",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // Page canvas
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .transformable(state = transformState),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        errorMessage != null -> {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Button(onClick = {
                                    BookLibraryManager.openPdfExternally(context, pdfFile, bookTitle)
                                }) {
                                    Text("فتح في قارئ PDF خارجي")
                                }
                                OutlinedButton(onClick = onDeleteVolume) {
                                    Text("حذف الملف وإعادة التحميل")
                                }
                            }
                        }

                        pageBitmap != null -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    bitmap = pageBitmap!!.asImageBitmap(),
                                    contentDescription = "صفحة ${currentPageIndex + 1}",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer(
                                            scaleX = scale,
                                            scaleY = scale,
                                            translationX = offset.x,
                                            translationY = offset.y
                                        )
                                        .padding(6.dp)
                                )
                            }
                        }
                    }

                    if (isRendering) {
                        CircularProgressIndicator()
                    }
                }

                // Bottom navigation & zoom bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (currentPageIndex > 0) currentPageIndex-- },
                            enabled = currentPageIndex > 0
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = "الصفحة السابقة")
                        }

                        FilledTonalButton(
                            onClick = { showJumpDialog = true },
                            enabled = pageCount > 0,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = if (pageCount > 0) "صفحة ${currentPageIndex + 1} / $pageCount" else "جارٍ الفتح…"
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { scale = (scale - 0.3f).coerceAtLeast(1f); if (scale <= 1.01f) offset = Offset.Zero }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "تصغير")
                            }
                            IconButton(onClick = { scale = (scale + 0.3f).coerceAtMost(3.5f) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "تكبير")
                            }
                            IconButton(
                                onClick = { if (currentPageIndex < pageCount - 1) currentPageIndex++ },
                                enabled = currentPageIndex < pageCount - 1
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = "الصفحة التالية")
                            }
                        }
                    }
                }
            }
        }
    }
}
