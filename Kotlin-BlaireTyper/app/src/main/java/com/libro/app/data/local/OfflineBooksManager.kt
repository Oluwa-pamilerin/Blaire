package com.libro.app.data.local

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object OfflineBooksManager {

	private const val OFFLINE_DIR_NAME = "offline_books"
	private const val MAX_OFFLINE_BOOKS = 10

	data class OfflineEntry(
		val bookUuid: String,
		val uri: Uri,
		val title: String?,
		val coverImgFront: String?
	)

	fun getOfflineFile(context: Context, bookUuid: String): File {
		return File(context.filesDir, "$OFFLINE_DIR_NAME/${bookUuid}.pdf")
	}

	fun getOfflineUriIfExists(context: Context, bookUuid: String): Uri? {
		val file = getOfflineFile(context, bookUuid)
		return if (file.exists()) {
			// Mark as recently used to keep it in the last 10
			file.setLastModified(System.currentTimeMillis())
			FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
		} else null
	}

	suspend fun downloadAndStore(context: Context, urlString: String, bookUuid: String, onProgress: ((Int) -> Unit)? = null): Uri? = withContext(Dispatchers.IO) {
		return@withContext try {
			val url = URL(urlString)
			val connection = (url.openConnection() as HttpURLConnection).apply {
				connectTimeout = 15000
				readTimeout = 30000
				instanceFollowRedirects = true
			}
			connection.connect()
			if (connection.responseCode in 200..299) {
				val targetDir = File(context.filesDir, OFFLINE_DIR_NAME).apply { if (!exists()) mkdirs() }
				val tempFile = File(targetDir, "${bookUuid}.download")
				val finalFile = File(targetDir, "${bookUuid}.pdf")
				val totalBytes = connection.contentLengthLong
				var lastPercent = -1
				connection.inputStream.use { input ->
					tempFile.outputStream().use { output ->
						if (totalBytes > 0) {
							val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
							var bytesRead: Int
							var downloaded: Long = 0
							while (true) {
								bytesRead = input.read(buffer)
								if (bytesRead == -1) break
								output.write(buffer, 0, bytesRead)
								downloaded += bytesRead
								val percent = ((downloaded * 100) / totalBytes).toInt().coerceIn(0, 100)
								if (percent != lastPercent) {
									lastPercent = percent
									onProgress?.invoke(percent)
								}
							}
							onProgress?.invoke(100)
						} else {
							input.copyTo(output)
						}
					}
				}
				// Atomically replace
				if (finalFile.exists()) finalFile.delete()
				tempFile.renameTo(finalFile)
				finalFile.setLastModified(System.currentTimeMillis())
				// Enforce LRU limit
				enforceLimit(context)
				FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", finalFile)
			} else null
		} catch (e: Exception) {
			onProgress?.invoke(0)
			null
		}
	}

	fun enforceLimit(context: Context) {
		val dir = File(context.filesDir, OFFLINE_DIR_NAME)
		if (!dir.exists()) return
		val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".pdf") }?.toList().orEmpty()
		if (files.size <= MAX_OFFLINE_BOOKS) return
		val toDelete = files.sortedBy { it.lastModified() }.take(files.size - MAX_OFFLINE_BOOKS)
		toDelete.forEach { it.delete() }
	}

	fun listOfflineBooks(context: Context): List<OfflineEntry> {
		val dir = File(context.filesDir, OFFLINE_DIR_NAME)
		if (!dir.exists()) return emptyList()
		val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".pdf") }?.toList().orEmpty()
		return files
			.sortedByDescending { it.lastModified() }
			.mapNotNull { file ->
				val name = file.name
				val uuid = name.removeSuffix(".pdf")
				if (uuid.isBlank()) null else {
					val (title, cover) = readMetadata(context, uuid)
					OfflineEntry(
						bookUuid = uuid,
						uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file),
						title = title,
						coverImgFront = cover
					)
				}
			}
	}

	private fun metaFile(context: Context, bookUuid: String): File {
		return File(File(context.filesDir, OFFLINE_DIR_NAME), "${bookUuid}.json")
	}

	fun saveMetadata(context: Context, bookUuid: String, title: String?, coverImgFront: String?) {
		try {
			val dir = File(context.filesDir, OFFLINE_DIR_NAME).apply { if (!exists()) mkdirs() }
			val file = metaFile(context, bookUuid)
			val json = buildString {
				append('{')
				append("\"title\":").append(title?.let { "\"${it.replace("\"", "\\\"")}\"" } ?: "null").append(',')
				append("\"coverImgFront\":").append(coverImgFront?.let { "\"${it.replace("\"", "\\\"")}\"" } ?: "null")
				append('}')
			}
			file.writeText(json)
		} catch (_: Exception) { }
	}

	fun readMetadata(context: Context, bookUuid: String): Pair<String?, String?> {
		return try {
			val file = metaFile(context, bookUuid)
			if (!file.exists()) return Pair(null, null)
			val text = file.readText()
			val title = Regex("\"title\"\\s*:\\s*\"(.*?)\"").find(text)?.groupValues?.getOrNull(1)
			val cover = Regex("\"coverImgFront\"\\s*:\\s*\"(.*?)\"").find(text)?.groupValues?.getOrNull(1)
			Pair(title, cover)
		} catch (_: Exception) { Pair(null, null) }
	}
}


