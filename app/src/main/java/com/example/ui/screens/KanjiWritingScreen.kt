package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KanjiData
import com.example.ui.components.GlassGoldCard
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SoftGold
import kotlin.math.hypot

@Composable
fun KanjiWritingScreen(
    onBack: () -> Unit,
    onSpeakJapanese: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedIndex by remember { mutableIntStateOf(0) }
    val kanji = KanjiData.items[selectedIndex]
    val userStrokes = remember(selectedIndex) { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember(selectedIndex) { mutableStateOf<List<Offset>>(emptyList()) }
    var showGuide by remember { mutableStateOf(true) }
    var feedbackText by remember(selectedIndex) { mutableStateOf<String?>(null) }

    val animProgress = remember { Animatable(0f) }
    var animating by remember { mutableStateOf(false) }

    LaunchedEffect(animating, selectedIndex) {
        if (animating) {
            animProgress.snapTo(0f)
            animProgress.animateTo(
                targetValue = kanji.strokes.size.toFloat(),
                animationSpec = tween(durationMillis = (kanji.strokes.size * 700).coerceAtLeast(1000))
            )
            animating = false
        } else {
            animProgress.snapTo(kanji.strokes.size.toFloat())
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Kanji Writing Studio",
            subtitle = "Urutan coretan, animasi, & latihan menulis",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(KanjiData.items.indices.toList()) { idx ->
                        val item = KanjiData.items[idx]
                        val selected = idx == selectedIndex
                        Surface(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedIndex = idx },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ChampagneGold else NavyElevated,
                            border = BorderStroke(1.dp, if (selected) SoftGold else HairlineBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = item.character,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) DeepBlack else OffWhite
                                )
                            }
                        }
                    }
                }
            }

            item {
                GlassGoldCard(highlightBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(MidnightNavy)
                                .border(1.5.dp, GoldBorder, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = kanji.character,
                                fontSize = 46.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftGold
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            GoldPillBadge(text = "${kanji.level.title} • ${kanji.strokeCount} coretan")
                            Spacer(Modifier.height(6.dp))
                            Text(kanji.meaningId, style = MaterialTheme.typography.titleLarge, color = OffWhite)
                            Spacer(Modifier.height(4.dp))
                            Text("Onyomi: ${kanji.onyomi}", style = MaterialTheme.typography.bodySmall, color = SoftGold)
                            Text("Kunyomi: ${kanji.kunyomi}", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                        }
                        IconButton(onClick = { onSpeakJapanese(kanji.exampleWords.firstOrNull()?.first ?: kanji.character) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Putar pelafalan", tint = ChampagneGold)
                        }
                    }
                }
            }

            // Interactive Stroke Pad
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MidnightNavy)
                        .border(1.5.dp, GoldBorder, RoundedCornerShape(22.dp))
                        .pointerInput(selectedIndex) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    currentStroke = listOf(offset)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentStroke = currentStroke + change.position
                                },
                                onDragEnd = {
                                    if (currentStroke.size >= 2) {
                                        userStrokes.add(currentStroke)
                                    }
                                    currentStroke = emptyList()
                                }
                            )
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Traditional 4-quadrant calligraphy grid
                        val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 12f))
                        drawLine(HairlineBorder, Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = 2f, pathEffect = dash)
                        drawLine(HairlineBorder, Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 2f, pathEffect = dash)

                        // Animated guide strokes
                        if (showGuide) {
                            kanji.strokes.forEachIndexed { sIdx, stroke ->
                                val progress = (animProgress.value - sIdx).coerceIn(0f, 1f)
                                if (progress > 0f && stroke.points.size >= 2) {
                                    val path = Path()
                                    val totalSegs = stroke.points.size - 1
                                    val scaled = progress * totalSegs
                                    val first = stroke.points.first()
                                    path.moveTo(first.first * w, first.second * h)
                                    for (i in 0 until totalSegs) {
                                        val segProg = (scaled - i).coerceIn(0f, 1f)
                                        if (segProg <= 0f) break
                                        val a = stroke.points[i]
                                        val b = stroke.points[i + 1]
                                        val x = (a.first + (b.first - a.first) * segProg) * w
                                        val y = (a.second + (b.second - a.second) * segProg) * h
                                        path.lineTo(x, y)
                                    }
                                    drawPath(
                                        path = path,
                                        color = ChampagneGold.copy(alpha = 0.28f),
                                        style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                    // Start dot marker
                                    drawCircle(
                                        color = SoftGold.copy(alpha = 0.65f),
                                        radius = 10f,
                                        center = Offset(first.first * w, first.second * h)
                                    )
                                }
                            }
                        }

                        // User strokes in luminous champagne gold
                        (userStrokes + listOf(currentStroke)).forEach { pts ->
                            if (pts.size >= 2) {
                                val path = Path().apply {
                                    moveTo(pts.first().x, pts.first().y)
                                    pts.drop(1).forEach { lineTo(it.x, it.y) }
                                }
                                drawPath(
                                    path = path,
                                    color = SoftGold,
                                    style = Stroke(width = 18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                    }

                    Text(
                        text = "${userStrokes.size} / ${kanji.strokeCount} coretan",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    )
                }
            }

            // Urutan Coretan (progressive stroke step thumbnails)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Urutan Coretan (${kanji.strokes.size} langkah)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = SoftGold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(kanji.strokes.indices.toList()) { stepIdx ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightNavy,
                                border = BorderStroke(1.dp, GoldBorder),
                                modifier = Modifier.size(62.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                        val cw = size.width
                                        val ch = size.height
                                        for (s in 0..stepIdx) {
                                            val pts = kanji.strokes[s].points
                                            if (pts.size >= 2) {
                                                val path = Path().apply {
                                                    moveTo(pts.first().first * cw, pts.first().second * ch)
                                                    pts.drop(1).forEach { lineTo(it.first * cw, it.second * ch) }
                                                }
                                                drawPath(
                                                    path = path,
                                                    color = if (s == stepIdx) ChampagneGold else OffWhite.copy(alpha = 0.45f),
                                                    style = Stroke(width = if (s == stepIdx) 5.5f else 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${stepIdx + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = SoftGold,
                                        modifier = Modifier.align(Alignment.TopStart).padding(start = 5.dp, top = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldOutlineButton(
                        text = "Animasi",
                        onClick = { showGuide = true; animating = true },
                        icon = Icons.Default.PlayArrow,
                        modifier = Modifier.weight(1f)
                    )
                    GoldOutlineButton(
                        text = "Undo",
                        onClick = { if (userStrokes.isNotEmpty()) userStrokes.removeAt(userStrokes.lastIndex) },
                        icon = Icons.AutoMirrored.Filled.Undo,
                        modifier = Modifier.weight(0.8f)
                    )
                    GoldOutlineButton(
                        text = "Hapus",
                        onClick = { userStrokes.clear(); feedbackText = null },
                        icon = Icons.Default.DeleteOutline,
                        modifier = Modifier.weight(0.85f)
                    )
                }
            }

            item {
                GoldPrimaryButton(
                    text = "Periksa Urutan Coretan",
                    onClick = {
                        feedbackText = if (userStrokes.size != kanji.strokeCount) {
                            "Jumlah coretan saat ini ${userStrokes.size}, target Kanji 「${kanji.character}」 adalah ${kanji.strokeCount} coretan."
                        } else {
                            // Compare normalized start points roughly with guide strokes
                            var matched = 0
                            userStrokes.forEachIndexed { idx, pts ->
                                val expected = kanji.strokes[idx].points.first()
                                val firstPt = pts.first()
                                // Rough sanity check in pad bounds (normalized approx 0..1 using max coord)
                                val maxCoord = maxOf(
                                    userStrokes.flatten().maxOfOrNull { maxOf(it.x, it.y) } ?: 1f,
                                    1f
                                )
                                val d = hypot((firstPt.x / maxCoord) - expected.first, (firstPt.y / maxCoord) - expected.second)
                                if (d < 0.45f) matched++
                            }
                            if (matched >= kanji.strokeCount - 1) {
                                "Bagus! Jumlah & urutan awal coretan (${matched}/${kanji.strokeCount}) sangat mendekati standar."
                            } else {
                                "Jumlah coretan tepat (${kanji.strokeCount}), tetapi coba ikuti titik awal emas pada animasi untuk urutan yang lebih akurat."
                            }
                        }
                    },
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!feedbackText.isNullOrBlank()) {
                item {
                    GlassGoldCard(highlightBorder = true) {
                        Text(feedbackText!!, style = MaterialTheme.typography.bodySmall, color = JadeSuccess)
                    }
                }
            }

            item {
                GlassGoldCard {
                    Text("Contoh Kosakata", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SoftGold)
                    Spacer(Modifier.height(8.dp))
                    kanji.exampleWords.forEach { (word, reading, meaning) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("$word ($reading)", style = MaterialTheme.typography.bodyMedium, color = OffWhite)
                                Text(meaning, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                            }
                            IconButton(onClick = { onSpeakJapanese(word) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Putar $word", tint = ChampagneGold)
                            }
                        }
                    }
                }
            }
        }
    }
}
