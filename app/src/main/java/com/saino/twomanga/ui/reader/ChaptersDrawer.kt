package com.saino.twomanga.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saino.twomanga.data.ChapterOrder
import com.saino.twomanga.data.ComicEntity
import com.saino.twomanga.reader.engine.NaturalSort
import com.saino.twomanga.ui.theme.Accent200
import com.saino.twomanga.ui.theme.Accent300
import com.saino.twomanga.ui.theme.BorderMedium
import com.saino.twomanga.ui.theme.GlassBorderSoft
import com.saino.twomanga.ui.theme.SuccessBg
import com.saino.twomanga.ui.theme.SuccessBorder
import com.saino.twomanga.ui.theme.SuccessGreen
import com.saino.twomanga.ui.theme.TextDisabled
import com.saino.twomanga.ui.theme.TextMuted
import com.saino.twomanga.ui.theme.TextPrimary
import com.saino.twomanga.ui.theme.TextSecondary
import com.saino.twomanga.ui.theme.glassCard
import com.saino.twomanga.ui.theme.liquidGlass

@Composable
fun ChaptersDrawerOverlay(
    visible: Boolean,
    currentComic: ComicEntity?,
    chapters: List<ComicEntity>,
    order: ChapterOrder,
    onToggleOrder: () -> Unit,
    onSelectChapter: (ComicEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x9907040D))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally { -it } + fadeIn(),
        exit = slideOutHorizontally { -it } + fadeOut()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.CenterStart
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth(0.86f)
                    .fillMaxHeight()
                    .liquidGlass(RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp), strong = true)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "فهرست چپترها و فایل‌ها",
                        style = MaterialTheme.typography.titleMedium,
                        color = Accent200,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("chapters_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = TextSecondary)
                    }
                }

                // Search + Order toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        singleLine = true,
                        placeholder = { Text("جستجو بر اساس شماره یا نام...", fontSize = 12.sp, color = TextMuted) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Accent300) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Accent300,
                            unfocusedBorderColor = GlassBorderSoft,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = Color(0x40000000),
                            unfocusedContainerColor = Color(0x33000000)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = onToggleOrder,
                        modifier = Modifier
                            .size(48.dp)
                            .glassCard(RoundedCornerShape(14.dp), active = true)
                            .testTag("chapters_order_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = if (order == ChapterOrder.ASC) "ترتیب: قدیمی به جدید" else "ترتیب: جدید به قدیمی",
                            tint = Accent200
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val normalizedQuery = NaturalSort.toAsciiDigits(search.trim()).lowercase()
                val sorted = remember(chapters, order, normalizedQuery) {
                    val base = if (order == ChapterOrder.ASC) chapters else chapters.reversed()
                    if (normalizedQuery.isEmpty()) base
                    else base.filter {
                        it.fileName.lowercase().contains(normalizedQuery) ||
                            it.seriesTitle.lowercase().contains(normalizedQuery) ||
                            it.chapterNumber.toString().contains(normalizedQuery)
                    }
                }

                if (sorted.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("موردی پیدا نشد", color = TextMuted)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sorted, key = { it.uriString }) { item ->
                            val isActive = item.uriString == currentComic?.uriString
                            val sub = when {
                                isActive -> "در حال مطالعه"
                                item.isRead -> "مطالعه شده"
                                else -> "آماده · ${item.comicFormat.label}"
                            }
                            val titleMain = if (item.chapterNumber > 0.0) {
                                NaturalSort.formatChapterFa(item.chapterNumber)
                            } else {
                                item.fileName
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassCard(RoundedCornerShape(16.dp), active = isActive)
                                    .clickable { onSelectChapter(item) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("drawer_chapter_${item.fileName}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0x1FA855F7))
                                            .border(1.dp, BorderMedium, RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                item.isRead -> Icons.Rounded.DoneAll
                                                isActive -> Icons.AutoMirrored.Rounded.MenuBook
                                                else -> Icons.Rounded.Image
                                            },
                                            contentDescription = null,
                                            tint = if (item.isRead) SuccessGreen else Accent200,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = titleMain,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = sub,
                                            fontSize = 10.5.sp,
                                            color = TextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (item.isRead) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(SuccessBg)
                                            .border(1.dp, SuccessBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = "مطالعه شده", tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                    }
                                } else {
                                    Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = TextDisabled)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
