package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.ui.components.LevelColorBadge
import com.example.ui.components.LocalAssetSlotBox
import com.example.ui.components.MediaSlots
import com.example.ui.components.SectionHeader
import com.example.ui.components.levelAccentColor
import com.example.ui.components.loadUserProfileBitmap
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
    SPEAKING,
    CAREER,
    ANALYTICS,
    CALENDAR,
    NOTES,
    AI_SENSEI,
    NOTIFICATIONS,
    CERTIFICATE,
    ADMIN_PANEL
}

@Composable
fun HomeScreen(
    profile: UserProfileRecord?,
    activityDays: List<ActivityDayRecord>,
    weaknesses: List<WeaknessStatRecord>,
    srsCards: List<SrsCardRecord>,
    totalBankQuestions: Int,
    unreadNotificationCount: Int,
    isAdmin: Boolean,
    profilePhotoPath: String? = null,
    scheduleText: String = "Sen • Rab • Jum — 19:30",
    onLevelChange: (StudyLevel) -> Unit,
    onOpenQuick: (QuickDestination) -> Unit,
    onOpenLearning: () -> Unit,
    onOpenPractice: () -> Unit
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
    val userLevel = (totalXp / 1000) + 1
    val xpInLevel = totalXp % 1000
    val xpProgress = (xpInLevel.toFloat() / 1000f).coerceIn(0f, 1f)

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

    val firstName = remember(profile?.displayName) {
        profile?.displayName?.trim()?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() } ?: "Pembelajar"
    }

    val quickTools = remember(isAdmin) {
        buildList {
            add(Triple(QuickDestination.FLASHCARDS, "Flashcard SRS", Icons.Default.Style))
            add(Triple(QuickDestination.KANJI_WRITING, "Kanji & Coretan", Icons.Default.Draw))
            add(Triple(QuickDestination.SHADOWING, "Listening", Icons.Default.GraphicEq))
            add(Triple(QuickDestination.SPEAKING, "Speaking", Icons.Default.Mic))
            add(Triple(QuickDestination.READING, "Dokkai / Baca", Icons.AutoMirrored.Filled.MenuBook))
            add(Triple(QuickDestination.DICTIONARY, "Kamus JP–ID", Icons.Default.Search))
            add(Triple(QuickDestination.CAREER, "Kerja Jepang", Icons.Default.Work))
            add(Triple(QuickDestination.CALENDAR, "Kalender & Badge", Icons.Default.CalendarMonth))
            add(Triple(QuickDestination.ANALYTICS, "Analisis Skor", Icons.Default.Analytics))
            add(Triple(QuickDestination.CERTIFICATE, "Sertifikat", Icons.Default.Verified))
            add(Triple(QuickDestination.NOTES, "Catatan Pribadi", Icons.Default.WorkspacePremium))
            if (isAdmin) {
                add(Triple(QuickDestination.ADMIN_PANEL, "Panel Admin", Icons.Default.AdminPanelSettings))
            }
        }
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val avatarBitmap = remember(profilePhotoPath) { loadUserProfileBitmap(context, profilePhotoPath, maxDim = 256) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Greeting Header matching Midnight Gold Reference
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GoldWash)
                            .border(1.5.dp, ChampagneGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarBitmap != null) {
                            Image(
                                bitmap = avatarBitmap,
                                contentDescription = "Foto profil pengguna",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Avatar pengguna",
                                tint = SoftGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Halo, $firstName!",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "日本語 MASTER • Selamat belajar hari ini!",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGold
                        )
                    }
                }
                Box {
                    IconButton(
                        onClick = { onOpenQuick(QuickDestination.NOTIFICATIONS) },
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifikasi",
                            tint = SoftGold
                        )
                    }
                    if (unreadNotificationCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(ChampagneGold)
                                .border(1.dp, DeepBlack, CircleShape)
                        )
                    }
                }
            }
        }

        // Level & XP Progress Card
        item {
            GlassGoldCard(highlightBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(GoldWash)
                                .border(1.dp, GoldBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Lv.$userLevel",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = SoftGold
                        )
                    }
                    Text(
                        text = "$xpInLevel / 1.000 XP",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MutedGray
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { xpProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = ChampagneGold,
                    trackColor = HairlineBorder
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BentoMetricTile(
                        icon = Icons.Default.LocalFireDepartment,
                        value = "$streak",
                        label = "Streak",
                        accent = ChampagneGold,
                        modifier = Modifier.weight(1f)
                    )
                    BentoMetricTile(
                        icon = Icons.Default.Star,
                        value = "$totalXp",
                        label = "Total XP",
                        accent = SoftGold,
                        modifier = Modifier.weight(1f)
                    )
                    BentoMetricTile(
                        icon = Icons.Default.Verified,
                        value = "$accuracy%",
                        label = "Akurasi",
                        accent = JadeSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Daily Target Card (with golden gift accent like reference)
        item {
            GlassGoldCard(onClick = onOpenPractice) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Target Harian",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SoftGold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Kerjakan $dailyTarget soal hari ini ($todayAnswered / $dailyTarget soal)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { dailyProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (dailyProgress >= 1f) JadeSuccess else ChampagneGold,
                            trackColor = HairlineBorder
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GoldWash)
                            .border(1.dp, GoldBorder, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = "Target harian",
                            tint = if (dailyProgress >= 1f) JadeSuccess else ChampagneGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        // Editorial Banner + AI Sensei CTA
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, GoldBorder, RoundedCornerShape(22.dp))
            ) {
                LocalAssetSlotBox(
                    slotFileName = MediaSlots.BANNER_UTAMA,
                    contentDescription = "Banner utama 日本語 MASTER",
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxSize(),
                    fallback = {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_midnight_gold),
                            contentDescription = "Lanskap Gunung Fuji Midnight Gold",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to DeepBlack.copy(alpha = 0.92f),
                                0.62f to DeepBlack.copy(alpha = 0.62f),
                                1f to DeepBlack.copy(alpha = 0.25f)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    GoldPillBadge(text = "${activeLevel.title} • ${activeLevel.subtitleId}")
                    Text(
                        text = "Jembatanmu Menuju Jepang",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = OffWhite
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldPrimaryButton(
                            text = "Belajar Sekarang",
                            onClick = onOpenLearning,
                            icon = Icons.Default.PlayArrow,
                            modifier = Modifier.weight(1f),
                            testTag = "home_continue_button"
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DeepBlack.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, GoldBorder),
                            modifier = Modifier
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenQuick(QuickDestination.AI_SENSEI) }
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

        // Materi Terakhir & Rekomendasi Berikutnya
        item {
            SectionHeader(title = "Materi Terakhir")
        }
        item {
            GlassGoldCard(onClick = onOpenLearning) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LevelColorBadge(level = activeLevel, size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.lastLessonTitle ?: "${activeLevel.title} • Unit 1",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeLevel.descriptionId,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    GoldPillBadge(text = "Lanjut →", backgroundColor = ChampagneGold, contentColor = DeepBlack, borderColor = SoftGold)
                }
            }
        }

        item {
            SectionHeader(title = "Rekomendasi Berikutnya")
        }
        item {
            GlassGoldCard(onClick = onOpenPractice) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GoldWash)
                            .border(1.dp, GoldBorder, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (weakestCategory != null) {
                                "Perkuat $weakestCategory (${activeLevel.code})"
                            } else {
                                "Latihan $totalBankQuestions Soal Aktif"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = OffWhite
                        )
                        Text(
                            text = "Kartu SRS jatuh tempo: $dueCardsCount • Bank soal tanpa duplikat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Mulai",
                        tint = ChampagneGold
                    )
                }
            }
        }

        // Jadwal Belajar Card
        item {
            GlassGoldCard(onClick = { onOpenQuick(QuickDestination.CALENDAR) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GoldWash)
                            .border(1.dp, GoldBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = "Jadwal belajar", tint = ChampagneGold, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Jadwal Belajar", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SoftGold)
                        Text(scheduleText, style = MaterialTheme.typography.bodySmall, color = OffWhite.copy(alpha = 0.88f))
                    }
                    GoldPillBadge(text = "Atur →")
                }
            }
        }

        // Active Level Quick Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Pilih Level Cepat")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StudyLevel.entries) { lvl ->
                        val selected = lvl == activeLevel
                        val accent = levelAccentColor(lvl)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onLevelChange(lvl) }
                                .testTag("level_chip_${lvl.code.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) accent else NavyElevated,
                            border = BorderStroke(1.dp, if (selected) OffWhite.copy(alpha = 0.5f) else HairlineBorder)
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

        // Full Studio Grid
        item {
            SectionHeader(title = "Studio & Fitur Lengkap")
        }
        items(quickTools.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { (dest, label, icon) ->
                    QuickModuleCard(
                        title = label,
                        icon = icon,
                        badge = when {
                            dest == QuickDestination.FLASHCARDS && dueCardsCount > 0 -> "$dueCardsCount due"
                            dest == QuickDestination.ADMIN_PANEL -> "ADMIN"
                            else -> null
                        },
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
private fun BentoMetricTile(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MidnightNavy)
            .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = OffWhite,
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
