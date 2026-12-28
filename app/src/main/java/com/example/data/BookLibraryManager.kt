package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

data class RemotePdfVolume(
    val archiveId: String,
    val remoteFileName: String,
    val displayTitle: String,
    val sizeBytes: Long,
    val volumeIndex: Int
) {
    val downloadUrl: String
        get() {
            val encodedPath = remoteFileName.split("/").joinToString("/") { segment ->
                URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
            }
            return "https://archive.org/download/$archiveId/$encodedPath"
        }

    val sizeLabel: String
        get() = formatBytes(sizeBytes)
}

data class DownloadedPdfVolume(
    val volumeIndex: Int,
    val displayTitle: String,
    val localFileName: String,
    val sizeBytes: Long,
    val archiveId: String
) {
    val sizeLabel: String
        get() = formatBytes(sizeBytes)
}

data class DownloadProgress(
    val downloadedBytes: Long,
    val totalBytes: Long
) {
    val percent: Int
        get() = if (totalBytes > 0L) ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100) else -1
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "حجم غير محدد"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) {
        String.format(Locale.US, "%.1f م.ب", mb)
    } else {
        val kb = (bytes / 1024L).coerceAtLeast(1L)
        "$kb ك.ب"
    }
}

/**
 * Downloads and manages real, complete, original PDF books from Internet Archive
 * inside app-private storage (context.filesDir/full_pdfs/).
 * Requires zero broad storage permissions (Google Play compliant).
 */
object BookLibraryManager {

    private const val DIR_NAME = "full_pdfs"
    private const val PREFS_NAME = "noor_pdf_reader_prefs"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    private fun safeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_]"), "_")

    private fun getBooksDir(context: Context): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun metaFile(context: Context, bookId: String): File =
        File(getBooksDir(context), "${safeId(bookId)}.meta.json")

    fun getLocalFile(context: Context, volume: DownloadedPdfVolume): File =
        File(getBooksDir(context), volume.localFileName)

    fun getDownloadedVolumes(context: Context, bookId: String): List<DownloadedPdfVolume> {
        val meta = metaFile(context, bookId)
        if (!meta.exists() || meta.length() <= 5L) return emptyList()
        return runCatching {
            val arr = JSONArray(meta.readText(Charsets.UTF_8))
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val fileName = o.getString("localFileName")
                    val f = File(getBooksDir(context), fileName)
                    if (f.exists() && f.length() > 1024L) {
                        add(
                            DownloadedPdfVolume(
                                volumeIndex = o.getInt("volumeIndex"),
                                displayTitle = o.getString("displayTitle"),
                                localFileName = fileName,
                                sizeBytes = f.length(),
                                archiveId = o.optString("archiveId", "")
                            )
                        )
                    }
                }
            }.sortedBy { it.volumeIndex }
        }.getOrDefault(emptyList())
    }

    fun getAllDownloadedBookCounts(context: Context, books: List<FreeBookEntry>): Map<String, Int> {
        val result = mutableMapOf<String, Int>()
        books.forEach { book ->
            val count = getDownloadedVolumes(context, book.id).size
            if (count > 0) result[book.id] = count
        }
        return result
    }

    fun getTotalSizeLabel(context: Context, bookId: String): String {
        val total = getDownloadedVolumes(context, bookId).sumOf { it.sizeBytes }
        return formatBytes(total)
    }

    private fun saveDownloadedVolumes(context: Context, bookId: String, volumes: List<DownloadedPdfVolume>) {
        val arr = JSONArray()
        volumes.sortedBy { it.volumeIndex }.forEach { v ->
            arr.put(
                JSONObject().apply {
                    put("volumeIndex", v.volumeIndex)
                    put("displayTitle", v.displayTitle)
                    put("localFileName", v.localFileName)
                    put("sizeBytes", v.sizeBytes)
                    put("archiveId", v.archiveId)
                }
            )
        }
        val target = metaFile(context, bookId)
        val tmp = File(target.parentFile, "${target.name}.tmp")
        tmp.writeText(arr.toString(), Charsets.UTF_8)
        if (!tmp.renameTo(target)) {
            target.writeText(arr.toString(), Charsets.UTF_8)
            tmp.delete()
        }
    }

    /**
     * Queries Internet Archive metadata API for all real downloadable PDF files
     * inside the book's primary or fallback identifiers.
     */
    suspend fun resolvePdfVolumes(book: FreeBookEntry): Result<List<RemotePdfVolume>> =
        withContext(Dispatchers.IO) {
            var lastError: Throwable? = null
            for (archiveId in book.allArchiveIds) {
                try {
                    val req = Request.Builder()
                        .url("https://archive.org/metadata/$archiveId")
                        .header("User-Agent", "NoorIslamicApp/1.0")
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            throw IllegalStateException("HTTP ${resp.code}")
                        }
                        val body = resp.body?.string().orEmpty()
                        val root = JSONObject(body)
                        val files = root.optJSONArray("files") ?: JSONArray()
                        val candidates = mutableListOf<Pair<String, Long>>()
                        val textFallbackCandidates = mutableListOf<Pair<String, Long>>()
                        for (i in 0 until files.length()) {
                            val f = files.optJSONObject(i) ?: continue
                            val name = f.optString("name")
                            if (!name.endsWith(".pdf", ignoreCase = true)) continue
                            val size = f.optString("size").toLongOrNull() ?: 0L
                            if (name.endsWith("_text.pdf", ignoreCase = true)) {
                                textFallbackCandidates.add(name to size)
                            } else if (!name.contains("_bw.pdf", ignoreCase = true)) {
                                candidates.add(name to size)
                            }
                        }
                        val chosenRaw = if (candidates.isNotEmpty()) candidates else textFallbackCandidates
                        if (chosenRaw.isNotEmpty()) {
                            val sorted = chosenRaw.sortedBy { it.first.lowercase(Locale.ROOT) }
                            val vols = sorted.mapIndexed { idx, (name, size) ->
                                val baseName = name.substringAfterLast('/').removeSuffix(".pdf")
                                val label = if (sorted.size == 1) {
                                    "الكتاب كاملاً"
                                } else {
                                    "الجزء ${idx + 1} — ${baseName.take(40)}"
                                }
                                RemotePdfVolume(
                                    archiveId = archiveId,
                                    remoteFileName = name,
                                    displayTitle = label,
                                    sizeBytes = size,
                                    volumeIndex = idx
                                )
                            }
                            return@withContext Result.success(vols)
                        }
                    }
                } catch (t: Throwable) {
                    lastError = t
                }
            }
            Result.failure(
                lastError ?: IllegalStateException("تعذّر العثور على ملف PDF في الأرشيف، تحقق من الاتصال أو افتح صفحة المصدر.")
            )
        }

    /**
     * Streams the real PDF file into private app storage, verifies the %PDF header,
     * reports progress, and updates the offline manifest.
     */
    suspend fun downloadVolume(
        context: Context,
        bookId: String,
        volume: RemotePdfVolume,
        onProgress: (DownloadProgress) -> Unit
    ): Result<DownloadedPdfVolume> = withContext(Dispatchers.IO) {
        val dir = getBooksDir(context)
        val localName = "${safeId(bookId)}_v${volume.volumeIndex}.pdf"
        val target = File(dir, localName)
        val temp = File(dir, "$localName.tmp")

        try {
            val url = volume.downloadUrl
            require(url.startsWith("https://")) { "رابط غير آمن" }

            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "NoorIslamicApp/1.0")
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("تعذّر تنزيل الملف (رمز ${resp.code})")
                }
                val body = resp.body ?: throw IllegalStateException("الملف فارغ")
                val totalBytes = if (body.contentLength() > 0L) body.contentLength() else volume.sizeBytes

                var downloaded = 0L
                var lastReportMs = 0L
                body.byteStream().use { input ->
                    FileOutputStream(temp).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastReportMs >= 120L) {
                                lastReportMs = now
                                onProgress(DownloadProgress(downloaded, totalBytes))
                            }
                        }
                        output.flush()
                    }
                }
                onProgress(DownloadProgress(downloaded, downloaded))
            }

            if (!isValidPdfFile(temp)) {
                temp.delete()
                throw IllegalStateException("الملف الذي تم تنزيله ليس PDF صالحاً. حاول مجدداً أو افتح صفحة المصدر.")
            }

            if (target.exists()) target.delete()
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }

            val saved = DownloadedPdfVolume(
                volumeIndex = volume.volumeIndex,
                displayTitle = volume.displayTitle,
                localFileName = localName,
                sizeBytes = target.length(),
                archiveId = volume.archiveId
            )

            val existing = getDownloadedVolumes(context, bookId)
                .filterNot { it.volumeIndex == saved.volumeIndex }
            saveDownloadedVolumes(context, bookId, existing + saved)

            Result.success(saved)
        } catch (t: Throwable) {
            temp.delete()
            Result.failure(t)
        }
    }

    private fun isValidPdfFile(file: File): Boolean {
        if (!file.exists() || file.length() < 1024L) return false
        return runCatching {
            val header = ByteArray(5)
            FileInputStream(file).use { it.read(header) }
            val magic = String(header, Charsets.US_ASCII)
            magic.startsWith("%PDF-")
        }.getOrDefault(false)
    }

    suspend fun deleteVolume(context: Context, bookId: String, volumeIndex: Int) =
        withContext(Dispatchers.IO) {
            val existing = getDownloadedVolumes(context, bookId)
            val target = existing.firstOrNull { it.volumeIndex == volumeIndex }
            if (target != null) {
                getLocalFile(context, target).delete()
            }
            val remaining = existing.filterNot { it.volumeIndex == volumeIndex }
            if (remaining.isEmpty()) {
                metaFile(context, bookId).delete()
            } else {
                saveDownloadedVolumes(context, bookId, remaining)
            }
        }

    suspend fun deleteAllVolumes(context: Context, bookId: String) =
        withContext(Dispatchers.IO) {
            getDownloadedVolumes(context, bookId).forEach { v ->
                getLocalFile(context, v).delete()
            }
            metaFile(context, bookId).delete()
        }

    fun getLastPage(context: Context, localFileName: String): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt("page_$localFileName", 0)

    fun saveLastPage(context: Context, localFileName: String, pageIndex: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("page_$localFileName", pageIndex)
            .apply()
    }

    fun openPdfExternally(context: Context, file: File, title: String) {
        runCatching {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                putExtra(Intent.EXTRA_TITLE, title)
            }
            context.startActivity(Intent.createChooser(intent, "فتح الكتاب باستخدام…"))
        }
    }

    fun openUrl(context: Context, url: String) {
        if (!url.startsWith("https://")) return
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }
}
