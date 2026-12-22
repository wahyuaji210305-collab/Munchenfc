package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.QuestionBank
import com.example.data.SkillCategory
import com.example.data.StudyLevel
import com.example.firebase.AnnouncementRecord
import com.example.firebase.CustomQuestionRecord
import com.example.firebase.LeaderboardEntry
import com.example.firebase.MASTER_ADMIN_EMAIL
import com.example.firebase.PlanConfigRecord
import com.example.ui.components.GlassGoldCard
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LevelSelectorChip
import com.example.ui.components.MasterBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SoftGold

private enum class AdminSection(val label: String) {
    DASHBOARD("Dashboard"),
    QUESTIONS("Soal"),
    DICTIONARY("Kamus"),
    ANNOUNCEMENTS("Pengumuman"),
    USERS("Pengguna")
}

@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    leaderboard: List<LeaderboardEntry>,
    customQuestions: List<CustomQuestionRecord>,
    announcements: List<AnnouncementRecord>,
    planConfig: PlanConfigRecord?,
    onAddQuestion: (String, String, String, String, String, String, List<String>, Int, String) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onBulkImportJson: (String) -> Unit,
    onAddDictionary: (String, String, String, String, String) -> Unit,
    onAddAnnouncement: (String, String, Boolean) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onUpdatePlanConfig: (Long, Long, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var activeSection by remember { mutableStateOf(AdminSection.DASHBOARD) }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Panel Admin",
            subtitle = "Pengelolaan konten, soal, kamus, & pengumuman",
            onBack = onBack
        )

        if (!isAdmin) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = CrimsonError)
                Spacer(Modifier.height(10.dp))
                Text("Akses Terbatas", style = MaterialTheme.typography.titleLarge, color = OffWhite)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Panel Admin hanya dapat diakses oleh akun Google terverifikasi ($MASTER_ADMIN_EMAIL) dan dilindungi oleh aturan keamanan Firestore zero-trust.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray
                )
            }
            return
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AdminSection.entries) { section ->
                LevelSelectorChip(
                    label = section.label,
                    selected = activeSection == section,
                    onClick = { activeSection = section },
                    minHeight = 36.dp
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        when (activeSection) {
            AdminSection.DASHBOARD -> AdminDashboardSection(
                leaderboard = leaderboard,
                customQuestions = customQuestions,
                announcements = announcements
            )
            AdminSection.QUESTIONS -> AdminQuestionsSection(
                customQuestions = customQuestions,
                onAddQuestion = onAddQuestion,
                onDeleteQuestion = onDeleteQuestion,
                onBulkImportJson = onBulkImportJson
            )
            AdminSection.DICTIONARY -> AdminDictionarySection(onAddDictionary = onAddDictionary)
            AdminSection.ANNOUNCEMENTS -> AdminAnnouncementsSection(
                announcements = announcements,
                planConfig = planConfig,
                onAddAnnouncement = onAddAnnouncement,
                onDeleteAnnouncement = onDeleteAnnouncement,
                onUpdatePlanConfig = onUpdatePlanConfig
            )
            AdminSection.USERS -> AdminUsersInfoSection(leaderboard = leaderboard)
        }
    }
}

@Composable
private fun AdminDashboardSection(
    leaderboard: List<LeaderboardEntry>,
    customQuestions: List<CustomQuestionRecord>,
    announcements: List<AnnouncementRecord>
) {
    val levelCounts = remember(customQuestions) {
        StudyLevel.entries.map { lvl ->
            val builtIn = QuestionBank.countByLevel(lvl)
            val custom = customQuestions.count { it.level == lvl.code }
            lvl.code to (builtIn + custom)
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassGoldCard(modifier = Modifier.weight(1f), highlightBorder = true) {
                    Text("${QuestionBank.allQuestions.size + customQuestions.size}", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = SoftGold)
                    Text("Total Soal Aktif", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                }
                GlassGoldCard(modifier = Modifier.weight(1f)) {
                    Text("${leaderboard.size}", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = JadeSuccess)
                    Text("Pengguna Aktif", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassGoldCard(modifier = Modifier.weight(1f)) {
                    Text("${customQuestions.size}", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                    Text("Soal Firestore", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                }
                GlassGoldCard(modifier = Modifier.weight(1f)) {
                    Text("${announcements.size}", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = OffWhite)
                    Text("Pengumuman", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                }
            }
        }
        item {
            GlassGoldCard(highlightBorder = true) {
                SectionHeader(title = "Distribusi Bank Soal per Level")
                Spacer(Modifier.height(12.dp))
                MasterBarChart(items = levelCounts)
            }
        }
    }
}

@Composable
private fun AdminQuestionsSection(
    customQuestions: List<CustomQuestionRecord>,
    onAddQuestion: (String, String, String, String, String, String, List<String>, Int, String) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onBulkImportJson: (String) -> Unit
) {
    var level by remember { mutableStateOf("N5") }
    var category by remember { mutableStateOf("GOI") }
    var prompt by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }
    var jsonInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassGoldCard(highlightBorder = true) {
                SectionHeader(title = "Tambah Soal Baru")
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StudyLevel.entries) { lvl ->
                        LevelSelectorChip(lvl.code, level == lvl.code, { level = lvl.code }, minHeight = 32.dp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SkillCategory.entries) { cat ->
                        LevelSelectorChip(cat.code, category == cat.code, { category = cat.code }, minHeight = 32.dp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                AdminField(prompt, { prompt = it }, "Pertanyaan")
                AdminField(optA, { optA = it }, "Pilihan A")
                AdminField(optB, { optB = it }, "Pilihan B")
                AdminField(optC, { optC = it }, "Pilihan C")
                AdminField(optD, { optD = it }, "Pilihan D")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("A", "B", "C", "D").forEachIndexed { idx, label ->
                        LevelSelectorChip("Benar: $label", correctIdx == idx, { correctIdx = idx }, minHeight = 32.dp)
                    }
                }
                AdminField(explanation, { explanation = it }, "Pembahasan Bahasa Indonesia")
                Spacer(Modifier.height(8.dp))
                GoldPrimaryButton(
                    text = "Simpan Soal ke Firestore",
                    icon = Icons.Default.Add,
                    onClick = {
                        val opts = listOf(optA, optB, optC, optD).filter { it.isNotBlank() }
                        onAddQuestion("", level, category, "MEDIUM", "Admin", prompt, opts, correctIdx, explanation)
                        prompt = ""; optA = ""; optB = ""; optC = ""; optD = ""; explanation = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            GlassGoldCard {
                SectionHeader(title = "Impor Massal JSON (max 100)")
                Spacer(Modifier.height(6.dp))
                Text(
                    "Format array JSON: [{\"id\":\"q_1\",\"level\":\"N5\",\"category\":\"GOI\",\"prompt\":\"...\",\"options\":[\"A\",\"B\"],\"correctIndex\":0,\"explanationId\":\"...\"}]",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedGray
                )
                Spacer(Modifier.height(8.dp))
                AdminField(jsonInput, { jsonInput = it }, "Tempel JSON soal di sini", singleLine = false)
                Spacer(Modifier.height(8.dp))
                GoldOutlineButton(
                    text = "Impor JSON ke Database",
                    icon = Icons.Default.UploadFile,
                    onClick = {
                        onBulkImportJson(jsonInput)
                        jsonInput = ""
                    },
                    enabled = jsonInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item { SectionHeader(title = "Soal Kustom di Database (${customQuestions.size})") }
        items(customQuestions, key = { it.id.ifBlank { it.prompt } }) { q ->
            GlassGoldCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        GoldPillBadge(text = "${q.level} • ${q.category}")
                        Spacer(Modifier.height(4.dp))
                        Text(q.prompt, style = MaterialTheme.typography.bodyMedium, color = OffWhite)
                    }
                    IconButton(onClick = { if (q.id.isNotBlank()) onDeleteQuestion(q.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus soal", tint = CrimsonError)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDictionarySection(
    onAddDictionary: (String, String, String, String, String) -> Unit
) {
    var word by remember { mutableStateOf("") }
    var reading by remember { mutableStateOf("") }
    var romaji by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("N5") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassGoldCard(highlightBorder = true) {
                SectionHeader(title = "Tambah Entri Kamus")
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StudyLevel.entries) { lvl ->
                        LevelSelectorChip(lvl.code, level == lvl.code, { level = lvl.code }, minHeight = 32.dp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                AdminField(word, { word = it }, "Kata Jepang / Kanji")
                AdminField(reading, { reading = it }, "Hiragana / Katakana")
                AdminField(romaji, { romaji = it }, "Romaji")
                AdminField(meaning, { meaning = it }, "Arti Bahasa Indonesia")
                Spacer(Modifier.height(8.dp))
                GoldPrimaryButton(
                    text = "Simpan ke Kamus",
                    onClick = {
                        onAddDictionary(word, reading, romaji, meaning, level)
                        word = ""; reading = ""; romaji = ""; meaning = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AdminAnnouncementsSection(
    announcements: List<AnnouncementRecord>,
    planConfig: PlanConfigRecord?,
    onAddAnnouncement: (String, String, Boolean) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onUpdatePlanConfig: (Long, Long, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var pinned by remember { mutableStateOf(false) }

    var freeLimit by remember(planConfig) { mutableStateOf((planConfig?.freeDailyQuizLimit ?: 5L).toString()) }
    var priceIdr by remember(planConfig) { mutableStateOf((planConfig?.premiumMonthlyPriceIdr ?: 49000L).toString()) }
    var highlight by remember(planConfig) { mutableStateOf(planConfig?.premiumHighlight ?: "") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassGoldCard(highlightBorder = true) {
                SectionHeader(title = "Terbitkan Pengumuman")
                Spacer(Modifier.height(8.dp))
                AdminField(title, { title = it }, "Judul Pengumuman")
                AdminField(body, { body = it }, "Isi Pengumuman", singleLine = false)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = pinned,
                        onCheckedChange = { pinned = it },
                        colors = CheckboxDefaults.colors(checkedColor = ChampagneGold, checkmarkColor = DeepBlack)
                    )
                    Text("Sematkan di atas", style = MaterialTheme.typography.bodySmall, color = OffWhite)
                }
                GoldPrimaryButton(
                    text = "Kirim Pengumuman",
                    onClick = {
                        onAddAnnouncement(title, body, pinned)
                        title = ""; body = ""; pinned = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(announcements, key = { it.id.ifBlank { it.title } }) { ann ->
            GlassGoldCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ann.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SoftGold)
                        Text(ann.body, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                    }
                    IconButton(onClick = { if (ann.id.isNotBlank()) onDeleteAnnouncement(ann.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = CrimsonError)
                    }
                }
            }
        }

        item {
            GlassGoldCard {
                SectionHeader(title = "Status Akses Platform")
                Spacer(Modifier.height(8.dp))
                Text(
                    "Seluruh materi JLPT N5–N1, JFT-Basic, bank soal, simulasi, dan studio suara saat ini 100% gratis untuk semua pengguna tanpa paywall atau biaya langganan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftGold.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun AdminUsersInfoSection(leaderboard: List<LeaderboardEntry>) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(shape = RoundedCornerShape(14.dp), color = NavyElevated, border = BorderStroke(1.dp, GoldBorder)) {
                Text(
                    text = "Untuk melindungi privasi sesuai aturan zero-trust Firestore, Admin menampilkan ringkasan publik dari papan peringkat (/leaderboard). Operasi manajemen akun tingkat tinggi (ban/reset) dikelola melalui Firebase Console.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftGold.copy(alpha = 0.9f),
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        items(leaderboard, key = { it.id.ifBlank { it.userId } }) { u ->
            GlassGoldCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(u.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = OffWhite)
                        Text("Level ${u.activeLevel} • Streak ${u.streakDays} hari • Akurasi ${u.accuracyPercent}%", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                    }
                    Spacer(Modifier.width(8.dp))
                    GoldPillBadge(text = "${u.totalXp} XP")
                }
            }
        }
    }
}

@Composable
private fun AdminField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = MutedGray) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ChampagneGold,
            unfocusedBorderColor = HairlineBorder,
            focusedTextColor = OffWhite,
            unfocusedTextColor = OffWhite
        )
    )
}
