package com.saino.twomanga.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saino.twomanga.data.ReminderMode
import com.saino.twomanga.reader.engine.NaturalSort
import com.saino.twomanga.ui.theme.Accent200
import com.saino.twomanga.ui.theme.Accent300
import com.saino.twomanga.ui.theme.Accent400
import com.saino.twomanga.ui.theme.Accent600
import com.saino.twomanga.ui.theme.Accent700
import com.saino.twomanga.ui.theme.BorderMedium
import com.saino.twomanga.ui.theme.BorderStrong
import com.saino.twomanga.ui.theme.TextMuted
import com.saino.twomanga.ui.theme.TextPrimary
import com.saino.twomanga.ui.theme.TextSecondary
import com.saino.twomanga.ui.theme.WarningAmber
import com.saino.twomanga.ui.theme.WarningBg
import com.saino.twomanga.ui.theme.WarningBorder
import com.saino.twomanga.ui.theme.liquidGlass
import kotlin.math.roundToInt

@Composable
fun ReaderTopHeader(
    visible: Boolean,
    titleFa: String,
    chapterBadge: String,
    subtitle: String,
    isBookMode: Boolean,
    onBack: () -> Unit,
    onToggleMode: () -> Unit,
    onToggleLock: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxWidth()
                    .liquidGlass(CircleShape, strong = true)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = TextSecondary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = titleFa,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(Color(0x2EA855F7), Color(0x1A7C3AED)))
                                    )
                                    .border(1.dp, BorderMedium, CircleShape)
                                    .padding(horizontal = 8.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = chapterBadge,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Accent200,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = subtitle,
                                fontSize = 10.sp,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    HeaderIconBtn(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = "حالت کتابی",
                        active = isBookMode,
                        onClick = onToggleMode,
                        testTag = "reader_mode_toggle"
                    )
                    HeaderIconBtn(
                        icon = Icons.Rounded.Lock,
                        contentDescription = "قفل رابط کاربری",
                        active = false,
                        onClick = onToggleLock,
                        testTag = "reader_lock_button"
                    )
                    HeaderIconBtn(
                        icon = Icons.Rounded.Settings,
                        contentDescription = "تنظیمات ریدر",
                        active = false,
                        onClick = onOpenSettings,
                        testTag = "reader_settings_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    if (active) Brush.linearGradient(listOf(Color(0x57A855F7), Color(0x337C3AED)))
                    else Brush.linearGradient(listOf(Color(0x11FFFFFF), Color(0x09FFFFFF)))
                )
                .border(1.dp, if (active) BorderStrong else Color(0x1AFFFFFF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) Accent200 else TextSecondary,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
fun ReaderBottomDock(
    visible: Boolean,
    currentPage: Int,
    totalPages: Int,
    hasNextChapter: Boolean,
    hasPrevChapter: Boolean,
    isAutoScrolling: Boolean,
    isFullscreen: Boolean,
    isBookMode: Boolean,
    reminderEnabled: Boolean,
    reminderMode: ReminderMode,
    reminderRemainingMs: Long,
    reminderDue: Boolean,
    reminderPaused: Boolean,
    onScrubPage: (Int) -> Unit,
    onNextChapter: () -> Unit,
    onPrevChapter: () -> Unit,
    onToggleAutoScroll: () -> Unit,
    onOpenChapters: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onScrollToTop: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { it },
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            val pct = if (totalPages > 0) {
                (((currentPage + 1).toFloat() / totalPages.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
            } else 0

            Column(
                modifier = Modifier
                    .widthIn(max = 544.dp)
                    .fillMaxWidth()
                    .liquidGlass(RoundedCornerShape(22.dp), strong = true)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // Single compact row: page counter + scrubber + percentage/reminder pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (totalPages > 0) {
                            "${NaturalSort.toFaDigits((currentPage + 1).toString().padStart(2, '0'))}/${NaturalSort.toFaDigits(totalPages.toString().padStart(2, '0'))}"
                        } else "--/--",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Accent200
                    )

                    ReaderScrubber(
                        currentPage = currentPage,
                        totalPages = totalPages,
                        isBookMode = isBookMode,
                        onScrubPage = onScrubPage,
                        modifier = Modifier.weight(1f)
                    )

                    if (reminderEnabled) {
                        ReminderLiveBadge(
                            mode = reminderMode,
                            remainingMs = reminderRemainingMs,
                            due = reminderDue,
                            paused = reminderPaused
                        )
                    } else {
                        Text(
                            text = "${NaturalSort.toFaDigits(pct)}٪",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted
                        )
                    }
                }

                // Compact dock controls row (48.dp touch targets preserved on IconButton)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNextChapter,
                        enabled = hasNextChapter,
                        modifier = Modifier.testTag("dock_next_chapter")
                    ) {
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = "چپتر بعد",
                            tint = if (hasNextChapter) TextSecondary else TextMuted.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DockDivider()

                    IconButton(
                        onClick = onToggleAutoScroll,
                        modifier = Modifier.testTag("dock_auto_scroll")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isAutoScrolling) Brush.linearGradient(listOf(Color(0x4DA855F7), Color(0x337C3AED)))
                                    else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .border(
                                    1.dp,
                                    if (isAutoScrolling) BorderStrong else Color.Transparent,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAutoScrolling) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isAutoScrolling) "توقف اتواسکرول" else "اتواسکرول",
                                tint = if (isAutoScrolling) Accent200 else TextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenChapters,
                        modifier = Modifier.testTag("dock_chapters_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.List,
                            contentDescription = "فهرست چپترها",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleFullscreen,
                        modifier = Modifier.testTag("dock_fullscreen_button")
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            contentDescription = "تمام‌صفحه",
                            tint = if (isFullscreen) Accent300 else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onScrollToTop,
                        modifier = Modifier.testTag("dock_scroll_top_button")
                    ) {
                        Icon(
                            Icons.Rounded.VerticalAlignTop,
                            contentDescription = "ابتدای چپتر",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DockDivider()

                    IconButton(
                        onClick = onPrevChapter,
                        enabled = hasPrevChapter,
                        modifier = Modifier.testTag("dock_prev_chapter")
                    ) {
                        Icon(
                            Icons.Rounded.ChevronLeft,
                            contentDescription = "چپتر قبل",
                            tint = if (hasPrevChapter) TextSecondary else TextMuted.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(18.dp)
            .background(
                Brush.verticalGradient(listOf(Color.Transparent, BorderMedium, Color.Transparent))
            )
    )
}

@Composable
private fun ReminderLiveBadge(
    mode: ReminderMode,
    remainingMs: Long,
    due: Boolean,
    paused: Boolean
) {
    val bgColor = if (paused) WarningBg else Color(0x1FA855F7)
    val borderColor = if (paused) WarningBorder else Color(0x52A855F7)
    val textColor = if (paused) WarningAmber else Accent300

    val totalSec = ((remainingMs + 999L) / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    val formatted = if (due) "اکنون" else NaturalSort.toFaDigits(
        "${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}"
    )
    val label = if (mode == ReminderMode.CLOCK) "تایمر" else "استراحت"

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(Icons.Rounded.Timer, contentDescription = null, tint = textColor, modifier = Modifier.size(11.dp))
        Text(text = "$label $formatted", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
    }
}

@Composable
private fun ReaderScrubber(
    currentPage: Int,
    totalPages: Int,
    isBookMode: Boolean,
    onScrubPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var widthPx by remember { mutableIntStateOf(1) }
    var isDragging by remember { mutableStateOf(false) }
    var dragRatio by remember { mutableFloatStateOf(0f) }

    val displayRatio = if (isDragging) {
        dragRatio
    } else if (totalPages > 1) {
        (currentPage.toFloat() / (totalPages - 1).toFloat()).coerceIn(0f, 1f)
    } else if (totalPages == 1) 1f else 0f

    val previewIndex = if (totalPages > 1) {
        (displayRatio * (totalPages - 1)).roundToInt().coerceIn(0, totalPages - 1)
    } else 0

    fun commitPosition(xPx: Float) {
        val rawRatio = (xPx / widthPx.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        // RTL scroll mode moves right->left; Book mode uses LTR slider unless user drags
        val ratio = if (isBookMode) rawRatio else (1f - rawRatio)
        dragRatio = ratio
        if (totalPages > 1) {
            val target = (ratio * (totalPages - 1)).roundToInt().coerceIn(0, totalPages - 1)
            onScrubPage(target)
        }
    }

    Box(
        modifier = modifier
            .height(30.dp)
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
            .pointerInput(totalPages, isBookMode) {
                detectTapGestures { offset ->
                    commitPosition(offset.x)
                }
            }
            .pointerInput(totalPages, isBookMode) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        commitPosition(offset.x)
                    },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        commitPosition(change.position.x)
                    }
                )
            }
            .testTag("reader_scrubber"),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
        ) {
            val trackH = 4.dp.toPx()
            val cy = size.height / 2f
            val thumbR = if (isDragging) 9.5.dp.toPx() else 7.dp.toPx()

            drawRoundRect(
                color = Color(0x14FFFFFF),
                topLeft = Offset(0f, cy - trackH / 2f),
                size = Size(size.width, trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
            )

            val fillW = (size.width * displayRatio).coerceIn(0f, size.width)
            val fillStartX = if (isBookMode) 0f else (size.width - fillW)
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Accent400, Accent600)),
                topLeft = Offset(fillStartX, cy - trackH / 2f),
                size = Size(fillW, trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
            )

            val thumbX = if (isBookMode) fillW else (size.width - fillW)
            drawCircle(
                brush = Brush.linearGradient(listOf(Accent400, Accent700)),
                radius = thumbR,
                center = Offset(thumbX.coerceIn(thumbR, size.width - thumbR), cy)
            )
            drawCircle(
                color = Color(0xEBFFFFFF),
                radius = thumbR - 1.5.dp.toPx(),
                center = Offset(thumbX.coerceIn(thumbR, size.width - thumbR), cy),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
        }

        if (isDragging && totalPages > 0) {
            val tipX = if (isBookMode) {
                (widthPx * displayRatio).roundToInt()
            } else {
                (widthPx * (1f - displayRatio)).roundToInt()
            }
            val tipHalfPx = with(density) { 42.dp.roundToPx() }
            val clampedOffset = (tipX - tipHalfPx).coerceIn(0, maxOf(0, widthPx - tipHalfPx * 2))
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset { IntOffset(clampedOffset, with(density) { (-34).dp.roundToPx() }) }
                    .liquidGlass(CircleShape, strong = true)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "صفحه ${NaturalSort.toFaDigits(previewIndex + 1)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Accent200
                )
            }
        }
    }
}

@Composable
fun FloatingUnlockButton(
    visible: Boolean,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        IconButton(
            onClick = onUnlock,
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
                .size(48.dp)
                .liquidGlass(CircleShape, strong = true)
                .testTag("reader_unlock_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.LockOpen,
                contentDescription = "نمایش نوارها",
                tint = Accent200
            )
        }
    }
}
