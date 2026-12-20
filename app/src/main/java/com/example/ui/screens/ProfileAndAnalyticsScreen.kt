package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumData
import com.example.data.SkillCategory
import com.example.data.StudyLevel
import com.example.firebase.ActivityDayRecord
import com.example.firebase.BookmarkRecord
import com.example.firebase.StudyNoteRecord
import com.example.firebase.UserProfileRecord
import com.example.firebase.WeaknessStatRecord
import com.example.ui.components.GlassGoldCard
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonError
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

@Composable
fun ProfileScreen(
    email: String?,
    profile: UserProfileRecord?,
    bookmarks: List<BookmarkRecord>,
    notes: List<StudyNoteRecord>,
    onUpdateSettings: (String, Long, Boolean) -> Unit,
    onOpenQuick: (QuickDestination) -> Unit,
    onSignOut: () -> Unit,
    isGuestMode: Boolean = false,
    onSignInGoogle: () -> Unit = {},
    onBackToWelcome: () -> Unit = {}
) {
    var editName by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "Pembelajar") }
    var editTarget by remember(profile?.dailyTargetQuestions) { mutableStateOf((profile?.dailyTargetQuestions ?: 20L).toString()) }
    var reminder by remember(profile?.reminderEnabled) { mutableStateOf(profile?.reminderEnabled ?: false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassGoldCard(highlightBorder = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(GoldWash)
                            .border(1.5.dp, GoldBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Profil", tint = SoftGold, modifier = Modifier.size(30.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile?.displayName ?: "Pembelajar", style = MaterialTheme.typography.titleLarge, color = OffWhite)
                        Text(
                            text = if (isGuestMode) "Mode Lokal (Tanpa Login)" else (email ?: "Akun Google tersinkron"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray
                        )
                        Spacer(Modifier.height(4.dp))
                        GoldPillBadge(text = "Level ${profile?.activeLevel ?: "N5"} • ${profile?.totalXp ?: 0} XP")
                    }
                }
            }
        }

        // Hub Shortcuts
        item {
            SectionHeader(title = "Alat Belajar & Progres")
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileTile("Weakness Lab", Icons.Default.Analytics, "Analisis skor", { onOpenQuick(QuickDestination.ANALYTICS) }, Modifier.weight(1f))
                ProfileTile("Kalender & Badge", Icons.Default.CalendarMonth, "${profile?.unlockedBadges?.size ?: 0} badge", { onOpenQuick(QuickDestination.CALENDAR) }, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileTile("Catatan Pribadi", Icons.Default.EditNote, "${notes.size} catatan", { onOpenQuick(QuickDestination.NOTES) }, Modifier.weight(1f))
                ProfileTile("Smart Review", Icons.Default.Style, "${bookmarks.size} bookmark", { onOpenQuick(QuickDestination.FLASHCARDS) }, Modifier.weight(1f))
            }
        }

        // Account Preferences
        item {
            GlassGoldCard {
                SectionHeader(title = "Target & Pengaturan")
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Nama Tampilan", color = MutedGray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = OffWhite,
                        unfocusedTextColor = OffWhite
                    )
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = editTarget,
                    onValueChange = { if (it.all { ch -> ch.isDigit() }) editTarget = it },
                    label = { Text("Target Soal Harian (1–500)", color = MutedGray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = OffWhite,
                        unfocusedTextColor = OffWhite
                    )
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pengingat Belajar", style = MaterialTheme.typography.titleSmall, color = OffWhite)
                        Text("Tampilkan preferensi pengingat harian di profil", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                    }
                    Switch(
                        checked = reminder,
                        onCheckedChange = { reminder = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = DeepBlack, checkedTrackColor = ChampagneGold)
                    )
                }
                Spacer(Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = "Simpan Pengaturan",
                    onClick = {
                        val target = editTarget.toLongOrNull()?.coerceIn(1L, 500L) ?: 20L
                        onUpdateSettings(editName, target, reminder)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Saved Bookmarks preview
        if (bookmarks.isNotEmpty()) {
            item {
                SectionHeader(title = "Bookmark Terbaru (${bookmarks.size})")
            }
            items(bookmarks.take(6), key = { it.id.ifBlank { it.term } }) { bm ->
                GlassGoldCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${bm.term} ${bm.reading?.let { "($it)" } ?: ""}", style = MaterialTheme.typography.titleSmall, color = SoftGold)
                            Text(bm.meaningId, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                        }
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        item {
            if (isGuestMode) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldOutlineButton(
                        text = "Masuk dengan Google (Sinkron Cloud)",
                        onClick = onSignInGoogle,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(
                        onClick = onBackToWelcome,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kembali ke Halaman Awal", color = MutedGray)
                    }
                }
            } else {
                GoldOutlineButton(
                    text = "Keluar dari Akun Google",
                    onClick = onSignOut,
                    icon = Icons.AutoMirrored.Filled.Logout,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ProfileTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassGoldCard(modifier = modifier, onClick = onClick) {
        Icon(icon, contentDescription = title, tint = ChampagneGold, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = OffWhite)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MutedGray)
    }
}

@Composable
fun WeaknessAnalyzerScreen(
    weaknesses: List<WeaknessStatRecord>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val byCategory = remember(weaknesses) {
        SkillCategory.entries.map { cat ->
            val matching = weaknesses.filter { it.category == cat.code }
            val attempts = matching.sumOf { it.attemptCount.toInt() }
            val wrongs = matching.sumOf { it.wrongCount.toInt() }
            val accuracy = if (attempts > 0) ((attempts - wrongs) * 100) / attempts else 0
            Triple(cat, attempts, accuracy)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Weakness Analyzer",
            subtitle = "Analisis kelemahan & rekomendasi materi prioritas",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassGoldCard(highlightBorder = true) {
                    Text("Akurasi per Kompetensi", style = MaterialTheme.typography.titleMedium, color = SoftGold)
                    Spacer(Modifier.height(14.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        val count = byCategory.size.coerceAtLeast(1)
                        val slotW = size.width / count
                        val barW = slotW * 0.56f
                        byCategory.forEachIndexed { idx, (_, attempts, acc) ->
                            val left = idx * slotW + (slotW - barW) / 2f
                            val trackH = size.height - 16f
                            drawRoundRect(
                                color = HairlineBorder,
                                topLeft = Offset(left, 8f),
                                size = Size(barW, trackH),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            val fillFrac = if (attempts > 0) (acc / 100f).coerceIn(0.06f, 1f) else 0f
                            if (fillFrac > 0f) {
                                val fillH = trackH * fillFrac
                                drawRoundRect(
                                    color = if (acc >= 75) JadeSuccess else if (acc >= 50) ChampagneGold else CrimsonError,
                                    topLeft = Offset(left, 8f + (trackH - fillH)),
                                    size = Size(barW, fillH),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        byCategory.forEach { (cat, _, acc) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(cat.labelJp, style = MaterialTheme.typography.labelSmall, color = OffWhite)
                                Text("$acc%", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                            }
                        }
                    }
                }
            }

            items(byCategory) { (cat, attempts, acc) ->
                val recommendation = when {
                    attempts == 0 -> "Belum ada data latihan. Kerjakan minimal 3 soal ${cat.labelId} untuk analisis."
                    acc < 60 -> "Prioritas tinggi! Pelajari kembali bab ${cat.labelId} dan ulangi soal salah."
                    acc < 80 -> "Cukup baik. Tambahkan latihan kesulitan Medium/Hard untuk mengunci pemahaman."
                    else -> "Penguasaan sangat kuat! Pertahankan dengan simulasi ujian berkala."
                }
                GlassGoldCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${cat.labelJp} • ${cat.labelId}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = OffWhite)
                        GoldPillBadge(text = if (attempts > 0) "$acc% ($attempts soal)" else "Belum diuji")
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { if (attempts > 0) acc / 100f else 0f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = if (acc >= 75) JadeSuccess else if (acc >= 50) ChampagneGold else CrimsonError,
                        trackColor = HairlineBorder
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(recommendation, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                }
            }
        }
    }
}

@Composable
fun CalendarAndAchievementsScreen(
    profile: UserProfileRecord?,
    activityDays: List<ActivityDayRecord>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val unlocked = remember(profile?.unlockedBadges) { profile?.unlockedBadges.orEmpty().toSet() }
    val weeklyAnswered = remember(activityDays) {
        activityDays.takeLast(7).sumOf { it.questionsAnswered.toInt() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Kalender & Badge",
            subtitle = "Streak belajar, riwayat aktivitas, & pencapaian",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassGoldCard(highlightBorder = true) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${profile?.streakDays ?: 0}", style = MaterialTheme.typography.displayMedium, color = ChampagneGold)
                            Text("Streak Hari", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$weeklyAnswered", style = MaterialTheme.typography.displayMedium, color = SoftGold)
                            Text("Soal 7 Hari", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${unlocked.size}/${CurriculumData.badges.size}", style = MaterialTheme.typography.displayMedium, color = JadeSuccess)
                            Text("Badge", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Riwayat Kalender Belajar")
            }
            if (activityDays.isEmpty()) {
                item {
                    GlassGoldCard {
                        Text(
                            "Belum ada aktivitas tercatat. Selesaikan 1 latihan untuk mulai membangun kalender & streak Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray
                        )
                    }
                }
            } else {
                items(activityDays.reversed().take(14), key = { it.dateKey }) { day ->
                    GlassGoldCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(day.dateKey, style = MaterialTheme.typography.titleSmall, color = OffWhite)
                                Text("${day.questionsAnswered} soal • ${day.correctCount} benar", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                            }
                            GoldPillBadge(text = "+${day.xpEarned} XP")
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Badge Pencapaian")
            }
            items(CurriculumData.badges, key = { it.id }) { badge ->
                val isUnlocked = badge.id in unlocked
                GlassGoldCard(highlightBorder = isUnlocked) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (isUnlocked) GoldWash else NavyElevated)
                                .border(1.dp, if (isUnlocked) ChampagneGold else HairlineBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.EmojiEvents,
                                contentDescription = badge.title,
                                tint = if (isUnlocked) ChampagneGold else MutedGray,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(badge.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = if (isUnlocked) SoftGold else OffWhite)
                            Text(badge.descriptionId, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                        }
                        GoldPillBadge(
                            text = if (isUnlocked) "TERBUKA" else badge.requirementLabel,
                            backgroundColor = if (isUnlocked) GoldWash else NavyElevated,
                            contentColor = if (isUnlocked) SoftGold else MutedGray,
                            borderColor = if (isUnlocked) GoldBorder else HairlineBorder
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PersonalNotesScreen(
    notes: List<StudyNoteRecord>,
    activeLevel: StudyLevel,
    onSaveNote: (String?, String, String, StudyLevel) -> Unit,
    onDeleteNote: (String) -> Unit,
    onBack: () -> Unit,
    isGuestMode: Boolean = false
) {
    BackHandler(onBack = onBack)

    var showEditor by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var draftTitle by remember { mutableStateOf("") }
    var draftBody by remember { mutableStateOf("") }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            containerColor = MidnightNavy,
            title = { Text(if (editingId == null) "Catatan Baru" else "Edit Catatan", color = OffWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        label = { Text("Judul", color = MutedGray) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ChampagneGold, unfocusedBorderColor = HairlineBorder, focusedTextColor = OffWhite, unfocusedTextColor = OffWhite)
                    )
                    OutlinedTextField(
                        value = draftBody,
                        onValueChange = { draftBody = it },
                        label = { Text("Isi Catatan", color = MutedGray) },
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        maxLines = 6,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ChampagneGold, unfocusedBorderColor = HairlineBorder, focusedTextColor = OffWhite, unfocusedTextColor = OffWhite)
                    )
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Simpan",
                    onClick = {
                        onSaveNote(editingId, draftTitle, draftBody, activeLevel)
                        showEditor = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) { Text("Batal", color = MutedGray) }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Catatan Pribadi",
            subtitle = if (isGuestMode) "Tersimpan di perangkat Anda" else "Tersinkron ke akun cloud Anda",
            onBack = onBack,
            trailing = {
                IconButton(onClick = {
                    editingId = null
                    draftTitle = ""
                    draftBody = ""
                    showEditor = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah catatan", tint = ChampagneGold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (notes.isEmpty()) {
                item {
                    GlassGoldCard {
                        Text(
                            "Belum ada catatan belajar. Tekan tombol + di kanan atas untuk mencatat rumus tata bahasa atau kosakata penting.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray
                        )
                    }
                }
            } else {
                items(notes, key = { it.id.ifBlank { it.title } }) { note ->
                    GlassGoldCard(onClick = {
                        editingId = note.id
                        draftTitle = note.title
                        draftBody = note.body
                        showEditor = true
                    }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                GoldPillBadge(text = note.level)
                                Spacer(Modifier.height(4.dp))
                                Text(note.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = OffWhite)
                                Spacer(Modifier.height(2.dp))
                                Text(note.body, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                            }
                            IconButton(onClick = { if (note.id.isNotBlank()) onDeleteNote(note.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus catatan", tint = CrimsonError)
                            }
                        }
                    }
                }
            }
        }
    }
}
