package com.libro.app.data.local

import android.content.Context
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import android.provider.OpenableColumns

object ImportedBooksManager {

  private const val PREFS_NAME = "imported_books_store"
  private const val KEY_ITEMS = "items_json"

  data class ImportedEntry(
    val uri: Uri,
    val displayName: String,
    val coverUri: Uri?
  )

  fun add(context: Context, uri: Uri) {
    val name = resolveDisplayName(context, uri) ?: uri.lastPathSegment ?: "Imported PDF"
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val current = parseJsonList(prefs.getString(KEY_ITEMS, "[]") ?: "[]").toMutableList()
    // Remove any existing entry with same Uri string
    current.removeAll { it.first == uri.toString() }
    val thumb = generateFirstPageThumbnail(context, uri)
    current.add(0, Triple(uri.toString(), name, thumb?.toString()))
    val limited = current.take(100) // keep last 100
    val json = buildString {
      append('[')
      limited.forEachIndexed { index, triple ->
        if (index > 0) append(',')
        append('{')
        append("\"uri\":\"").append(escape(triple.first)).append("\",")
        append("\"name\":\"").append(escape(triple.second)).append("\",")
        append("\"cover\":")
        if (triple.third != null) {
          append("\"").append(escape(triple.third!!)).append("\"")
        } else append("null")
        append('}')
      }
      append(']')
    }
    prefs.edit().putString(KEY_ITEMS, json).apply()
  }

  fun list(context: Context): List<ImportedEntry> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return parseJsonList(prefs.getString(KEY_ITEMS, "[]") ?: "[]").map {
      ImportedEntry(uri = Uri.parse(it.first), displayName = it.second, coverUri = it.third?.let(Uri::parse))
    }
  }

  fun remove(context: Context, uri: Uri) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val current = parseJsonList(prefs.getString(KEY_ITEMS, "[]") ?: "[]").toMutableList()
    val filtered = current.filterNot { it.first == uri.toString() }
    // save filtered list
    val json = buildString {
      append('[')
      filtered.forEachIndexed { index, triple ->
        if (index > 0) append(',')
        append('{')
        append("\"uri\":\"").append(escape(triple.first)).append("\",")
        append("\"name\":\"").append(escape(triple.second)).append("\",")
        append("\"cover\":")
        if (triple.third != null) {
          append("\"").append(escape(triple.third!!)).append("\"")
        } else append("null")
        append('}')
      }
      append(']')
    }
    prefs.edit().putString(KEY_ITEMS, json).apply()
  }

  private fun parseJsonList(json: String): List<Triple<String, String, String?>> {
    // Minimal tolerant parser for our simple array of objects
    val entries = mutableListOf<Triple<String, String, String?>>()
    val objectRegex = Regex("\\{(.*?)\\}")
    val uriRegex = Regex("\"uri\"\\s*:\\s*\"(.*?)\"")
    val nameRegex = Regex("\"name\"\\s*:\\s*\"(.*?)\"")
    val coverRegex = Regex("\"cover\"\\s*:\\s*(\"(.*?)\"|null)")
    objectRegex.findAll(json).forEach { match ->
      val obj = match.groupValues[1]
      val uri = uriRegex.find(obj)?.groupValues?.getOrNull(1)
      val name = nameRegex.find(obj)?.groupValues?.getOrNull(1)
      val cover = coverRegex.find(obj)?.let { m ->
        val full = m.groupValues.getOrNull(1)
        if (full == null || full == "null") null else m.groupValues.getOrNull(2)
      }
      if (!uri.isNullOrBlank() && !name.isNullOrBlank()) {
        entries.add(Triple(uri, name, cover))
      }
    }
    return entries
  }

  private fun escape(s: String): String = s.replace("\\", "\\\\").replace("\"", "\\\"")

  private fun resolveDisplayName(context: Context, uri: Uri): String? {
    return try {
      var name: String? = null
      val cursor: Cursor? = context.contentResolver.query(uri, null, null, null, null)
      cursor?.use {
        if (it.moveToFirst()) {
          val idx = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
          if (idx >= 0) name = it.getString(idx)
        }
      }
      name
    } catch (_: Exception) { null }
  }

  private fun generateFirstPageThumbnail(context: Context, sourceUri: Uri): Uri? {
    return try {
      val pfd: ParcelFileDescriptor = context.contentResolver.openFileDescriptor(sourceUri, "r") ?: return null
      pfd.use { fd ->
        PdfRenderer(fd).use { renderer ->
          if (renderer.pageCount <= 0) return null
          renderer.openPage(0).use { page ->
            val pageWidth = page.width
            val pageHeight = page.height
            val targetWidth = 480
            val scale = targetWidth.toFloat() / pageWidth.toFloat()
            val targetHeight = (pageHeight * scale).toInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            val dir = File(context.filesDir, "imported_thumbs").apply { if (!exists()) mkdirs() }
            val fileName = (sourceUri.toString().hashCode().toString()) + ".png"
            val outFile = File(dir, fileName)
            FileOutputStream(outFile).use { fos ->
              bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
          }
        }
      }
    } catch (_: Exception) { null }
  }
}


