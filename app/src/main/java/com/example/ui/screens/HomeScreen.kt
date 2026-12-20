package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.QuestionBank
import com.example.data.SkillCategory
import com.example.data.StudyLevel
import com.example.firebase.ActivityDayRecord
import com.example.firebase.SrsCardRecord
import com.example.firebase.UserProfileRecord
import com.example.firebase.WeaknessStatRecord
import com.example.ui.components.GlassGoldCard
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SoftGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class QuickDestination {
    DICTIONARY,
    KANJI_WRITING,
    FLASHCARDS,
    READING,
    SHADOWING,
    CAREER,
    ANALYTICS,
    CALENDAR,
    NOTES
}

@Composable
fun HomeScreen(
    profile: UserProfileRecord?,
    activityDays: List<ActivityDayRecord>,
    weaknesses: List<WeaknessStatRecord>,
    srsCards: List<SrsCardRecord>,
    onLevelChange: (StudyLevel) -> Unit,
    onOpenQuick: (QuickDestination) -> Unit,
    onOpenLearning: () -> Unit,
    onOpenPractice: () -> Unit,
    onOpenAiSensei: () -> Unit
) {
    val activeLevel = remember(profile?.activeLevel) {
        StudyLevel.entries.firstOrNull { it.code == profile?.activeLevel } ?: StudyLevel.N5
    }
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val todayAnswered = remember(activityDays, todayKey) {
        activityDays.firstOrNull { it.dateKey == todayKey }?.questionsAnswered?.toInt() ?: 0
    }
    val dailyTarget = (profile?.dailyTargetQuestions?.toInt() ?: 20).coerceAtLeast(1)
    val dailyProgress = (todayAnswered.toFloat() / dailyTarget.toFloat()).coerceIn(0f, 1f)

    val totalAnswered = profile?.totalAnswered?.toInt() ?: 0
    val totalCorrect = profile?.totalCorrect?.toInt() ?: 0
    val accuracy = if (totalAnswered > 0) (totalCorrect * 100) / totalAnswered else 0
    val streak = profile?.streakDays?.toInt() ?: 0
    val totalXp = profile?.totalXp?.toInt() ?: 0
    val realQuestionCount = remember { QuestionBank.allQuestions.size }
    val dueCardsCount = remember(srsCards) {
        val now = System.currentTimeMillis()
        srsCards.count { it.nextReviewAtMillis <= now }
    }

    val weakestCategory = remember(weaknesses) {
        weaknesses
            .filter { it.attemptCount >= 2 }
            .maxByOrNull { it.wrongCount.toFloat() / it.attemptCount.toFloat() }
            ?.let { stat ->
                SkillCategory.entries.firstOrNull { it.code == stat.category }?.labelId ?: stat.category
            }
    }

    val quickTools = remember {
        listOf(
            Triple(QuickDestination.FLASHCARDS, "Smart Review", Icons.Default.Style),
            Triple(QuickDestination.KANJI_WRITING, "Kanji Writing", Icons.Default.Draw),
            Triple(QuickDestination.DICTIONARY, "Smart Kamus", Icons.Default.Search),
            Triple(QuickDestination.READING, "Reading Mode", Icons.AutoMirrored.Filled.MenuBook),
            Triple(QuickDestination.SHADOWING, "Shadowing", Icons.Default.GraphicEq),
            Triple(QuickDestination.CAREER, "Karier Jepang", Icons.Default.Work),
            Triple(QuickDestination.ANALYTICS, "Weakness Lab", Icons.Default.Analytics),
            Triple(QuickDestination.CALENDAR, "Kalender & Badge", Icons.Default.CalendarMonth)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial Midnight Gold Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(214.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, GoldBorder, RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_midnight_gold),
                    contentDescription = "Banner Gunung Fuji Midnight Gold",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to DeepBlack.copy(alpha = 0.92f),
                                0.58f to DeepBlack.copy(alpha = 0.65f),
                                1f to DeepBlack.copy(alpha = 0.25f)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoldPillBadge(text = "${activeLevel.title} • ${activeLevel.subtitleId}")
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DeepBlack.copy(alpha = 0.7f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "$streak hari",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SoftGold
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "NIHONVERSE",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = ChampagneGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Selamat datang, ${profile?.displayName?.split(" ")?.firstOrNull() ?: "Pembelajar"}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Master Japanese. Unlock Your Future.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftGold.copy(alpha = 0.9f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldPrimaryButton(
                            text = "Lanjutkan Belajar",
                            onClick = onOpenLearning,
                            icon = Icons.Default.PlayArrow,
                            modifier = Modifier.weight(1f),
                            testTag = "home_continue_button"
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DeepBlack.copy(alpha = 0.72f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldBorder),
                            modifier = Modifier
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenAiSensei)
                                .testTag("home_ai_sensei_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "AI Sensei", tint = SoftGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sensei", style = MaterialTheme.typography.labelLarge, color = SoftGold)
                            }
                        }
                    }
                }
            }
        }

        // Active Level Quick Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Level Aktif")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StudyLevel.entries) { lvl ->
                        val selected = lvl == activeLevel
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onLevelChange(lvl) }
                                .testTag("level_chip_${lvl.code.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) ChampagneGold else NavyElevated,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (selected) SoftGold else HairlineBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = lvl.code,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) DeepBlack else OffWhite
                                )
                                Text(
                                    text = "${QuestionBank.countByLevel(lvl)} soal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) DeepBlack.copy(alpha = 0.72f) else MutedGray
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Target & Performance Bento Card
        item {
            GlassGoldCard(highlightBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(90.dp)) {
                        Canvas(modifier = Modifier.size(84.dp)) {
                            drawArc(
                                color = HairlineBorder,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = ChampagneGold,
                                startAngle = -90f,
                                sweepAngle = 360f * dailyProgress,
                                useCenter = false,
                                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${(dailyProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SoftGold
                            )
                            Text(
                                text = "Harian",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedGray
                            )
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Target Harian: $todayAnswered / $dailyTarget soal",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = OffWhite
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatTile("Dijawab", "$totalAnswered", Modifier.weight(1f))
                            MiniStatTile("Akurasi", "$accuracy%", Modifier.weight(1f), JadeSuccess)
                            MiniStatTile("XP", "$totalXp", Modifier.weight(1f), SoftGold)
                        }
                        LinearProgressIndicator(
                            progress = { dailyProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = ChampagneGold,
                            trackColor = HairlineBorder
                        )
                    }
                }
            }
        }

        // Recommendation & Last Studied
        item {
            GlassGoldCard(onClick = onOpenPractice) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        GoldPillBadge(text = "REKOMENDASI BELAJAR")
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (weakestCategory != null) {
                                "Perkuat $weakestCategory di ${activeLevel.title}"
                            } else {
                                "Mulai evaluasi ${activeLevel.title} sekarang"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Bank soal aktif saat ini: $realQuestionCount soal terkurasi (tanpa duplikat). Kartu SRS jatuh tempo: $dueCardsCount.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray
                        )
                        if (!profile?.lastLessonTitle.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Terakhir dipelajari: ${profile?.lastLessonTitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GoldWash)
                            .border(1.dp, GoldBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Mulai", tint = SoftGold)
                    }
                }
            }
        }

        // Quick Module Access Grid (2 columns x 4 rows)
        item {
            SectionHeader(title = "Studio & Modul Lengkap")
        }
        items(quickTools.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { (dest, label, icon) ->
                    QuickModuleCard(
                        title = label,
                        icon = icon,
                        badge = if (dest == QuickDestination.FLASHCARDS && dueCardsCount > 0) "$dueCardsCount due" else null,
                        onClick = { onOpenQuick(dest) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = OffWhite
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MidnightNavy)
            .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp))
            .padding(vertical = 6.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedGray,
            maxLines = 1
        )
    }
}

@Composable
private fun QuickModuleCard(
    title: String,
    icon: ImageVector,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassGoldCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GoldWash)
                    .border(1.dp, GoldBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = ChampagneGold, modifier = Modifier.size(20.dp))
            }
            if (badge != null) {
                GoldPillBadge(text = badge)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = OffWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
