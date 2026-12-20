package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Difficulty
import com.example.data.QuestionBank
import com.example.data.QuizQuestion
import com.example.data.SkillCategory
import com.example.data.StudyLevel
import com.example.firebase.ExamResultRecord
import com.example.ui.components.GlassGoldCard
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LevelSelectorChip
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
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
import com.example.viewmodel.ActiveQuizSession

@Composable
fun PracticeScreen(
    activeLevel: StudyLevel,
    examResults: List<ExamResultRecord>,
    wrongIds: Set<String>,
    activeSession: ActiveQuizSession?,
    onStartSession: (String, StudyLevel, String, List<QuizQuestion>, Int) -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onToggleFlag: (Int) -> Unit,
    onFinishSession: () -> Unit,
    onCloseSession: () -> Unit,
    onSpeakJapanese: (String) -> Unit
) {
    if (activeSession != null) {
        QuizSessionView(
            session = activeSession,
            onSelectAnswer = onSelectAnswer,
            onNavigateQuestion = onNavigateQuestion,
            onToggleFlag = onToggleFlag,
            onFinishSession = onFinishSession,
            onCloseSession = onCloseSession,
            onSpeakJapanese = onSpeakJapanese
        )
        return
    }

    var filterLevel by remember(activeLevel) { mutableStateOf(activeLevel) }
    var filterCategory by remember { mutableStateOf<SkillCategory?>(null) }
    var filterDifficulty by remember { mutableStateOf<Difficulty?>(null) }

    val matchingQuestions = remember(filterLevel, filterCategory, filterDifficulty) {
        QuestionBank.filterQuestions(filterLevel, filterCategory, filterDifficulty)
    }
    val wrongPool = remember(wrongIds) {
        QuestionBank.filterQuestions(onlyIds = wrongIds)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("practice_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Bank Soal & Simulasi",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SoftGold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Total tersedia saat ini: ${QuestionBank.allQuestions.size} soal terkurasi tanpa duplikat (N5–N1 & JFT-Basic). Bank soal dirancang modular agar dapat terus bertambah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray
                )
            }
        }

        // Honest disclaimer pill
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = NavyElevated,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Text(
                    text = "Catatan: Seluruh soal dan hasil simulasi merupakan latihan internal Nihonverse, bukan soal atau sertifikat resmi JLPT/JFT-Basic.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftGold.copy(alpha = 0.85f),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Custom Filter Builder
        item {
            GlassGoldCard(highlightBorder = true) {
                SectionHeader(title = "Filter Latihan")
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StudyLevel.entries) { lvl ->
                        LevelSelectorChip(
                            label = lvl.code,
                            selected = filterLevel == lvl,
                            onClick = { filterLevel = lvl },
                            minHeight = 36.dp
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        LevelSelectorChip(
                            label = "Semua Kategori",
                            selected = filterCategory == null,
                            onClick = { filterCategory = null },
                            minHeight = 34.dp
                        )
                    }
                    items(SkillCategory.entries) { cat ->
                        LevelSelectorChip(
                            label = cat.labelId,
                            selected = filterCategory == cat,
                            onClick = { filterCategory = cat },
                            minHeight = 34.dp
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LevelSelectorChip(
                        label = "Semua",
                        selected = filterDifficulty == null,
                        onClick = { filterDifficulty = null },
                        minHeight = 34.dp
                    )
                    Difficulty.entries.forEach { diff ->
                        LevelSelectorChip(
                            label = diff.label,
                            selected = filterDifficulty == diff,
                            onClick = { filterDifficulty = diff },
                            minHeight = 34.dp
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                GoldPrimaryButton(
                    text = "Mulai Latihan (${matchingQuestions.size} soal)",
                    onClick = {
                        onStartSession(
                            "Latihan ${filterLevel.code}${filterCategory?.let { " • ${it.labelId}" } ?: ""}",
                            filterLevel,
                            when {
                                filterDifficulty != null -> "DIFFICULTY"
                                filterCategory != null -> "CATEGORY"
                                else -> "RANDOM"
                            },
                            matchingQuestions.shuffled(),
                            0
                        )
                    },
                    icon = Icons.Default.PlayArrow,
                    enabled = matchingQuestions.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "start_filtered_quiz_button"
                )
            }
        }

        // Practice Modes Grid
        item {
            SectionHeader(title = "Mode Latihan & Ujian")
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeTile(
                    title = "Acak Cepat",
                    subtitle = "10 soal campuran",
                    icon = Icons.Default.Shuffle,
                    onClick = {
                        onStartSession(
                            "Latihan Acak Lintas Level",
                            filterLevel,
                            "RANDOM",
                            QuestionBank.allQuestions.shuffled().take(10),
                            0
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                ModeTile(
                    title = "Sprint Timer",
                    subtitle = "8 soal • 3 menit",
                    icon = Icons.Default.Timer,
                    onClick = {
                        onStartSession(
                            "Sprint Timer ${filterLevel.code}",
                            filterLevel,
                            "TIMED",
                            QuestionBank.filterQuestions(level = filterLevel).shuffled().take(8),
                            180
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeTile(
                    title = "Simulasi JLPT",
                    subtitle = "${filterLevel.code} • 10 menit",
                    icon = Icons.Default.WorkspacePremium,
                    onClick = {
                        val examLvl = if (filterLevel == StudyLevel.JFT) StudyLevel.N5 else filterLevel
                        onStartSession(
                            "Simulasi Ujian ${examLvl.title}",
                            examLvl,
                            "EXAM_JLPT",
                            QuestionBank.filterQuestions(level = examLvl).shuffled(),
                            600
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                ModeTile(
                    title = "Simulasi JFT",
                    subtitle = "IRODORI • 8 menit",
                    icon = Icons.Default.WorkspacePremium,
                    onClick = {
                        onStartSession(
                            "Simulasi Ujian JFT-Basic",
                            StudyLevel.JFT,
                            "EXAM_JFT",
                            QuestionBank.filterQuestions(level = StudyLevel.JFT).shuffled(),
                            480
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            GlassGoldCard(
                onClick = if (wrongPool.isNotEmpty()) {
                    {
                        onStartSession(
                            "Ulangi Soal Salah (${wrongPool.size})",
                            filterLevel,
                            "WRONG_REVIEW",
                            wrongPool.shuffled(),
                            0
                        )
                    }
                } else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Replay, contentDescription = null, tint = if (wrongPool.isNotEmpty()) CrimsonError else MutedGray)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Review Soal Pernah Salah", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = OffWhite)
                            Text(
                                text = if (wrongPool.isNotEmpty()) "${wrongPool.size} soal menunggu ditaklukkan kembali." else "Belum ada riwayat jawaban salah.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGray
                            )
                        }
                    }
                    if (wrongPool.isNotEmpty()) {
                        GoldPillBadge(text = "MULAI", backgroundColor = CrimsonContainer, contentColor = CrimsonError, borderColor = CrimsonError.copy(alpha = 0.4f))
                    }
                }
            }
        }

        // Exam History
        item {
            SectionHeader(title = "Riwayat Nilai & Ujian")
        }
        if (examResults.isEmpty()) {
            item {
                GlassGoldCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, contentDescription = null, tint = MutedGray)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Riwayat latihan dan simulasi ujian Anda akan otomatis tercatat di sini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray
                        )
                    }
                }
            }
        } else {
            items(examResults.take(10), key = { it.id.ifBlank { "${it.title}_${it.createdAt}" } }) { res ->
                val passed = res.scorePercent >= 70
                GlassGoldCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(res.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = OffWhite)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${res.level} • ${res.correctCount}/${res.totalCount} benar • ${formatDuration(res.durationSeconds.toInt())}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGray
                            )
                        }
                        GoldPillBadge(
                            text = "${res.scorePercent}%",
                            backgroundColor = if (passed) JadeContainer else CrimsonContainer,
                            contentColor = if (passed) JadeSuccess else CrimsonError,
                            borderColor = if (passed) JadeSuccess.copy(alpha = 0.4f) else CrimsonError.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassGoldCard(modifier = modifier, onClick = onClick) {
        Icon(icon, contentDescription = title, tint = ChampagneGold, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = OffWhite)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedGray)
    }
}

@Composable
private fun QuizSessionView(
    session: ActiveQuizSession,
    onSelectAnswer: (Int, Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onToggleFlag: (Int) -> Unit,
    onFinishSession: () -> Unit,
    onCloseSession: () -> Unit,
    onSpeakJapanese: (String) -> Unit
) {
    var showFinishConfirm by remember { mutableStateOf(false) }
    var showNavigator by remember { mutableStateOf(false) }

    if (session.completed) {
        QuizResultSummary(session = session, onClose = onCloseSession, onSpeakJapanese = onSpeakJapanese)
        return
    }

    val currentQ = session.questions[session.currentIndex]
    val selectedOption = session.answers[session.currentIndex]
    val isFlagged = session.currentIndex in session.flagged
    val progress = (session.answers.size.toFloat() / session.questions.size.toFloat()).coerceIn(0f, 1f)

    if (showFinishConfirm) {
        AlertDialog(
            onDismissRequest = { showFinishConfirm = false },
            containerColor = MidnightNavy,
            title = { Text("Selesaikan Sesi?", color = OffWhite) },
            text = {
                Text(
                    "Anda telah menjawab ${session.answers.size} dari ${session.questions.size} soal. Kirim jawaban untuk penilaian otomatis?",
                    color = MutedGray
                )
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Selesai & Nilai",
                    onClick = {
                        showFinishConfirm = false
                        onFinishSession()
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showFinishConfirm = false }) {
                    Text("Lanjut", color = SoftGold)
                }
            }
        )
    }

    if (showNavigator) {
        AlertDialog(
            onDismissRequest = { showNavigator = false },
            containerColor = MidnightNavy,
            title = { Text("Navigasi Nomor Soal", color = OffWhite) },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(220.dp)
                ) {
                    items(session.questions.indices.toList()) { idx ->
                        val answered = session.answers.containsKey(idx)
                        val flagged = idx in session.flagged
                        val bg = when {
                            idx == session.currentIndex -> ChampagneGold
                            flagged -> CrimsonContainer
                            answered -> JadeContainer
                            else -> NavyElevated
                        }
                        val fg = when {
                            idx == session.currentIndex -> DeepBlack
                            flagged -> CrimsonError
                            answered -> JadeSuccess
                            else -> OffWhite
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .border(1.dp, if (idx == session.currentIndex) SoftGold else HairlineBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    onNavigateQuestion(idx)
                                    showNavigator = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${idx + 1}", style = MaterialTheme.typography.labelLarge, color = fg)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNavigator = false }) {
                    Text("Tutup", color = SoftGold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("quiz_session_view")
    ) {
        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onCloseSession) {
                Icon(Icons.Default.Close, contentDescription = "Keluar sesi", tint = MutedGray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(session.title, style = MaterialTheme.typography.titleSmall, color = OffWhite, maxLines = 1)
                Text(
                    text = if (session.totalSeconds > 0) "Sisa ${formatDuration(session.remainingSeconds)}" else "Waktu ${formatDuration(session.elapsedSeconds)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (session.totalSeconds > 0 && session.remainingSeconds < 30) CrimsonError else ChampagneGold
                )
            }
            IconButton(onClick = { onToggleFlag(session.currentIndex) }) {
                Icon(
                    Icons.Default.Flag,
                    contentDescription = "Tandai soal",
                    tint = if (isFlagged) CrimsonError else MutedGray
                )
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = ChampagneGold,
            trackColor = HairlineBorder
        )
        Spacer(Modifier.height(14.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldPillBadge(text = "SOAL ${session.currentIndex + 1}/${session.questions.size}")
                    GoldPillBadge(text = currentQ.category.labelId, backgroundColor = NavyElevated, contentColor = OffWhite, borderColor = HairlineBorder)
                    GoldPillBadge(text = currentQ.difficulty.label, backgroundColor = NavyElevated, contentColor = SoftGold, borderColor = HairlineBorder)
                }
            }

            if (!currentQ.contextPassage.isNullOrBlank()) {
                item {
                    GlassGoldCard {
                        Text(currentQ.contextPassage, style = MaterialTheme.typography.bodyLarge, color = SoftGold)
                    }
                }
            }

            if (!currentQ.audioScriptJp.isNullOrBlank()) {
                item {
                    GoldOutlineButton(
                        text = "Putar Audio Soal (Choukai)",
                        onClick = { onSpeakJapanese(currentQ.audioScriptJp) },
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Text(
                    text = currentQ.prompt,
                    style = MaterialTheme.typography.titleLarge,
                    color = OffWhite
                )
            }

            items(currentQ.options.size) { idx ->
                val chosen = selectedOption == idx
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectAnswer(session.currentIndex, idx) }
                        .testTag("quiz_option_$idx"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (chosen) GoldWash else MidnightNavy,
                    border = BorderStroke(1.2.dp, if (chosen) ChampagneGold else HairlineBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (chosen) ChampagneGold else NavyElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (chosen) DeepBlack else OffWhite
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = currentQ.options[idx],
                            style = MaterialTheme.typography.bodyLarge,
                            color = OffWhite
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldOutlineButton(
                text = "Nomor",
                onClick = { showNavigator = true },
                modifier = Modifier.weight(0.9f)
            )
            if (session.currentIndex > 0) {
                GoldOutlineButton(
                    text = "Prev",
                    onClick = { onNavigateQuestion(session.currentIndex - 1) },
                    modifier = Modifier.weight(0.8f)
                )
            }
            if (session.currentIndex < session.questions.lastIndex) {
                GoldPrimaryButton(
                    text = "Berikutnya",
                    onClick = { onNavigateQuestion(session.currentIndex + 1) },
                    modifier = Modifier.weight(1.3f)
                )
            } else {
                GoldPrimaryButton(
                    text = "Selesai",
                    onClick = { showFinishConfirm = true },
                    modifier = Modifier.weight(1.3f),
                    testTag = "finish_quiz_button"
                )
            }
        }
    }
}

@Composable
private fun QuizResultSummary(
    session: ActiveQuizSession,
    onClose: () -> Unit,
    onSpeakJapanese: (String) -> Unit
) {
    val passed = session.scorePercent >= 70
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quiz_result_summary"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassGoldCard(highlightBorder = true) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (passed) JadeSuccess else ChampagneGold,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Hasil ${session.title}", style = MaterialTheme.typography.titleMedium, color = OffWhite)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${session.scorePercent}%",
                        style = MaterialTheme.typography.displayLarge,
                        color = if (passed) JadeSuccess else SoftGold
                    )
                    Text(
                        text = "${session.correctCount} benar dari ${session.questions.size} soal • Durasi ${formatDuration(session.elapsedSeconds)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Simulasi latihan internal — bukan sertifikat resmi JLPT/JFT-Basic.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray
                    )
                    Spacer(Modifier.height(14.dp))
                    GoldPrimaryButton(text = "Kembali ke Bank Soal", onClick = onClose, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        item {
            SectionHeader(title = "Pembahasan Bahasa Indonesia")
        }

        items(session.questions.size) { idx ->
            val q = session.questions[idx]
            val userChoice = session.answers[idx]
            val correct = userChoice == q.correctIndex
            GlassGoldCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GoldPillBadge(
                        text = if (correct) "BENAR #${idx + 1}" else "SALAH #${idx + 1}",
                        backgroundColor = if (correct) JadeContainer else CrimsonContainer,
                        contentColor = if (correct) JadeSuccess else CrimsonError,
                        borderColor = if (correct) JadeSuccess.copy(alpha = 0.4f) else CrimsonError.copy(alpha = 0.4f)
                    )
                    if (!q.audioScriptJp.isNullOrBlank()) {
                        IconButton(onClick = { onSpeakJapanese(q.audioScriptJp) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Putar audio", tint = ChampagneGold)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(q.prompt, style = MaterialTheme.typography.titleSmall, color = OffWhite)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Jawaban Anda: ${userChoice?.let { q.options.getOrNull(it) } ?: "Belum dijawab"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (correct) JadeSuccess else CrimsonError
                )
                Text(
                    text = "Kunci: ${q.options[q.correctIndex]}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SoftGold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = q.explanationId,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray
                )
            }
        }
    }
}

private fun formatDuration(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%02d:%02d".format(m, s)
}
