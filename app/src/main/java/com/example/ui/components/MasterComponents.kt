package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudyLevel
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.LevelJftColor
import com.example.ui.theme.LevelN1Color
import com.example.ui.theme.LevelN2Color
import com.example.ui.theme.LevelN3Color
import com.example.ui.theme.LevelN4Color
import com.example.ui.theme.LevelN5Color
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SoftGold
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

fun levelAccentColor(level: StudyLevel): Color = when (level) {
    StudyLevel.N5 -> LevelN5Color
    StudyLevel.N4 -> LevelN4Color
    StudyLevel.N3 -> LevelN3Color
    StudyLevel.N2 -> LevelN2Color
    StudyLevel.N1 -> LevelN1Color
    StudyLevel.JFT -> LevelJftColor
}

@Composable
fun LevelColorBadge(
    level: StudyLevel,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp
) {
    val accent = levelAccentColor(level)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(accent.copy(alpha = 0.95f), accent.copy(alpha = 0.65f))
                )
            )
            .border(1.dp, OffWhite.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = level.code,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (level == StudyLevel.JFT) 13.sp else 18.sp
            ),
            color = DeepBlack,
            maxLines = 1
        )
    }
}

@Composable
fun AudioWaveformVisualizer(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 24,
    activeColor: Color = ChampagneGold,
    inactiveColor: Color = HairlineBorder
) {
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        val w = size.width
        val h = size.height
        val slot = w / barCount
        val barWidth = (slot * 0.52f).coerceAtLeast(3f)
        val centerY = h / 2f

        for (i in 0 until barCount) {
            val env = sin(PI * (i + 0.5) / barCount).toFloat().coerceAtLeast(0.18f)
            val wave = if (isActive) {
                (0.32f + 0.68f * abs(sin(phase + i * 0.55f))) * env
            } else {
                (0.22f + 0.25f * abs(sin(i * 0.8f))) * env
            }
            val barH = (h * wave).coerceIn(6f, h - 4f)
            val x = i * slot + (slot - barWidth) / 2f
            drawRoundRect(
                color = if (isActive) activeColor else inactiveColor,
                topLeft = Offset(x, centerY - barH / 2f),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun ScoreRingCanvas(
    scorePercent: Int,
    modifier: Modifier = Modifier,
    ringSize: Dp = 156.dp,
    label: String = "Nilai Akhir"
) {
    val clamped = scorePercent.coerceIn(0, 100)
    val sweep = 360f * (clamped / 100f)
    val ringColor = when {
        clamped >= 75 -> ChampagneGold
        clamped >= 50 -> SoftGold
        else -> CrimsonError
    }

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val strokePx = 12.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            // Track ring
            drawArc(
                color = HairlineBorder,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            // Progress ring
            drawArc(
                brush = Brush.sweepGradient(listOf(AntiqueGold, ringColor, SoftGold)),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$clamped",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 46.sp
                ),
                color = SoftGold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MutedGray
            )
        }
    }
}

@Composable
fun MonthlyCalendarGrid(
    year: Int,
    monthZeroBased: Int,
    activeDateKeys: Set<String>,
    todayKey: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val monthTitle = remember(year, monthZeroBased) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val monthName = cal.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale("id", "ID")) ?: ""
        "${monthName.replaceFirstChar { it.uppercase() }} $year"
    }

    val (leadingBlanks, daysInMonth) = remember(year, monthZeroBased) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // Sun=1..Sat=7
        val blanks = firstDayOfWeek - 1
        blanks to cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val dayLabels = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
    val cells = remember(leadingBlanks, daysInMonth) {
        List(leadingBlanks) { null } + (1..daysInMonth).toList()
    }
    val rows = remember(cells) { cells.chunked(7) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPreviousMonth) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Bulan sebelumnya", tint = SoftGold)
            }
            Text(
                text = monthTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SoftGold
            )
            IconButton(onClick = onNextMonth) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Bulan berikutnya", tint = SoftGold)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            dayLabels.forEach { d ->
                Text(
                    text = d,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ChampagneGold
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        rows.forEach { week ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (i in 0 until 7) {
                    val dayNum = week.getOrNull(i)
                    if (dayNum == null) {
                        Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                    } else {
                        val key = "%04d-%02d-%02d".format(Locale.US, year, monthZeroBased + 1, dayNum)
                        val isActive = key in activeDateKeys
                        val isToday = key == todayKey
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            shape = CircleShape,
                            color = when {
                                isToday -> ChampagneGold
                                isActive -> GoldWash
                                else -> NavyElevated.copy(alpha = 0.45f)
                            },
                            border = BorderStroke(
                                width = if (isToday || isActive) 1.dp else 0.dp,
                                color = when {
                                    isToday -> SoftGold
                                    isActive -> GoldBorder
                                    else -> Color.Transparent
                                }
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$dayNum",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isToday || isActive) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = when {
                                        isToday -> DeepBlack
                                        isActive -> SoftGold
                                        else -> OffWhite.copy(alpha = 0.78f)
                                    }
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
fun MasterBarChart(
    items: List<Pair<String, Int>>,
    modifier: Modifier = Modifier,
    barColor: Color = ChampagneGold,
    secondaryColor: Color = JadeSuccess
) {
    val maxVal = (items.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val count = items.size.coerceAtLeast(1)
            val slotW = size.width / count
            val barW = (slotW * 0.54f).coerceAtLeast(10f)
            val trackH = size.height - 12f
            items.forEachIndexed { idx, (_, value) ->
                val left = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = HairlineBorder,
                    topLeft = Offset(left, 6f),
                    size = Size(barW, trackH),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                val frac = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                if (frac > 0f) {
                    val fillH = (trackH * frac).coerceAtLeast(8f)
                    drawRoundRect(
                        color = if (idx % 2 == 0) barColor else secondaryColor,
                        topLeft = Offset(left, 6f + (trackH - fillH)),
                        size = Size(barW, fillH),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            items.forEach { (label, value) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("$value", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SoftGold)
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MutedGray, maxLines = 1)
                }
            }
        }
    }
}
