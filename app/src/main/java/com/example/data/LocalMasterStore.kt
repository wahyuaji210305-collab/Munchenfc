package com.example.data

import android.content.Context
import com.example.firebase.ActivityDayRecord
import com.example.firebase.BookmarkRecord
import com.example.firebase.ExamResultRecord
import com.example.firebase.SearchHistoryRecord
import com.example.firebase.SrsCardRecord
import com.example.firebase.StudyNoteRecord
import com.example.firebase.UserProfileRecord
import com.example.firebase.WeaknessStatRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalMasterStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("japanese_master_local", Context.MODE_PRIVATE)

    private val _profilePhotoPath = MutableStateFlow(prefs.getString("profilePhotoPath", null))
    val profilePhotoPath: StateFlow<String?> = _profilePhotoPath.asStateFlow()

    private val _scheduleText = MutableStateFlow(prefs.getString("scheduleText", "Sen • Rab • Jum — 19:30") ?: "Sen • Rab • Jum — 19:30")
    val scheduleText: StateFlow<String> = _scheduleText.asStateFlow()

    private val _profile = MutableStateFlow(loadProfile())
    val profile: StateFlow<UserProfileRecord> = _profile.asStateFlow()

    private val _bookmarks = MutableStateFlow(loadBookmarks())
    val bookmarks: StateFlow<List<BookmarkRecord>> = _bookmarks.asStateFlow()

    private val _examResults = MutableStateFlow(loadExamResults())
    val examResults: StateFlow<List<ExamResultRecord>> = _examResults.asStateFlow()

    private val _srsCards = MutableStateFlow(loadSrsCards())
    val srsCards: StateFlow<List<SrsCardRecord>> = _srsCards.asStateFlow()

    private val _notes = MutableStateFlow(loadNotes())
    val notes: StateFlow<List<StudyNoteRecord>> = _notes.asStateFlow()

    private val _activityDays = MutableStateFlow(loadActivityDays())
    val activityDays: StateFlow<List<ActivityDayRecord>> = _activityDays.asStateFlow()

    private val _weaknesses = MutableStateFlow(loadWeaknesses())
    val weaknesses: StateFlow<List<WeaknessStatRecord>> = _weaknesses.asStateFlow()

    private val _searchHistory = MutableStateFlow(loadSearchHistory())
    val searchHistory: StateFlow<List<SearchHistoryRecord>> = _searchHistory.asStateFlow()

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    private fun yesterdayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86_400_000L))

    fun setActiveLevel(level: StudyLevel) {
        updateProfile(_profile.value.copy(activeLevel = level.code))
    }

    fun markLastLesson(title: String) {
        updateProfile(_profile.value.copy(lastLessonTitle = title.take(200)))
    }

    fun updateSettings(displayName: String, dailyTarget: Long, reminderEnabled: Boolean) {
        updateProfile(
            _profile.value.copy(
                displayName = displayName.trim().ifBlank { "Pembelajar" }.take(100),
                dailyTargetQuestions = dailyTarget.coerceIn(1L, 500L),
                reminderEnabled = reminderEnabled
            )
        )
    }

    fun updateSchedule(schedule: String) {
        val clean = schedule.trim().ifBlank { "Setiap hari — 19:30" }.take(80)
        _scheduleText.value = clean
        prefs.edit().putString("scheduleText", clean).apply()
    }

    fun saveProfilePhotoFromUri(uri: android.net.Uri): Boolean = runCatching {
        val dest = java.io.File(appContext.filesDir, "profile_photo_local.jpg")
        appContext.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        } ?: return false
        prefs.edit().putString("profilePhotoPath", dest.absolutePath).apply()
        _profilePhotoPath.value = dest.absolutePath
        true
    }.getOrDefault(false)

    fun exportBackupJson(): String {
        val p = _profile.value
        return JSONObject().apply {
            put("app", "日本語 MASTER")
            put("exportedAt", todayKey())
            put("displayName", p.displayName)
            put("activeLevel", p.activeLevel)
            put("dailyTargetQuestions", p.dailyTargetQuestions)
            put("streakDays", p.streakDays)
            put("totalXp", p.totalXp)
            put("totalAnswered", p.totalAnswered)
            put("totalCorrect", p.totalCorrect)
            put("totalStudySeconds", p.totalStudySeconds)
            put("scheduleText", _scheduleText.value)
            put("unlockedBadges", JSONArray(p.unlockedBadges))
            put("bookmarksCount", _bookmarks.value.size)
            put("examResultsCount", _examResults.value.size)
            put("notesCount", _notes.value.size)
            put("srsCardsCount", _srsCards.value.size)
        }.toString(2)
    }

    fun toggleBookmark(
        docKey: String,
        itemType: String,
        term: String,
        reading: String?,
        meaningId: String,
        level: StudyLevel,
        remove: Boolean
    ) {
        val current = _bookmarks.value.toMutableList()
        if (remove) {
            current.removeAll { it.id == docKey || it.term == term }
        } else {
            current.removeAll { it.id == docKey }
            current.add(
                0,
                BookmarkRecord(
                    id = docKey,
                    userId = "local",
                    itemType = itemType,
                    term = term.take(200),
                    reading = reading?.take(200),
                    meaningId = meaningId.take(400),
                    level = level.code
                )
            )
        }
        _bookmarks.value = current
        saveBookmarks(current)
    }

    fun recordExamCompletion(
        title: String,
        level: String,
        mode: String,
        correctCount: Int,
        totalCount: Int,
        durationSeconds: Int,
        wrongQuestionIds: List<String>,
        categoryStats: Map<String, Pair<Int, Int>>
    ) {
        val safeTotal = totalCount.coerceIn(1, 500)
        val safeCorrect = correctCount.coerceIn(0, safeTotal)
        val scorePercent = (safeCorrect * 100) / safeTotal
        val xpEarned = safeCorrect * 12 + (safeTotal - safeCorrect) * 3 + if (scorePercent >= 80) 25 else 0
        val today = todayKey()
        val yesterday = yesterdayKey()

        // 1. Exam result
        val resList = _examResults.value.toMutableList()
        resList.add(
            0,
            ExamResultRecord(
                id = "local_${System.currentTimeMillis()}",
                userId = "local",
                title = title.take(120).ifBlank { "Latihan" },
                level = level,
                mode = mode,
                scorePercent = scorePercent.toLong(),
                correctCount = safeCorrect.toLong(),
                totalCount = safeTotal.toLong(),
                durationSeconds = durationSeconds.coerceIn(0, 18000).toLong(),
                wrongQuestionIds = wrongQuestionIds.take(100)
            )
        )
        _examResults.value = resList.take(100)
        saveExamResults(_examResults.value)

        // 2. Daily activity
        val actList = _activityDays.value.toMutableList()
        val idx = actList.indexOfFirst { it.dateKey == today }
        if (idx >= 0) {
            val existing = actList[idx]
            actList[idx] = existing.copy(
                questionsAnswered = existing.questionsAnswered + safeTotal,
                correctCount = existing.correctCount + safeCorrect,
                xpEarned = existing.xpEarned + xpEarned
            )
        } else {
            actList.add(
                ActivityDayRecord(
                    id = today,
                    userId = "local",
                    dateKey = today,
                    questionsAnswered = safeTotal.toLong(),
                    correctCount = safeCorrect.toLong(),
                    xpEarned = xpEarned.toLong()
                )
            )
        }
        val sortedAct = actList.sortedBy { it.dateKey }
        _activityDays.value = sortedAct
        saveActivityDays(sortedAct)

        // 3. Weaknesses
        val weakList = _weaknesses.value.toMutableList()
        categoryStats.forEach { (cat, pair) ->
            val (attempts, wrongs) = pair
            val wId = "${level}_$cat"
            val wIdx = weakList.indexOfFirst { it.id == wId }
            if (wIdx >= 0) {
                val ex = weakList[wIdx]
                weakList[wIdx] = ex.copy(
                    attemptCount = ex.attemptCount + attempts,
                    wrongCount = ex.wrongCount + wrongs
                )
            } else {
                weakList.add(
                    WeaknessStatRecord(
                        id = wId,
                        userId = "local",
                        category = cat,
                        level = level,
                        attemptCount = attempts.toLong(),
                        wrongCount = wrongs.toLong()
                    )
                )
            }
        }
        _weaknesses.value = weakList
        saveWeaknesses(weakList)

        // 4. Profile stats & badges
        val p = _profile.value
        val newStreak = when (p.lastStudyDate) {
            today -> maxOf(1L, p.streakDays)
            yesterday -> p.streakDays + 1L
            else -> 1L
        }
        val newAnswered = p.totalAnswered + safeTotal
        val newCorrect = p.totalCorrect + safeCorrect
        val newXp = p.totalXp + xpEarned
        val badges = p.unlockedBadges.toMutableSet()
        badges.add("WELCOME")
        if (newAnswered >= 5) badges.add("FIRST_QUIZ")
        if (newAnswered >= 50) badges.add("SCHOLAR_50")
        if (scorePercent >= 90) badges.add("SHARPSHOOTER")
        if (newStreak >= 3) badges.add("STREAK_3")
        if (newStreak >= 7) badges.add("STREAK_7")
        if (newXp >= 500) badges.add("GOLD_500")
        if (mode == "EXAM_JLPT" || mode == "EXAM_JFT") badges.add("EXAM_CHALLENGER")

        updateProfile(
            p.copy(
                streakDays = newStreak,
                lastStudyDate = today,
                totalXp = newXp,
                totalAnswered = newAnswered,
                totalCorrect = newCorrect,
                totalStudySeconds = p.totalStudySeconds + durationSeconds.coerceIn(0, 18000),
                lastLessonTitle = title.take(200),
                unlockedBadges = badges.toList().take(30)
            )
        )
    }

    fun recordSrsReview(
        cardKey: String,
        term: String,
        reading: String?,
        meaningId: String,
        level: StudyLevel,
        cardType: String,
        existing: SrsCardRecord?,
        quality: Int
    ) {
        val prevReps = existing?.repetitions?.toInt() ?: 0
        val prevInterval = existing?.intervalDays?.toInt() ?: 0
        val prevEase = existing?.easeFactor ?: 2.5
        val prevLapses = existing?.lapses?.toInt() ?: 0

        val newReps: Int
        val newInterval: Int
        val newEase: Double
        val newLapses: Int
        if (quality < 3) {
            newReps = 0; newInterval = 0; newEase = (prevEase - 0.2).coerceAtLeast(1.3); newLapses = prevLapses + 1
        } else {
            newInterval = when (prevReps) {
                0 -> if (quality == 5) 3 else 1
                1 -> if (quality == 3) 4 else 6
                else -> (prevInterval * prevEase * if (quality == 5) 1.25 else if (quality == 3) 0.85 else 1.0).toInt().coerceAtLeast(1)
            }.coerceAtMost(3650)
            val delta = 0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)
            newReps = prevReps + 1
            newEase = (prevEase + delta).coerceIn(1.3, 5.0)
            newLapses = prevLapses
        }
        val nextReview = if (newInterval == 0) {
            System.currentTimeMillis() + 60_000L * 5
        } else {
            System.currentTimeMillis() + newInterval * 86_400_000L
        }

        val updated = SrsCardRecord(
            id = cardKey,
            userId = "local",
            cardKey = cardKey,
            term = term,
            reading = reading,
            meaningId = meaningId,
            level = level.code,
            cardType = cardType,
            repetitions = newReps.toLong(),
            intervalDays = newInterval.toLong(),
            easeFactor = newEase,
            lapses = newLapses.toLong(),
            nextReviewAtMillis = nextReview
        )
        val list = _srsCards.value.toMutableList()
        list.removeAll { it.cardKey == cardKey }
        list.add(updated)
        _srsCards.value = list
        saveSrsCards(list)
    }

    fun saveNote(noteId: String?, title: String, body: String, level: StudyLevel) {
        val safeTitle = title.trim().take(120)
        if (safeTitle.isEmpty()) return
        val list = _notes.value.toMutableList()
        val id = if (noteId.isNullOrBlank()) "note_${System.currentTimeMillis()}" else noteId
        list.removeAll { it.id == id }
        list.add(
            0,
            StudyNoteRecord(
                id = id,
                userId = "local",
                title = safeTitle,
                body = body.trim().take(4000),
                level = level.code
            )
        )
        _notes.value = list
        saveNotes(list)
    }

    fun deleteNote(noteId: String) {
        val list = _notes.value.filterNot { it.id == noteId }
        _notes.value = list
        saveNotes(list)
    }

    fun recordSearch(query: String) {
        val safe = query.trim().take(80)
        if (safe.length < 2) return
        val list = _searchHistory.value.toMutableList()
        list.removeAll { it.query.equals(safe, ignoreCase = true) }
        list.add(0, SearchHistoryRecord(id = "sh_${safe.hashCode()}", userId = "local", query = safe))
        val trimmed = list.take(20)
        _searchHistory.value = trimmed
        saveSearchHistory(trimmed)
    }

    private fun updateProfile(next: UserProfileRecord) {
        _profile.value = next
        val obj = JSONObject().apply {
            put("displayName", next.displayName)
            put("activeLevel", next.activeLevel)
            put("dailyTargetQuestions", next.dailyTargetQuestions)
            put("streakDays", next.streakDays)
            put("lastStudyDate", next.lastStudyDate ?: "")
            put("totalXp", next.totalXp)
            put("totalAnswered", next.totalAnswered)
            put("totalCorrect", next.totalCorrect)
            put("totalStudySeconds", next.totalStudySeconds)
            put("lastLessonTitle", next.lastLessonTitle ?: "")
            put("unlockedBadges", JSONArray(next.unlockedBadges))
            put("reminderEnabled", next.reminderEnabled)
        }
        prefs.edit().putString("profile", obj.toString()).apply()
    }

    private fun loadProfile(): UserProfileRecord {
        val raw = prefs.getString("profile", null) ?: return UserProfileRecord(
            id = "local",
            userId = "local",
            displayName = "Pembelajar",
            activeLevel = "N5",
            dailyTargetQuestions = 20L,
            unlockedBadges = listOf("WELCOME"),
            plan = "FREE"
        )
        return runCatching {
            val o = JSONObject(raw)
            val badgesArr = o.optJSONArray("unlockedBadges") ?: JSONArray()
            UserProfileRecord(
                id = "local",
                userId = "local",
                displayName = o.optString("displayName", "Pembelajar"),
                activeLevel = o.optString("activeLevel", "N5"),
                dailyTargetQuestions = o.optLong("dailyTargetQuestions", 20L),
                streakDays = o.optLong("streakDays", 0L),
                lastStudyDate = o.optString("lastStudyDate").ifBlank { null },
                totalXp = o.optLong("totalXp", 0L),
                totalAnswered = o.optLong("totalAnswered", 0L),
                totalCorrect = o.optLong("totalCorrect", 0L),
                totalStudySeconds = o.optLong("totalStudySeconds", 0L),
                lastLessonTitle = o.optString("lastLessonTitle").ifBlank { null },
                unlockedBadges = List(badgesArr.length()) { badgesArr.optString(it) },
                reminderEnabled = o.optBoolean("reminderEnabled", false),
                plan = "FREE"
            )
        }.getOrDefault(UserProfileRecord(id = "local", userId = "local", displayName = "Pembelajar", plan = "FREE"))
    }

    private fun saveBookmarks(list: List<BookmarkRecord>) {
        val arr = JSONArray()
        list.forEach { b ->
            arr.put(JSONObject().apply {
                put("id", b.id); put("itemType", b.itemType); put("term", b.term)
                put("reading", b.reading ?: ""); put("meaningId", b.meaningId); put("level", b.level)
            })
        }
        prefs.edit().putString("bookmarks", arr.toString()).apply()
    }

    private fun loadBookmarks(): List<BookmarkRecord> = runCatching {
        val arr = JSONArray(prefs.getString("bookmarks", "[]"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            BookmarkRecord(
                id = o.optString("id"), userId = "local", itemType = o.optString("itemType", "WORD"),
                term = o.optString("term"), reading = o.optString("reading").ifBlank { null },
                meaningId = o.optString("meaningId"), level = o.optString("level", "N5")
            )
        }
    }.getOrDefault(emptyList())

    private fun saveExamResults(list: List<ExamResultRecord>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id); put("title", r.title); put("level", r.level); put("mode", r.mode)
                put("scorePercent", r.scorePercent); put("correctCount", r.correctCount)
                put("totalCount", r.totalCount); put("durationSeconds", r.durationSeconds)
                put("wrongQuestionIds", JSONArray(r.wrongQuestionIds))
            })
        }
        prefs.edit().putString("examResults", arr.toString()).apply()
    }

    private fun loadExamResults(): List<ExamResultRecord> = runCatching {
        val arr = JSONArray(prefs.getString("examResults", "[]"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val wArr = o.optJSONArray("wrongQuestionIds") ?: JSONArray()
            ExamResultRecord(
                id = o.optString("id"), userId = "local", title = o.optString("title"),
                level = o.optString("level", "N5"), mode = o.optString("mode", "RANDOM"),
                scorePercent = o.optLong("scorePercent"), correctCount = o.optLong("correctCount"),
                totalCount = o.optLong("totalCount", 1L), durationSeconds = o.optLong("durationSeconds"),
                wrongQuestionIds = List(wArr.length()) { wArr.optString(it) }
            )
        }
    }.getOrDefault(emptyList())

    private fun saveSrsCards(list: List<SrsCardRecord>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("cardKey", c.cardKey); put("term", c.term); put("reading", c.reading ?: "")
                put("meaningId", c.meaningId); put("level", c.level); put("cardType", c.cardType)
                put("repetitions", c.repetitions); put("intervalDays", c.intervalDays)
                put("easeFactor", c.easeFactor); put("lapses", c.lapses)
                put("nextReviewAtMillis", c.nextReviewAtMillis)
            })
        }
        prefs.edit().putString("srsCards", arr.toString()).apply()
    }

    private fun loadSrsCards(): List<SrsCardRecord> = runCatching {
        val arr = JSONArray(prefs.getString("srsCards", "[]"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val key = o.optString("cardKey")
            SrsCardRecord(
                id = key, userId = "local", cardKey = key, term = o.optString("term"),
                reading = o.optString("reading").ifBlank { null }, meaningId = o.optString("meaningId"),
                level = o.optString("level", "N5"), cardType = o.optString("cardType", "VOCAB"),
                repetitions = o.optLong("repetitions"), intervalDays = o.optLong("intervalDays"),
                easeFactor = o.optDouble("easeFactor", 2.5), lapses = o.optLong("lapses"),
                nextReviewAtMillis = o.optLong("nextReviewAtMillis")
            )
        }
    }.getOrDefault(emptyList())

    private fun saveNotes(list: List<StudyNoteRecord>) {
        val arr = JSONArray()
        list.forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id); put("title", n.title); put("body", n.body); put("level", n.level)
            })
        }
        prefs.edit().putString("notes", arr.toString()).apply()
    }

    private fun loadNotes(): List<StudyNoteRecord> = runCatching {
        val arr = JSONArray(prefs.getString("notes", "[]"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            StudyNoteRecord(
                id = o.optString("id"), userId = "local", title = o.optString("title"),
                body = o.optString("body"), level = o.optString("level", "N5")
            )
        }
    }.getOrDefault(emptyList())

    private fun saveActivityDays(list: List<ActivityDayRecord>) {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(JSONObject().apply {
                put("dateKey", a.dateKey); put("questionsAnswered", a.questionsAnswered)
                put("correctCount", a.correctCount); put("xpEarned", a.xpEarned)
            })
        }
        prefs.edit().putString("activityDays", arr.toString()).apply()
    }

    private fun loadActivityDays(): List<ActivityDayRecord> = runCatching {
        val arr = JSONArray(prefs.getString("activityDays", "[]"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val dk = o.optString("dateKey")
            ActivityDayRecord(
                id = dk, userId = "local", dateKey = dk,
                questionsAnswered = o.optLong("questionsAnswered"),
                correctCount = o.optLong("correctCount"),
                xpEarned = o.optLong("xpEarned")
            )
        }
    }.getOrDefault(emptyList())

    private fun saveWeaknesses(list: List<WeaknessStatRecord>) {
        val arr = JSONArray()
        list.forEach { w ->
            arr.put(JSONObject().apply {
                put("id", w.id); put("category", w.category); put("level", w.level)
                put("attemptCount", w.attemptCount); put("wrongCount", w.wrongCount)
            })
        }
        prefs.edit().putString("weaknesses", arr.toString()).apply()
    }

    private fun loadWeaknesses(): List<WeaknessStatRecord> = runCatching {
        val arr = JSONArray(prefs.getString("weaknesses", "[]"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            WeaknessStatRecord(
                id = o.optString("id"), userId = "local", category = o.optString("category"),
                level = o.optString("level", "N5"), attemptCount = o.optLong("attemptCount"),
                wrongCount = o.optLong("wrongCount")
            )
        }
    }.getOrDefault(emptyList())

    private fun saveSearchHistory(list: List<SearchHistoryRecord>) {
        val arr = JSONArray()
        list.forEach { s -> arr.put(s.query) }
        prefs.edit().putString("searchHistory", arr.toString()).apply()
    }

    private fun loadSearchHistory(): List<SearchHistoryRecord> = runCatching {
        val arr = JSONArray(prefs.getString("searchHistory", "[]"))
        List(arr.length()) { i ->
            val q = arr.optString(i)
            SearchHistoryRecord(id = "sh_${q.hashCode()}", userId = "local", query = q)
        }
    }.getOrDefault(emptyList())
}
