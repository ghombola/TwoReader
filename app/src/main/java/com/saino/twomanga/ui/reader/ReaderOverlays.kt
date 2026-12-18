package com.saino.twomanga.ui.reader

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saino.twomanga.data.ComicEntity
import com.saino.twomanga.data.ReminderMode
import com.saino.twomanga.reader.engine.NaturalSort
import com.saino.twomanga.ui.theme.Accent200
import com.saino.twomanga.ui.theme.Accent300
import com.saino.twomanga.ui.theme.Accent400
import com.saino.twomanga.ui.theme.Accent500
import com.saino.twomanga.ui.theme.Accent600
import com.saino.twomanga.ui.theme.Accent700
import com.saino.twomanga.ui.theme.Accent800
import com.saino.twomanga.ui.theme.AuroraBackground
import com.saino.twomanga.ui.theme.BorderMedium
import com.saino.twomanga.ui.theme.BorderStrong
import com.saino.twomanga.ui.theme.DangerBg
import com.saino.twomanga.ui.theme.DangerBorder
import com.saino.twomanga.ui.theme.DangerRed
import com.saino.twomanga.ui.theme.TextMuted
import com.saino.twomanga.ui.theme.TextPrimary
import com.saino.twomanga.ui.theme.TextSecondary
import com.saino.twomanga.ui.theme.liquidGlass

@Composable
fun BootOverlay(
    visible: Boolean,
    stage: String,
    progress: Float,
    error: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(animationSpec = tween(320))
    ) {
        val transition = rememberInfiniteTransition(label = "boot_float")
        val floatY by transition.animateFloat(
            initialValue = 0f,
            targetValue = -10f,
            animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
            label = "boot_y"
        )
        val rot by transition.animateFloat(
            initialValue = -5f,
            targetValue = -2f,
            animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
            label = "boot_rot"
        )

        AuroraBackground(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .liquidGlass(RoundedCornerShape(32.dp), strong = true)
                        .padding(horizontal = 28.dp, vertical = 34.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TWOREADER · READER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.6.sp,
                        color = Accent300
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .graphicsLayer { translationY = floatY }
                            .rotate(rot)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF513180), Color(0xFF24103F))))
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = Accent200,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "یک فصل تازه، یک جهان تازه",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "تصویرها آماده می‌شوند؛ داستان منتظر توست.",
                        fontSize = 11.5.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    if (error != null) {
                        Text(
                            text = error,
                            fontSize = 12.sp,
                            color = DangerRed,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(containerColor = Accent600)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تلاش مجدد")
                            }
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF))
                            ) {
                                Text("بازگشت", color = TextPrimary)
                            }
                        }
                    } else {
                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0.07f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape),
                            color = Accent400,
                            trackColor = Color(0x14FFFFFF)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stage,
                            fontSize = 11.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ZoomOverlay(
    bitmap: Bitmap?,
    loading: Boolean,
    colorFilter: ColorFilter?,
    onClose: () -> Unit
) {
    var scale by remember(bitmap) { mutableFloatStateOf(1f) }
    var offset by remember(bitmap) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize(1, 1)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB07040D))
            .onSizeChanged { containerSize = it }
            .pointerInput(bitmap) {
                detectTapGestures(
                    onDoubleTap = { tap ->
                        if (scale > 1.2f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            val nextScale = 2.6f
                            val cx = containerSize.width / 2f
                            val cy = containerSize.height / 2f
                            val dx = (cx - tap.x) * (nextScale - 1f)
                            val dy = (cy - tap.y) * (nextScale - 1f)
                            val maxX = containerSize.width * (nextScale - 1f) / 2f
                            val maxY = containerSize.height * (nextScale - 1f) / 2f
                            scale = nextScale
                            offset = Offset(dx.coerceIn(-maxX, maxX), dy.coerceIn(-maxY, maxY))
                        }
                    }
                )
            }
            .pointerInput(bitmap) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val nextScale = (scale * zoom).coerceIn(1f, 5f)
                    val maxX = containerSize.width * (nextScale - 1f) / 2f
                    val maxY = containerSize.height * (nextScale - 1f) / 2f
                    val newOffset = if (nextScale <= 1.02f) Offset.Zero else Offset(
                        (offset.x + pan.x).coerceIn(-maxX, maxX),
                        (offset.y + pan.y).coerceIn(-maxY, maxY)
                    )
                    scale = nextScale
                    offset = newOffset
                }
            }
    ) {
        if (loading || bitmap == null) {
            CircularProgressIndicator(
                color = Accent400,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "بزرگ‌نمایی تصویر",
                contentScale = ContentScale.Fit,
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    }
            )
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
                .size(48.dp)
                .liquidGlass(CircleShape, strong = true)
                .testTag("zoom_close_button")
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "بستن بزرگ‌نمایی", tint = TextPrimary)
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
                .liquidGlass(CircleShape, strong = true)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "دوبار لمس: زوم · دو انگشت: جابه‌جایی و زوم",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun ReminderAlertDialog(
    reminderMode: ReminderMode,
    reminderLabel: String,
    configuredMinutes: Int,
    onContinueSame: () -> Unit,
    onApplyMinutes: (Int) -> Unit,
    onDisable: () -> Unit,
    onSaveAndExit: () -> Unit
) {
    var minutesStr by remember(configuredMinutes) { mutableStateOf(configuredMinutes.toString()) }
    val title = reminderLabel.ifBlank {
        if (reminderMode == ReminderMode.CLOCK) "زمان انجام کار رسیده" else "وقت استراحته"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC702030A))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .liquidGlass(RoundedCornerShape(26.dp), strong = true)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0x3DA855F7), Color(0x147C3AED))))
                    .border(1.dp, BorderStrong, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = Accent200, modifier = Modifier.size(34.dp))
            }

            Text(
                text = if (reminderMode == ReminderMode.CLOCK) "تایمر شخصی" else "یادآور مطالعه",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Accent300
            )
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (reminderMode == ReminderMode.CLOCK) {
                    "زمان تنظیم‌شدهٔ تایمر شخصی شما به پایان رسید."
                } else {
                    "زمان استراحت چشم فرا رسیده است. چند لحظه به چشمانت استراحت بده."
                },
                fontSize = 12.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x1FFFFFFF))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("زمان تنظیم‌شده", fontSize = 12.sp, color = TextMuted)
                Text("${NaturalSort.toFaDigits(configuredMinutes)} دقیقه", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Accent200)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = minutesStr,
                    onValueChange = { raw -> minutesStr = raw.filter { it.isDigit() }.take(3) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent400,
                        unfocusedBorderColor = BorderMedium,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.width(88.dp)
                )
                Text("دقیقه", fontSize = 12.sp, color = TextMuted)
            }

            Button(
                onClick = onContinueSame,
                colors = ButtonDefaults.buttonColors(containerColor = Accent600),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("با همین زمان ادامه بده", fontWeight = FontWeight.ExtraBold, color = Color.White)
            }

            Button(
                onClick = {
                    val m = minutesStr.toIntOrNull()?.coerceIn(1, 240) ?: configuredMinutes
                    onApplyMinutes(m)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0x28A855F7)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("ثبت زمان جدید", fontWeight = FontWeight.Bold, color = Accent200)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onDisable,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x14FFFFFF)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("خاموش کردن", fontSize = 11.sp, color = TextSecondary)
                }
                Button(
                    onClick = onSaveAndExit,
                    colors = ButtonDefaults.buttonColors(containerColor = DangerBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .border(1.dp, DangerBorder, RoundedCornerShape(14.dp))
                ) {
                    Text("ذخیره و خروج", fontSize = 11.sp, color = DangerRed)
                }
            }
        }
    }
}

@Composable
fun ChapterEndCard(
    currentComic: ComicEntity,
    pageCount: Int,
    nextChapter: ComicEntity?,
    onGoNext: () -> Unit
) {
    val label = if (currentComic.chapterNumber > 0.0) NaturalSort.formatChapterFa(currentComic.chapterNumber) else currentComic.fileName
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .liquidGlass(RoundedCornerShape(28.dp), strong = true)
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0x4DA855F7), Color(0x2E7C3AED))))
                    .border(1.dp, BorderStrong, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = Accent200, modifier = Modifier.size(26.dp))
            }
            Text("پایان $label", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary, textAlign = TextAlign.Center)
            Text("${NaturalSort.toFaDigits(pageCount)} صفحه", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)

            if (nextChapter != null) {
                val nextLabel = if (nextChapter.chapterNumber > 0.0) {
                    "${NaturalSort.formatChapterFa(nextChapter.chapterNumber)} ‹"
                } else {
                    "${nextChapter.fileName} ‹"
                }
                Button(
                    onClick = onGoNext,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent600),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .height(48.dp)
                        .testTag("chapter_end_next_button")
                ) {
                    Text(nextLabel, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            } else {
                Text("آخرین چپتر موجود در کتابخانه", fontSize = 12.sp, color = TextMuted)
            }
        }
    }
}

@Composable
fun NextChapterFloatingCard(
    visible: Boolean,
    nextChapter: ComicEntity?,
    autoNextEnabled: Boolean,
    secondsRemaining: Int,
    progress: Float,
    onGoNow: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible && nextChapter != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (nextChapter == null) return@AnimatedVisibility
        val name = if (nextChapter.chapterNumber > 0.0) NaturalSort.formatChapterFa(nextChapter.chapterNumber) else nextChapter.fileName
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .liquidGlass(RoundedCornerShape(22.dp), strong = true)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0x2EA855F7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("‹", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Accent200)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Text(
                        text = if (autoNextEnabled) "ادامه در ${NaturalSort.toFaDigits(secondsRemaining)} ثانیه" else "برای ادامه آماده‌ای؟",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onGoNow,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent700),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("ادامهٔ مطالعه", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
                Button(
                    onClick = onCancel,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x1FFFFFFF)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("فعلاً نه", fontSize = 12.sp, color = TextSecondary)
                }
            }
            if (autoNextEnabled) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape),
                    color = Accent400,
                    trackColor = Color(0x22FFFFFF)
                )
            }
        }
    }
}

@Composable
fun ReaderCenterToasts(
    chapterToastText: String?,
    indicatorToastText: String?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = chapterToastText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Column(
                modifier = Modifier
                    .liquidGlass(RoundedCornerShape(24.dp), strong = true)
                    .padding(horizontal = 28.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("در حال بارگذاری", fontSize = 10.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(4.dp))
                Text(chapterToastText.orEmpty(), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Accent200)
            }
        }

        AnimatedVisibility(
            visible = indicatorToastText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 74.dp)
        ) {
            Box(
                modifier = Modifier
                    .liquidGlass(CircleShape, strong = true)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(indicatorToastText.orEmpty(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Accent200)
            }
        }
    }
}
