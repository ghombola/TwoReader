package com.saino.twomanga.ui.reader

import android.graphics.Bitmap
import android.util.LruCache
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.saino.twomanga.data.ChapterOrder
import com.saino.twomanga.data.ComicEntity
import com.saino.twomanga.data.LibraryRepository
import com.saino.twomanga.data.PreloadMode
import com.saino.twomanga.data.ReaderSettings
import com.saino.twomanga.data.ReminderMode
import com.saino.twomanga.data.SettingsRepository
import com.saino.twomanga.reader.engine.ColorPreset
import com.saino.twomanga.reader.engine.ComicArchiveReader
import com.saino.twomanga.reader.engine.ImageEnhancer
import com.saino.twomanga.reader.engine.ImageQuality
import com.saino.twomanga.reader.engine.NaturalSort
import com.saino.twomanga.reader.engine.PageDimensions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlin.math.max
import kotlin.math.min

sealed interface PageLoadState {
    data object Idle : PageLoadState
    data object Loading : PageLoadState
    data class Ready(val bitmap: Bitmap, val width: Int, val height: Int) : PageLoadState
    data class Error(val message: String) : PageLoadState
}

enum class ExperiencePreset {
    NORMAL, WEBTOON, MANGA, NIGHT, FOCUS, ECONOMY
}

data class ReaderUiState(
    val currentComic: ComicEntity? = null,
    val chapters: List<ComicEntity> = emptyList(),
    val pageCount: Int = 0,
    val pageDimensions: Map<Int, PageDimensions> = emptyMap(),
    val pageStates: Map<Int, PageLoadState> = emptyMap(),
    val currentPage: Int = 0,
    val restorePageRequest: Int? = null,
    val jumpPageRequest: Pair<Int, Long>? = null,
    val isWebtoonMode: Boolean = false,
    val bootVisible: Boolean = true,
    val bootStage: String = "آماده‌سازی صفحه‌های فصل",
    val bootProgress: Float = 0.15f,
    val bootError: String? = null,
    val uiVisible: Boolean = true,
    val uiLocked: Boolean = false,
    val isFullscreen: Boolean = false,
    val isAutoScrolling: Boolean = false,
    val showSettings: Boolean = false,
    val showChaptersDrawer: Boolean = false,
    val zoomPageIndex: Int? = null,
    val zoomBitmap: Bitmap? = null,
    val zoomLoading: Boolean = false,
    val chapterToastText: String? = null,
    val toastText: String? = null,
    val nextChapter: ComicEntity? = null,
    val prevChapter: ComicEntity? = null,
    val nextCountdownVisible: Boolean = false,
    val nextCountdownSecondsRemaining: Int = 0,
    val nextCountdownProgress: Float = 0f,
    val settings: ReaderSettings = ReaderSettings(),
    val reminderRemainingMs: Long = 30L * 60_000L,
    val reminderDue: Boolean = false,
    val reminderPaused: Boolean = false
)

class ReaderViewModel(
    private val libraryRepository: LibraryRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    private var activeReader: ComicArchiveReader? = null
    private var openJob: Job? = null
    private var preloadJob: Job? = null
    private var countdownJob: Job? = null
    private var saveProgressJob: Job? = null
    private var reminderJob: Job? = null
    private var appInForeground = true
    private var studyElapsedMs = 0L
    private var lastReminderTickMs = System.currentTimeMillis()
    private var nextCountdownDismissed = false

    private val decodeSemaphore = Semaphore(2)
    private val inFlightPages = HashSet<Int>()

    // ~72 MiB bounded LRU cache for decoded/enhanced page bitmaps
    private val bitmapCache = object : LruCache<String, Bitmap>(72 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { newSettings ->
                val old = _uiState.value.settings
                _uiState.update { it.copy(settings = newSettings) }
                val qualityChanged = old.quality != newSettings.quality ||
                    old.linesBoost != newSettings.linesBoost ||
                    old.strength != newSettings.strength
                if (qualityChanged) {
                    reloadCachedPagesForQualityChange()
                }
                syncReminderOnSettingsChange(old, newSettings)
            }
        }
        startReminderTicker()
    }

    fun setAppForeground(foreground: Boolean) {
        appInForeground = foreground
        if (!foreground) {
            flushProgressNow()
        }
    }

    fun openComic(comic: ComicEntity, chapters: List<ComicEntity>) {
        openJob?.cancel()
        preloadJob?.cancel()
        countdownJob?.cancel()
        nextCountdownDismissed = false

        val orderedList = chapters.ifEmpty { listOf(comic) }
            .sortedWith(
                compareBy<ComicEntity> { it.chapterNumber }
                    .thenComparator { a, b -> NaturalSort.compareNatural(a.fileName, b.fileName) }
            )
        val idx = orderedList.indexOfFirst { it.uriString == comic.uriString }.coerceAtLeast(0)
        val prev = orderedList.getOrNull(idx - 1)
        val next = orderedList.getOrNull(idx + 1)

        inFlightPages.clear()
        _uiState.update {
            it.copy(
                currentComic = comic,
                chapters = orderedList,
                pageCount = 0,
                pageDimensions = emptyMap(),
                pageStates = emptyMap(),
                currentPage = comic.currentPage.coerceAtLeast(0),
                restorePageRequest = null,
                isAutoScrolling = false,
                zoomPageIndex = null,
                zoomBitmap = null,
                nextChapter = next,
                prevChapter = prev,
                nextCountdownVisible = false,
                bootVisible = true,
                bootError = null,
                bootStage = "در حال باز کردن فایل...",
                bootProgress = 0.18f,
                chapterToastText = formatComicDisplayTitle(comic)
            )
        }

        openJob = viewModelScope.launch {
            delay(850)
            _uiState.update { it.copy(chapterToastText = null) }
        }

        viewModelScope.launch {
            try {
                activeReader?.close()
                activeReader = null

                _uiState.update { it.copy(bootStage = "آماده‌سازی صفحه‌های فصل", bootProgress = 0.45f) }
                val reader = libraryRepository.cacheManager.openReader(comic.uriString, comic.comicFormat)
                activeReader = reader

                val total = reader.pageCount
                if (total <= 0) {
                    _uiState.update {
                        it.copy(
                            bootVisible = true,
                            bootError = "هیچ صفحه یا تصویری در این فایل پیدا نشد.",
                            bootProgress = 1f
                        )
                    }
                    return@launch
                }

                _uiState.update { it.copy(bootStage = "تحلیل چیدمان صفحات...", bootProgress = 0.72f) }
                val webtoon = reader.detectWebtoonLayout()
                val startPage = comic.currentPage.coerceIn(0, total - 1)

                val initialDims = HashMap<Int, PageDimensions>()
                val windowStart = max(0, startPage - 1)
                val windowEnd = min(total - 1, startPage + 3)
                for (p in windowStart..windowEnd) {
                    reader.getPageDimensions(p)?.let { initialDims[p] = it }
                }

                _uiState.update {
                    it.copy(
                        pageCount = total,
                        pageDimensions = initialDims,
                        currentPage = startPage,
                        restorePageRequest = startPage,
                        isWebtoonMode = webtoon,
                        bootStage = "صفحه‌ها آماده شدند",
                        bootProgress = 1f
                    )
                }

                requestPageLoad(startPage)
                for (p in windowStart..windowEnd) {
                    requestPageLoad(p)
                }

                // Hide boot overlay after first visible page triggers or short grace delay
                delay(220)
                _uiState.update { it.copy(bootVisible = false) }

                // Update library thumbnail & progress metadata
                launch {
                    libraryRepository.ensureCoverExtracted(comic)
                    libraryRepository.updateProgress(
                        uriString = comic.uriString,
                        pageCount = total,
                        currentPage = startPage,
                        isRead = comic.isRead || startPage >= total - 1,
                        isWebtoon = webtoon
                    )
                }

                // Background dimension + optional full-chapter preload
                preloadJob = launch {
                    for (p in 0 until total) {
                        if (!isActive) break
                        if (!_uiState.value.pageDimensions.containsKey(p)) {
                            reader.getPageDimensions(p)?.let { dim ->
                                _uiState.update { st ->
                                    st.copy(pageDimensions = st.pageDimensions + (p to dim))
                                }
                            }
                        }
                        if (_uiState.value.settings.preload == PreloadMode.ALL) {
                            requestPageLoad(p)
                        }
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        bootVisible = true,
                        bootError = t.localizedMessage ?: "خطا در باز کردن فایل"
                    )
                }
            }
        }
    }

    fun consumeRestorePageRequest() {
        _uiState.update { it.copy(restorePageRequest = null) }
    }

    fun consumeJumpPageRequest() {
        _uiState.update { it.copy(jumpPageRequest = null) }
    }

    fun retryBoot() {
        val comic = _uiState.value.currentComic ?: return
        openComic(comic, _uiState.value.chapters)
    }

    fun requestPageLoad(index: Int, highPriority: Boolean = false) {
        val st = _uiState.value
        val comic = st.currentComic ?: return
        val reader = activeReader ?: return
        if (index !in 0 until st.pageCount) return

        val cacheKey = cacheKeyFor(comic.uriString, index, st.settings)
        val cached = bitmapCache.get(cacheKey)
        if (cached != null && !cached.isRecycled) {
            val currentState = st.pageStates[index]
            if (currentState !is PageLoadState.Ready || currentState.bitmap !== cached) {
                _uiState.update { cur ->
                    cur.copy(pageStates = cur.pageStates + (index to PageLoadState.Ready(cached, cached.width, cached.height)))
                }
            }
            return
        }

        synchronized(inFlightPages) {
            if (!inFlightPages.add(index)) return
        }

        _uiState.update { cur ->
            if (cur.pageStates[index] is PageLoadState.Ready) cur
            else cur.copy(pageStates = cur.pageStates + (index to PageLoadState.Loading))
        }

        viewModelScope.launch {
            try {
                decodeSemaphore.withPermit {
                    if (activeReader !== reader) return@withPermit
                    val settings = _uiState.value.settings
                    val maxWidth = if (settings.readerModeBook) 1600 else min(1600, max(900, (settings.widthPx * 1.5f).toInt()))
                    val maxPixels = if (settings.quality == ImageQuality.SD && !settings.linesBoost) 6_000_000 else 4_500_000

                    val raw = reader.renderPageBitmap(index, maxWidth = maxWidth, maxPixels = maxPixels)
                        ?: throw IllegalStateException("خطا در خواندن صفحه")

                    val isLong = raw.height.toFloat() / raw.width.coerceAtLeast(1) >= 2.0f
                    val enhanced = ImageEnhancer.enhanceBitmapIfNeeded(
                        source = raw,
                        quality = settings.quality,
                        linesBoost = settings.linesBoost,
                        strengthPercent = settings.strength,
                        isLongStrip = isLong
                    )
                    if (enhanced !== raw) raw.recycle()

                    val finalKey = cacheKeyFor(comic.uriString, index, _uiState.value.settings)
                    bitmapCache.put(finalKey, enhanced)

                    _uiState.update { cur ->
                        if (cur.currentComic?.uriString != comic.uriString) cur
                        else {
                            val dim = PageDimensions(enhanced.width, enhanced.height)
                            cur.copy(
                                pageStates = cur.pageStates + (index to PageLoadState.Ready(enhanced, enhanced.width, enhanced.height)),
                                pageDimensions = cur.pageDimensions + (index to cur.pageDimensions.getOrElse(index) { dim })
                            )
                        }
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                _uiState.update { cur ->
                    cur.copy(
                        pageStates = cur.pageStates + (
                            index to PageLoadState.Error(t.localizedMessage ?: "بارگذاری صفحه ناموفق بود")
                        )
                    )
                }
            } finally {
                synchronized(inFlightPages) {
                    inFlightPages.remove(index)
                }
            }
        }

        if (highPriority) {
            for (ahead in 1..2) {
                if (index + ahead in 0 until st.pageCount) requestPageLoad(index + ahead)
            }
        }
    }

    fun retryPage(index: Int) {
        _uiState.update { cur ->
            cur.copy(pageStates = cur.pageStates - index)
        }
        requestPageLoad(index, highPriority = true)
    }

    fun retryAllFailed() {
        val failed = _uiState.value.pageStates.filterValues { it is PageLoadState.Error }.keys.toList()
        failed.forEach { retryPage(it) }
    }

    private fun reloadCachedPagesForQualityChange() {
        val cur = _uiState.value
        val page = cur.currentPage
        val total = cur.pageCount
        if (total <= 0) return
        _uiState.update { it.copy(pageStates = emptyMap()) }
        for (p in max(0, page - 1)..min(total - 1, page + 2)) {
            requestPageLoad(p)
        }
    }

    fun onPageChanged(pageIndex: Int, reachedChapterEnd: Boolean = false) {
        val st = _uiState.value
        if (st.pageCount <= 0) return
        val clamped = pageIndex.coerceIn(0, st.pageCount - 1)
        val changed = clamped != st.currentPage
        if (changed) {
            _uiState.update { it.copy(currentPage = clamped) }
            scheduleProgressSave(clamped)
            for (p in max(0, clamped - 1)..min(st.pageCount - 1, clamped + 3)) {
                requestPageLoad(p)
            }
        }
        evaluateNextChapterPrompt(clamped, reachedChapterEnd)
    }

    fun jumpToPage(pageIndex: Int) {
        val total = _uiState.value.pageCount
        if (total <= 0) return
        val clamped = pageIndex.coerceIn(0, total - 1)
        _uiState.update {
            it.copy(
                currentPage = clamped,
                jumpPageRequest = clamped to System.nanoTime()
            )
        }
        for (p in max(0, clamped - 1)..min(total - 1, clamped + 2)) {
            requestPageLoad(p)
        }
        scheduleProgressSave(clamped)
    }

    private fun scheduleProgressSave(pageIndex: Int) {
        saveProgressJob?.cancel()
        saveProgressJob = viewModelScope.launch {
            delay(800)
            persistProgressInternal(pageIndex)
        }
    }

    fun flushProgressNow() {
        val st = _uiState.value
        val comic = st.currentComic ?: return
        if (st.pageCount <= 0) return
        val page = st.currentPage.coerceIn(0, st.pageCount - 1)
        val isRead = comic.isRead || page >= st.pageCount - 1
        viewModelScope.launch {
            libraryRepository.updateProgress(
                uriString = comic.uriString,
                pageCount = st.pageCount,
                currentPage = page,
                isRead = isRead,
                isWebtoon = st.isWebtoonMode
            )
        }
    }

    private suspend fun persistProgressInternal(pageIndex: Int) {
        val st = _uiState.value
        val comic = st.currentComic ?: return
        if (st.pageCount <= 0) return
        val isRead = comic.isRead || pageIndex >= st.pageCount - 1
        libraryRepository.updateProgress(
            uriString = comic.uriString,
            pageCount = st.pageCount,
            currentPage = pageIndex,
            isRead = isRead,
            isWebtoon = st.isWebtoonMode
        )
    }

    private fun evaluateNextChapterPrompt(pageIndex: Int, reachedChapterEnd: Boolean) {
        val st = _uiState.value
        val next = st.nextChapter
        val nearEnd = st.pageCount > 0 && pageIndex >= st.pageCount - 1
        if (next == null || nextCountdownDismissed || !nearEnd || st.showSettings || st.showChaptersDrawer || st.zoomPageIndex != null) {
            if (st.nextCountdownVisible) {
                countdownJob?.cancel()
                _uiState.update { it.copy(nextCountdownVisible = false) }
            }
            return
        }

        if (!st.nextCountdownVisible) {
            val totalSec = st.settings.nextDelaySeconds
            _uiState.update {
                it.copy(
                    nextCountdownVisible = true,
                    nextCountdownSecondsRemaining = totalSec,
                    nextCountdownProgress = 1f
                )
            }
        }

        if (st.settings.autoNext && (reachedChapterEnd || st.settings.readerModeBook)) {
            if (countdownJob?.isActive != true) {
                val delayMs = st.settings.nextDelaySeconds * 1000L
                countdownJob = viewModelScope.launch {
                    val start = System.currentTimeMillis()
                    while (isActive) {
                        val elapsed = System.currentTimeMillis() - start
                        val remaining = max(0L, delayMs - elapsed)
                        val sec = ((remaining + 999L) / 1000L).toInt()
                        val pct = (remaining.toFloat() / delayMs.toFloat()).coerceIn(0f, 1f)
                        _uiState.update {
                            it.copy(
                                nextCountdownSecondsRemaining = sec,
                                nextCountdownProgress = pct
                            )
                        }
                        if (remaining <= 0L) {
                            goNextChapter()
                            break
                        }
                        delay(150)
                    }
                }
            }
        } else {
            countdownJob?.cancel()
        }
    }

    fun dismissNextChapterPrompt() {
        nextCountdownDismissed = true
        countdownJob?.cancel()
        _uiState.update { it.copy(nextCountdownVisible = false) }
    }

    fun goNextChapter() {
        val next = _uiState.value.nextChapter ?: return
        flushProgressNow()
        openComic(next, _uiState.value.chapters)
    }

    fun goPrevChapter() {
        val prev = _uiState.value.prevChapter ?: return
        flushProgressNow()
        openComic(prev, _uiState.value.chapters)
    }

    fun selectChapter(comic: ComicEntity) {
        if (comic.uriString == _uiState.value.currentComic?.uriString) {
            toggleChaptersDrawer(false)
            return
        }
        toggleChaptersDrawer(false)
        flushProgressNow()
        openComic(comic, _uiState.value.chapters)
    }

    fun toggleReaderMode() {
        val nextBook = !_uiState.value.settings.readerModeBook
        updateSettings { it.copy(readerModeBook = nextBook) }
        _uiState.update { it.copy(isAutoScrolling = false) }
        showToast(if (nextBook) "حالت کتابی" else "حالت اسکرول")
    }

    fun toggleUiVisibility() {
        val cur = _uiState.value
        if (cur.uiLocked) return
        _uiState.update { it.copy(uiVisible = !it.uiVisible) }
    }

    fun setUiVisibility(visible: Boolean) {
        if (_uiState.value.uiLocked && visible) return
        _uiState.update { it.copy(uiVisible = visible) }
    }

    fun toggleUiLock() {
        val nextLocked = !_uiState.value.uiLocked
        _uiState.update {
            it.copy(
                uiLocked = nextLocked,
                uiVisible = !nextLocked
            )
        }
    }

    fun toggleFullscreen() {
        _uiState.update { it.copy(isFullscreen = !it.isFullscreen) }
    }

    fun toggleAutoScroll() {
        val next = !_uiState.value.isAutoScrolling
        _uiState.update {
            it.copy(
                isAutoScrolling = next,
                uiVisible = if (next && !it.uiLocked) false else it.uiVisible
            )
        }
    }

    fun stopAutoScroll() {
        if (_uiState.value.isAutoScrolling) {
            _uiState.update { it.copy(isAutoScrolling = false) }
        }
    }

    fun toggleSettings(open: Boolean? = null) {
        val target = open ?: !_uiState.value.showSettings
        _uiState.update {
            it.copy(
                showSettings = target,
                showChaptersDrawer = if (target) false else it.showChaptersDrawer
            )
        }
    }

    fun toggleChaptersDrawer(open: Boolean? = null) {
        val target = open ?: !_uiState.value.showChaptersDrawer
        _uiState.update {
            it.copy(
                showChaptersDrawer = target,
                showSettings = if (target) false else it.showSettings
            )
        }
    }

    fun toggleChapterOrder() {
        val nextOrder = if (_uiState.value.settings.chapterOrder == ChapterOrder.ASC) {
            ChapterOrder.DESC
        } else {
            ChapterOrder.ASC
        }
        updateSettings { it.copy(chapterOrder = nextOrder) }
    }

    fun openZoom(pageIndex: Int) {
        val reader = activeReader ?: return
        val comic = _uiState.value.currentComic ?: return
        if (pageIndex !in 0 until _uiState.value.pageCount) return
        _uiState.update {
            it.copy(
                zoomPageIndex = pageIndex,
                zoomLoading = true,
                zoomBitmap = null,
                isAutoScrolling = false
            )
        }
        viewModelScope.launch {
            val settings = _uiState.value.settings
            val highRes = runCatching {
                val raw = reader.renderPageBitmap(pageIndex, maxWidth = 2400, maxPixels = 8_000_000) ?: return@runCatching null
                val isLong = raw.height.toFloat() / raw.width.coerceAtLeast(1) >= 2.0f
                val enhanced = ImageEnhancer.enhanceBitmapIfNeeded(
                    source = raw,
                    quality = settings.quality,
                    linesBoost = settings.linesBoost,
                    strengthPercent = settings.strength,
                    isLongStrip = isLong
                )
                if (enhanced !== raw) raw.recycle()
                enhanced
            }.getOrNull()

            if (_uiState.value.zoomPageIndex == pageIndex && _uiState.value.currentComic?.uriString == comic.uriString) {
                if (highRes != null) {
                    _uiState.update { it.copy(zoomBitmap = highRes, zoomLoading = false) }
                } else {
                    val fallback = (_uiState.value.pageStates[pageIndex] as? PageLoadState.Ready)?.bitmap
                    _uiState.update { it.copy(zoomBitmap = fallback, zoomLoading = false) }
                    if (fallback == null) {
                        closeZoom()
                        showToast("این بخش هنوز آمادهٔ بزرگ‌نمایی نیست؛ دوباره امتحان کن")
                    }
                }
            }
        }
    }

    fun closeZoom() {
        _uiState.update { it.copy(zoomPageIndex = null, zoomBitmap = null, zoomLoading = false) }
    }

    fun updateSettings(transform: (ReaderSettings) -> ReaderSettings) {
        viewModelScope.launch {
            settingsRepository.update(transform)
        }
    }

    fun applyExperiencePreset(preset: ExperiencePreset) {
        viewModelScope.launch {
            if (preset == ExperiencePreset.NORMAL) {
                settingsRepository.resetToDefaults()
                showToast("حالت عادی و تنظیمات پیش‌فرض اعمال شد")
                return@launch
            }
            settingsRepository.update { cur ->
                when (preset) {
                    ExperiencePreset.NORMAL -> ReaderSettings()
                    ExperiencePreset.WEBTOON -> cur.copy(
                        readerModeBook = false,
                        widthPx = 800,
                        gapPx = 0,
                        autoHideUI = true,
                        prefetchNext = false,
                        breakReminder = true,
                        reminderMinutes = 30
                    )
                    ExperiencePreset.MANGA -> cur.copy(
                        readerModeBook = true,
                        bookFitPercent = 92,
                        showBadge = true,
                        smoothPaging = true,
                        autoHideUI = false
                    )
                    ExperiencePreset.NIGHT -> cur.copy(
                        brightness = 88,
                        warmth = 28,
                        colorPreset = ColorPreset.NIGHT,
                        invert = false
                    )
                    ExperiencePreset.FOCUS -> cur.copy(
                        autoHideUI = true,
                        showBadge = false,
                        doubleTapZoom = true
                    )
                    ExperiencePreset.ECONOMY -> cur.copy(
                        quality = ImageQuality.SD,
                        prefetchNext = false,
                        preload = PreloadMode.SMART,
                        keepAwake = false,
                        linesBoost = false,
                        widthPx = min(cur.widthPx, 900),
                        strength = 80
                    )
                }
            }
            showToast("تجربهٔ مطالعه اعمال شد")
        }
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            settingsRepository.resetToDefaults()
            showToast("تنظیمات به حالت پیش‌فرض برگشت")
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastText = message) }
        viewModelScope.launch {
            delay(2000)
            _uiState.update { cur -> if (cur.toastText == message) cur.copy(toastText = null) else cur }
        }
    }

    // ─── Study Reminder & Personal Clock Timer ───
    private fun syncReminderOnSettingsChange(old: ReaderSettings, new: ReaderSettings) {
        val toggled = old.breakReminder != new.breakReminder
        val modeChanged = old.reminderMode != new.reminderMode
        val minutesChanged = old.reminderMinutes != new.reminderMinutes
        if (!new.breakReminder) {
            studyElapsedMs = 0L
            _uiState.update { it.copy(reminderDue = false, reminderPaused = false, reminderRemainingMs = new.reminderMinutes * 60_000L) }
            return
        }
        if (toggled || modeChanged || minutesChanged) {
            if (new.reminderMode == ReminderMode.STUDY) {
                studyElapsedMs = 0L
                _uiState.update {
                    it.copy(
                        reminderDue = false,
                        reminderRemainingMs = new.reminderMinutes * 60_000L
                    )
                }
            } else {
                val now = System.currentTimeMillis()
                val validExistingDeadline = new.reminderClockDeadlineMs > 0L && !toggled && !modeChanged && !minutesChanged
                if (!validExistingDeadline) {
                    val newDeadline = now + new.reminderMinutes * 60_000L
                    viewModelScope.launch {
                        settingsRepository.update {
                            it.copy(reminderClockDeadlineMs = newDeadline, reminderClockDue = false)
                        }
                    }
                    _uiState.update {
                        it.copy(reminderDue = false, reminderRemainingMs = new.reminderMinutes * 60_000L)
                    }
                }
            }
        }
    }

    private fun startReminderTicker() {
        reminderJob?.cancel()
        reminderJob = viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val dt = (now - lastReminderTickMs).coerceIn(0L, 2000L)
                lastReminderTickMs = now

                val st = _uiState.value
                val s = st.settings
                if (s.breakReminder) {
                    val totalMs = s.reminderMinutes.coerceIn(1, 240) * 60_000L
                    if (s.reminderMode == ReminderMode.CLOCK) {
                        val deadline = if (s.reminderClockDeadlineMs > 0L) s.reminderClockDeadlineMs else now + totalMs
                        if (s.reminderClockDeadlineMs <= 0L) {
                            settingsRepository.update { it.copy(reminderClockDeadlineMs = deadline, reminderClockDue = false) }
                        }
                        val rem = max(0L, deadline - now)
                        val isDue = s.reminderClockDue || rem <= 0L
                        if (isDue && !s.reminderClockDue) {
                            settingsRepository.update { it.copy(reminderClockDue = true) }
                        }
                        _uiState.update {
                            it.copy(reminderRemainingMs = rem, reminderDue = isDue, reminderPaused = false)
                        }
                    } else {
                        val modalOpen = st.showSettings || st.showChaptersDrawer || st.zoomPageIndex != null || st.bootVisible
                        val paused = !appInForeground || modalOpen || st.reminderDue
                        if (!paused) {
                            studyElapsedMs += dt
                        }
                        val rem = max(0L, totalMs - studyElapsedMs)
                        val isDue = rem <= 0L
                        _uiState.update {
                            it.copy(
                                reminderRemainingMs = rem,
                                reminderDue = isDue,
                                reminderPaused = paused && !isDue
                            )
                        }
                    }
                }
                delay(500)
            }
        }
    }

    fun continueReminderWithSameDuration() {
        val mins = _uiState.value.settings.reminderMinutes
        studyElapsedMs = 0L
        val newDeadline = System.currentTimeMillis() + mins * 60_000L
        _uiState.update { it.copy(reminderDue = false, reminderRemainingMs = mins * 60_000L) }
        updateSettings { it.copy(reminderClockDeadlineMs = newDeadline, reminderClockDue = false) }
    }

    fun applyNewReminderMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(1, 240)
        studyElapsedMs = 0L
        val newDeadline = System.currentTimeMillis() + clamped * 60_000L
        _uiState.update { it.copy(reminderDue = false, reminderRemainingMs = clamped * 60_000L) }
        updateSettings {
            it.copy(
                breakReminder = true,
                reminderMinutes = clamped,
                reminderClockDeadlineMs = newDeadline,
                reminderClockDue = false
            )
        }
    }

    fun disableReminder() {
        studyElapsedMs = 0L
        _uiState.update { it.copy(reminderDue = false) }
        updateSettings { it.copy(breakReminder = false, reminderClockDeadlineMs = 0L, reminderClockDue = false) }
    }

    private fun cacheKeyFor(uri: String, index: Int, s: ReaderSettings): String {
        val effQ = ImageEnhancer.effectiveQuality(s.quality, s.linesBoost)
        val str = if (effQ == ImageQuality.SD) 100 else s.strength
        val w = if (s.readerModeBook) 1600 else s.widthPx
        return "$uri|$index|${effQ.id}|$str|$w"
    }

    override fun onCleared() {
        super.onCleared()
        activeReader?.close()
        activeReader = null
    }

    companion object {
        fun formatComicDisplayTitle(comic: ComicEntity): String {
            return if (comic.chapterNumber > 0.0) NaturalSort.formatChapterFa(comic.chapterNumber) else comic.fileName
        }
    }

    class Factory(
        private val libraryRepository: LibraryRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReaderViewModel(libraryRepository, settingsRepository) as T
        }
    }
}
