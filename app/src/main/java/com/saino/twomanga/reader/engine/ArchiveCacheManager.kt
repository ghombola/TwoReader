package com.saino.twomanga.reader.engine

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

class ArchiveCacheManager(private val context: Context) {

    private val archiveDir = File(context.cacheDir, "archives").apply { mkdirs() }
    private val thumbsDir = File(context.cacheDir, "thumbs").apply { mkdirs() }
    private val importedDir = File(context.filesDir, "imported").apply { mkdirs() }
    private val copyMutex = Mutex()

    suspend fun openReader(uriString: String, format: ComicFormat): ComicArchiveReader {
        val uri = Uri.parse(uriString)
        return when (format) {
            ComicFormat.PDF -> PdfComicReader.open(context, uri)
            ComicFormat.ZIP, ComicFormat.CBZ -> {
                val file = resolveLocalArchiveFile(uri, format.extension)
                ZipComicReader.open(file)
            }
            ComicFormat.CBR -> {
                val file = resolveLocalArchiveFile(uri, format.extension)
                RarComicReader.open(file)
            }
        }
    }

    suspend fun resolveLocalArchiveFile(uri: Uri, ext: String): File = withContext(Dispatchers.IO) {
        if (uri.scheme == "file" && uri.path != null) {
            val direct = File(uri.path!!)
            if (direct.exists()) return@withContext direct
        }
        val key = sha256(uri.toString())
        val cached = File(archiveDir, "$key.$ext")
        if (cached.exists() && cached.length() > 0L) {
            cached.setLastModified(System.currentTimeMillis())
            return@withContext cached
        }
        copyMutex.withLock {
            if (cached.exists() && cached.length() > 0L) {
                cached.setLastModified(System.currentTimeMillis())
                return@withLock cached
            }
            pruneCacheIfNeeded(maxBytes = 320L * 1024L * 1024L)
            val temp = File(archiveDir, "$key.$ext.tmp")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(temp).use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            } ?: throw IllegalStateException("دسترسی به فایل ممکن نیست")
            if (!temp.renameTo(cached)) {
                temp.copyTo(cached, overwrite = true)
                temp.delete()
            }
            cached
        }
    }

    suspend fun copyToAppLibrary(uri: Uri, fileName: String): Uri = withContext(Dispatchers.IO) {
        val safeName = fileName.replace(Regex("""[^\w.\-\u0600-\u06FF ]"""), "_")
        val key = sha256(uri.toString()).take(10)
        val dest = File(importedDir, "${key}_$safeName")
        if (!dest.exists() || dest.length() == 0L) {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            } ?: throw IllegalStateException("کپی فایل انجام نشد")
        }
        Uri.fromFile(dest)
    }

    fun getExistingThumbPath(uriString: String): String? {
        val file = File(thumbsDir, "${sha256(uriString)}.jpg")
        return if (file.exists() && file.length() > 0L) file.absolutePath else null
    }

    suspend fun ensureCoverThumbnail(uriString: String, format: ComicFormat): String? = withContext(Dispatchers.IO) {
        val target = File(thumbsDir, "${sha256(uriString)}.jpg")
        if (target.exists() && target.length() > 0L) return@withContext target.absolutePath

        runCatching {
            openReader(uriString, format).use { reader ->
                val thumb = reader.extractCoverThumbnail(maxWidth = 360) ?: return@use null
                try {
                    FileOutputStream(target).use { out ->
                        thumb.compress(Bitmap.CompressFormat.JPEG, 85, out)
                    }
                    target.absolutePath
                } finally {
                    thumb.recycle()
                }
            }
        }.getOrNull()
    }

    private fun pruneCacheIfNeeded(maxBytes: Long) {
        val files = archiveDir.listFiles()?.toList().orEmpty()
        var total = files.sumOf { it.length() }
        if (total <= maxBytes) return
        val sorted = files.sortedBy { it.lastModified() }
        for (file in sorted) {
            if (total <= maxBytes * 0.75) break
            val len = file.length()
            if (file.delete()) total -= len
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }.take(32)
    }
}
