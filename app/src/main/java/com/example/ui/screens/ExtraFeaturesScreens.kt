package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.ActivityDayRecord
import com.example.firebase.AnnouncementRecord
import com.example.firebase.ExamResultRecord
import com.example.firebase.PlanConfigRecord
import com.example.firebase.SrsCardRecord
import com.example.firebase.UserProfileRecord
import com.example.ui.components.GlassGoldCard
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JadeContainer
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SoftGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    profile: UserProfileRecord?,
    activityDays: List<ActivityDayRecord>,
    srsCards: List<SrsCardRecord>,
    announcements: List<AnnouncementRecord>,
    onOpenFlashcards: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val todayAnswered = remember(activityDays, todayKey) {
        activityDays.firstOrNull { it.dateKey == todayKey }?.questionsAnswered?.toInt() ?: 0
    }
    val dailyTarget = (profile?.dailyTargetQuestions?.toInt() ?: 20).coerceAtLeast(1)
    val remaining = (dailyTarget - todayAnswered).coerceAtLeast(0)
    val dueCards = remember(srsCards) {
        val now = System.currentTimeMillis()
        srsCards.count { it.nextReviewAtMillis <= now }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Notifikasi & Pengumuman",
            subtitle = "Pengingat target harian & info resmi platform",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionHeader(title = "Pengingat Belajar Anda") }

            item {
                GlassGoldCard(highlightBorder = remaining > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(GoldWash).border(1.dp, GoldBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (remaining == 0) Icons.Default.CheckCircle else Icons.Default.Notifications,
                                contentDescription = null,
                                tint = if (remaining == 0) JadeSuccess else ChampagneGold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (remaining == 0) "Target Harian Tercapai!" else "Sisa $remaining soal lagi hari ini",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = OffWhite
                            )
                            Text(
                                text = "Progres hari ini: $todayAnswered / $dailyTarget soal. Pertahankan konsistensi Anda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGray
                            )
                        }
                    }
                }
            }

            if (dueCards > 0) {
                item {
                    GlassGoldCard(onClick = onOpenFlashcards) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(GoldWash).border(1.dp, GoldBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Style, contentDescription = null, tint = ChampagneGold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("$dueCards Kartu Flashcard Jatuh Tempo", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SoftGold)
                                Text("Ketuk untuk membuka Smart Review (SRS) sekarang.", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                            }
                        }
                    }
                }
            }

            item {
                GlassGoldCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(GoldWash).border(1.dp, GoldBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = ChampagneGold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Streak Belajar: ${profile?.streakDays ?: 0} hari", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = OffWhite)
                            Text("Selesaikan minimal 1 sesi latihan setiap hari agar streak tidak putus.", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                        }
                    }
                }
            }

            item { SectionHeader(title = "Pengumuman Admin") }

            if (announcements.isEmpty()) {
                item {
                    GlassGoldCard {
                        Text(
                            text = "Belum ada pengumuman baru dari pengelola 日本語 MASTER.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray
                        )
                    }
                }
            } else {
                items(announcements, key = { it.id.ifBlank { it.title } }) { ann ->
                    GlassGoldCard(highlightBorder = ann.pinned) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SoftGold)
                                    if (ann.pinned) GoldPillBadge(text = "DISENAT")
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(ann.body, style = MaterialTheme.typography.bodySmall, color = OffWhite.copy(alpha = 0.9f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumScreen(
    profile: UserProfileRecord?,
    planConfig: PlanConfigRecord?,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Akses Penuh — Gratis",
            subtitle = "Semua fitur 日本語 MASTER terbuka tanpa biaya",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassGoldCard(highlightBorder = true) {
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.size(64.dp).clip(CircleShape).background(JadeContainer).border(2.dp, JadeSuccess, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = JadeSuccess, modifier = Modifier.size(34.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        GoldPillBadge(
                            text = "100% GRATIS • TANPA LANGGANAN",
                            backgroundColor = JadeContainer,
                            contentColor = JadeSuccess,
                            borderColor = JadeSuccess.copy(alpha = 0.55f)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Semua Materi Terbuka Penuh",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = SoftGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Seluruh modul belajar, bank soal, simulasi ujian, studio suara, dan sertifikat internal dapat digunakan secara gratis tanpa paywall.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            item {
                GlassGoldCard(highlightBorder = true) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Fitur Aktif untuk Semua Pengguna", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SoftGold)
                        GoldPillBadge(text = "Rp 0")
                    }
                    Spacer(Modifier.height(10.dp))
                    FeatureCheckRow("Kurikulum JLPT N5–N1 & program JFT-Basic penuh", true)
                    FeatureCheckRow("Bank soal & simulasi ujian tanpa batas kuota harian", true)
                    FeatureCheckRow("Flashcard SRS, Kanji & urutan coretan, serta Kamus JP–ID", true)
                    FeatureCheckRow("Listening, Speaking (mikrofon ja-JP), Dokkai & Kerja Jepang", true)
                    FeatureCheckRow("Analisis skor, Kalender streak, & Sertifikat internal", true)
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NavyElevated,
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Text(
                        text = "Tidak ada biaya tersembunyi atau batas harian. Selamat belajar bahasa Jepang sampai mahir!",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGold.copy(alpha = 0.9f),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureCheckRow(text: String, highlighted: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Star,
            contentDescription = null,
            tint = if (highlighted) ChampagneGold else MutedGray,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = if (highlighted) OffWhite else MutedGray)
    }
}

@Composable
fun CertificateScreen(
    profile: UserProfileRecord?,
    examResults: List<ExamResultRecord>,
    onIssueCertificate: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val totalAnswered = profile?.totalAnswered?.toInt() ?: 0
    val totalCorrect = profile?.totalCorrect?.toInt() ?: 0
    val accuracy = if (totalAnswered > 0) (totalCorrect * 100) / totalAnswered else 0
    val totalXp = profile?.totalXp?.toInt() ?: 0
    val todayLabel = remember { SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date()) }
    val eligible = examResults.isNotEmpty() || totalAnswered >= 5

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Sertifikat Internal",
            subtitle = "Bukti pencapaian internal 日本語 MASTER",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(listOf(MidnightNavy, DeepBlack, MidnightNavy))
                        )
                        .border(2.dp, ChampagneGold, RoundedCornerShape(22.dp))
                        .padding(6.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                        // Decorative inner gold double-border canvas
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawRect(
                                color = AntiqueGold.copy(alpha = 0.7f),
                                topLeft = Offset(0f, 0f),
                                size = Size(size.width, size.height),
                                style = Stroke(width = 2f)
                            )
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp, horizontal = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "日本語 MASTER",
                                style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.sp, fontWeight = FontWeight.Bold),
                                color = SoftGold
                            )
                            Text(
                                text = "SERTIFIKAT PENCAPAIAN INTERNAL",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                                color = ChampagneGold
                            )
                            Spacer(Modifier.height(16.dp))
                            Text("Diberikan kepada", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = profile?.displayName ?: "Pembelajar",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = OffWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Atas dedikasi belajar pada jalur ${profile?.activeLevel ?: "N5"} dengan pencapaian $totalXp XP, akurasi $accuracy%, dan ${examResults.size} sesi simulasi selesai.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OffWhite.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Diterbitkan: $todayLabel",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftGold
                            )
                            Spacer(Modifier.height(12.dp))
                            GoldPillBadge(
                                text = "INTERNAL • BUKAN RESMI JLPT/JFT-BASIC",
                                backgroundColor = GoldWash,
                                contentColor = SoftGold,
                                borderColor = GoldBorder
                            )
                        }
                    }
                }
            }

            item {
                com.example.ui.components.LocalAssetSlotBox(
                    slotFileName = com.example.ui.components.MediaSlots.PENCAPAIAN,
                    contentDescription = "Foto Wisuda / Pencapaian",
                    shape = RoundedCornerShape(18.dp),
                    showGoldBorder = true,
                    modifier = Modifier.fillMaxWidth().height(110.dp),
                    fallback = {
                        Text(
                            text = "Slot Foto Pencapaian (18-pencapaian.jpg)",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftGold.copy(alpha = 0.78f)
                        )
                    }
                )
            }

            item {
                GoldPrimaryButton(
                    text = if (eligible) "Simpan Sertifikat Internal" else "Selesaikan 1 Latihan Terlebih Dahulu",
                    onClick = onIssueCertificate,
                    enabled = eligible,
                    icon = Icons.Default.Verified,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(
                    text = "Penting: Sertifikat ini adalah penghargaan internal platform 日本語 MASTER untuk memotivasi proses belajar, dan tidak menggantikan sertifikat resmi JLPT (Japan Foundation / JEES) maupun JFT-Basic.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
