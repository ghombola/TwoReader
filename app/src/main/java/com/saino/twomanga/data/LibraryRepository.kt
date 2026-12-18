package com.saino.twomanga.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile
import com.saino.twomanga.reader.engine.ArchiveCacheManager
import com.saino.twomanga.reader.engine.ComicFormat
import com.saino.twomanga.reader.engine.NaturalSort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class LibraryRepository(
    private val context: Context,
    private val dao: LibraryDao,
    val cacheManager: ArchiveCacheManager
) {

    val foldersFlow: Flow<List<WatchedFolderEntity>> = dao.observeFolders()
    val comicsFlow: Flow<List<ComicEntity>> = dao.observeAllComics()
    val continueReadingFlow: Flow<ComicEntity?> = dao.observeContinueReading()

    suspend fun getComic(uriString: String): ComicEntity? = dao.getComic(uriString)

    suspend fun importFolder(treeUri: Uri): Int = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val rootDoc = DocumentFile.fromTreeUri(context, treeUri) ?: return@withContext 0
        val folderName = rootDoc.name ?: "پوشه کمیک"
        dao.upsertFolder(
            WatchedFolderEntity(
                treeUri = treeUri.toString(),
                displayName = folderName,
                addedAt = System.currentTimeMillis()
            )
        )
        scanFolderInternal(rootDoc, treeUri.toString(), folderName)
    }

    suspend fun rescanAllFolders(): Int = withContext(Dispatchers.IO) {
        var totalAdded = 0
        val folders = dao.getAllFolders()
        for (folder in folders) {
            val treeUri = Uri.parse(folder.treeUri)
            val rootDoc = DocumentFile.fromTreeUri(context, treeUri) ?: continue
            totalAdded += scanFolderInternal(rootDoc, folder.treeUri, folder.displayName)
        }
        totalAdded
    }

    private suspend fun scanFolderInternal(
        rootDoc: DocumentFile,
        rootTreeUri: String,
        rootName: String
    ): Int {
        var count = 0
        val queue = ArrayDeque<Pair<DocumentFile, String>>()
        queue.add(rootDoc to rootName)

        while (queue.isNotEmpty()) {
            val (dir, currentFolderName) = queue.removeFirst()
            val children = runCatching { dir.listFiles() }.getOrNull() ?: continue
            for (child in children) {
                val name = child.name ?: continue
                if (child.isDirectory) {
                    if (!name.startsWith(".")) {
                        queue.add(child to name)
                    }
                    continue
                }
                val format = ComicFormat.fromFileName(name)
                    ?: ComicFormat.fromMimeType(child.type)
                    ?: continue

                val existing = dao.getComic(child.uri.toString())
                if (existing != null) {
                    count++
                    continue
                }

                val meta = NaturalSort.parseComicMetadata(name, currentFolderName)
                val thumbPath = cacheManager.getExistingThumbPath(child.uri.toString())
                val entity = ComicEntity(
                    uriString = child.uri.toString(),
                    fileName = name,
                    seriesTitle = meta.seriesTitle,
                    chapterNumber = meta.chapterNumber,
                    format = format.name,
                    parentFolderUri = rootTreeUri,
                    folderName = currentFolderName,
                    fileSize = child.length(),
                    addedAt = System.currentTimeMillis(),
                    coverPath = thumbPath
                )
                dao.insertComicIfMissing(entity)
                count++
            }
        }
        return count
    }

    suspend fun importSingleFile(uri: Uri, copyIfNotPersistable: Boolean = true): ComicEntity? =
        withContext(Dispatchers.IO) {
            val existingDirect = dao.getComic(uri.toString())
            if (existingDirect != null) return@withContext existingDirect

            var persisted = false
            if (uri.scheme == "content") {
                persisted = runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    true
                }.getOrDefault(false)
            } else if (uri.scheme == "file") {
                persisted = true
            }

            val (displayName, size) = queryDisplayNameAndSize(uri)
            val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
            val format = ComicFormat.fromFileName(displayName)
                ?: ComicFormat.fromMimeType(mime)
                ?: return@withContext null

            val finalUri = if (!persisted && copyIfNotPersistable) {
                cacheManager.copyToAppLibrary(uri, displayName)
            } else {
                uri
            }

            val finalUriStr = finalUri.toString()
            dao.getComic(finalUriStr)?.let { return@withContext it }

            val meta = NaturalSort.parseComicMetadata(displayName, null)
            val entity = ComicEntity(
                uriString = finalUriStr,
                fileName = displayName,
                seriesTitle = meta.seriesTitle,
                chapterNumber = meta.chapterNumber,
                format = format.name,
                parentFolderUri = null,
                folderName = null,
                fileSize = size,
                addedAt = System.currentTimeMillis(),
                coverPath = cacheManager.getExistingThumbPath(finalUriStr)
            )
            dao.upsertComic(entity)
            entity
        }

    suspend fun ensureCoverExtracted(comic: ComicEntity): String? {
        if (!comic.coverPath.isNullOrEmpty() && java.io.File(comic.coverPath).exists()) {
            return comic.coverPath
        }
        val path = cacheManager.ensureCoverThumbnail(comic.uriString, comic.comicFormat) ?: return null
        dao.updateCoverPath(comic.uriString, path)
        return path
    }

    suspend fun updateProgress(
        uriString: String,
        pageCount: Int,
        currentPage: Int,
        isRead: Boolean,
        isWebtoon: Boolean
    ) {
        dao.updateProgress(
            uriString = uriString,
            pageCount = pageCount,
            currentPage = currentPage,
            isRead = isRead,
            lastReadAt = System.currentTimeMillis(),
            isWebtoon = isWebtoon
        )
    }

    suspend fun toggleRead(uriString: String, isRead: Boolean) {
        dao.updateReadFlag(uriString, isRead)
    }

    suspend fun clearHistoryItem(uriString: String) {
        dao.clearHistoryItem(uriString)
    }

    suspend fun clearAllHistory() {
        dao.clearAllHistory()
    }

    suspend fun removeComic(comic: ComicEntity) {
        dao.deleteComic(comic.uriString)
    }

    suspend fun removeFolder(folderUri: String) {
        dao.deleteComicsByFolder(folderUri)
        dao.deleteFolder(folderUri)
    }

    private fun queryDisplayNameAndSize(uri: Uri): Pair<String, Long> {
        if (uri.scheme == "file") {
            val f = java.io.File(uri.path ?: "")
            return (f.name.ifBlank { "comic" }) to f.length()
        }
        var name = uri.lastPathSegment?.substringAfterLast('/') ?: "comic"
        var size = 0L
        runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0) {
                        cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { name = it }
                    }
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        size = cursor.getLong(sizeIdx)
                    }
                }
            }
        }
        return name to size
    }
}
