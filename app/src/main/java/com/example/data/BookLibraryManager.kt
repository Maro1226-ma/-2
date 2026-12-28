package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Manages free offline books stored in app-private storage (context.filesDir/free_books).
 * Requires NO broad storage permissions (Google Play compliant).
 */
object BookLibraryManager {

    private const val DIR_NAME = "free_books"

    private fun getBooksDir(context: Context): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun bookFile(context: Context, bookId: String): File =
        File(getBooksDir(context), "${bookId.replace(Regex("[^a-zA-Z0-9_]"), "_")}.json")

    fun isDownloaded(context: Context, bookId: String): Boolean =
        bookFile(context, bookId).let { it.exists() && it.length() > 20 }

    fun getDownloadedIds(context: Context): Set<String> {
        val dir = getBooksDir(context)
        val files = dir.listFiles() ?: return emptySet()
        return files
            .filter { it.isFile && it.name.endsWith(".json") && it.length() > 20 }
            .map { it.name.removeSuffix(".json") }
            .toSet()
    }

    fun getFileSizeKb(context: Context, bookId: String): Int {
        val file = bookFile(context, bookId)
        if (!file.exists()) return 0
        return ((file.length() + 1023L) / 1024L).toInt().coerceAtLeast(1)
    }

    suspend fun downloadBookOffline(context: Context, book: FreeBookEntry): Result<FreeBookEntry> =
        withContext(Dispatchers.IO) {
            runCatching {
                val json = JSONObject().apply {
                    put("id", book.id)
                    put("category", book.category.name)
                    put("title", book.title)
                    put("author", book.author)
                    put("levelTag", book.levelTag)
                    put("pagesHint", book.pagesHint)
                    put("description", book.description)
                    put("downloadedAt", System.currentTimeMillis())
                    val chaptersArr = JSONArray()
                    book.chapters.forEach { ch ->
                        chaptersArr.put(
                            JSONObject().apply {
                                put("title", ch.title)
                                put("body", ch.body)
                            }
                        )
                    }
                    put("chapters", chaptersArr)
                }
                val target = bookFile(context, book.id)
                val tmp = File(target.parentFile, "${target.name}.tmp")
                tmp.writeText(json.toString(), Charsets.UTF_8)
                if (!tmp.renameTo(target)) {
                    target.writeText(json.toString(), Charsets.UTF_8)
                    tmp.delete()
                }
                book
            }
        }

    suspend fun readOfflineBook(context: Context, bookId: String): FreeBookEntry? =
        withContext(Dispatchers.IO) {
            val file = bookFile(context, bookId)
            if (!file.exists() || file.length() <= 20) return@withContext null
            runCatching {
                val json = JSONObject(file.readText(Charsets.UTF_8))
                val arr = json.getJSONArray("chapters")
                val chapters = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(BookChapter(title = o.getString("title"), body = o.getString("body")))
                    }
                }
                FreeBookEntry(
                    id = json.getString("id"),
                    category = BookCategory.valueOf(json.getString("category")),
                    title = json.getString("title"),
                    author = json.getString("author"),
                    levelTag = json.optString("levelTag", ""),
                    pagesHint = json.optString("pagesHint", ""),
                    description = json.optString("description", ""),
                    chapters = chapters
                )
            }.getOrNull()
        }

    suspend fun deleteBook(context: Context, bookId: String): Boolean =
        withContext(Dispatchers.IO) {
            val file = bookFile(context, bookId)
            if (file.exists()) file.delete() else false
        }
}
