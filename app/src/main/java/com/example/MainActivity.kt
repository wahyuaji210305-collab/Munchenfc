package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.JapaneseAudioEngine
import com.example.data.QuestionBank
import com.example.data.StudyLevel
import com.example.firebase.MasterPlatformRepository
import com.example.firebase.NihonverseRepository
import com.example.firebase.configureAppCheck
import com.example.firebase.isVerifiedAdmin
import com.example.firebase.signOutUser
import com.example.ui.components.MidnightGoldBackdrop
import com.example.ui.components.SubScreenTopBar
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AiSenseiScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CalendarAndAchievementsScreen
import com.example.ui.screens.CertificateScreen
import com.example.ui.screens.FlashcardSrsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JapanCareerScreen
import com.example.ui.screens.KanjiWritingScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LearningScreen
import com.example.ui.screens.LocalAppShell
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PersonalNotesScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuickDestination
import com.example.ui.screens.ReadingModeScreen
import com.example.ui.screens.ShadowingAudioScreen
import com.example.ui.screens.SmartDictionaryScreen
import com.example.ui.screens.SpeakingStudioScreen
import com.example.ui.screens.WeaknessAnalyzerScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldWash
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NihonverseTheme
import com.example.ui.theme.SoftGold
import com.example.viewmodel.AiSenseiViewModel
import com.example.viewmodel.DataState
import com.example.viewmodel.MasterPlatformViewModel
import com.example.viewmodel.NihonverseViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Beranda", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    LEARNING("Materi", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_learning"),
    PRACTICE("Latihan", Icons.Filled.Quiz, Icons.Outlined.Quiz, "nav_practice"),
    LEADERBOARD("Peringkat", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_leaderboard"),
    PROFILE("Profil", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Step 1: Configure Firebase App Check with launch intent BEFORE Compose UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())
        }

        setContent {
            NihonverseTheme {
                NihonverseRoot()
            }
        }
    }
}

@Composable
private fun NihonverseRoot() {
    val context = LocalContext.current
    var showWelcome by remember { mutableStateOf(true) }
    var showOptionalSignIn by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(null) }

    DisposableEffect(context) {
        val auth = runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            Firebase.auth
        }.getOrNull()
        currentUser = runCatching { auth?.currentUser }.getOrNull()

        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
            if (firebaseAuth.currentUser != null) showOptionalSignIn = false
        }
        runCatching { auth?.addAuthStateListener(listener) }
        onDispose {
            runCatching { auth?.removeAuthStateListener(listener) }
        }
    }

    val activeUser = currentUser
    when {
        showWelcome -> WelcomeScreen(onStartClick = { showWelcome = false })
        showOptionalSignIn && activeUser == null -> {
            BackHandler { showOptionalSignIn = false }
            AuthScreen(onAuthSuccess = {
                currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                showOptionalSignIn = false
            })
        }
        activeUser == null -> {
            LocalAppShell(onRequestGoogleSignIn = { showOptionalSignIn = true })
        }
        else -> {
            val uid = activeUser.uid
            val displayName = activeUser.displayName ?: activeUser.email?.substringBefore("@") ?: "Pembelajar"
            val email = activeUser.email
            val adminFlag = runCatching { isVerifiedAdmin() }.getOrDefault(false)
            key(uid) {
                AuthenticatedAppShell(
                    uid = uid,
                    displayName = displayName,
                    email = email,
                    isAdmin = adminFlag
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    uid: String,
    displayName: String,
    email: String?,
    isAdmin: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val repository = remember(uid) { NihonverseRepository(context) }
    val platformRepo = remember(uid) { MasterPlatformRepository(context) }

    val appVm: NihonverseViewModel = viewModel(
        key = "nv_$uid",
        factory = viewModelFactory {
            initializer { NihonverseViewModel(repository, uid, displayName) }
        }
    )
    val platformVm: MasterPlatformViewModel = viewModel(
        key = "mp_$uid",
        factory = viewModelFactory {
            initializer { MasterPlatformViewModel(platformRepo) }
        }
    )
    val aiVm: AiSenseiViewModel = viewModel(key = "ai_$uid")

    val audioEngine = remember { JapaneseAudioEngine(context) }
    DisposableEffect(Unit) {
        onDispose { audioEngine.release() }
    }

    val profileState by appVm.profileState.collectAsStateWithLifecycle()
    val bookmarksState by appVm.bookmarksState.collectAsStateWithLifecycle()
    val examResultsState by appVm.examResultsState.collectAsStateWithLifecycle()
    val srsCardsState by appVm.srsCardsState.collectAsStateWithLifecycle()
    val notesState by appVm.notesState.collectAsStateWithLifecycle()
    val activityState by appVm.activityState.collectAsStateWithLifecycle()
    val weaknessesState by appVm.weaknessesState.collectAsStateWithLifecycle()
    val quizSession by appVm.quizSession.collectAsStateWithLifecycle()
    val toastMessage by appVm.toastMessage.collectAsStateWithLifecycle()

    val leaderboard by platformVm.leaderboard.collectAsStateWithLifecycle()
    val customQuestionRecords by platformVm.customQuestionRecords.collectAsStateWithLifecycle()
    val customQuestions by platformVm.customQuestions.collectAsStateWithLifecycle()
    val announcements by platformVm.announcements.collectAsStateWithLifecycle()
    val planConfig by platformVm.planConfig.collectAsStateWithLifecycle()
    val searchHistoryRecords by platformVm.searchHistory.collectAsStateWithLifecycle()
    val platformToast by platformVm.toast.collectAsStateWithLifecycle()

    val aiLevel by aiVm.selectedLevel.collectAsStateWithLifecycle()
    val senseiMessages by aiVm.senseiMessages.collectAsStateWithLifecycle()
    val senseiState by aiVm.senseiState.collectAsStateWithLifecycle()
    val activeScenario by aiVm.activeScenario.collectAsStateWithLifecycle()
    val roleplayMessages by aiVm.roleplayMessages.collectAsStateWithLifecycle()
    val roleplayState by aiVm.roleplayState.collectAsStateWithLifecycle()

    val speechRate by audioEngine.speechRate.collectAsStateWithLifecycle()
    val audioStatus by audioEngine.statusMessage.collectAsStateWithLifecycle()

    val profile = (profileState as? DataState.Success)?.data
    val bookmarks = (bookmarksState as? DataState.Success)?.data.orEmpty()
    val examResults = (examResultsState as? DataState.Success)?.data.orEmpty()
    val srsCards = (srsCardsState as? DataState.Success)?.data.orEmpty()
    val notes = (notesState as? DataState.Success)?.data.orEmpty()
    val activityDays = (activityState as? DataState.Success)?.data.orEmpty()
    val weaknesses = (weaknessesState as? DataState.Success)?.data.orEmpty()

    val activeLevel = StudyLevel.entries.firstOrNull { it.code == profile?.activeLevel } ?: StudyLevel.N5
    val totalBankQuestions = remember(customQuestions) {
        val ids = HashSet<String>()
        QuestionBank.allQuestions.forEach { ids.add(it.id) }
        customQuestions.forEach { ids.add(it.id) }
        ids.size
    }
    val unreadNotifCount = remember(announcements, srsCards, activityDays, profile) {
        val now = System.currentTimeMillis()
        val dueCount = srsCards.count { it.nextReviewAtMillis <= now }
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val todayAns = activityDays.firstOrNull { it.dateKey == todayKey }?.questionsAnswered ?: 0L
        val targetGap = if (todayAns < (profile?.dailyTargetQuestions ?: 20L)) 1 else 0
        announcements.size + (if (dueCount > 0) 1 else 0) + targetGap
    }

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var activeSubScreen by remember { mutableStateOf<QuickDestination?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            appVm.clearToast()
        }
    }
    LaunchedEffect(platformToast) {
        platformToast?.let {
            snackbarHostState.showSnackbar(it)
            platformVm.clearToast()
        }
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
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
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
                                    appVm.reviewSrsCard(k, t, r, m, lvl, type, existing, q)
                                },
                                onSpeakJapanese = { audioEngine.speak(it) },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.DICTIONARY -> SmartDictionaryScreen(
                                bookmarks = bookmarks,
                                searchHistory = searchHistoryRecords.map { it.query },
                                onRecordSearch = { platformVm.recordSearch(it) },
                                onToggleBookmark = { key, type, term, reading, meaning, lvl, saved ->
                                    appVm.toggleBookmark(key, type, term, reading, meaning, lvl, saved)
                                },
                                onSpeakJapanese = { audioEngine.speak(it) },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.READING -> ReadingModeScreen(
                                onSpeakJapanese = { audioEngine.speak(it) },
                                onStartQuiz = { q ->
                                    activeSubScreen = null
                                    selectedTab = MainTab.PRACTICE
                                    appVm.startQuizSession("Pemahaman Bacaan", q.level, "CHAPTER", listOf(q))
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
                                    appVm.startQuizSession("Latihan Karier Jepang", q.level, "CATEGORY", listOf(q))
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
                                onSaveNote = { id, title, body, lvl -> appVm.saveNote(id, title, body, lvl) },
                                onDeleteNote = { id -> appVm.deleteNote(id) },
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
                                announcements = announcements,
                                onOpenFlashcards = { activeSubScreen = QuickDestination.FLASHCARDS },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.CERTIFICATE -> CertificateScreen(
                                profile = profile,
                                examResults = examResults,
                                onIssueCertificate = { platformVm.issueCertificate(profile, examResults.size) },
                                onBack = { activeSubScreen = null }
                            )
                            QuickDestination.ADMIN_PANEL -> AdminPanelScreen(
                                isAdmin = isAdmin,
                                leaderboard = leaderboard,
                                customQuestions = customQuestionRecords,
                                announcements = announcements,
                                planConfig = planConfig,
                                onAddQuestion = { id, lvl, cat, diff, tag, prompt, opts, correct, expl ->
                                    platformVm.addCustomQuestion(id, lvl, cat, diff, tag, prompt, opts, correct, expl)
                                },
                                onDeleteQuestion = { platformVm.deleteCustomQuestion(it) },
                                onBulkImportJson = { platformVm.bulkImportJson(it) },
                                onAddDictionary = { w, r, rm, m, lvl -> platformVm.addDictionaryEntry(w, r, rm, m, lvl) },
                                onAddAnnouncement = { t, b, p -> platformVm.addAnnouncement(t, b, p) },
                                onDeleteAnnouncement = { platformVm.deleteAnnouncement(it) },
                                onUpdatePlanConfig = { lim, price, hl -> platformVm.updatePlanConfig(lim, price, hl) },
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
                                totalBankQuestions = totalBankQuestions,
                                unreadNotificationCount = unreadNotifCount,
                                isAdmin = isAdmin,
                                onLevelChange = { lvl ->
                                    appVm.setActiveLevel(lvl)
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
                                    appVm.setActiveLevel(lvl)
                                    aiVm.setLevel(lvl)
                                },
                                onSpeakJapanese = { audioEngine.speak(it) },
                                onToggleBookmark = { key, type, term, reading, meaning, lvl, saved ->
                                    appVm.toggleBookmark(key, type, term, reading, meaning, lvl, saved)
                                },
                                onStartChapterQuiz = { ch ->
                                    val qs = QuestionBank.filterQuestions(level = ch.level, category = ch.category)
                                        .ifEmpty { QuestionBank.filterQuestions(level = ch.level) }
                                    selectedTab = MainTab.PRACTICE
                                    appVm.startQuizSession("${ch.level.code} • ${ch.title}", ch.level, "CHAPTER", qs.shuffled())
                                },
                                onStartJftExam = {
                                    selectedTab = MainTab.PRACTICE
                                    appVm.startQuizSession(
                                        "Simulasi Ujian JFT-Basic",
                                        StudyLevel.JFT,
                                        "EXAM_JFT",
                                        QuestionBank.filterQuestions(level = StudyLevel.JFT).shuffled(),
                                        480
                                    )
                                },
                                onOpenQuick = { dest -> activeSubScreen = dest },
                                onChapterViewed = { title -> appVm.markLastLesson(title) }
                            )
                            MainTab.PRACTICE -> PracticeScreen(
                                activeLevel = activeLevel,
                                examResults = examResults,
                                wrongIds = appVm.currentWrongQuestionIds(),
                                activeSession = quizSession,
                                extraQuestions = customQuestions,
                                onStartSession = { title, lvl, mode, qs, timer ->
                                    appVm.startQuizSession(title, lvl, mode, qs, timer)
                                },
                                onSelectAnswer = { qIdx, oIdx -> appVm.selectQuizAnswer(qIdx, oIdx) },
                                onNavigateQuestion = { idx -> appVm.navigateQuizQuestion(idx) },
                                onToggleFlag = { idx -> appVm.toggleQuizFlag(idx) },
                                onFinishSession = { appVm.finishQuizSession() },
                                onCloseSession = { appVm.closeQuizSession() },
                                onSpeakJapanese = { audioEngine.speak(it) }
                            )
                            MainTab.LEADERBOARD -> LeaderboardScreen(
                                entries = leaderboard,
                                currentUserId = uid
                            )
                            MainTab.PROFILE -> ProfileScreen(
                                email = email,
                                profile = profile,
                                bookmarks = bookmarks,
                                notes = notes,
                                isAdmin = isAdmin,
                                onUpdateSettings = { name, target, rem -> appVm.updateSettings(name, target, rem) },
                                onOpenQuick = { dest -> activeSubScreen = dest },
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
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
