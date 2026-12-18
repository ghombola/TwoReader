package com.saino.twomanga.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saino.twomanga.data.GapColorMode
import com.saino.twomanga.data.PreloadMode
import com.saino.twomanga.data.ReaderSettings
import com.saino.twomanga.data.ReminderMode
import com.saino.twomanga.reader.engine.ColorFilterUtil
import com.saino.twomanga.reader.engine.ColorPreset
import com.saino.twomanga.reader.engine.ImageQuality
import com.saino.twomanga.reader.engine.NaturalSort
import com.saino.twomanga.ui.theme.Accent200
import com.saino.twomanga.ui.theme.Accent300
import com.saino.twomanga.ui.theme.Accent400
import com.saino.twomanga.ui.theme.Accent500
import com.saino.twomanga.ui.theme.Accent600
import com.saino.twomanga.ui.theme.Accent700
import com.saino.twomanga.ui.theme.BorderMedium
import com.saino.twomanga.ui.theme.BorderStrong
import com.saino.twomanga.ui.theme.BorderSubtle
import com.saino.twomanga.ui.theme.GlassBorderSoft
import com.saino.twomanga.ui.theme.TextMuted
import com.saino.twomanga.ui.theme.TextPrimary
import com.saino.twomanga.ui.theme.TextSecondary
import com.saino.twomanga.ui.theme.WarningAmber
import com.saino.twomanga.ui.theme.WarningBg
import com.saino.twomanga.ui.theme.WarningBorder
import com.saino.twomanga.ui.theme.glassCard
import kotlin.math.roundToInt

@Composable
fun ExperienceTabPane(
    state: ReaderUiState,
    onApplyPreset: (ExperiencePreset) -> Unit,
    onUpdateSettings: ((ReaderSettings) -> ReaderSettings) -> Unit
) {
    val settings = state.settings
    SectionLabel("شروع سریع · انتخاب تجربهٔ مطالعه")

    val presets = listOf(
        Triple(ExperiencePreset.NORMAL, "◉", "حالت عادی" to "بازگشت به تنظیمات پیش‌فرض و تجربهٔ استاندارد ریدر"),
        Triple(ExperiencePreset.WEBTOON, "↕", "مانهوا و وب‌تون" to "نمایش پیوسته، تمرکز روی تصویرهای بلند و یادآور مطالعه"),
        Triple(ExperiencePreset.MANGA, "▤", "مانگا و صفحه‌ای" to "چیدمان کتابی، ورق‌زدن و اندازهٔ مناسب صفحه"),
        Triple(ExperiencePreset.NIGHT, "☾", "مطالعهٔ شبانه" to "نور گرم‌تر و روشنایی ملایم‌تر"),
        Triple(ExperiencePreset.FOCUS, "◎", "تمرکز روی داستان" to "رابط خلوت‌تر و پنهان‌شدن خودکار نوارها"),
        Triple(ExperiencePreset.ECONOMY, "⌁", "حالت کم‌مصرف" to "پردازش سبک‌تر، پیش‌بارگذاری کمتر و مصرف حافظهٔ پایین‌تر")
    )

    val presetRows = presets.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        presetRows.forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { (preset, glyph, labels) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .glassCard(RoundedCornerShape(16.dp), active = preset == ExperiencePreset.NORMAL)
                            .clickable { onApplyPreset(preset) }
                            .padding(horizontal = 11.dp, vertical = 10.dp)
                            .testTag("preset_exp_${preset.name.lowercase()}"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color(0x28A855F7))
                                    .border(1.dp, BorderMedium, RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(glyph, color = Accent200, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = labels.first,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1
                            )
                            if (preset == ExperiencePreset.NORMAL) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Accent300, modifier = Modifier.size(15.dp))
                            }
                        }
                        Text(
                            text = labels.second,
                            fontSize = 10.sp,
                            color = TextMuted,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }

    SectionLabel("پیشنهادهای هوشمند برای این اثر")
    SettingsGroup {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (state.isWebtoonMode) "این اثر برای خواندن پیوسته مناسب است" else "این اثر صفحه‌محور است",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = if (state.isWebtoonMode) {
                        "حالت اسکرول، فاصلهٔ صفر بین صفحه‌ها و یادآور استراحت برای مانهوا و وب‌تون پیشنهاد می‌شود."
                    } else {
                        "حالت کتابی و ورق‌زدن افقی را امتحان کن؛ هر زمان خواستی می‌توانی به اسکرول برگردی."
                    },
                    fontSize = 10.5.sp,
                    color = TextMuted,
                    lineHeight = 17.sp
                )
            }
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Accent300)
        }
    }

    SectionLabel("یادآور و تایمر شخصی")
    var minutesInput by remember(settings.reminderMinutes) { mutableStateOf(settings.reminderMinutes.toString()) }
    var labelInput by remember(settings.reminderLabel) { mutableStateOf(settings.reminderLabel) }

    SettingsGroup {
        ToggleRow(
            title = "فعال‌سازی یادآور",
            subtitle = "در زمان تعیین‌شده یک کارت بزرگ با انتخاب‌های مختلف نمایش داده می‌شود.",
            checked = settings.breakReminder,
            onCheckedChange = { on -> onUpdateSettings { it.copy(breakReminder = on) } },
            testTag = "toggle_break_reminder"
        )
        GroupDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("نوع زمان‌سنج", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                Text("استراحت چشم در مطالعه فعال؛ تایمر شخصی زمان واقعی", fontSize = 10.5.sp, color = TextMuted)
            }
            Spacer(modifier = Modifier.width(8.dp))
            SegmentedRow(
                options = listOf(ReminderMode.STUDY to "استراحت چشم", ReminderMode.CLOCK to "تایمر شخصی"),
                selected = settings.reminderMode,
                onSelect = { mode -> onUpdateSettings { it.copy(reminderMode = mode) } }
            )
        }
        GroupDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("مدت زمان", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                Text("از ۱ تا ۲۴۰ دقیقه", fontSize = 10.5.sp, color = TextMuted)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = minutesInput,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(3)
                        minutesInput = digits
                        digits.toIntOrNull()?.let { m ->
                            onUpdateSettings { it.copy(reminderMinutes = m.coerceIn(1, 240)) }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent400,
                        unfocusedBorderColor = GlassBorderSoft,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.width(76.dp)
                )
                Text("دقیقه", fontSize = 11.sp, color = TextMuted)
            }
        }
        GroupDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("عنوان یادآوری", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                Text("مثلاً وقت استراحت، کلاس یا قرار", fontSize = 10.5.sp, color = TextMuted)
            }
            OutlinedTextField(
                value = labelInput,
                onValueChange = { txt ->
                    val trimmed = txt.take(64)
                    labelInput = trimmed
                    onUpdateSettings { it.copy(reminderLabel = trimmed.trim()) }
                },
                singleLine = true,
                placeholder = { Text("وقت استراحته", fontSize = 11.sp, color = TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent400,
                    unfocusedBorderColor = GlassBorderSoft,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.width(150.dp)
            )
        }
        GroupDivider()
        ReminderStatusCard(state = state)
    }
}

@Composable
private fun ReminderStatusCard(state: ReaderUiState) {
    val enabled = state.settings.breakReminder
    val paused = state.reminderPaused
    val due = state.reminderDue
    val totalMs = state.settings.reminderMinutes.coerceIn(1, 240) * 60_000L
    val pct = if (enabled) (1f - state.reminderRemainingMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f) else 0f

    val secTotal = ((state.reminderRemainingMs + 999L) / 1000L).coerceAtLeast(0L)
    val timeText = if (!enabled) "خاموش" else if (due) "اکنون" else NaturalSort.toFaDigits(
        "${(secTotal / 60).toString().padStart(2, '0')}:${(secTotal % 60).toString().padStart(2, '0')}"
    )

    val borderColor = when {
        !enabled -> BorderSubtle
        due || paused -> WarningBorder
        else -> BorderStrong
    }
    val bgColor = when {
        !enabled -> Color(0x14FFFFFF)
        due || paused -> WarningBg
        else -> Color(0x1FA855F7)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = if (paused || due) WarningAmber else Accent300, modifier = Modifier.size(16.dp))
                Text(
                    text = when {
                        !enabled -> "یادآور خاموش است"
                        due -> "زمان یادآوری فرا رسید"
                        paused -> "متوقف (تنظیمات باز است)"
                        else -> "در حال شمارش"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
            }
            Text(
                text = timeText,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (paused || due) WarningAmber else Accent300
            )
        }
        LinearProgressIndicator(
            progress = { pct },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = if (paused || due) WarningAmber else Accent500,
            trackColor = Color(0x33FFFFFF)
        )
    }
}

@Composable
fun ReadingTabPane(
    state: ReaderUiState,
    onUpdateSettings: ((ReaderSettings) -> ReaderSettings) -> Unit
) {
    val s = state.settings
    SectionLabel("نحوهٔ نمایش")
    SettingsGroup {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("حالت خواندن", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                Text("اسکرول عمودی یا ورق‌زدن افقی مثل کتاب", fontSize = 10.5.sp, color = TextMuted)
            }
            SegmentedRow(
                options = listOf(false to "اسکرول", true to "کتابی"),
                selected = s.readerModeBook,
                onSelect = { book -> onUpdateSettings { it.copy(readerModeBook = book) } }
            )
        }
        if (!s.readerModeBook) {
            GroupDivider()
            SliderRow(
                title = "عرض صفحه",
                valueLabel = "${s.widthPx}px",
                value = s.widthPx.toFloat(),
                range = 300f..1600f,
                steps = 25,
                onValueChange = { v -> onUpdateSettings { it.copy(widthPx = ((v / 50f).roundToInt() * 50).coerceIn(300, 1600)) } }
            )
        }
    }

    SectionLabel("ظاهر صفحه")
    SettingsGroup {
        if (!s.readerModeBook) {
            SliderRow(
                title = "فاصلهٔ صفحه‌ها",
                subtitle = "در حالت اسکرول",
                valueLabel = "${s.gapPx}px",
                value = s.gapPx.toFloat(),
                range = 0f..40f,
                steps = 19,
                onValueChange = { v -> onUpdateSettings { it.copy(gapPx = ((v / 2f).roundToInt() * 2).coerceIn(0, 40)) } }
            )
            GroupDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("رنگ فاصله‌ها", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Text("پس‌زمینهٔ بین صفحه‌ها", fontSize = 10.5.sp, color = TextMuted)
                }
                SegmentedRow(
                    options = listOf(
                        GapColorMode.AUTO to "خودکار",
                        GapColorMode.WHITE to "سفید",
                        GapColorMode.BLACK to "مشکی"
                    ),
                    selected = s.gapColor,
                    onSelect = { mode -> onUpdateSettings { it.copy(gapColor = mode) } }
                )
            }
        } else {
            SliderRow(
                title = "اندازهٔ صفحه در حالت کتابی",
                subtitle = "نسبت صفحه به ارتفاع صفحه‌نمایش",
                valueLabel = "${s.bookFitPercent}%",
                value = s.bookFitPercent.toFloat(),
                range = 70f..100f,
                steps = 14,
                onValueChange = { v -> onUpdateSettings { it.copy(bookFitPercent = ((v / 2f).roundToInt() * 2).coerceIn(70, 100)) } }
            )
            GroupDivider()
            ToggleRow(
                title = "شمارهٔ صفحه",
                subtitle = "نمایش شمارهٔ صفحه در حالت کتابی",
                checked = s.showBadge,
                onCheckedChange = { on -> onUpdateSettings { it.copy(showBadge = on) } }
            )
        }
    }

    SectionLabel("اتواسکرول")
    SettingsGroup {
        SliderRow(
            title = "سرعت",
            subtitle = "در حالت کتابی، فاصلهٔ ورق‌زدن خودکار را تعیین می‌کند",
            valueLabel = "${s.autoScrollSpeed}x",
            value = s.autoScrollSpeed,
            range = 0.5f..15f,
            steps = 28,
            onValueChange = { v ->
                val stepped = ((v * 2f).roundToInt() / 2f).coerceIn(0.5f, 15f)
                onUpdateSettings { it.copy(autoScrollSpeed = stepped) }
            }
        )
    }

    SectionLabel("ادامهٔ مطالعه")
    SettingsGroup {
        ToggleRow(
            title = "رفتن خودکار به چپتر بعد",
            subtitle = "پس از رسیدن به پایان چپتر؛ هر لحظه قابل لغو است",
            checked = s.autoNext,
            onCheckedChange = { on -> onUpdateSettings { it.copy(autoNext = on) } }
        )
        GroupDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("زمان شمارش معکوس", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                Text("در کارت پایان چپتر", fontSize = 10.5.sp, color = TextMuted)
            }
            SegmentedRow(
                options = listOf(3 to "۳ ثانیه", 5 to "۵ ثانیه"),
                selected = s.nextDelaySeconds,
                onSelect = { sec -> onUpdateSettings { it.copy(nextDelaySeconds = sec) } }
            )
        }
    }

    SectionLabel("بارگذاری صفحات")
    SettingsGroup {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("روش بارگذاری صفحات", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                Text("هوشمند: دریافت تدریجی · همه: کل فصل", fontSize = 10.5.sp, color = TextMuted)
            }
            SegmentedRow(
                options = listOf(PreloadMode.SMART to "هوشمند", PreloadMode.ALL to "همه"),
                selected = s.preload,
                onSelect = { mode -> onUpdateSettings { it.copy(preload = mode) } }
            )
        }
    }
}

@Composable
fun ColorTabPane(
    settings: ReaderSettings,
    onUpdateSettings: ((ReaderSettings) -> ReaderSettings) -> Unit
) {
    SectionLabel("فیلتر رنگ")
    val rows = ColorPreset.entries.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { preset ->
                    val selected = settings.colorPreset == preset
                    val swatchFilter: ColorFilter? = remember(preset) {
                        ColorFilterUtil.buildPresetColorFilter(preset)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .glassCard(RoundedCornerShape(14.dp), active = selected)
                            .clickable { onUpdateSettings { it.copy(colorPreset = preset) } }
                            .padding(6.dp)
                            .testTag("color_preset_${preset.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFFDE7C8), Color(0xFFF08FB0), Color(0xFF7C6CF0), Color(0xFF1B1642))
                                    )
                                )
                                .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(9.dp))
                        ) {
                            if (swatchFilter != null) {
                                // Subtle overlay tint indicator matching preset tone
                                val tint = when (preset) {
                                    ColorPreset.INK, ColorPreset.BW -> Color(0x55888888)
                                    ColorPreset.PAPER, ColorPreset.WARM -> Color(0x44D99B4E)
                                    ColorPreset.NIGHT -> Color(0x661C1208)
                                    ColorPreset.VIVID -> Color(0x28EC4899)
                                    ColorPreset.CINEMA -> Color(0x334C1D95)
                                    ColorPreset.SOFT -> Color(0x22FFFFFF)
                                    ColorPreset.NONE -> Color.Transparent
                                }
                                Box(modifier = Modifier.fillMaxWidth().height(36.dp).background(tint))
                            }
                        }
                        Text(
                            text = preset.labelFa,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) TextPrimary else TextSecondary
                        )
                    }
                }
            }
        }
    }

    SectionLabel("تنظیم دقیق")
    SettingsGroup {
        SliderRow(
            title = "روشنایی",
            valueLabel = "${settings.brightness}%",
            value = settings.brightness.toFloat(),
            range = 40f..130f,
            steps = 17,
            onValueChange = { v -> onUpdateSettings { it.copy(brightness = ((v / 5f).roundToInt() * 5).coerceIn(40, 130)) } }
        )
        GroupDivider()
        SliderRow(
            title = "کنتراست",
            valueLabel = "${settings.contrast}%",
            value = settings.contrast.toFloat(),
            range = 70f..150f,
            steps = 15,
            onValueChange = { v -> onUpdateSettings { it.copy(contrast = ((v / 5f).roundToInt() * 5).coerceIn(70, 150)) } }
        )
        GroupDivider()
        SliderRow(
            title = "اشباع رنگ",
            valueLabel = "${settings.saturation}%",
            value = settings.saturation.toFloat(),
            range = 0f..200f,
            steps = 39,
            onValueChange = { v -> onUpdateSettings { it.copy(saturation = ((v / 5f).roundToInt() * 5).coerceIn(0, 200)) } }
        )
        GroupDivider()
        SliderRow(
            title = "نور گرم (کاهش نور آبی)",
            subtitle = "مناسب مطالعهٔ شبانه",
            valueLabel = "${settings.warmth}%",
            value = settings.warmth.toFloat(),
            range = 0f..100f,
            steps = 19,
            onValueChange = { v -> onUpdateSettings { it.copy(warmth = ((v / 5f).roundToInt() * 5).coerceIn(0, 100)) } }
        )
        GroupDivider()
        ToggleRow(
            title = "معکوس‌کردن رنگ‌ها",
            subtitle = "حالت تیره برای صفحه‌های سفید",
            checked = settings.invert,
            onCheckedChange = { on -> onUpdateSettings { it.copy(invert = on) } }
        )
    }
}

@Composable
fun ImageQualityTabPane(
    settings: ReaderSettings,
    onUpdateSettings: ((ReaderSettings) -> ReaderSettings) -> Unit
) {
    SectionLabel("سطح پردازش")
    val rows = ImageQuality.entries.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { quality ->
                    val selected = settings.quality == quality
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .glassCard(RoundedCornerShape(14.dp), active = selected)
                            .clickable { onUpdateSettings { it.copy(quality = quality) } }
                            .padding(10.dp)
                            .testTag("quality_card_${quality.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (selected) Accent600 else Color.Transparent)
                                .border(2.dp, if (selected) Accent300 else BorderStrong, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color.White))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(quality.titleFa, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                                if (quality == ImageQuality.HD) {
                                    Text(
                                        text = "پیشنهادی",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Accent200,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0x24A855F7))
                                            .border(1.dp, BorderMedium, CircleShape)
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(quality.subtitleFa, fontSize = 10.sp, color = TextMuted, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }
    }

    SettingsGroup {
        SliderRow(
            title = "شدت پردازش",
            subtitle = "روی سطح «شفاف» و «حداکثر» اثر می‌گذارد",
            valueLabel = "${settings.strength}%",
            value = settings.strength.toFloat(),
            range = 50f..150f,
            steps = 9,
            onValueChange = { v -> onUpdateSettings { it.copy(strength = ((v / 10f).roundToInt() * 10).coerceIn(50, 150)) } }
        )
        GroupDivider()
        ToggleRow(
            title = "وضوح خطوط",
            subtitle = "حتی در سطح «اصلی»، فقط خطوط را شفاف می‌کند",
            checked = settings.linesBoost,
            onCheckedChange = { on -> onUpdateSettings { it.copy(linesBoost = on) } }
        )
    }
}

@Composable
fun ControlTabPane(
    settings: ReaderSettings,
    onUpdateSettings: ((ReaderSettings) -> ReaderSettings) -> Unit
) {
    SectionLabel("لمس و ورق‌زدن")
    SettingsGroup {
        if (settings.readerModeBook) {
            ToggleRow(
                title = "ورق‌زدن با لمس کناره‌ها",
                subtitle = "خاموش: ورق‌زدن فقط با کشیدن صفحه و ضربه فقط برای نوارها",
                checked = settings.tapPageTurn,
                onCheckedChange = { on -> onUpdateSettings { it.copy(tapPageTurn = on) } }
            )
            GroupDivider()
            ToggleRow(
                title = "وارونه‌کردن جهت ورق‌زدن",
                subtitle = "کناره‌ها در حالت کتابی معکوس می‌شوند",
                checked = settings.tapSwap,
                onCheckedChange = { on -> onUpdateSettings { it.copy(tapSwap = on) } }
            )
            GroupDivider()
            ToggleRow(
                title = "انیمیشن ورق‌زدن",
                subtitle = "خاموش: جابه‌جایی آنی",
                checked = settings.smoothPaging,
                onCheckedChange = { on -> onUpdateSettings { it.copy(smoothPaging = on) } }
            )
            GroupDivider()
        }
        ToggleRow(
            title = "بزرگ‌نمایی با دوبار لمس",
            subtitle = "خاموش: لمس بدون تأخیر",
            checked = settings.doubleTapZoom,
            onCheckedChange = { on -> onUpdateSettings { it.copy(doubleTapZoom = on) } }
        )
        if (!settings.readerModeBook) {
            GroupDivider()
            ToggleRow(
                title = "لمس بالا و پایین برای اسکرول",
                subtitle = "در حالت اسکرول، یک صفحه‌نمایش جلو یا عقب می‌رود",
                checked = settings.tapScroll,
                onCheckedChange = { on -> onUpdateSettings { it.copy(tapScroll = on) } }
            )
        }
    }

    SectionLabel("نوارها و صفحه‌نمایش")
    SettingsGroup {
        if (!settings.readerModeBook) {
            ToggleRow(
                title = "پنهان‌شدن خودکار نوارها",
                subtitle = "با اسکرول رو به پایین پنهان و با برگشت دوباره نمایان می‌شوند",
                checked = settings.autoHideUI,
                onCheckedChange = { on -> onUpdateSettings { it.copy(autoHideUI = on) } }
            )
            GroupDivider()
        }
        ToggleRow(
            title = "روشن‌ماندن صفحه",
            subtitle = "در حین مطالعه صفحه خاموش نمی‌شود",
            checked = settings.keepAwake,
            onCheckedChange = { on -> onUpdateSettings { it.copy(keepAwake = on) } }
        )
    }

    SectionLabel("راحتی و عملکرد")
    SettingsGroup {
        ToggleRow(
            title = "کاهش انیمیشن‌ها",
            subtitle = "حرکت‌های تزئینی کمتر برای دستگاه‌های ضعیف‌تر",
            checked = settings.reduceMotion,
            onCheckedChange = { on -> onUpdateSettings { it.copy(reduceMotion = on) } }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.ExtraBold,
        color = TextMuted,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard(RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 4.dp),
        content = content
    )
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
            Text(subtitle, fontSize = 10.5.sp, color = TextMuted, lineHeight = 16.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Accent600,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0x26FFFFFF),
                uncheckedBorderColor = BorderSubtle
            ),
            modifier = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier
        )
    }
}

@Composable
private fun SliderRow(
    title: String,
    subtitle: String? = null,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                if (!subtitle.isNullOrEmpty()) {
                    Text(subtitle, fontSize = 10.5.sp, color = TextMuted)
                }
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x1FA855F7))
                    .border(1.dp, BorderMedium, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(valueLabel, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Accent300)
            }
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = Accent400,
                activeTrackColor = Accent500,
                inactiveTrackColor = Color(0x1AFFFFFF)
            )
        )
    }
}

@Composable
private fun <T> SegmentedRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x47000000))
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .glassCard(RoundedCornerShape(10.dp), active = active)
                    .clickable { onSelect(value) }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (active) TextPrimary else TextSecondary
                )
            }
        }
    }
}
