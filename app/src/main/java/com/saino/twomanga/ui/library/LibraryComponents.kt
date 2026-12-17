package com.saino.twomanga.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.saino.twomanga.data.ComicEntity
import com.saino.twomanga.data.WatchedFolderEntity
import com.saino.twomanga.reader.engine.NaturalSort
import com.saino.twomanga.ui.theme.Accent200
import com.saino.twomanga.ui.theme.Accent300
import com.saino.twomanga.ui.theme.Accent400
import com.saino.twomanga.ui.theme.Accent500
import com.saino.twomanga.ui.theme.Accent600
import com.saino.twomanga.ui.theme.Accent700
import com.saino.twomanga.ui.theme.Accent800
import com.saino.twomanga.ui.theme.BgElevated
import com.saino.twomanga.ui.theme.BgSurface
import com.saino.twomanga.ui.theme.BorderMedium
import com.saino.twomanga.ui.theme.BorderStrong
import com.saino.twomanga.ui.theme.BorderSubtle
import com.saino.twomanga.ui.theme.DangerRed
import com.saino.twomanga.ui.theme.GlassBorderSoft
import com.saino.twomanga.ui.theme.SuccessBg
import com.saino.twomanga.ui.theme.SuccessBorder
import com.saino.twomanga.ui.theme.SuccessGreen
import com.saino.twomanga.ui.theme.TextMuted
import com.saino.twomanga.ui.theme.TextPrimary
import com.saino.twomanga.ui.theme.TextSecondary
import com.saino.twomanga.ui.theme.glassCard
import com.saino.twomanga.ui.theme.liquidGlass
import java.io.File

@Composable
fun ContinueReadingHero(
    comic: ComicEntity,
    onClick: () -> Unit
) {
    val pct = if (comic.pageCount > 0) {
        (((comic.currentPage + 1).toFloat() / comic.pageCount.toFloat()) * 100f).toInt().coerceIn(1, 100)
    } else 0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(RoundedCornerShape(24.dp), strong = true)
            .clickable(onClick = onClick)
            .testTag("continue_reading_card")
    ) {
        // Subtle diagonal purple ambient glow behind card content
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0x2EA855F7), Color.Transparent, Color(0x1F7C3AED))
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CoverPoster(
                coverPath = comic.coverPath,
                formatLabel = comic.comicFormat.label,
                progressFraction = if (comic.pageCount > 0) (comic.currentPage + 1).toFloat() / comic.pageCount else null,
                modifier = Modifier
                    .width(76.dp)
                    .aspectRatio(0.68f)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x33A855F7))
                            .border(1.dp, BorderMedium, CircleShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ادامه مطالعه",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Accent200
                        )
                    }
                    if (pct > 0) {
                        Text(
                            text = "${NaturalSort.toFaDigits(pct)}٪",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Accent300
                        )
                    }
                }

                Text(
                    text = comic.seriesTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = if (comic.chapterNumber > 0.0) {
                        "${NaturalSort.formatChapterFa(comic.chapterNumber)} · ${comic.fileName}"
                    } else comic.fileName,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (comic.pageCount > 0) {
                    Text(
                        text = "صفحه ${NaturalSort.toFaDigits(comic.currentPage + 1)} از ${NaturalSort.toFaDigits(comic.pageCount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Accent500, Accent800)))
                    .border(1.dp, Color(0x44FFFFFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "ادامه مطالعه",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun SeriesGridCard(
    group: SeriesGroup,
    onClick: () -> Unit
) {
    val allRead = group.chapters.isNotEmpty() && group.readCount == group.chapters.size
    val readProgress = if (group.chapters.isNotEmpty()) {
        group.readCount.toFloat() / group.chapters.size.toFloat()
    } else null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("series_card_${group.title}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.7f)
        ) {
            CoverPoster(
                coverPath = group.coverPath,
                formatLabel = group.formats.firstOrNull()?.label ?: "CBZ",
                progressFraction = if (readProgress != null && readProgress > 0f) readProgress else null,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xD607040D))
                    .border(1.dp, BorderMedium, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${NaturalSort.toFaDigits(group.chapters.size)} فصل",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Accent200
                )
            }

            if (allRead) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(SuccessBg)
                        .border(1.dp, SuccessBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.DoneAll, contentDescription = "مطالعه شده", tint = SuccessGreen, modifier = Modifier.size(14.dp))
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = group.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "خوانده شده: ${NaturalSort.toFaDigits(group.readCount)} از ${NaturalSort.toFaDigits(group.chapters.size)}",
                fontSize = 10.sp,
                color = TextMuted
            )
            LinearProgressIndicator(
                progress = { readProgress ?: 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape),
                color = Accent500,
                trackColor = Color(0x33FFFFFF)
            )
        }
    }
}

@Composable
fun SeriesListRow(
    group: SeriesGroup,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CoverPoster(
            coverPath = group.coverPath,
            formatLabel = group.formats.firstOrNull()?.label ?: "CBZ",
            progressFraction = if (group.chapters.isNotEmpty() && group.readCount > 0) {
                group.readCount.toFloat() / group.chapters.size
            } else null,
            modifier = Modifier
                .width(60.dp)
                .aspectRatio(0.68f)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = group.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${NaturalSort.toFaDigits(group.chapters.size)} فایل · خوانده شده: ${NaturalSort.toFaDigits(group.readCount)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            LinearProgressIndicator(
                progress = {
                    if (group.chapters.isEmpty()) 0f else group.readCount.toFloat() / group.chapters.size
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape),
                color = Accent500,
                trackColor = Color(0x33FFFFFF)
            )
        }
        Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = TextMuted)
    }
}

@Composable
fun FolderBrowserView(
    folderGroups: List<FolderGroup>,
    watchedFolders: List<WatchedFolderEntity>,
    isGridView: Boolean,
    onOpenFolder: (FolderGroup) -> Unit,
    onAddFolder: () -> Unit,
    onRescan: () -> Unit,
    onRemoveWatchedFolder: (WatchedFolderEntity) -> Unit
) {
    if (folderGroups.isEmpty() && watchedFolders.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .liquidGlass(RoundedCornerShape(26.dp), strong = true)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.Folder, contentDescription = null, tint = Accent300, modifier = Modifier.size(40.dp))
                Text("هنوز پوشه‌ای اضافه نشده", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    "پوشهٔ اصلی کمیک‌ها یا دانلودها را انتخاب کن تا همهٔ زیرپوشه‌ها و فایل‌ها به‌صورت پوشه‌بندی نمایش داده شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                LibraryGlassButton(
                    text = "افزودن پوشه",
                    icon = Icons.Rounded.CreateNewFolder,
                    primary = true,
                    onClick = onAddFolder,
                    testTag = "folders_empty_add"
                )
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (folderGroups.isNotEmpty()) {
            item {
                Text(
                    text = "پوشه‌های شناسایی‌شده (${NaturalSort.toFaDigits(folderGroups.size)})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            if (isGridView) {
                val pairs = folderGroups.chunked(2)
                items(pairs) { rowFolders ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowFolders.forEach { folder ->
                            FolderGridCard(
                                folder = folder,
                                onClick = { onOpenFolder(folder) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowFolders.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(folderGroups, key = { it.key }) { folder ->
                    FolderListRow(folder = folder, onClick = { onOpenFolder(folder) })
                }
            }
        }

        if (watchedFolders.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "مسیرهای متصل‌شده",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            items(watchedFolders, key = { it.treeUri }) { root ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassCard(RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Folder, contentDescription = null, tint = Accent300, modifier = Modifier.size(20.dp))
                    Text(
                        text = root.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(onClick = onRescan) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "اسکن مجدد", tint = TextSecondary)
                    }
                    IconButton(onClick = { onRemoveWatchedFolder(root) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف پوشه", tint = DangerRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderGridCard(
    folder: FolderGroup,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .glassCard(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("folder_card_${folder.displayName}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.15f)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Color(0x33A855F7), BgElevated)))
                .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
        ) {
            if (!folder.coverPath.isNullOrEmpty() && File(folder.coverPath).exists()) {
                AsyncImage(
                    model = File(folder.coverPath),
                    contentDescription = folder.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Brush.verticalGradient(listOf(Color(0x4407040D), Color(0xCC07040D))))
                )
            }

            Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = null,
                tint = Accent200,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(28.dp)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xD907040D))
                    .border(1.dp, BorderMedium, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${NaturalSort.toFaDigits(folder.comics.size)} فایل",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Accent200
                )
            }
        }

        Text(
            text = folder.displayName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = folder.formats.joinToString(" · ") { it.label },
            fontSize = 10.sp,
            color = TextMuted
        )
    }
}

@Composable
private fun FolderListRow(
    folder: FolderGroup,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("folder_row_${folder.displayName}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0x2EA855F7))
                .border(1.dp, BorderMedium, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Folder, contentDescription = null, tint = Accent200)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = folder.displayName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${NaturalSort.toFaDigits(folder.comics.size)} فایل · خوانده نشده: ${NaturalSort.toFaDigits(folder.unreadCount)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
        Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = TextMuted)
    }
}

@Composable
fun HistoryListView(
    historyComics: List<ComicEntity>,
    onOpenComic: (ComicEntity) -> Unit,
    onRemoveHistoryItem: (ComicEntity) -> Unit,
    onClearAllHistory: () -> Unit
) {
    if (historyComics.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .liquidGlass(RoundedCornerShape(24.dp), strong = true)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = Accent300, modifier = Modifier.size(38.dp))
                Text("تاریخچه مطالعه خالی است", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    "فایل‌هایی که باز و مطالعه کنید به‌طور خودکار در اینجا ثبت می‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${NaturalSort.toFaDigits(historyComics.size)} مورد در تاریخچه",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted
                )
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onClearAllHistory)
                        .padding(horizontal = 10.dp)
                        .testTag("history_clear_all"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                    Text("پاک کردن همه", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DangerRed)
                }
            }
        }

        items(historyComics, key = { "hist_${it.uriString}" }) { comic ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard(RoundedCornerShape(18.dp))
                    .clickable { onOpenComic(comic) }
                    .padding(10.dp)
                    .testTag("history_item_${comic.fileName}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CoverPoster(
                    coverPath = comic.coverPath,
                    formatLabel = comic.comicFormat.label,
                    progressFraction = if (comic.pageCount > 0) (comic.currentPage + 1).toFloat() / comic.pageCount else null,
                    modifier = Modifier
                        .width(56.dp)
                        .aspectRatio(0.68f)
                )

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = comic.seriesTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (comic.chapterNumber > 0.0) {
                            "${NaturalSort.formatChapterFa(comic.chapterNumber)} · ${comic.fileName}"
                        } else comic.fileName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatRelativeTimeFa(comic.lastReadAt),
                            fontSize = 10.sp,
                            color = Accent300,
                            fontWeight = FontWeight.Bold
                        )
                        if (comic.pageCount > 0) {
                            Text(
                                text = "صفحه ${NaturalSort.toFaDigits(comic.currentPage + 1)} از ${NaturalSort.toFaDigits(comic.pageCount)}",
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                IconButton(onClick = { onRemoveHistoryItem(comic) }) {
                    Icon(Icons.Rounded.Close, contentDescription = "حذف از تاریخچه", tint = TextMuted)
                }
            }
        }
    }
}

@Composable
fun ComicGridCard(
    comic: ComicEntity,
    onClick: () -> Unit,
    onToggleRead: () -> Unit,
    onRemove: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("comic_card_${comic.fileName}"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
        ) {
            CoverPoster(
                coverPath = comic.coverPath,
                formatLabel = comic.comicFormat.label,
                progressFraction = if (comic.pageCount > 0) (comic.currentPage + 1).toFloat() / comic.pageCount else null,
                modifier = Modifier.fillMaxSize()
            )

            if (comic.isRead) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(SuccessBg)
                        .border(1.dp, SuccessBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = "مطالعه شده", tint = SuccessGreen, modifier = Modifier.size(14.dp))
                }
            }

            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        Icons.Rounded.MoreVert,
                        contentDescription = "گزینه‌ها",
                        tint = Color.White,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xA607040D))
                            .padding(4.dp)
                            .size(18.dp)
                    )
                }
                ComicItemMenu(
                    expanded = menuOpen,
                    isRead = comic.isRead,
                    onDismiss = { menuOpen = false },
                    onToggleRead = {
                        menuOpen = false
                        onToggleRead()
                    },
                    onRemove = {
                        menuOpen = false
                        onRemove()
                    }
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 3.dp)) {
            Text(
                text = NaturalSort.formatChapterFa(comic.chapterNumber).takeIf { comic.chapterNumber > 0.0 } ?: comic.seriesTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = comic.fileName,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ComicListRow(
    comic: ComicEntity,
    onClick: () -> Unit,
    onToggleRead: () -> Unit,
    onRemove: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CoverPoster(
            coverPath = comic.coverPath,
            formatLabel = comic.comicFormat.label,
            progressFraction = if (comic.pageCount > 0) (comic.currentPage + 1).toFloat() / comic.pageCount else null,
            modifier = Modifier
                .width(58.dp)
                .aspectRatio(0.68f)
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (comic.chapterNumber > 0.0) {
                        "${comic.seriesTitle} · ${NaturalSort.formatChapterFa(comic.chapterNumber)}"
                    } else comic.seriesTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (comic.isRead) {
                    Icon(Icons.Rounded.Check, contentDescription = "مطالعه شده", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                }
            }
            Text(
                text = comic.fileName,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (comic.pageCount > 0) {
                Text(
                    text = "صفحه ${NaturalSort.toFaDigits(comic.currentPage + 1)} از ${NaturalSort.toFaDigits(comic.pageCount)}",
                    fontSize = 10.sp,
                    color = Accent300
                )
            }
        }

        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "گزینه‌ها", tint = TextSecondary)
            }
            ComicItemMenu(
                expanded = menuOpen,
                isRead = comic.isRead,
                onDismiss = { menuOpen = false },
                onToggleRead = {
                    menuOpen = false
                    onToggleRead()
                },
                onRemove = {
                    menuOpen = false
                    onRemove()
                }
            )
        }
    }
}

@Composable
private fun ComicItemMenu(
    expanded: Boolean,
    isRead: Boolean,
    onDismiss: () -> Unit,
    onToggleRead: () -> Unit,
    onRemove: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = BgElevated
    ) {
        DropdownMenuItem(
            text = { Text(if (isRead) "علامت به‌عنوان نخوانده" else "علامت به‌عنوان خوانده‌شده", color = TextPrimary) },
            onClick = onToggleRead
        )
        DropdownMenuItem(
            text = { Text("حذف از کتابخانه", color = DangerRed) },
            onClick = onRemove
        )
    }
}

@Composable
fun CoverPoster(
    coverPath: String?,
    formatLabel: String,
    progressFraction: Float?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(BgElevated, BgSurface)))
            .border(1.dp, GlassBorderSoft, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (!coverPath.isNullOrEmpty() && File(coverPath).exists()) {
            AsyncImage(
                model = File(coverPath),
                contentDescription = "جلد اثر",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = null,
                tint = Accent400.copy(alpha = 0.6f),
                modifier = Modifier.size(30.dp)
            )
        }

        // Bottom scrim so format & progress always stand out over light manga pages
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(38.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC07040D))))
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(horizontal = 7.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color(0xD907040D))
                .border(1.dp, BorderMedium, RoundedCornerShape(7.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = formatLabel,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Accent300
            )
        }

        if (progressFraction != null) {
            LinearProgressIndicator(
                progress = { progressFraction.coerceIn(0f, 1f) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(4.dp),
                color = Accent500,
                trackColor = Color(0x33FFFFFF)
            )
        }
    }
}

@Composable
fun LibraryGlassButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    primary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val bg = if (primary) {
        Brush.linearGradient(listOf(Accent600, Accent700))
    } else {
        Brush.linearGradient(listOf(Color(0x26FFFFFF), Color(0x14A855F7)))
    }
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, if (primary) Color(0x33FFFFFF) else BorderMedium, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
fun TwoMangaPromoBanner(
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val openSite = {
        runCatching { uriHandler.openUri("https://twomanga.top") }
        Unit
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xE634135E), Color(0xEC160829), Color(0xE628104B))
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(listOf(Accent400.copy(alpha = 0.65f), BorderMedium, Accent500.copy(alpha = 0.45f))),
                RoundedCornerShape(22.dp)
            )
            .clickable(onClick = openSite)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("twomanga_promo_banner")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Brush.linearGradient(listOf(Accent500, Accent800)))
                    .border(1.dp, Color(0x4DFFFFFF), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = "Twomanga.top",
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x3DA855F7))
                            .border(1.dp, BorderStrong, CircleShape)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "خواندن آنلاین · تبلیغ",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Accent200
                        )
                    }
                    Text(
                        text = "Twomanga.top",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Accent300
                    )
                }

                Text(
                    text = "جدیدترین مانگا و مانهوا را آنلاین در TwoManga بخوانید",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Accent600, Accent700)))
                    .border(1.dp, Color(0x44FFFFFF), CircleShape)
                    .clickable(onClick = openSite)
                    .padding(horizontal = 12.dp)
                    .testTag("twomanga_promo_cta"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "باز کردن",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "ورود به سایت Twomanga.top",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyLibraryState(
    onAddFolder: () -> Unit,
    onOpenFile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .liquidGlass(RoundedCornerShape(28.dp), strong = true)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0x38A855F7), Color.Transparent)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(Accent500.copy(alpha = 0.45f), Color(0xFF24103F))))
                        .border(1.dp, BorderStrong, RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = Accent200,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Text(
                    text = "به TwoReader خوش آمدید",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "پوشهٔ دانلودها یا کمیک‌ها را انتخاب کن تا تمام سری‌ها، زیرپوشه‌ها و تاریخچه مطالعه به‌صورت خودکار و منظم دسته‌بندی شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("ZIP", "CBZ", "CBR", "PDF").forEach { fmt ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x28A855F7))
                                .border(1.dp, BorderMedium, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = fmt,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Accent200
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LibraryGlassButton(
                        text = "انتخاب پوشه",
                        icon = Icons.Rounded.CreateNewFolder,
                        primary = true,
                        onClick = onAddFolder,
                        modifier = Modifier.weight(1f),
                        testTag = "empty_add_folder_button"
                    )
                    LibraryGlassButton(
                        text = "باز کردن فایل",
                        icon = Icons.Rounded.FileOpen,
                        primary = false,
                        onClick = onOpenFile,
                        modifier = Modifier.weight(1f),
                        testTag = "empty_open_file_button"
                    )
                }
            }
        }

        TwoMangaPromoBanner(
            modifier = Modifier.widthIn(max = 540.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WelcomeFeatureChip(
                icon = Icons.Rounded.ViewCarousel,
                title = "کتابی و وب‌تون",
                subtitle = "اسکرول روان و ورق‌زدن",
                modifier = Modifier.weight(1f)
            )
            WelcomeFeatureChip(
                icon = Icons.Rounded.Palette,
                title = "۹ فیلتر رنگی",
                subtitle = "خواندن راحت در شب",
                modifier = Modifier.weight(1f)
            )
            WelcomeFeatureChip(
                icon = Icons.Rounded.AutoAwesome,
                title = "تقویت خطوط",
                subtitle = "شفاف‌سازی هوشمند صفحه",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun WelcomeFeatureChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .glassCard(RoundedCornerShape(18.dp))
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Accent300, modifier = Modifier.size(20.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            fontSize = 9.5.sp,
            color = TextMuted,
            maxLines = 2,
            lineHeight = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

private fun formatRelativeTimeFa(timestampMs: Long): String {
    val diff = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val mins = diff / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 1 -> "همین الان"
        mins < 60 -> "${NaturalSort.toFaDigits(mins)} دقیقه پیش"
        hours < 24 -> "${NaturalSort.toFaDigits(hours)} ساعت پیش"
        days == 1L -> "دیروز"
        else -> "${NaturalSort.toFaDigits(days)} روز پیش"
    }
}
