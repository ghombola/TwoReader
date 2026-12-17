package com.saino.twomanga.ui.library

import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saino.twomanga.data.ComicEntity
import com.saino.twomanga.reader.engine.ComicFormat
import com.saino.twomanga.reader.engine.NaturalSort
import com.saino.twomanga.ui.theme.Accent200
import com.saino.twomanga.ui.theme.Accent300
import com.saino.twomanga.ui.theme.Accent400
import com.saino.twomanga.ui.theme.Accent500
import com.saino.twomanga.ui.theme.Accent600
import com.saino.twomanga.ui.theme.Accent800
import com.saino.twomanga.ui.theme.AuroraBackground
import com.saino.twomanga.ui.theme.BgElevated
import com.saino.twomanga.ui.theme.BorderMedium
import com.saino.twomanga.ui.theme.BorderStrong
import com.saino.twomanga.ui.theme.GlassBorderSoft
import com.saino.twomanga.ui.theme.TextMuted
import com.saino.twomanga.ui.theme.TextPrimary
import com.saino.twomanga.ui.theme.TextSecondary
import com.saino.twomanga.ui.theme.glassCard
import com.saino.twomanga.ui.theme.liquidGlass

private val SUPPORTED_OPEN_MIME_TYPES = arrayOf(
    "application/pdf",
    "application/zip",
    "application/x-zip-compressed",
    "application/x-cbz",
    "application/vnd.comicbook+zip",
    "application/x-cbr",
    "application/vnd.comicbook-rar",
    "application/x-rar-compressed",
    "application/vnd.rar",
    "application/octet-stream",
    "*/*"
)

private val INITIAL_DOWNLOADS_TREE_URI: Uri? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADownload")
    } else null

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onOpenComic: (ComicEntity, List<ComicEntity>) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var filtersExpanded by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) viewModel.importFolder(uri)
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importSingleFile(uri) { imported ->
                onOpenComic(imported, viewModel.chaptersFor(imported))
            }
        }
    }

    val inDrillDown = state.selectedSeries != null || state.selectedFolderName != null
    val hasActiveFilterOrQuery = state.searchQuery.isNotEmpty() || state.activeFilterCount > 0

    BackHandler(enabled = inDrillDown || filtersExpanded || hasActiveFilterOrQuery) {
        when {
            inDrillDown -> viewModel.closeDrillDown()
            filtersExpanded -> filtersExpanded = false
            hasActiveFilterOrQuery -> viewModel.clearFilters()
        }
    }

    LaunchedEffect(state.message) {
        val msg = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    AuroraBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 76.dp)
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1080.dp)
                        .statusBarsPadding()
                ) {
                    LibraryTopBar(
                        drillDownTitle = state.selectedSeries ?: state.selectedFolderName,
                        drillDownSubtitle = when {
                            state.selectedSeries != null -> "فصل‌های این سری"
                            state.selectedFolderName != null -> "فایل‌های داخل این پوشه"
                            else -> null
                        },
                        totalComics = state.comics.size,
                        totalFolders = state.folderGroups.size,
                        isGridView = state.isGridView,
                        isScanning = state.isScanning,
                        showSortMenu = showSortMenu,
                        currentSort = state.sortOrder,
                        onBackDrillDown = { viewModel.closeDrillDown() },
                        onToggleGrid = { viewModel.toggleGridView() },
                        onRescan = { viewModel.rescanFolders() },
                        onSortMenuToggle = { showSortMenu = it },
                        onSelectSort = {
                            viewModel.setSortOrder(it)
                            showSortMenu = false
                        }
                    )

                    AdvancedSearchDock(
                        query = state.searchQuery,
                        formatFilter = state.formatFilter,
                        readDateFilter = state.readDateFilter,
                        activeFilterCount = state.activeFilterCount,
                        filtersExpanded = filtersExpanded,
                        onQueryChange = { viewModel.setSearchQuery(it) },
                        onToggleFilters = { filtersExpanded = !filtersExpanded },
                        onFormatSelected = { viewModel.setFormatFilter(it) },
                        onReadDateSelected = { viewModel.setReadDateFilter(it) },
                        onClearAll = { viewModel.clearFilters() }
                    )

                    if (state.isScanning) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .height(3.dp)
                                .clip(CircleShape),
                            color = Accent400,
                            trackColor = Color(0x22FFFFFF)
                        )
                    }

                    if (!inDrillDown && state.comics.isNotEmpty()) {
                        BrowseTabsRow(
                            browseTab = state.browseTab,
                            onTabSelected = { viewModel.setBrowseTab(it) }
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when {
                            state.comics.isEmpty() && state.folders.isEmpty() -> {
                                EmptyLibraryState(
                                    onAddFolder = { folderPicker.launch(INITIAL_DOWNLOADS_TREE_URI) },
                                    onOpenFile = { filePicker.launch(SUPPORTED_OPEN_MIME_TYPES) }
                                )
                            }

                            inDrillDown -> {
                                ComicCollectionView(
                                    comics = state.filteredComics,
                                    continueReading = null,
                                    showPromoBanner = false,
                                    hasActiveFilter = hasActiveFilterOrQuery,
                                    sectionTitle = state.selectedSeries?.let { "فصل‌های «$it»" }
                                        ?: state.selectedFolderName?.let { "فایل‌های «$it»" },
                                    isGridView = state.isGridView,
                                    onOpenComic = { comic ->
                                        onOpenComic(comic, viewModel.chaptersFor(comic))
                                    },
                                    onToggleRead = { viewModel.toggleRead(it) },
                                    onRemove = { viewModel.removeComic(it) },
                                    onClearFilters = { viewModel.clearFilters() }
                                )
                            }

                            state.browseTab == LibraryBrowseTab.FOLDERS -> {
                                FolderBrowserView(
                                    folderGroups = state.folderGroups,
                                    watchedFolders = state.folders,
                                    isGridView = state.isGridView,
                                    onOpenFolder = { folder -> viewModel.openFolder(folder.key) },
                                    onAddFolder = { folderPicker.launch(INITIAL_DOWNLOADS_TREE_URI) },
                                    onRescan = { viewModel.rescanFolders() },
                                    onRemoveWatchedFolder = { viewModel.removeFolder(it) }
                                )
                            }

                            state.browseTab == LibraryBrowseTab.HISTORY -> {
                                HistoryListView(
                                    historyComics = state.historyComics,
                                    onOpenComic = { comic ->
                                        onOpenComic(comic, viewModel.chaptersFor(comic))
                                    },
                                    onRemoveHistoryItem = { viewModel.clearHistoryItem(it) },
                                    onClearAllHistory = { viewModel.clearAllHistory() }
                                )
                            }

                            state.browseTab == LibraryBrowseTab.SERIES -> {
                                SeriesLibraryView(
                                    seriesGroups = state.seriesGroups,
                                    continueReading = state.continueReading,
                                    hasActiveFilter = hasActiveFilterOrQuery,
                                    isGridView = state.isGridView,
                                    onContinue = { comic ->
                                        onOpenComic(comic, viewModel.chaptersFor(comic))
                                    },
                                    onSeriesClick = { group ->
                                        if (group.chapters.size == 1) {
                                            val only = group.chapters.first()
                                            onOpenComic(only, listOf(only))
                                        } else {
                                            viewModel.openSeries(group.title)
                                        }
                                    },
                                    onClearFilters = { viewModel.clearFilters() }
                                )
                            }

                            else -> {
                                ComicCollectionView(
                                    comics = state.filteredComics,
                                    continueReading = state.continueReading,
                                    showPromoBanner = true,
                                    hasActiveFilter = hasActiveFilterOrQuery,
                                    isGridView = state.isGridView,
                                    onOpenComic = { comic ->
                                        onOpenComic(comic, viewModel.chaptersFor(comic))
                                    },
                                    onToggleRead = { viewModel.toggleRead(it) },
                                    onRemove = { viewModel.removeComic(it) },
                                    onClearFilters = { viewModel.clearFilters() }
                                )
                            }
                        }
                    }
                }

                LibraryBottomImportDock(
                    onAddFolder = { folderPicker.launch(INITIAL_DOWNLOADS_TREE_URI) },
                    onOpenFile = { filePicker.launch(SUPPORTED_OPEN_MIME_TYPES) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun LibraryTopBar(
    drillDownTitle: String?,
    drillDownSubtitle: String?,
    totalComics: Int,
    totalFolders: Int,
    isGridView: Boolean,
    isScanning: Boolean,
    showSortMenu: Boolean,
    currentSort: LibrarySortOrder,
    onBackDrillDown: () -> Unit,
    onToggleGrid: () -> Unit,
    onRescan: () -> Unit,
    onSortMenuToggle: (Boolean) -> Unit,
    onSelectSort: (LibrarySortOrder) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .liquidGlass(RoundedCornerShape(24.dp), strong = true)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (drillDownTitle != null) {
                IconButton(
                    onClick = onBackDrillDown,
                    modifier = Modifier.testTag("drilldown_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = TextPrimary
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(Accent500, Accent800)))
                        .border(1.dp, Color(0x4DFFFFFF), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                if (drillDownTitle == null) {
                    Text(
                        text = "کتابخانهٔ شخصی",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Accent300
                    )
                }
                Text(
                    text = drillDownTitle ?: "TwoReader",
                    style = if (drillDownTitle == null) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = drillDownSubtitle ?: if (totalComics > 0) {
                        "${NaturalSort.toFaDigits(totalComics)} فایل در ${NaturalSort.toFaDigits(totalFolders)} پوشه"
                    } else {
                        "کتابخوان هوشمند مانگا و کمیک"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                IconButton(
                    onClick = { onSortMenuToggle(true) },
                    modifier = Modifier.testTag("library_sort_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = "مرتب‌سازی", tint = TextSecondary)
                }
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { onSortMenuToggle(false) },
                    containerColor = BgElevated
                ) {
                    LibrarySortOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = order.labelFa,
                                    color = if (order == currentSort) Accent300 else TextPrimary,
                                    fontWeight = if (order == currentSort) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingIcon = {
                                if (order == currentSort) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Accent400)
                                }
                            },
                            onClick = { onSelectSort(order) }
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleGrid,
                modifier = Modifier.testTag("library_view_toggle")
            ) {
                Icon(
                    imageVector = if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                    contentDescription = if (isGridView) "نمای لیستی" else "نمای شبکه‌ای",
                    tint = TextSecondary
                )
            }

            IconButton(
                onClick = onRescan,
                enabled = !isScanning,
                modifier = Modifier.testTag("library_rescan_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "اسکن مجدد پوشه‌ها", tint = TextSecondary)
            }
        }
    }
}

@Composable
private fun AdvancedSearchDock(
    query: String,
    formatFilter: ComicFormat?,
    readDateFilter: ReadDateFilter,
    activeFilterCount: Int,
    filtersExpanded: Boolean,
    onQueryChange: (String) -> Unit,
    onToggleFilters: () -> Unit,
    onFormatSelected: (ComicFormat?) -> Unit,
    onReadDateSelected: (ReadDateFilter) -> Unit,
    onClearAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = "جستجو در نام اثر، پوشه یا فایل...",
                        fontSize = 12.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = Accent300, modifier = Modifier.size(20.dp))
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن جستجو", tint = TextMuted)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent400,
                    unfocusedBorderColor = GlassBorderSoft,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = Color(0x660D0617),
                    unfocusedContainerColor = Color(0x4D0D0617)
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("library_search_input")
            )

            Box(
                modifier = Modifier
                    .height(52.dp)
                    .glassCard(RoundedCornerShape(18.dp), active = filtersExpanded || activeFilterCount > 0)
                    .clickable(onClick = onToggleFilters)
                    .padding(horizontal = 12.dp)
                    .testTag("advanced_filter_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "فیلتر پیشرفته",
                        tint = if (filtersExpanded || activeFilterCount > 0) Accent200 else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "فیلتر",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (filtersExpanded || activeFilterCount > 0) TextPrimary else TextSecondary
                    )
                    if (activeFilterCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Accent600),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = NaturalSort.toFaDigits(activeFilterCount),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = filtersExpanded || activeFilterCount > 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(RoundedCornerShape(18.dp), strong = false)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = Accent300, modifier = Modifier.size(14.dp))
                        Text("فرمت فایل", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = TextSecondary)
                    }

                    if (query.isNotEmpty() || activeFilterCount > 0) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable(onClick = onClearAll)
                                .testTag("clear_all_filters_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0x28A855F7))
                                    .border(1.dp, BorderMedium, CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.ClearAll, contentDescription = null, tint = Accent200, modifier = Modifier.size(13.dp))
                                Text("پاک‌کردن فیلترها", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Accent200)
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        CompactFilterChip(
                            label = "همه فرمت‌ها",
                            selected = formatFilter == null,
                            onClick = { onFormatSelected(null) },
                            testTag = "filter_all"
                        )
                    }
                    items(ComicFormat.entries) { format ->
                        CompactFilterChip(
                            label = format.label,
                            selected = formatFilter == format,
                            onClick = {
                                onFormatSelected(if (formatFilter == format) null else format)
                            },
                            testTag = "filter_${format.extension}"
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = Accent300, modifier = Modifier.size(13.dp))
                    Text("تاریخ خواندن", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = TextSecondary)
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ReadDateFilter.entries) { dateFilter ->
                        CompactFilterChip(
                            label = dateFilter.labelFa,
                            selected = readDateFilter == dateFilter,
                            onClick = { onReadDateSelected(dateFilter) },
                            testTag = "filter_date_${dateFilter.name.lowercase()}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .glassCard(CircleShape, active = selected)
                .padding(horizontal = 13.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (selected) TextPrimary else TextMuted
            )
        }
    }
}

@Composable
private fun BrowseTabsRow(
    browseTab: LibraryBrowseTab,
    onTabSelected: (LibraryBrowseTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x45000000))
            .border(1.dp, GlassBorderSoft, RoundedCornerShape(18.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LibraryBrowseTab.entries.forEach { tab ->
            val active = tab == browseTab
            val icon = when (tab) {
                LibraryBrowseTab.SERIES -> Icons.Rounded.CollectionsBookmark
                LibraryBrowseTab.FOLDERS -> Icons.Rounded.Folder
                LibraryBrowseTab.ALL_FILES -> Icons.Rounded.LibraryBooks
                LibraryBrowseTab.HISTORY -> Icons.Rounded.History
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .glassCard(RoundedCornerShape(14.dp), active = active)
                    .clickable { onTabSelected(tab) }
                    .padding(horizontal = 4.dp)
                    .testTag("library_tab_${tab.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (active) Accent200 else TextMuted,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = tab.labelFa,
                    fontSize = 11.sp,
                    color = if (active) TextPrimary else TextMuted,
                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SeriesLibraryView(
    seriesGroups: List<SeriesGroup>,
    continueReading: ComicEntity?,
    hasActiveFilter: Boolean,
    isGridView: Boolean,
    onContinue: (ComicEntity) -> Unit,
    onSeriesClick: (SeriesGroup) -> Unit,
    onClearFilters: () -> Unit
) {
    if (seriesGroups.isEmpty()) {
        FilteredEmptyState(
            hasActiveFilter = hasActiveFilter,
            onClearFilters = onClearFilters
        )
        return
    }

    if (isGridView) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 148.dp),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (continueReading != null && !hasActiveFilter) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ContinueReadingHero(comic = continueReading, onClick = { onContinue(continueReading) })
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                TwoMangaPromoBanner()
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                LibrarySectionHeading(
                    title = if (hasActiveFilter) "نتایج جستجو" else "سری‌های شما",
                    subtitle = "مجموعه‌های آماده برای ادامهٔ مطالعه",
                    count = seriesGroups.size,
                    countLabel = "سری"
                )
            }
            items(seriesGroups, key = { it.title }) { group ->
                SeriesGridCard(group = group, onClick = { onSeriesClick(group) })
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (continueReading != null && !hasActiveFilter) {
                item {
                    ContinueReadingHero(comic = continueReading, onClick = { onContinue(continueReading) })
                }
            }
            item {
                TwoMangaPromoBanner()
            }
            item {
                LibrarySectionHeading(
                    title = if (hasActiveFilter) "نتایج جستجو" else "سری‌های شما",
                    subtitle = "مجموعه‌های آماده برای ادامهٔ مطالعه",
                    count = seriesGroups.size,
                    countLabel = "سری"
                )
            }
            items(seriesGroups, key = { it.title }) { group ->
                SeriesListRow(group = group, onClick = { onSeriesClick(group) })
            }
        }
    }
}

@Composable
private fun ComicCollectionView(
    comics: List<ComicEntity>,
    continueReading: ComicEntity?,
    showPromoBanner: Boolean,
    hasActiveFilter: Boolean,
    sectionTitle: String? = null,
    isGridView: Boolean,
    onOpenComic: (ComicEntity) -> Unit,
    onToggleRead: (ComicEntity) -> Unit,
    onRemove: (ComicEntity) -> Unit,
    onClearFilters: () -> Unit
) {
    if (comics.isEmpty()) {
        FilteredEmptyState(
            hasActiveFilter = hasActiveFilter,
            onClearFilters = onClearFilters
        )
        return
    }

    if (isGridView) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 148.dp),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (continueReading != null && !hasActiveFilter) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ContinueReadingHero(comic = continueReading, onClick = { onOpenComic(continueReading) })
                }
            }
            if (showPromoBanner) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    TwoMangaPromoBanner()
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                LibrarySectionHeading(
                    title = if (hasActiveFilter) "نتایج جستجو" else sectionTitle ?: "همهٔ فایل‌ها",
                    subtitle = "آثار موجود در کتابخانه",
                    count = comics.size,
                    countLabel = "فایل"
                )
            }
            items(comics, key = { it.uriString }) { comic ->
                ComicGridCard(
                    comic = comic,
                    onClick = { onOpenComic(comic) },
                    onToggleRead = { onToggleRead(comic) },
                    onRemove = { onRemove(comic) }
                )
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (continueReading != null && !hasActiveFilter) {
                item {
                    ContinueReadingHero(comic = continueReading, onClick = { onOpenComic(continueReading) })
                }
            }
            if (showPromoBanner) {
                item {
                    TwoMangaPromoBanner()
                }
            }
            item {
                LibrarySectionHeading(
                    title = if (hasActiveFilter) "نتایج جستجو" else sectionTitle ?: "همهٔ فایل‌ها",
                    subtitle = "آثار موجود در کتابخانه",
                    count = comics.size,
                    countLabel = "فایل"
                )
            }
            items(comics, key = { it.uriString }) { comic ->
                ComicListRow(
                    comic = comic,
                    onClick = { onOpenComic(comic) },
                    onToggleRead = { onToggleRead(comic) },
                    onRemove = { onRemove(comic) }
                )
            }
        }
    }
}

@Composable
private fun LibrarySectionHeading(
    title: String,
    subtitle: String,
    count: Int,
    countLabel: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
        Box(
            modifier = Modifier
                .glassCard(CircleShape, active = true)
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(
                text = "${NaturalSort.toFaDigits(count)} $countLabel",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Accent200
            )
        }
    }
}

@Composable
private fun FilteredEmptyState(
    hasActiveFilter: Boolean,
    onClearFilters: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .liquidGlass(RoundedCornerShape(24.dp), strong = true)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = Accent300, modifier = Modifier.size(34.dp))
            Text(
                text = if (hasActiveFilter) "موردی با این جستجو یا فیلتر پیدا نشد" else "فایلی در این بخش پیدا نشد",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            if (hasActiveFilter) {
                LibraryGlassButton(
                    text = "پاک‌کردن فیلترها",
                    icon = Icons.Rounded.ClearAll,
                    primary = true,
                    onClick = onClearFilters,
                    testTag = "empty_clear_filters_button"
                )
            }
        }
    }
}

@Composable
private fun LibraryBottomImportDock(
    onAddFolder: () -> Unit,
    onOpenFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .liquidGlass(CircleShape, strong = true)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LibraryGlassButton(
            text = "افزودن پوشه",
            icon = Icons.Rounded.Add,
            primary = true,
            onClick = onAddFolder,
            testTag = "dock_add_folder_button"
        )
        LibraryGlassButton(
            text = "فایل تکی",
            icon = Icons.Rounded.FileOpen,
            primary = false,
            onClick = onOpenFile,
            testTag = "dock_open_file_button"
        )
    }
}
