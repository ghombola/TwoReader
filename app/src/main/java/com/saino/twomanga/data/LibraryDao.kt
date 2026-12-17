package com.saino.twomanga.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {

    @Query("SELECT * FROM watched_folders ORDER BY addedAt DESC")
    fun observeFolders(): Flow<List<WatchedFolderEntity>>

    @Query("SELECT * FROM watched_folders")
    suspend fun getAllFolders(): List<WatchedFolderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(folder: WatchedFolderEntity)

    @Query("DELETE FROM watched_folders WHERE treeUri = :treeUri")
    suspend fun deleteFolder(treeUri: String)

    @Query("SELECT * FROM comics ORDER BY CASE WHEN lastReadAt > 0 THEN lastReadAt ELSE addedAt END DESC")
    fun observeAllComics(): Flow<List<ComicEntity>>

    @Query("SELECT * FROM comics WHERE uriString = :uriString LIMIT 1")
    suspend fun getComic(uriString: String): ComicEntity?

    @Query("SELECT * FROM comics WHERE lastReadAt > 0 ORDER BY lastReadAt DESC LIMIT 1")
    fun observeContinueReading(): Flow<ComicEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertComicIfMissing(comic: ComicEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertComic(comic: ComicEntity)

    @Query(
        "UPDATE comics SET pageCount = :pageCount, currentPage = :currentPage, " +
            "isRead = :isRead, lastReadAt = :lastReadAt, isWebtoonDetected = :isWebtoon WHERE uriString = :uriString"
    )
    suspend fun updateProgress(
        uriString: String,
        pageCount: Int,
        currentPage: Int,
        isRead: Boolean,
        lastReadAt: Long,
        isWebtoon: Boolean
    )

    @Query("UPDATE comics SET coverPath = :coverPath WHERE uriString = :uriString")
    suspend fun updateCoverPath(uriString: String, coverPath: String)

    @Query("UPDATE comics SET isRead = :isRead WHERE uriString = :uriString")
    suspend fun updateReadFlag(uriString: String, isRead: Boolean)

    @Query("UPDATE comics SET lastReadAt = 0 WHERE uriString = :uriString")
    suspend fun clearHistoryItem(uriString: String)

    @Query("UPDATE comics SET lastReadAt = 0")
    suspend fun clearAllHistory()

    @Query("DELETE FROM comics WHERE uriString = :uriString")
    suspend fun deleteComic(uriString: String)

    @Query("DELETE FROM comics WHERE parentFolderUri = :folderUri")
    suspend fun deleteComicsByFolder(folderUri: String)
}
