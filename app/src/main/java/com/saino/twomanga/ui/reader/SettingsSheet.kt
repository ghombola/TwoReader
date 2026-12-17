package com.saino.twomanga.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saino.twomanga.data.ReaderSettings
import com.saino.twomanga.ui.theme.Accent200
import com.saino.twomanga.ui.theme.Accent300
import com.saino.twomanga.ui.theme.BorderMedium
import com.saino.twomanga.ui.theme.BorderStrong
import com.saino.twomanga.ui.theme.BorderSubtle
import com.saino.twomanga.ui.theme.DangerBg
import com.saino.twomanga.ui.theme.DangerBorder
import com.saino.twomanga.ui.theme.DangerRed
import com.saino.twomanga.ui.theme.GlassBorderSoft
import com.saino.twomanga.ui.theme.TextMuted
import com.saino.twomanga.ui.theme.TextPrimary
import com.saino.twomanga.ui.theme.TextSecondary
import com.saino.twomanga.ui.theme.glassCard
import com.saino.twomanga.ui.theme.liquidGlass

enum class SettingsTab(val labelFa: String, val icon: ImageVector) {
    EXPERIENCE("تجربه", Icons.Rounded.AutoAwesome),
    READING("مطالعه", Icons.AutoMirrored.Rounded.MenuBook),
    COLOR("نور و رنگ", Icons.Rounded.Palette),
    IMAGE("کیفیت تصویر", Icons.Rounded.SmartButton),
    CONTROL("تعامل", Icons.Rounded.TouchApp)
}

@Composable
fun SettingsOverlay(
    state: ReaderUiState,
    onDismiss: () -> Unit,
    onToggleReaderMode: () -> Unit,
    onApplyPreset: (ExperiencePreset) -> Unit,
    onUpdateSettings: ((ReaderSettings) -> ReaderSettings) -> Unit,
    onResetAll: () -> Unit
) {
    var activeTab by remember { mutableStateOf(SettingsTab.EXPERIENCE) }
    val settings = state.settings

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC07040D))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .heightIn(max = 720.dp)
                .liquidGlass(RoundedCornerShape(28.dp), strong = true)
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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = Accent200)
                    Text(
                        text = "تنظیمات ریدر",
                        style = MaterialTheme.typography.titleMedium,
                        color = Accent200,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0x38A855F7), Color(0x227C3AED))))
                        .border(1.dp, BorderMedium, CircleShape)
                        .clickable(onClick = onToggleReaderMode)
                        .padding(horizontal = 12.dp)
                        .testTag("settings_mode_chip"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (settings.readerModeBook) "حالت کتابی" else "حالت اسکرول",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Accent200
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = TextSecondary)
                }
            }

            // 5-Tab Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x38000000))
                    .border(1.dp, GlassBorderSoft, RoundedCornerShape(20.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SettingsTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .glassCard(RoundedCornerShape(14.dp), active = selected)
                            .clickable { activeTab = tab }
                            .padding(horizontal = 2.dp, vertical = 6.dp)
                            .testTag("settings_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (selected) TextPrimary else TextMuted,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.labelFa,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) TextPrimary else TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    SettingsTab.EXPERIENCE -> ExperienceTabPane(
                        state = state,
                        onApplyPreset = onApplyPreset,
                        onUpdateSettings = onUpdateSettings
                    )
                    SettingsTab.READING -> ReadingTabPane(
                        state = state,
                        onUpdateSettings = onUpdateSettings
                    )
                    SettingsTab.COLOR -> ColorTabPane(
                        settings = settings,
                        onUpdateSettings = onUpdateSettings
                    )
                    SettingsTab.IMAGE -> ImageQualityTabPane(
                        settings = settings,
                        onUpdateSettings = onUpdateSettings
                    )
                    SettingsTab.CONTROL -> ControlTabPane(
                        settings = settings,
                        onUpdateSettings = onUpdateSettings
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x2E000000))
                    .border(1.dp, BorderSubtle, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DangerBg)
                        .border(1.dp, DangerBorder, RoundedCornerShape(14.dp))
                        .clickable(onClick = onResetAll)
                        .testTag("settings_reset_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "بازگردانی به تنظیمات پیش‌فرض",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DangerRed
                    )
                }
            }
        }
    }
}
