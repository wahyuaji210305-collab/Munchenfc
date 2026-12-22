package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MainTab
import com.example.audio.JapaneseAudioEngine
import com.example.data.LocalMasterStore
import com.example.data.QuestionBank
import com.example.data.QuizQuestion
import com.example.data.StudyLevel
import com.example.ui.components.MidnightGoldBackdrop
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldWash
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.SoftGold
import com.example.viewmodel.ActiveQuizSession
import com.example.viewmodel.AiSenseiViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LocalAppShell(
    onRequestGoogleSignIn: () -> Unit
) {
    val context = LocalContext.current
    val store = remember { LocalMasterStore(context) }
    val aiVm: AiSenseiViewModel = viewModel(key = "ai_local")
    val audioEngine = remember { JapaneseAudioEngine(context) }

    DisposableEffect(Unit) {
        onDispose { audioEngine.release() }
    }

    val profile by store.profile.collectAsStateWithLifecycle()
    val profilePhotoPath by store.profilePhotoPath.collectAsStateWithLifecycle()
    val scheduleText by store.scheduleText.collectAsStateWithLifecycle()
    val bookmarks by store.bookmarks.collectAsStateWithLifecycle()
    val examResults by store.examResults.collectAsStateWithLifecycle()
    val srsCards by store.srsCards.collectAsStateWithLifecycle()
    val notes by store.notes.collectAsStateWithLifecycle()
    val activityDays by store.activityDays.collectAsStateWithLifecycle()
    val weaknesses by store.weaknesses.collectAsStateWithLifecycle()
    val searchHistory by store.searchHistory.collectAsStateWithLifecycle()

    val aiLevel by aiVm.selectedLevel.collectAsStateWithLifecycle()
    val senseiMessages by aiVm.senseiMessages.collectAsStateWithLifecycle()
    val senseiState by aiVm.senseiState.collectAsStateWithLifecycle()
    val activeScenario by aiVm.activeScenario.collectAsStateWithLifecycle()
    val roleplayMessages by aiVm.roleplayMessages.collectAsStateWithLifecycle()
    val roleplayState by aiVm.roleplayState.collectAsStateWithLifecycle()

    val speechRate by audioEngine.speechRate.collectAsStateWithLifecycle()
    val audioStatus by audioEngine.statusMessage.collectAsStateWithLifecycle()

    val activeLevel = StudyLevel.entries.firstOrNull { it.code == profile.activeLevel } ?: StudyLevel.N5
    val totalAccuracy = if (profile.totalAnswered > 0L) ((profile.totalCorrect * 100L) / profile.totalAnswered).toInt() else 0

    var quizSession by remember { mutableStateOf<ActiveQuizSession?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var activeSubScreen by remember { mutableStateOf<QuickDestination?>(null) }

    // Timer tick for active timed/untimed quizzes
    LaunchedEffect(quizSession?.title, quizSession?.questions?.size, quizSession?.completed) {
        val sess = quizSession ?: return@LaunchedEffect
        if (sess.completed) return@LaunchedEffect
        while (true) {
            delay(1000L)
            val cur = quizSession ?: break
            if (cur.completed) break
            val nextElapsed = cur.elapsedSeconds + 1
            val nextRemaining = if (cur.totalSeconds > 0) (cur.totalSeconds - nextElapsed).coerceAtLeast(0) else 0
            quizSession = cur.copy(elapsedSeconds = nextElapsed, remainingSeconds = nextRemaining)
            if (cur.totalSeconds > 0 && nextRemaining == 0) {
                val finished = finishLocalSession(cur, store)
                quizSession = finished
                toast = "Waktu habis! Nilai tersimpan di perangkat."
                break
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toast) {
        toast?.let {
            snackbarHostState.showSnackbar(it)
            toast = null
        }
    }

    val unreadNotifCount = remember(srsCards, activityDays, profile) {
        val due = srsCards.count { it.nextReviewAtMillis <= System.currentTimeMillis() }
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val todayAns = activityDays.firstOrNull { it.dateKey == todayKey }?.questionsAnswered ?: 0L
        (if (due > 0) 1 else 0) + (if (todayAns < profile.dailyTargetQuestions) 1 else 0)
    }

    val wrongIds = remember(examResults) {
        examResults.flatMap { it.wrongQuestionIds }.toSet()
    }

    fun startQuiz(title: String, level: StudyLevel, mode: String, questions: List<QuizQuestion>, timerSeconds: Int = 0) {
        if (questions.isEmpty()) {
            toast = "Tidak ada soal tersedia untuk filter ini."
            return
        }
        quizSession = ActiveQuizSession(
            title = title,
            level = level,
            mode = mode,
            questions = questions,
            totalSeconds = timerSeconds,
            remainingSeconds = timerSeconds
        )
    }

    MidnightGoldBackdrop {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = NavyElevated,
                        contentColor = SoftGold
                    )
                }
            },
            bottomBar = {
                if (!useRail && activeSubScreen == null) {
                    NavigationBar(
                        containerColor = MidnightNavy,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = SoftGold,
                                    indicatorColor = GoldWash,
                                    unselectedIconColor = MutedGray,
                                    unselectedTextColor = MutedGray
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail && activeSubScreen == null) {
                    NavigationRail(
                        containerColor = MidnightNavy,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = SoftGold,
                                    indicatorColor = GoldWash,
                                    unselectedIconColor = MutedGray,
                                    unselectedTextColor = MutedGray
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    val sub = activeSubScreen
                    if (sub != null) {
                        when (sub) {
                            QuickDestination.KANJI_WRITING -> KanjiWritingScreen(
                                onBack = { activeSubScreen = null },
                                onSpeakJapanese = { audioEngine.speak(it) }
                            )
                            QuickDestination.FLASHCARDS -> FlashcardSrsScreen(
                                srsRecords = srsCards,
                                onReview = { k, t, r, m, lvl, type, existing, q ->
                                    store.recordSrsReview(k, t, r, m, lvl, type, existing, q)
                                },
                                onSpeakJapanese = { audioEngine.speak(it) },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.DICTIONARY -> SmartDictionaryScreen(
                                bookmarks = bookmarks,
                                searchHistory = searchHistory.map { it.query },
                                onRecordSearch = { store.recordSearch(it) },
                                onToggleBookmark = { key, type, term, reading, meaning, lvl, saved ->
                                    store.toggleBookmark(key, type, term, reading, meaning, lvl, saved)
                                    toast = if (saved) "Bookmark dihapus." else "Disimpan ke bookmark."
                                },
                                onSpeakJapanese = { audioEngine.speak(it) },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.READING -> ReadingModeScreen(
                                onSpeakJapanese = { audioEngine.speak(it) },
                                onStartQuiz = { q ->
                                    activeSubScreen = null
                                    selectedTab = MainTab.PRACTICE
                                    startQuiz("Pemahaman Bacaan", q.level, "CHAPTER", listOf(q))
                                },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.SHADOWING -> ShadowingAudioScreen(
                                speechRate = speechRate,
                                audioStatus = audioStatus,
                                onRateChange = { audioEngine.setRate(it) },
                                onSpeakJapanese = { audioEngine.speak(it) },
                                onReplay = { audioEngine.replay() },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.SPEAKING -> SpeakingStudioScreen(
                                onSpeakJapanese = { audioEngine.speak(it) },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.CAREER -> JapanCareerScreen(
                                onSpeakJapanese = { audioEngine.speak(it) },
                                onStartQuiz = { q ->
                                    activeSubScreen = null
                                    selectedTab = MainTab.PRACTICE
                                    startQuiz("Latihan Karier Jepang", q.level, "CATEGORY", listOf(q))
                                },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.ANALYTICS -> WeaknessAnalyzerScreen(
                                weaknesses = weaknesses,
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.CALENDAR -> CalendarAndAchievementsScreen(
                                profile = profile,
                                activityDays = activityDays,
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.NOTES -> PersonalNotesScreen(
                                notes = notes,
                                activeLevel = activeLevel,
                                onSaveNote = { id, title, body, lvl ->
                                    store.saveNote(id, title, body, lvl)
                                    toast = "Catatan disimpan di perangkat."
                                },
                                onDeleteNote = { id ->
                                    store.deleteNote(id)
                                    toast = "Catatan dihapus."
                                },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.AI_SENSEI -> {
                                BackHandler { activeSubScreen = null }
                                Column(modifier = Modifier.fillMaxSize()) {
                                    SubScreenTopBar(
                                        title = "AI Sensei",
                                        subtitle = "Tutor pribadi & simulasi percakapan Jepang",
                                        onBack = { activeSubScreen = null }
                                    )
                                    Box(modifier = Modifier.weight(1f)) {
                                        AiSenseiScreen(
                                            selectedLevel = aiLevel,
                                            senseiMessages = senseiMessages,
                                            senseiState = senseiState,
                                            activeScenario = activeScenario,
                                            roleplayMessages = roleplayMessages,
                                            roleplayState = roleplayState,
                                            onLevelChange = { aiVm.setLevel(it) },
                                            onSendSenseiPrompt = { aiVm.sendSenseiPrompt(it) },
                                            onClearSenseiChat = { aiVm.clearSenseiChat() },
                                            onStartScenario = { aiVm.startScenario(it) },
                                            onSendRoleplayTurn = { aiVm.sendRoleplayTurn(it) },
                                            onSpeakJapanese = { audioEngine.speak(it) }
                                        )
                                    }
                                }
                            }
                            QuickDestination.NOTIFICATIONS -> NotificationsScreen(
                                profile = profile,
                                activityDays = activityDays,
                                srsCards = srsCards,
                                announcements = emptyList(),
                                onOpenFlashcards = { activeSubScreen = QuickDestination.FLASHCARDS },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.CERTIFICATE -> CertificateScreen(
                                profile = profile,
                                examResults = examResults,
                                onIssueCertificate = {
                                    toast = "Sertifikat internal aktif berdasarkan progres belajar di perangkat Anda."
                                },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.ADMIN_PANEL -> AdminPanelScreen(
                                isAdmin = false,
                                leaderboard = emptyList(),
                                customQuestions = emptyList(),
                                announcements = emptyList(),
                                planConfig = null,
                                onAddQuestion = { _, _, _, _, _, _, _, _, _ -> },
                                onDeleteQuestion = {},
                                onBulkImportJson = {},
                                onAddDictionary = { _, _, _, _, _ -> },
                                onAddAnnouncement = { _, _, _ -> },
                                onDeleteAnnouncement = {},
                                onUpdatePlanConfig = { _, _, _ -> },
                                onBack = { activeSubScreen = null }
                            )
                        }
                    } else {
                        when (selectedTab) {
                            MainTab.HOME -> HomeScreen(
                                profile = profile,
                                activityDays = activityDays,
                                weaknesses = weaknesses,
                                srsCards = srsCards,
                                totalBankQuestions = QuestionBank.allQuestions.size,
                                unreadNotificationCount = unreadNotifCount,
                                isAdmin = false,
                                profilePhotoPath = profilePhotoPath,
                                scheduleText = scheduleText,
                                onLevelChange = { lvl ->
                                    store.setActiveLevel(lvl)
                                    aiVm.setLevel(lvl)
                                },
                                onOpenQuick = { dest -> activeSubScreen = dest },
                                onOpenLearning = { selectedTab = MainTab.LEARNING },
                                onOpenPractice = { selectedTab = MainTab.PRACTICE }
                            )
                            MainTab.LEARNING -> LearningScreen(
                                activeLevel = activeLevel,
                                bookmarks = bookmarks,
                                onLevelChange = { lvl ->
                                    store.setActiveLevel(lvl)
                                    aiVm.setLevel(lvl)
                                },
                                onSpeakJapanese = { audioEngine.speak(it) },
                                onToggleBookmark = { key, type, term, reading, meaning, lvl, saved ->
                                    store.toggleBookmark(key, type, term, reading, meaning, lvl, saved)
                                    toast = if (saved) "Bookmark dihapus." else "Disimpan ke bookmark."
                                },
                                onStartChapterQuiz = { ch ->
                                    val qs = QuestionBank.filterQuestions(level = ch.level, category = ch.category)
                                        .ifEmpty { QuestionBank.filterQuestions(level = ch.level) }
                                    selectedTab = MainTab.PRACTICE
                                    startQuiz("${ch.level.code} • ${ch.title}", ch.level, "CHAPTER", qs.shuffled())
                                },
                                onStartJftExam = {
                                    selectedTab = MainTab.PRACTICE
                                    startQuiz(
                                        "Simulasi Ujian JFT-Basic",
                                        StudyLevel.JFT,
                                        "EXAM_JFT",
                                        QuestionBank.filterQuestions(level = StudyLevel.JFT).shuffled(),
                                        480
                                    )
                                },
                                onOpenQuick = { dest -> activeSubScreen = dest },
                                onChapterViewed = { title -> store.markLastLesson(title) }
                            )
                            MainTab.PRACTICE -> PracticeScreen(
                                activeLevel = activeLevel,
                                examResults = examResults,
                                wrongIds = wrongIds,
                                activeSession = quizSession,
                                onStartSession = { title, lvl, mode, qs, timer ->
                                    startQuiz(title, lvl, mode, qs, timer)
                                },
                                onSelectAnswer = { qIdx, oIdx ->
                                    val cur = quizSession ?: return@PracticeScreen
                                    if (!cur.completed) {
                                        quizSession = cur.copy(answers = cur.answers + (qIdx to oIdx))
                                    }
                                },
                                onNavigateQuestion = { idx ->
                                    val cur = quizSession ?: return@PracticeScreen
                                    if (idx in cur.questions.indices) {
                                        quizSession = cur.copy(currentIndex = idx)
                                    }
                                },
                                onToggleFlag = { idx ->
                                    val cur = quizSession ?: return@PracticeScreen
                                    val updated = if (idx in cur.flagged) cur.flagged - idx else cur.flagged + idx
                                    quizSession = cur.copy(flagged = updated)
                                },
                                onFinishSession = {
                                    val cur = quizSession ?: return@PracticeScreen
                                    if (!cur.completed) {
                                        quizSession = finishLocalSession(cur, store)
                                        toast = "Hasil ujian tersimpan di perangkat."
                                    }
                                },
                                onCloseSession = { quizSession = null },
                                onSpeakJapanese = { audioEngine.speak(it) }
                            )
                            MainTab.LEADERBOARD -> LeaderboardScreen(
                                entries = emptyList(),
                                currentUserId = "local",
                                isGuest = true,
                                localName = profile.displayName,
                                localXp = profile.totalXp,
                                localStreak = profile.streakDays,
                                localAccuracy = totalAccuracy,
                                onSignInClick = onRequestGoogleSignIn
                            )
                            MainTab.PROFILE -> ProfileScreen(
                                email = null,
                                profile = profile,
                                bookmarks = bookmarks,
                                notes = notes,
                                isAdmin = false,
                                isGuest = true,
                                profilePhotoPath = profilePhotoPath,
                                scheduleText = scheduleText,
                                onPickProfilePhoto = { uri ->
                                    val saved = store.saveProfilePhotoFromUri(uri)
                                    toast = if (saved) "Foto profil diperbarui." else "Gagal menyimpan foto profil."
                                },
                                onUpdateSchedule = { sched ->
                                    store.updateSchedule(sched)
                                },
                                onExportBackupJson = { store.exportBackupJson() },
                                onUpdateSettings = { name, target, rem ->
                                    store.updateSettings(name, target, rem)
                                    toast = "Pengaturan disimpan di perangkat."
                                },
                                onOpenQuick = { dest -> activeSubScreen = dest },
                                onSignOut = {}
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

private fun finishLocalSession(cur: ActiveQuizSession, store: LocalMasterStore): ActiveQuizSession {
    var correct = 0
    val wrongIds = mutableListOf<String>()
    val catStats = mutableMapOf<String, Pair<Int, Int>>()
    cur.questions.forEachIndexed { idx, q ->
        val chosen = cur.answers[idx]
        val isCorrect = chosen == q.correctIndex
        if (isCorrect) correct++ else wrongIds.add(q.id)
        val prev = catStats[q.category.code] ?: (0 to 0)
        catStats[q.category.code] = (prev.first + 1) to (prev.second + if (isCorrect) 0 else 1)
    }
    val score = ((correct * 100) / cur.questions.size.coerceAtLeast(1)).coerceIn(0, 100)
    store.recordExamCompletion(
        title = cur.title,
        level = cur.level.code,
        mode = cur.mode,
        correctCount = correct,
        totalCount = cur.questions.size,
        durationSeconds = cur.elapsedSeconds,
        wrongQuestionIds = wrongIds,
        categoryStats = catStats
    )
    return cur.copy(completed = true, correctCount = correct, scorePercent = score)
}
