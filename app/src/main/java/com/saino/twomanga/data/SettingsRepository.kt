package com.saino.twomanga.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.saino.twomanga.reader.engine.ColorPreset
import com.saino.twomanga.reader.engine.ImageQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "twomanga_settings_v11")

enum class GapColorMode(val id: String, val labelFa: String) {
    AUTO("auto", "خودکار"),
    WHITE("white", "سفید"),
    BLACK("black", "مشکی");

    companion object {
        fun fromId(id: String?): GapColorMode = entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class PreloadMode(val id: String, val labelFa: String) {
    SMART("smart", "هوشمند"),
    ALL("all", "همه");

    companion object {
        fun fromId(id: String?): PreloadMode = entries.firstOrNull { it.id == id } ?: SMART
    }
}

enum class ReminderMode(val id: String, val labelFa: String) {
    STUDY("study", "استراحت چشم"),
    CLOCK("clock", "تایمر شخصی");

    companion object {
        fun fromId(id: String?): ReminderMode = entries.firstOrNull { it.id == id } ?: STUDY
    }
}

enum class ChapterOrder(val id: String) {
    ASC("asc"),
    DESC("desc");

    companion object {
        fun fromId(id: String?): ChapterOrder = if (id == "asc") ASC else DESC
    }
}

data class ReaderSettings(
    val widthPx: Int = 800,
    val autoScrollSpeed: Float = 2.5f,
    val gapPx: Int = 10,
    val gapColor: GapColorMode = GapColorMode.AUTO,
    val bookFitPercent: Int = 88,
    val showBadge: Boolean = true,
    val readerModeBook: Boolean = false,
    val preload: PreloadMode = PreloadMode.SMART,
    val prefetchNext: Boolean = false,
    val autoNext: Boolean = false,
    val nextDelaySeconds: Int = 5,
    val colorPreset: ColorPreset = ColorPreset.NONE,
    val brightness: Int = 100,
    val contrast: Int = 100,
    val saturation: Int = 100,
    val warmth: Int = 0,
    val invert: Boolean = false,
    val quality: ImageQuality = ImageQuality.SD,
    val strength: Int = 100,
    val linesBoost: Boolean = false,
    val tapSwap: Boolean = false,
    val tapPageTurn: Boolean = false,
    val tapScroll: Boolean = false,
    val smoothPaging: Boolean = true,
    val doubleTapZoom: Boolean = true,
    val autoHideUI: Boolean = false,
    val keepAwake: Boolean = false,
    val reduceMotion: Boolean = false,
    val breakReminder: Boolean = false,
    val reminderMinutes: Int = 30,
    val reminderMode: ReminderMode = ReminderMode.STUDY,
    val reminderLabel: String = "",
    val reminderClockDeadlineMs: Long = 0L,
    val reminderClockDue: Boolean = false,
    val chapterOrder: ChapterOrder = ChapterOrder.DESC,
    val libraryGridMode: Boolean = true
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val WIDTH = intPreferencesKey("width_px")
        val SPEED = floatPreferencesKey("speed")
        val GAP = intPreferencesKey("gap_px")
        val GAP_COLOR = stringPreferencesKey("gap_color")
        val BOOK_FIT = intPreferencesKey("book_fit")
        val SHOW_BADGE = booleanPreferencesKey("show_badge")
        val READER_MODE = booleanPreferencesKey("reader_mode")
        val PRELOAD = stringPreferencesKey("preload")
        val PREFETCH_NEXT = booleanPreferencesKey("prefetch_next")
        val AUTO_NEXT = booleanPreferencesKey("auto_next")
        val NEXT_DELAY = intPreferencesKey("next_delay")
        val PRESET = stringPreferencesKey("preset")
        val BRIGHTNESS = intPreferencesKey("brightness")
        val CONTRAST = intPreferencesKey("contrast")
        val SATURATION = intPreferencesKey("saturation")
        val WARMTH = intPreferencesKey("warmth")
        val INVERT = booleanPreferencesKey("invert")
        val QUALITY = stringPreferencesKey("quality")
        val STRENGTH = intPreferencesKey("strength")
        val LINES = booleanPreferencesKey("lines")
        val TAP_SWAP = booleanPreferencesKey("tap_swap")
        val TAP_PAGE_TURN = booleanPreferencesKey("tap_page_turn")
        val TAP_SCROLL = booleanPreferencesKey("tap_scroll")
        val SMOOTH_PAGING = booleanPreferencesKey("smooth_paging")
        val DOUBLE_TAP_ZOOM = booleanPreferencesKey("double_tap_zoom")
        val AUTO_HIDE_UI = booleanPreferencesKey("auto_hide_ui")
        val KEEP_AWAKE = booleanPreferencesKey("keep_awake")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val BREAK_REMINDER = booleanPreferencesKey("break_reminder")
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes")
        val REMINDER_MODE = stringPreferencesKey("reminder_mode")
        val REMINDER_LABEL = stringPreferencesKey("reminder_label")
        val REMINDER_CLOCK_DEADLINE = longPreferencesKey("reminder_clock_deadline")
        val REMINDER_CLOCK_DUE = booleanPreferencesKey("reminder_clock_due")
        val CHAPTER_ORDER = stringPreferencesKey("chapter_order")
        val LIBRARY_GRID = booleanPreferencesKey("library_grid")
    }

    val settingsFlow: Flow<ReaderSettings> = context.dataStore.data.map { p ->
        ReaderSettings(
            widthPx = (p[Keys.WIDTH] ?: 800).coerceIn(300, 1600),
            autoScrollSpeed = (p[Keys.SPEED] ?: 2.5f).coerceIn(0.5f, 15f),
            gapPx = (p[Keys.GAP] ?: 10).coerceIn(0, 40),
            gapColor = GapColorMode.fromId(p[Keys.GAP_COLOR]),
            bookFitPercent = (p[Keys.BOOK_FIT] ?: 88).coerceIn(70, 100),
            showBadge = p[Keys.SHOW_BADGE] ?: true,
            readerModeBook = p[Keys.READER_MODE] ?: false,
            preload = PreloadMode.fromId(p[Keys.PRELOAD]),
            prefetchNext = p[Keys.PREFETCH_NEXT] ?: false,
            autoNext = p[Keys.AUTO_NEXT] ?: false,
            nextDelaySeconds = if (p[Keys.NEXT_DELAY] == 3) 3 else 5,
            colorPreset = ColorPreset.fromId(p[Keys.PRESET]),
            brightness = (p[Keys.BRIGHTNESS] ?: 100).coerceIn(40, 130),
            contrast = (p[Keys.CONTRAST] ?: 100).coerceIn(70, 150),
            saturation = (p[Keys.SATURATION] ?: 100).coerceIn(0, 200),
            warmth = (p[Keys.WARMTH] ?: 0).coerceIn(0, 100),
            invert = p[Keys.INVERT] ?: false,
            quality = ImageQuality.fromId(p[Keys.QUALITY]),
            strength = (p[Keys.STRENGTH] ?: 100).coerceIn(50, 150),
            linesBoost = p[Keys.LINES] ?: false,
            tapSwap = p[Keys.TAP_SWAP] ?: false,
            tapPageTurn = p[Keys.TAP_PAGE_TURN] ?: false,
            tapScroll = p[Keys.TAP_SCROLL] ?: false,
            smoothPaging = p[Keys.SMOOTH_PAGING] ?: true,
            doubleTapZoom = p[Keys.DOUBLE_TAP_ZOOM] ?: true,
            autoHideUI = p[Keys.AUTO_HIDE_UI] ?: false,
            keepAwake = p[Keys.KEEP_AWAKE] ?: false,
            reduceMotion = p[Keys.REDUCE_MOTION] ?: false,
            breakReminder = p[Keys.BREAK_REMINDER] ?: false,
            reminderMinutes = (p[Keys.REMINDER_MINUTES] ?: 30).coerceIn(1, 240),
            reminderMode = ReminderMode.fromId(p[Keys.REMINDER_MODE]),
            reminderLabel = p[Keys.REMINDER_LABEL] ?: "",
            reminderClockDeadlineMs = p[Keys.REMINDER_CLOCK_DEADLINE] ?: 0L,
            reminderClockDue = p[Keys.REMINDER_CLOCK_DUE] ?: false,
            chapterOrder = ChapterOrder.fromId(p[Keys.CHAPTER_ORDER]),
            libraryGridMode = p[Keys.LIBRARY_GRID] ?: true
        )
    }

    suspend fun update(transform: (ReaderSettings) -> ReaderSettings) {
        context.dataStore.edit { prefs ->
            val cur = ReaderSettings(
                widthPx = (prefs[Keys.WIDTH] ?: 800).coerceIn(300, 1600),
                autoScrollSpeed = (prefs[Keys.SPEED] ?: 2.5f).coerceIn(0.5f, 15f),
                gapPx = (prefs[Keys.GAP] ?: 10).coerceIn(0, 40),
                gapColor = GapColorMode.fromId(prefs[Keys.GAP_COLOR]),
                bookFitPercent = (prefs[Keys.BOOK_FIT] ?: 88).coerceIn(70, 100),
                showBadge = prefs[Keys.SHOW_BADGE] ?: true,
                readerModeBook = prefs[Keys.READER_MODE] ?: false,
                preload = PreloadMode.fromId(prefs[Keys.PRELOAD]),
                prefetchNext = prefs[Keys.PREFETCH_NEXT] ?: false,
                autoNext = prefs[Keys.AUTO_NEXT] ?: false,
                nextDelaySeconds = if (prefs[Keys.NEXT_DELAY] == 3) 3 else 5,
                colorPreset = ColorPreset.fromId(prefs[Keys.PRESET]),
                brightness = (prefs[Keys.BRIGHTNESS] ?: 100).coerceIn(40, 130),
                contrast = (prefs[Keys.CONTRAST] ?: 100).coerceIn(70, 150),
                saturation = (prefs[Keys.SATURATION] ?: 100).coerceIn(0, 200),
                warmth = (prefs[Keys.WARMTH] ?: 0).coerceIn(0, 100),
                invert = prefs[Keys.INVERT] ?: false,
                quality = ImageQuality.fromId(prefs[Keys.QUALITY]),
                strength = (prefs[Keys.STRENGTH] ?: 100).coerceIn(50, 150),
                linesBoost = prefs[Keys.LINES] ?: false,
                tapSwap = prefs[Keys.TAP_SWAP] ?: false,
                tapPageTurn = prefs[Keys.TAP_PAGE_TURN] ?: false,
                tapScroll = prefs[Keys.TAP_SCROLL] ?: false,
                smoothPaging = prefs[Keys.SMOOTH_PAGING] ?: true,
                doubleTapZoom = prefs[Keys.DOUBLE_TAP_ZOOM] ?: true,
                autoHideUI = prefs[Keys.AUTO_HIDE_UI] ?: false,
                keepAwake = prefs[Keys.KEEP_AWAKE] ?: false,
                reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
                breakReminder = prefs[Keys.BREAK_REMINDER] ?: false,
                reminderMinutes = (prefs[Keys.REMINDER_MINUTES] ?: 30).coerceIn(1, 240),
                reminderMode = ReminderMode.fromId(prefs[Keys.REMINDER_MODE]),
                reminderLabel = prefs[Keys.REMINDER_LABEL] ?: "",
                reminderClockDeadlineMs = prefs[Keys.REMINDER_CLOCK_DEADLINE] ?: 0L,
                reminderClockDue = prefs[Keys.REMINDER_CLOCK_DUE] ?: false,
                chapterOrder = ChapterOrder.fromId(prefs[Keys.CHAPTER_ORDER]),
                libraryGridMode = prefs[Keys.LIBRARY_GRID] ?: true
            )
            val next = transform(cur)
            prefs[Keys.WIDTH] = next.widthPx.coerceIn(300, 1600)
            prefs[Keys.SPEED] = next.autoScrollSpeed.coerceIn(0.5f, 15f)
            prefs[Keys.GAP] = next.gapPx.coerceIn(0, 40)
            prefs[Keys.GAP_COLOR] = next.gapColor.id
            prefs[Keys.BOOK_FIT] = next.bookFitPercent.coerceIn(70, 100)
            prefs[Keys.SHOW_BADGE] = next.showBadge
            prefs[Keys.READER_MODE] = next.readerModeBook
            prefs[Keys.PRELOAD] = next.preload.id
            prefs[Keys.PREFETCH_NEXT] = next.prefetchNext
            prefs[Keys.AUTO_NEXT] = next.autoNext
            prefs[Keys.NEXT_DELAY] = if (next.nextDelaySeconds == 3) 3 else 5
            prefs[Keys.PRESET] = next.colorPreset.id
            prefs[Keys.BRIGHTNESS] = next.brightness.coerceIn(40, 130)
            prefs[Keys.CONTRAST] = next.contrast.coerceIn(70, 150)
            prefs[Keys.SATURATION] = next.saturation.coerceIn(0, 200)
            prefs[Keys.WARMTH] = next.warmth.coerceIn(0, 100)
            prefs[Keys.INVERT] = next.invert
            prefs[Keys.QUALITY] = next.quality.id
            prefs[Keys.STRENGTH] = next.strength.coerceIn(50, 150)
            prefs[Keys.LINES] = next.linesBoost
            prefs[Keys.TAP_SWAP] = next.tapSwap
            prefs[Keys.TAP_PAGE_TURN] = next.tapPageTurn
            prefs[Keys.TAP_SCROLL] = next.tapScroll
            prefs[Keys.SMOOTH_PAGING] = next.smoothPaging
            prefs[Keys.DOUBLE_TAP_ZOOM] = next.doubleTapZoom
            prefs[Keys.AUTO_HIDE_UI] = next.autoHideUI
            prefs[Keys.KEEP_AWAKE] = next.keepAwake
            prefs[Keys.REDUCE_MOTION] = next.reduceMotion
            prefs[Keys.BREAK_REMINDER] = next.breakReminder
            prefs[Keys.REMINDER_MINUTES] = next.reminderMinutes.coerceIn(1, 240)
            prefs[Keys.REMINDER_MODE] = next.reminderMode.id
            prefs[Keys.REMINDER_LABEL] = next.reminderLabel.take(64)
            prefs[Keys.REMINDER_CLOCK_DEADLINE] = next.reminderClockDeadlineMs
            prefs[Keys.REMINDER_CLOCK_DUE] = next.reminderClockDue
            prefs[Keys.CHAPTER_ORDER] = next.chapterOrder.id
            prefs[Keys.LIBRARY_GRID] = next.libraryGridMode
        }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { prefs ->
            val keepGrid = prefs[Keys.LIBRARY_GRID] ?: true
            prefs.clear()
            prefs[Keys.LIBRARY_GRID] = keepGrid
        }
    }
}
