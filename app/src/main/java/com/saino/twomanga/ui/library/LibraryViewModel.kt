package com.saino.twomanga.ui.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.saino.twomanga.data.ComicEntity
import com.saino.twomanga.data.LibraryRepository
import com.saino.twomanga.data.SettingsRepository
import com.saino.twomanga.data.WatchedFolderEntity
import com.saino.twomanga.reader.engine.ComicFormat
import com.saino.twomanga.reader.engine.NaturalSort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.io.File
import java.util.Calendar

enum class LibraryBrowseTab(val labelFa: String) {
    SERIES("سری‌ها"),
    FOLDERS("پوشه‌ها"),
    ALL_FILES("فایل‌ها"),
    HISTORY("تاریخچه")
}

enum class LibrarySortOrder(val labelFa: String) {
    RECENT("آخرین مطالعه"),
    NAME("نام (طبیعی)"),
    ADDED("جدیدترین")
}

enum class ReadDateFilter(val labelFa: String) {
    ALL("همه زمان‌ها"),
    TODAY("امروز"),
    LAST_7_DAYS("۷ روز اخیر"),
    LAST_30_DAYS("۳۰ روز اخیر"),
    UNREAD("خوانده‌نشده")
}

data class SeriesGroup(
    val title: String,
    val chapters: List<ComicEntity>,
    val coverPath: String?,
    val readCount: Int,
    val latestReadAt: Long,
    val formats: Set<ComicFormat>
)

data class FolderGroup(
    val key: String,
    val displayName: String,
    val rootTreeUri: String?,
    val comics: List<ComicEntity>,
    val coverPath: String?,
    val unreadCount: Int,
    val formats: Set<ComicFormat>
)

data class LibraryUiState(
    val folders: List<WatchedFolderEntity> = emptyList(),
    val comics: List<ComicEntity> = emptyList(),
    val filteredComics: List<ComicEntity> = emptyList(),
    val seriesGroups: List<SeriesGroup> = emptyList(),
    val folderGroups: List<FolderGroup> = emptyList(),
    val historyComics: List<ComicEntity> = emptyList(),
    val continueReading: ComicEntity? = null,
    val browseTab: LibraryBrowseTab = LibraryBrowseTab.SERIES,
    val selectedSeries: String? = null,
    val selectedFolderName: String? = null,
    val formatFilter: ComicFormat? = null,
    val readDateFilter: ReadDateFilter = ReadDateFilter.ALL,
    val sortOrder: LibrarySortOrder = LibrarySortOrder.RECENT,
    val searchQuery: String = "",
    val isGridView: Boolean = true,
    val isScanning: Boolean = false,
    val message: String? = null
) {
    val activeFilterCount: Int
        get() = (if (formatFilter != null) 1 else 0) +
            (if (readDateFilter != ReadDateFilter.ALL) 1 else 0)
}

private data class LibraryControlsState(
    val browseTab: LibraryBrowseTab = LibraryBrowseTab.SERIES,
    val selectedSeries: String? = null,
    val selectedFolderName: String? = null,
    val formatFilter: ComicFormat? = null,
    val readDateFilter: ReadDateFilter = ReadDateFilter.ALL,
    val sortOrder: LibrarySortOrder = LibrarySortOrder.RECENT,
    val searchQuery: String = "",
    val isScanning: Boolean = false,
    val message: String? = null
)

class LibraryViewModel(
    private val libraryRepository: LibraryRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val controls = MutableStateFlow(LibraryControlsState())
    private val thumbSemaphore = Semaphore(2)
    private val thumbAttempted = HashSet<String>()

    val uiState: StateFlow<LibraryUiState> = combine(
        libraryRepository.foldersFlow,
        libraryRepository.comicsFlow,
        libraryRepository.continueReadingFlow,
        settingsRepository.settingsFlow,
        controls
    ) { folders, comics, continueReading, settings, ctrl ->
        val query = NaturalSort.toAsciiDigits(ctrl.searchQuery.trim()).lowercase()
        val now = System.currentTimeMillis()
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val dayMs = 86_400_000L

        fun matchesFilters(comic: ComicEntity): Boolean {
            val formatOk = ctrl.formatFilter == null || comic.comicFormat == ctrl.formatFilter
            val dateOk = when (ctrl.readDateFilter) {
                ReadDateFilter.ALL -> true
                ReadDateFilter.TODAY -> comic.lastReadAt >= startOfToday
                ReadDateFilter.LAST_7_DAYS -> comic.lastReadAt >= (now - 7L * dayMs)
                ReadDateFilter.LAST_30_DAYS -> comic.lastReadAt >= (now - 30L * dayMs)
                ReadDateFilter.UNREAD -> comic.lastReadAt == 0L && !comic.isRead
            }
            val queryOk = query.isEmpty() ||
                comic.seriesTitle.lowercase().contains(query) ||
                comic.fileName.lowercase().contains(query) ||
                (comic.folderName?.lowercase()?.contains(query) == true)
            return formatOk && dateOk && queryOk
        }

        val filtered = comics.filter { comic ->
            val seriesOk = ctrl.selectedSeries == null || comic.seriesTitle == ctrl.selectedSeries
            val folderKey = comic.folderName ?: "فایل‌های تکی"
            val folderOk = ctrl.selectedFolderName == null || folderKey == ctrl.selectedFolderName
            matchesFilters(comic) && seriesOk && folderOk
        }

        val sorted = when (ctrl.sortOrder) {
            LibrarySortOrder.RECENT -> filtered.sortedWith(
                compareByDescending<ComicEntity> { it.lastReadAt }
                    .thenComparator { a, b ->
                        val chCmp = a.chapterNumber.compareTo(b.chapterNumber)
                        if (chCmp != 0) chCmp else NaturalSort.compareNatural(a.fileName, b.fileName)
                    }
            )
            LibrarySortOrder.NAME -> filtered.sortedWith { a, b ->
                val s = NaturalSort.compareNatural(a.seriesTitle, b.seriesTitle)
                if (s != 0) s else {
                    val c = a.chapterNumber.compareTo(b.chapterNumber)
                    if (c != 0) c else NaturalSort.compareNatural(a.fileName, b.fileName)
                }
            }
            LibrarySortOrder.ADDED -> filtered.sortedByDescending { it.addedAt }
        }

        val seriesGroups = comics
            .filter(::matchesFilters)
            .groupBy { it.seriesTitle }
            .map { (title, list) ->
                val orderedChapters = list.sortedWith(
                    compareBy<ComicEntity> { it.chapterNumber }
                        .thenComparator { a, b -> NaturalSort.compareNatural(a.fileName, b.fileName) }
                )
                SeriesGroup(
                    title = title,
                    chapters = orderedChapters,
                    coverPath = orderedChapters.firstOrNull { !it.coverPath.isNullOrEmpty() }?.coverPath,
                    readCount = orderedChapters.count { it.isRead },
                    latestReadAt = orderedChapters.maxOfOrNull { it.lastReadAt } ?: 0L,
                    formats = orderedChapters.map { it.comicFormat }.toSet()
                )
            }
            .let { groupsList ->
                when (ctrl.sortOrder) {
                    LibrarySortOrder.RECENT -> groupsList.sortedWith(
                        compareByDescending<SeriesGroup> { it.latestReadAt }
                            .thenComparator { a, b -> NaturalSort.compareNatural(a.title, b.title) }
                    )
                    LibrarySortOrder.NAME -> groupsList.sortedWith { a, b -> NaturalSort.compareNatural(a.title, b.title) }
                    LibrarySortOrder.ADDED -> groupsList.sortedByDescending { g -> g.chapters.maxOfOrNull { it.addedAt } ?: 0L }
                }
            }

        val folderGroups = comics
            .filter(::matchesFilters)
            .groupBy { it.folderName ?: "فایل‌های تکی" }
            .map { (folderName, list) ->
                val ordered = list.sortedWith(
                    compareBy<ComicEntity> { it.chapterNumber }
                        .thenComparator { a, b -> NaturalSort.compareNatural(a.fileName, b.fileName) }
                )
                FolderGroup(
                    key = folderName,
                    displayName = folderName,
                    rootTreeUri = ordered.firstNotNullOfOrNull { it.parentFolderUri },
                    comics = ordered,
                    coverPath = ordered.firstOrNull { !it.coverPath.isNullOrEmpty() }?.coverPath,
                    unreadCount = ordered.count { !it.isRead },
                    formats = ordered.map { it.comicFormat }.toSet()
                )
            }
            .sortedWith { a, b -> NaturalSort.compareNatural(a.displayName, b.displayName) }

        val historyComics = comics
            .filter { it.lastReadAt > 0L && matchesFilters(it) }
            .sortedByDescending { it.lastReadAt }

        LibraryUiState(
            folders = folders,
            comics = comics,
            filteredComics = sorted,
            seriesGroups = seriesGroups,
            folderGroups = folderGroups,
            historyComics = historyComics,
            continueReading = continueReading,
            browseTab = ctrl.browseTab,
            selectedSeries = ctrl.selectedSeries,
            selectedFolderName = ctrl.selectedFolderName,
            formatFilter = ctrl.formatFilter,
            readDateFilter = ctrl.readDateFilter,
            sortOrder = ctrl.sortOrder,
            searchQuery = ctrl.searchQuery,
            isGridView = settings.libraryGridMode,
            isScanning = ctrl.isScanning,
            message = ctrl.message
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibraryUiState())

    init {
        viewModelScope.launch {
            libraryRepository.comicsFlow.collect { comics ->
                comics.forEach { comic ->
                    val missingThumb = comic.coverPath.isNullOrEmpty() || !File(comic.coverPath).exists()
                    if (missingThumb && thumbAttempted.add(comic.uriString)) {
                        launch {
                            thumbSemaphore.withPermit {
                                libraryRepository.ensureCoverExtracted(comic)
                            }
                        }
                    }
                }
            }
        }
    }

    fun importFolder(uri: Uri) {
        viewModelScope.launch {
            controls.update { it.copy(isScanning = true) }
            val count = runCatching { libraryRepository.importFolder(uri) }.getOrDefault(0)
            controls.update {
                it.copy(
                    isScanning = false,
                    message = if (count > 0) {
                        "${NaturalSort.toFaDigits(count)} فایل از پوشه به کتابخانه اضافه شد"
                    } else {
                        "فایل ZIP، CBZ، CBR یا PDF در این پوشه پیدا نشد"
                    }
                )
            }
        }
    }

    fun rescanFolders() {
        viewModelScope.launch {
            controls.update { it.copy(isScanning = true) }
            val count = runCatching { libraryRepository.rescanAllFolders() }.getOrDefault(0)
            controls.update {
                it.copy(
                    isScanning = false,
                    message = "بروزرسانی کتابخانه انجام شد (${NaturalSort.toFaDigits(count)} فایل)"
                )
            }
        }
    }

    fun importSingleFile(uri: Uri, onOpened: (ComicEntity) -> Unit) {
        viewModelScope.launch {
            controls.update { it.copy(isScanning = true) }
            val imported = runCatching { libraryRepository.importSingleFile(uri) }.getOrNull()
            controls.update {
                it.copy(
                    isScanning = false,
                    message = if (imported == null) "فرمت فایل پشتیبانی نمی‌شود (ZIP/CBZ/CBR/PDF)" else null
                )
            }
            if (imported != null) {
                onOpened(imported)
            }
        }
    }

    fun chaptersFor(comic: ComicEntity): List<ComicEntity> {
        val all = uiState.value.comics
        val bySeries = all.filter { it.seriesTitle == comic.seriesTitle }
        val siblings = if (bySeries.size > 1) bySeries else {
            val byFolder = comic.folderName?.let { f -> all.filter { it.folderName == f } }.orEmpty()
            if (byFolder.size > 1) byFolder else bySeries
        }
        return (if (siblings.isNotEmpty()) siblings else listOf(comic))
            .sortedWith(
                compareBy<ComicEntity> { it.chapterNumber }
                    .thenComparator { a, b -> NaturalSort.compareNatural(a.fileName, b.fileName) }
            )
    }

    fun setBrowseTab(tab: LibraryBrowseTab) {
        controls.update { it.copy(browseTab = tab, selectedSeries = null, selectedFolderName = null) }
    }

    fun openSeries(seriesTitle: String) {
        controls.update { it.copy(selectedSeries = seriesTitle, selectedFolderName = null) }
    }

    fun openFolder(folderName: String) {
        controls.update { it.copy(selectedFolderName = folderName, selectedSeries = null) }
    }

    fun closeDrillDown() {
        controls.update { it.copy(selectedSeries = null, selectedFolderName = null) }
    }

    fun setFormatFilter(format: ComicFormat?) {
        controls.update { it.copy(formatFilter = format) }
    }

    fun setReadDateFilter(filter: ReadDateFilter) {
        controls.update { it.copy(readDateFilter = filter) }
    }

    fun setSortOrder(order: LibrarySortOrder) {
        controls.update { it.copy(sortOrder = order) }
    }

    fun setSearchQuery(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }

    fun clearFilters() {
        controls.update {
            it.copy(
                searchQuery = "",
                formatFilter = null,
                readDateFilter = ReadDateFilter.ALL
            )
        }
    }

    fun toggleGridView() {
        viewModelScope.launch {
            settingsRepository.update { it.copy(libraryGridMode = !it.libraryGridMode) }
        }
    }

    fun toggleRead(comic: ComicEntity) {
        viewModelScope.launch {
            libraryRepository.toggleRead(comic.uriString, !comic.isRead)
        }
    }

    fun clearHistoryItem(comic: ComicEntity) {
        viewModelScope.launch {
            libraryRepository.clearHistoryItem(comic.uriString)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            libraryRepository.clearAllHistory()
            controls.update { it.copy(message = "تاریخچه مطالعه پاک شد") }
        }
    }

    fun removeComic(comic: ComicEntity) {
        viewModelScope.launch {
            libraryRepository.removeComic(comic)
            controls.update { it.copy(message = "فایل از فهرست کتابخانه حذف شد") }
        }
    }

    fun removeFolder(folder: WatchedFolderEntity) {
        viewModelScope.launch {
            libraryRepository.removeFolder(folder.treeUri)
            controls.update { it.copy(message = "پوشه «${folder.displayName}» حذف شد") }
        }
    }

    fun clearMessage() {
        controls.update { it.copy(message = null) }
    }

    class Factory(
        private val libraryRepository: LibraryRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LibraryViewModel(libraryRepository, settingsRepository) as T
        }
    }
}
