package com.saino.twomanga.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.saino.twomanga.reader.engine.ComicFormat

@Entity(tableName = "watched_folders")
data class WatchedFolderEntity(
    @PrimaryKey val treeUri: String,
    val displayName: String,
    val addedAt: Long
)

@Entity(tableName = "comics")
data class ComicEntity(
    @PrimaryKey val uriString: String,
    val fileName: String,
    val seriesTitle: String,
    val chapterNumber: Double,
    val format: String,
    val parentFolderUri: String?,
    val folderName: String?,
    val fileSize: Long,
    val addedAt: Long,
    val pageCount: Int = 0,
    val currentPage: Int = 0,
    val isRead: Boolean = false,
    val lastReadAt: Long = 0L,
    val coverPath: String? = null,
    val isWebtoonDetected: Boolean = false
) {
    val comicFormat: ComicFormat
        get() = ComicFormat.entries.firstOrNull { it.name == format } ?: ComicFormat.CBZ
}
