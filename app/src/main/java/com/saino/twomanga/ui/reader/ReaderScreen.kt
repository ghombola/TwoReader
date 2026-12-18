package com.saino.twomanga.ui.reader

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saino.twomanga.data.GapColorMode
import com.saino.twomanga.reader.engine.ColorFilterUtil
import com.saino.twomanga.reader.engine.NaturalSort
import com.saino.twomanga.ui.theme.Accent200
import com.saino.twomanga.ui.theme.Accent300
import com.saino.twomanga.ui.theme.Accent500
import com.saino.twomanga.ui.theme.Accent600
import com.saino.twomanga.ui.theme.AuroraBackground
import com.saino.twomanga.ui.theme.BgSurface
import com.saino.twomanga.ui.theme.BorderMedium
import com.saino.twomanga.ui.theme.BorderStrong
import com.saino.twomanga.ui.theme.BorderSubtle
import com.saino.twomanga.ui.theme.DangerBg
import com.saino.twomanga.ui.theme.DangerBorder
import com.saino.twomanga.ui.theme.DangerRed
import com.saino.twomanga.ui.theme.TextMuted
import com.saino.twomanga.ui.theme.TextPrimary
import com.saino.twomanga.ui.theme.TextSecondary
import com.saino.twomanga.ui.theme.liquidGlass
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max

@Composable
fun ReaderScreen(
    viewModel: ReaderViewModel,
    onExitToLibrary: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.settings
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Lifecycle foreground/background tracking for Study Reminder & saving progress
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.setAppForeground(true)
                Lifecycle.Event.ON_PAUSE -> viewModel.setAppForeground(false)
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.flushProgressNow()
        }
    }

    // Keep screen awake flag
    DisposableEffect(settings.keepAwake) {
        val activity = context as? Activity
        if (settings.keepAwake) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Fullscreen system bars control
    DisposableEffect(state.isFullscreen) {
        val window = (context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        if (controller != null) {
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (state.isFullscreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // System back handling
    BackHandler {
        when {
            state.reminderDue -> viewModel.continueReminderWithSameDuration()
            state.zoomPageIndex != null -> viewModel.closeZoom()
            state.showSettings -> viewModel.toggleSettings(false)
            state.showChaptersDrawer -> viewModel.toggleChaptersDrawer(false)
            else -> {
                viewModel.flushProgressNow()
                onExitToLibrary()
            }
        }
    }

    val colorFilter: ColorFilter? = remember(
        settings.colorPreset,
        settings.brightness,
        settings.contrast,
        settings.saturation,
        settings.warmth,
        settings.invert
    ) {
        ColorFilterUtil.buildReaderColorFilter(
            preset = settings.colorPreset,
            brightnessPercent = settings.brightness,
            contrastPercent = settings.contrast,
            saturationPercent = settings.saturation,
            warmthPercent = settings.warmth,
            invert = settings.invert
        )
    }

    val listState = rememberLazyListState()
    val totalPagerCount = max(1, state.pageCount + 1)
    val pagerState = rememberPagerState(
        initialPage = state.currentPage.coerceIn(0, totalPagerCount - 1),
        pageCount = { max(1, state.pageCount + 1) }
    )

    // Restore initial page when chapter loads
    LaunchedEffect(state.restorePageRequest, settings.readerModeBook) {
        val target = state.restorePageRequest ?: return@LaunchedEffect
        if (state.pageCount > 0) {
            val clamped = target.coerceIn(0, state.pageCount - 1)
            if (settings.readerModeBook) {
                pagerState.scrollToPage(clamped)
            } else {
                listState.scrollToItem(clamped)
            }
            viewModel.consumeRestorePageRequest()
        }
    }

    // Jump to page from scrubber or scroll-to-top
    LaunchedEffect(state.jumpPageRequest) {
        val req = state.jumpPageRequest ?: return@LaunchedEffect
        val target = req.first.coerceIn(0, max(0, state.pageCount - 1))
        if (settings.readerModeBook) {
            pagerState.scrollToPage(target)
        } else {
            listState.scrollToItem(target)
        }
        viewModel.consumeJumpPageRequest()
    }

    // Auto-scroll coroutine in Scroll Mode
    LaunchedEffect(
        state.isAutoScrolling,
        settings.readerModeBook,
        settings.autoScrollSpeed,
        state.showSettings,
        state.showChaptersDrawer,
        state.zoomPageIndex,
        state.reminderDue
    ) {
        if (!state.isAutoScrolling || settings.readerModeBook) return@LaunchedEffect
        if (state.showSettings || state.showChaptersDrawer || state.zoomPageIndex != null || state.reminderDue) return@LaunchedEffect

        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos
                val px = settings.autoScrollSpeed * 115f * dt
                if (px > 0f) {
                    val consumed = listState.dispatchRawDelta(px)
                    if (consumed < px * 0.2f && !listState.canScrollForward) {
                        viewModel.stopAutoScroll()
                    }
                }
            }
        }
    }

    // Auto-flip coroutine in Book Mode
    LaunchedEffect(
        state.isAutoScrolling,
        settings.readerModeBook,
        settings.autoScrollSpeed,
        state.showSettings,
        state.showChaptersDrawer,
        state.zoomPageIndex,
        state.reminderDue
    ) {
        if (!state.isAutoScrolling || !settings.readerModeBook) return@LaunchedEffect
        if (state.showSettings || state.showChaptersDrawer || state.zoomPageIndex != null || state.reminderDue) return@LaunchedEffect

        val intervalMs = max(1600L, (12000f / settings.autoScrollSpeed.coerceAtLeast(0.25f)).toLong())
        while (isActive) {
            delay(intervalMs)
            val next = pagerState.currentPage + 1
            if (next < state.pageCount + 1) {
                if (settings.smoothPaging && !settings.reduceMotion) {
                    pagerState.animateScrollToPage(next)
                } else {
                    pagerState.scrollToPage(next)
                }
            } else {
                viewModel.stopAutoScroll()
                break
            }
        }
    }

    // Track scroll page changes & auto-hide UI
    LaunchedEffect(listState, settings.readerModeBook, state.pageCount, settings.autoHideUI) {
        if (settings.readerModeBook || state.pageCount <= 0) return@LaunchedEffect
        var prevIndex = listState.firstVisibleItemIndex
        var prevOffset = listState.firstVisibleItemScrollOffset
        snapshotFlow {
            Triple(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset,
                listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            )
        }.collect { (firstIdx, firstOffset, lastVisible) ->
            val currentIdx = firstIdx.coerceIn(0, state.pageCount - 1)
            val reachedEnd = lastVisible >= state.pageCount
            viewModel.onPageChanged(currentIdx, reachedChapterEnd = reachedEnd)

            if (settings.autoHideUI && !state.isAutoScrolling && !state.uiLocked) {
                val delta = (firstIdx - prevIndex) * 400 + (firstOffset - prevOffset)
                if (abs(delta) > 36) {
                    val show = delta < 0 || (firstIdx == 0 && firstOffset < 100)
                    viewModel.setUiVisibility(show)
                    prevIndex = firstIdx
                    prevOffset = firstOffset
                }
            }
        }
    }

    // Track book mode page changes
    LaunchedEffect(pagerState, settings.readerModeBook, state.pageCount) {
        if (!settings.readerModeBook || state.pageCount <= 0) return@LaunchedEffect
        snapshotFlow { pagerState.currentPage }.collect { page ->
            val clamped = page.coerceIn(0, state.pageCount - 1)
            val reachedEnd = page >= state.pageCount
            viewModel.onPageChanged(clamped, reachedChapterEnd = reachedEnd)
        }
    }

    val failedCount by remember(state.pageStates) {
        derivedStateOf { state.pageStates.values.count { it is PageLoadState.Error } }
    }

    AuroraBackground(
        modifier = Modifier.fillMaxSize(),
        animate = !settings.reduceMotion && state.uiVisible
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (state.pageCount > 0) {
                if (settings.readerModeBook) {
                    BookPagerContent(
                        state = state,
                        pagerState = pagerState,
                        colorFilter = colorFilter,
                        onRequestPage = { viewModel.requestPageLoad(it) },
                        onRetryPage = { viewModel.retryPage(it) },
                        onDoubleTapPage = { idx ->
                            if (settings.doubleTapZoom) viewModel.openZoom(idx)
                        },
                        onTapCenter = { viewModel.toggleUiVisibility() },
                        onFlipBy = { delta ->
                            viewModel.stopAutoScroll()
                            val target = (pagerState.currentPage + delta).coerceIn(0, state.pageCount)
                            coroutineScope.launch {
                                if (settings.smoothPaging && !settings.reduceMotion) {
                                    pagerState.animateScrollToPage(target)
                                } else {
                                    pagerState.scrollToPage(target)
                                }
                            }
                        },
                        onGoNextChapter = { viewModel.goNextChapter() }
                    )
                } else {
                    VerticalScrollContent(
                        state = state,
                        listState = listState,
                        colorFilter = colorFilter,
                        onRequestPage = { viewModel.requestPageLoad(it) },
                        onRetryPage = { viewModel.retryPage(it) },
                        onDoubleTapPage = { idx ->
                            if (settings.doubleTapZoom) viewModel.openZoom(idx)
                        },
                        onTapZone = { normY ->
                            if (state.isAutoScrolling) {
                                viewModel.stopAutoScroll()
                                viewModel.toggleUiVisibility()
                            } else if (settings.tapScroll && (normY < 0.28f || normY > 0.72f)) {
                                val dist = view.height * 0.85f * if (normY < 0.5f) -1f else 1f
                                coroutineScope.launch {
                                    if (settings.reduceMotion) listState.scrollBy(dist)
                                    else listState.animateScrollBy(dist)
                                }
                            } else {
                                viewModel.toggleUiVisibility()
                            }
                        },
                        onGoNextChapter = { viewModel.goNextChapter() }
                    )
                }
            }

            // Failed pages floating chip
            if (failedCount > 0 && !state.bootVisible) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = if (state.uiVisible) 150.dp else 24.dp)
                        .liquidGlass(CircleShape, strong = true)
                        .border(1.dp, DangerBorder, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${NaturalSort.toFaDigits(failedCount)} صفحه بارگذاری نشد",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Button(
                        onClick = { viewModel.retryAllFailed() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x47A855F7)),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("بارگذاری مجدد همه", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    }
                }
            }

            // Top Glass Pill Header
            val currentComic = state.currentComic
            ReaderTopHeader(
                visible = state.uiVisible && !state.uiLocked && !state.bootVisible,
                titleFa = currentComic?.seriesTitle ?: "TwoReader",
                chapterBadge = currentComic?.let { ReaderViewModel.formatComicDisplayTitle(it) } ?: "",
                subtitle = currentComic?.let { "${it.comicFormat.label} · ${it.fileName}" } ?: "",
                isBookMode = settings.readerModeBook,
                onBack = {
                    viewModel.flushProgressNow()
                    onExitToLibrary()
                },
                onToggleMode = { viewModel.toggleReaderMode() },
                onToggleLock = { viewModel.toggleUiLock() },
                onOpenSettings = { viewModel.toggleSettings(true) },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Bottom Glass Dock
            ReaderBottomDock(
                visible = state.uiVisible && !state.uiLocked && !state.bootVisible,
                currentPage = state.currentPage,
                totalPages = state.pageCount,
                hasNextChapter = state.nextChapter != null,
                hasPrevChapter = state.prevChapter != null,
                isAutoScrolling = state.isAutoScrolling,
                isFullscreen = state.isFullscreen,
                isBookMode = settings.readerModeBook,
                reminderEnabled = settings.breakReminder,
                reminderMode = settings.reminderMode,
                reminderRemainingMs = state.reminderRemainingMs,
                reminderDue = state.reminderDue,
                reminderPaused = state.reminderPaused,
                onScrubPage = { idx ->
                    viewModel.stopAutoScroll()
                    viewModel.jumpToPage(idx)
                },
                onNextChapter = { viewModel.goNextChapter() },
                onPrevChapter = { viewModel.goPrevChapter() },
                onToggleAutoScroll = { viewModel.toggleAutoScroll() },
                onOpenChapters = { viewModel.toggleChaptersDrawer(true) },
                onToggleFullscreen = { viewModel.toggleFullscreen() },
                onScrollToTop = {
                    viewModel.stopAutoScroll()
                    viewModel.jumpToPage(0)
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Floating Unlock Button when UI locked
            FloatingUnlockButton(
                visible = state.uiLocked && !state.bootVisible,
                onUnlock = { viewModel.toggleUiLock() },
                modifier = Modifier.align(Alignment.TopStart)
            )

            // Floating Next Chapter Card
            NextChapterFloatingCard(
                visible = state.nextCountdownVisible && !state.bootVisible,
                nextChapter = state.nextChapter,
                autoNextEnabled = settings.autoNext,
                secondsRemaining = state.nextCountdownSecondsRemaining,
                progress = state.nextCountdownProgress,
                onGoNow = { viewModel.goNextChapter() },
                onCancel = { viewModel.dismissNextChapterPrompt() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 148.dp)
            )

            // Toasts
            ReaderCenterToasts(
                chapterToastText = state.chapterToastText,
                indicatorToastText = state.toastText
            )

            // Chapters Drawer
            ChaptersDrawerOverlay(
                visible = state.showChaptersDrawer,
                currentComic = state.currentComic,
                chapters = state.chapters,
                order = settings.chapterOrder,
                onToggleOrder = { viewModel.toggleChapterOrder() },
                onSelectChapter = { viewModel.selectChapter(it) },
                onDismiss = { viewModel.toggleChaptersDrawer(false) }
            )

            // Settings Overlay
            if (state.showSettings) {
                SettingsOverlay(
                    state = state,
                    onDismiss = { viewModel.toggleSettings(false) },
                    onToggleReaderMode = { viewModel.toggleReaderMode() },
                    onApplyPreset = { viewModel.applyExperiencePreset(it) },
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onResetAll = { viewModel.resetAllSettings() }
                )
            }

            // Zoom Overlay
            if (state.zoomPageIndex != null) {
                ZoomOverlay(
                    bitmap = state.zoomBitmap,
                    loading = state.zoomLoading,
                    colorFilter = colorFilter,
                    onClose = { viewModel.closeZoom() }
                )
            }

            // Study Reminder / Personal Timer Alert
            if (state.reminderDue) {
                ReminderAlertDialog(
                    reminderMode = settings.reminderMode,
                    reminderLabel = settings.reminderLabel,
                    configuredMinutes = settings.reminderMinutes,
                    onContinueSame = { viewModel.continueReminderWithSameDuration() },
                    onApplyMinutes = { mins -> viewModel.applyNewReminderMinutes(mins) },
                    onDisable = { viewModel.disableReminder() },
                    onSaveAndExit = {
                        viewModel.disableReminder()
                        viewModel.flushProgressNow()
                        onExitToLibrary()
                    }
                )
            }

            // Boot Screen Overlay
            BootOverlay(
                visible = state.bootVisible,
                stage = state.bootStage,
                progress = state.bootProgress,
                error = state.bootError,
                onRetry = { viewModel.retryBoot() },
                onBack = onExitToLibrary
            )
        }
    }
}

@Composable
private fun VerticalScrollContent(
    state: ReaderUiState,
    listState: LazyListState,
    colorFilter: ColorFilter?,
    onRequestPage: (Int) -> Unit,
    onRetryPage: (Int) -> Unit,
    onDoubleTapPage: (Int) -> Unit,
    onTapZone: (Float) -> Unit,
    onGoNextChapter: () -> Unit
) {
    val s = state.settings
    val continuous = state.isWebtoonMode && s.gapPx == 0
    val gapFill = when {
        continuous -> Color.Transparent
        s.gapColor == GapColorMode.BLACK || (s.gapColor == GapColorMode.AUTO && s.invert) -> Color.Black
        else -> Color.White
    }
    val sidePad = if (continuous) 0.dp else 8.dp
    val gapHeight = if (continuous) 0.dp else s.gapPx.dp

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val viewportHeightPx = constraints.maxHeight.coerceAtLeast(1)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("reader_scroll_list"),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = if (continuous) 0.dp else 92.dp,
                bottom = 176.dp
            )
        ) {
            items(
                count = state.pageCount,
                key = { idx -> "${state.currentComic?.uriString ?: ""}_$idx" }
            ) { index ->
                LaunchedEffect(index) {
                    onRequestPage(index)
                }

                val pageState = state.pageStates[index] ?: PageLoadState.Idle
                val dim = state.pageDimensions[index]
                val aspect = dim?.aspectRatio?.coerceIn(0.12f, 4f) ?: 0.7f

                Column(
                    modifier = Modifier
                        .widthIn(max = s.widthPx.dp)
                        .fillMaxWidth()
                        .padding(horizontal = sidePad)
                        .background(if (pageState is PageLoadState.Ready) gapFill else BgSurface)
                ) {
                    if (index > 0 && gapHeight > 0.dp) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(gapHeight)
                                .background(gapFill)
                        )
                    }

                    ReaderPageSlot(
                        index = index,
                        pageState = pageState,
                        aspectRatio = aspect,
                        colorFilter = colorFilter,
                        contentScale = ContentScale.FillWidth,
                        doubleTapEnabled = s.doubleTapZoom,
                        onTap = { _, rootY ->
                            onTapZone(rootY / viewportHeightPx.toFloat())
                        },
                        onRetry = { onRetryPage(index) },
                        onDoubleTap = { onDoubleTapPage(index) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item(key = "chapter_end_card") {
                state.currentComic?.let { comic ->
                    ChapterEndCard(
                        currentComic = comic,
                        pageCount = state.pageCount,
                        nextChapter = state.nextChapter,
                        onGoNext = onGoNextChapter
                    )
                }
            }
        }
    }
}

@Composable
private fun BookPagerContent(
    state: ReaderUiState,
    pagerState: PagerState,
    colorFilter: ColorFilter?,
    onRequestPage: (Int) -> Unit,
    onRetryPage: (Int) -> Unit,
    onDoubleTapPage: (Int) -> Unit,
    onTapCenter: () -> Unit,
    onFlipBy: (Int) -> Unit,
    onGoNextChapter: () -> Unit
) {
    val s = state.settings
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val viewWidthPx = constraints.maxWidth.coerceAtLeast(1)

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("reader_book_pager"),
                beyondViewportPageCount = 1
            ) { page ->
                if (page >= state.pageCount) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            state.currentComic?.let { comic ->
                                ChapterEndCard(
                                    currentComic = comic,
                                    pageCount = state.pageCount,
                                    nextChapter = state.nextChapter,
                                    onGoNext = onGoNextChapter
                                )
                            }
                        }
                    }
                } else {
                    LaunchedEffect(page) {
                        onRequestPage(page)
                    }
                    val pageState = state.pageStates[page] ?: PageLoadState.Idle
                    val dim = state.pageDimensions[page]
                    val aspect = dim?.aspectRatio?.coerceIn(0.15f, 3.5f) ?: 0.7f
                    val fitFraction = (s.bookFitPercent / 100f).coerceIn(0.7f, 1f)

                    fun handleBookTap(rootX: Float) {
                        if (!s.tapPageTurn) {
                            onTapCenter()
                            return
                        }
                        val normX = rootX / viewWidthPx.toFloat()
                        val dir = if (s.tapSwap) -1 else 1
                        when {
                            normX < 1f / 3f -> onFlipBy(-dir)
                            normX > 2f / 3f -> onFlipBy(dir)
                            else -> onTapCenter()
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(s.tapPageTurn, s.tapSwap) {
                                detectTapGestures(onTap = { pos -> handleBookTap(pos.x) })
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(fitFraction),
                            contentAlignment = Alignment.Center
                        ) {
                            ReaderPageSlot(
                                index = page,
                                pageState = pageState,
                                aspectRatio = aspect,
                                colorFilter = colorFilter,
                                contentScale = ContentScale.Fit,
                                doubleTapEnabled = s.doubleTapZoom,
                                onTap = { rootX, _ -> handleBookTap(rootX) },
                                onRetry = { onRetryPage(page) },
                                onDoubleTap = { onDoubleTapPage(page) },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        if (s.showBadge && pageState is PageLoadState.Ready) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 14.dp)
                                    .liquidGlass(CircleShape, strong = true)
                                    .padding(horizontal = 12.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${page + 1}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Accent200
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderPageSlot(
    index: Int,
    pageState: PageLoadState,
    aspectRatio: Float,
    colorFilter: ColorFilter?,
    contentScale: ContentScale,
    doubleTapEnabled: Boolean,
    onTap: (Float, Float) -> Unit,
    onRetry: () -> Unit,
    onDoubleTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (pageState) {
        is PageLoadState.Ready -> {
            val fitModifier = if (contentScale == ContentScale.FillWidth) {
                modifier
                    .aspectRatio(pageState.width.toFloat() / pageState.height.coerceAtLeast(1).toFloat())
            } else {
                modifier
            }
            var rootTopLeft by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
            val currentOnTap by androidx.compose.runtime.rememberUpdatedState(onTap)
            val currentOnDoubleTap by androidx.compose.runtime.rememberUpdatedState(onDoubleTap)
            Image(
                bitmap = pageState.bitmap.asImageBitmap(),
                contentDescription = "صفحه ${NaturalSort.toFaDigits(index + 1)}",
                contentScale = contentScale,
                colorFilter = colorFilter,
                modifier = fitModifier
                    .onGloballyPositioned { coords ->
                        rootTopLeft = coords.localToRoot(androidx.compose.ui.geometry.Offset.Zero)
                    }
                    .pointerInput(index, doubleTapEnabled) {
                        detectTapGestures(
                            onDoubleTap = if (doubleTapEnabled) { { currentOnDoubleTap() } } else null,
                            onTap = { pos ->
                                currentOnTap(rootTopLeft.x + pos.x, rootTopLeft.y + pos.y)
                            }
                        )
                    }
            )
        }

        is PageLoadState.Error -> {
            Column(
                modifier = modifier
                    .aspectRatio(aspectRatio.coerceAtLeast(0.55f))
                    .background(Color(0x9907040D))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(DangerBg)
                        .border(1.dp, DangerBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("!", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = DangerRed)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(pageState.message, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x52A855F7)),
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = TextPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("بارگذاری مجدد", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                }
            }
        }

        PageLoadState.Idle, PageLoadState.Loading -> {
            val shimmer = rememberInfiniteTransition(label = "page_shimmer")
            val alpha by shimmer.animateFloat(
                initialValue = 0.05f,
                targetValue = 0.14f,
                animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
                label = "shimmer_alpha"
            )
            Column(
                modifier = modifier
                    .aspectRatio(aspectRatio.coerceAtLeast(0.55f))
                    .background(BgSurface)
                    .background(Brush.linearGradient(listOf(Color.Transparent, Accent500.copy(alpha = alpha), Color.Transparent))),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = Accent300,
                    trackColor = BorderSubtle,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x0AFFFFFF))
                        .border(1.dp, BorderSubtle, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "صفحه ${NaturalSort.toFaDigits(index + 1)}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )
                }
            }
        }
    }
}
