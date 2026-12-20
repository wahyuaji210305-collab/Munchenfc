package com.example.data

import android.content.Context
import com.example.firebase.ActivityDayRecord
import com.example.firebase.BookmarkRecord
import com.example.firebase.ExamResultRecord
import com.example.firebase.NihonverseStore
import com.example.firebase.SrsCardRecord
import com.example.firebase.StudyNoteRecord
import com.example.firebase.UserProfileRecord
import com.example.firebase.WeaknessStatRecord
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * On-device persistence for learners using Nihonverse without Google Sign-In.
 * Never calls Firestore or Firebase Auth.
 */
class LocalProgressStore(context: Context) : NihonverseStore {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(loadProfile())
    private val _bookmarks = MutableStateFlow(loadBookmarks())
    private val _examResults = MutableStateFlow(loadExamResults())
    private val _srsCards = MutableStateFlow(loadSrsCards())
    private val _notes = MutableStateFlow(loadNotes())
    private val _activityDays = MutableStateFlow(loadActivityDays())
    private val _weaknesses = MutableStateFlow(loadWeaknesses())

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86_400_000L))

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { "item" }

    override fun observeProfile(): Flow<UserProfileRecord?> = _profile.asStateFlow()
    override fun observeBookmarks(): Flow<List<BookmarkRecord>> = _bookmarks.asStateFlow()
    override fun observeExamResults(): Flow<List<ExamResultRecord>> = _examResults.asStateFlow()
    override fun observeSrsCards(): Flow<List<SrsCardRecord>> = _srsCards.asStateFlow()
    override fun observeNotes(): Flow<List<StudyNoteRecord>> = _notes.asStateFlow()
    override fun observeActivityDays(): Flow<List<ActivityDayRecord>> = _activityDays.asStateFlow()
    override fun observeWeaknesses(): Flow<List<WeaknessStatRecord>> = _weaknesses.asStateFlow()

    override suspend fun ensureProfileExists(displayName: String): Result<Unit> {
        if (_profile.value == null) {
            val safeName = displayName.trim().ifBlank { "Pembelajar" }.take(100)
            val created = UserProfileRecord(
                id = LOCAL_UID,
                userId = LOCAL_UID,
                displayName = safeName,
                activeLevel = "N5",
                dailyTargetQuestions = 20L,
                streakDays = 0L,
                totalXp = 0L,
                totalAnswered = 0L,
                totalCorrect = 0L,
                unlockedBadges = listOf("WELCOME"),
                reminderEnabled = false,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            saveProfile(created)
        }
        return Result.success(Unit)
    }

    override suspend fun updateProfilePreferences(
        activeLevel: String?,
        dailyTargetQuestions: Long?,
        displayName: String?,
        lastLessonTitle: String?,
        reminderEnabled: Boolean?
    ): Result<Unit> {
        val current = _profile.value ?: UserProfileRecord(id = LOCAL_UID, userId = LOCAL_UID)
        val updated = current.copy(
            activeLevel = activeLevel?.takeIf { it in VALID_LEVELS } ?: current.activeLevel,
            dailyTargetQuestions = dailyTargetQuestions?.coerceIn(1L, 500L) ?: current.dailyTargetQuestions,
            displayName = displayName?.trim()?.ifBlank { "Pembelajar" }?.take(100) ?: current.displayName,
            lastLessonTitle = lastLessonTitle?.take(200) ?: current.lastLessonTitle,
            reminderEnabled = reminderEnabled ?: current.reminderEnabled,
            updatedAt = Timestamp.now()
        )
        saveProfile(updated)
        return Result.success(Unit)
    }

    override suspend fun toggleBookmark(
        docKey: String,
        itemType: String,
        term: String,
        reading: String?,
        meaningId: String,
        level: String,
        remove: Boolean
    ): Result<Unit> {
        val docId = sanitizeDocId(docKey)
        val current = _bookmarks.value.toMutableList()
        current.removeAll { it.id == docId }
        if (!remove) {
            val safeLevel = if (level in VALID_LEVELS) level else "N5"
            current.add(
                0,
                BookmarkRecord(
                    id = docId,
                    userId = LOCAL_UID,
                    itemType = itemType,
                    term = term.take(200),
                    reading = reading?.take(200),
                    meaningId = meaningId.take(400),
                    level = safeLevel,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
            )
        }
        saveBookmarks(current)
        return Result.success(Unit)
    }

    override suspend fun recordExamCompletion(
        title: String,
        level: String,
        mode: String,
        correctCount: Int,
        totalCount: Int,
        durationSeconds: Int,
        wrongQuestionIds: List<String>,
        categoryStats: Map<String, Pair<Int, Int>>,
        currentProfile: UserProfileRecord?
    ): Result<Unit> {
        val safeTotal = totalCount.coerceIn(1, 500)
        val safeCorrect = correctCount.coerceIn(0, safeTotal)
        val scorePercent = (safeCorrect * 100) / safeTotal
        val xpEarned = safeCorrect * 12 + (safeTotal - safeCorrect) * 3 + if (scorePercent >= 80) 25 else 0
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()
        val now = Timestamp.now()

        // 1. Exam result history
        val results = _examResults.value.toMutableList()
        results.add(
            0,
            ExamResultRecord(
                id = UUID.randomUUID().toString(),
                userId = LOCAL_UID,
                title = title.take(120).ifBlank { "Latihan" },
                level = level,
                mode = mode,
                scorePercent = scorePercent.toLong(),
                correctCount = safeCorrect.toLong(),
                totalCount = safeTotal.toLong(),
                durationSeconds = durationSeconds.coerceIn(0, 18000).toLong(),
                wrongQuestionIds = wrongQuestionIds.take(100),
                createdAt = now,
                updatedAt = now
            )
        )
        saveExamResults(results.take(100))

        // 2. Daily activity
        val activities = _activityDays.value.toMutableList()
        val actIdx = activities.indexOfFirst { it.dateKey == today }
        if (actIdx >= 0) {
            val prev = activities[actIdx]
            activities[actIdx] = prev.copy(
                questionsAnswered = prev.questionsAnswered + safeTotal,
                correctCount = prev.correctCount + safeCorrect,
                xpEarned = prev.xpEarned + xpEarned,
                updatedAt = now
            )
        } else {
            activities.add(
                ActivityDayRecord(
                    id = today,
                    userId = LOCAL_UID,
                    dateKey = today,
                    questionsAnswered = safeTotal.toLong(),
                    correctCount = safeCorrect.toLong(),
                    xpEarned = xpEarned.toLong(),
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
        saveActivityDays(activities.sortedBy { it.dateKey })

        // 3. Weakness stats per category
        val weakList = _weaknesses.value.toMutableList()
        categoryStats.forEach { (category, pair) ->
            val (attempts, wrongs) = pair
            val wId = sanitizeDocId("${level}_$category")
            val wIdx = weakList.indexOfFirst { it.id == wId }
            if (wIdx >= 0) {
                val prev = weakList[wIdx]
                weakList[wIdx] = prev.copy(
                    attemptCount = prev.attemptCount + attempts,
                    wrongCount = prev.wrongCount + wrongs,
                    updatedAt = now
                )
            } else {
                weakList.add(
                    WeaknessStatRecord(
                        id = wId,
                        userId = LOCAL_UID,
                        category = category.take(40),
                        level = level,
                        attemptCount = attempts.toLong(),
                        wrongCount = wrongs.toLong(),
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
        }
        saveWeaknesses(weakList)

        // 4. Profile streak, totals, and badges
        val profile = _profile.value ?: currentProfile ?: UserProfileRecord(id = LOCAL_UID, userId = LOCAL_UID)
        val newStreak = when (profile.lastStudyDate) {
            today -> maxOf(1L, profile.streakDays)
            yesterday -> profile.streakDays + 1L
            else -> 1L
        }
        val newAnswered = profile.totalAnswered + safeTotal
        val newXp = profile.totalXp + xpEarned
        val badges = profile.unlockedBadges.toMutableSet()
        badges.add("WELCOME")
        if (newAnswered >= 5) badges.add("FIRST_QUIZ")
        if (newAnswered >= 50) badges.add("SCHOLAR_50")
        if (scorePercent >= 90) badges.add("SHARPSHOOTER")
        if (newStreak >= 3) badges.add("STREAK_3")
        if (newStreak >= 7) badges.add("STREAK_7")
        if (newXp >= 500) badges.add("GOLD_500")
        if (mode == "EXAM_JLPT" || mode == "EXAM_JFT") badges.add("EXAM_CHALLENGER")

        saveProfile(
            profile.copy(
                streakDays = newStreak,
                lastStudyDate = today,
                totalXp = newXp,
                totalAnswered = newAnswered,
                totalCorrect = profile.totalCorrect + safeCorrect,
                lastLessonTitle = title.take(200),
                unlockedBadges = badges.toList().take(30),
                updatedAt = now
            )
        )
        return Result.success(Unit)
    }

    override suspend fun recordSrsReview(
        cardKey: String,
        term: String,
        reading: String?,
        meaningId: String,
        level: String,
        cardType: String,
        existing: SrsCardRecord?,
        quality: Int
    ): Result<Unit> {
        val docId = sanitizeDocId(cardKey)
        val prevReps = existing?.repetitions?.toInt() ?: 0
        val prevInterval = existing?.intervalDays?.toInt() ?: 0
        val prevEase = existing?.easeFactor ?: 2.5
        val prevLapses = existing?.lapses?.toInt() ?: 0

        val newReps: Int
        val newInterval: Int
        val newEase: Double
        val newLapses: Int
        if (quality < 3) {
            newReps = 0
            newInterval = 0
            newEase = (prevEase - 0.2).coerceAtLeast(1.3)
            newLapses = prevLapses + 1
        } else {
            val interval = when (prevReps) {
                0 -> if (quality == 5) 3 else 1
                1 -> if (quality == 3) 4 else 6
                else -> (prevInterval * prevEase * if (quality == 5) 1.25 else if (quality == 3) 0.85 else 1.0)
                    .toInt()
                    .coerceAtLeast(1)
            }
            val easeDelta = 0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)
            newReps = prevReps + 1
            newInterval = interval.coerceAtMost(3650)
            newEase = (prevEase + easeDelta).coerceIn(1.3, 5.0)
            newLapses = prevLapses
        }

        val nextReviewMillis = if (newInterval == 0) {
            System.currentTimeMillis() + 60_000L * 5
        } else {
            System.currentTimeMillis() + newInterval * 86_400_000L
        }

        val list = _srsCards.value.toMutableList()
        list.removeAll { it.id == docId }
        list.add(
            SrsCardRecord(
                id = docId,
                userId = LOCAL_UID,
                cardKey = cardKey.take(120),
                term = term.take(100),
                reading = reading?.take(120),
                meaningId = meaningId.take(300),
                level = level,
                cardType = cardType,
                repetitions = newReps.toLong(),
                intervalDays = newInterval.toLong(),
                easeFactor = newEase,
                lapses = newLapses.toLong(),
                nextReviewAtMillis = nextReviewMillis,
                createdAt = existing?.createdAt ?: Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        )
        saveSrsCards(list)
        return Result.success(Unit)
    }

    override suspend fun saveNote(noteId: String?, title: String, body: String, level: String): Result<Unit> {
        val safeTitle = title.trim().take(120)
        if (safeTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Judul catatan wajib diisi."))
        }
        val safeBody = body.trim().take(4000)
        val safeLevel = if (level in VALID_LEVELS) level else "N5"
        val now = Timestamp.now()
        val list = _notes.value.toMutableList()

        if (noteId.isNullOrBlank()) {
            list.add(
                0,
                StudyNoteRecord(
                    id = UUID.randomUUID().toString(),
                    userId = LOCAL_UID,
                    title = safeTitle,
                    body = safeBody,
                    level = safeLevel,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            val idx = list.indexOfFirst { it.id == noteId }
            if (idx >= 0) {
                val prev = list[idx]
                list[idx] = prev.copy(
                    title = safeTitle,
                    body = safeBody,
                    level = safeLevel,
                    updatedAt = now
                )
            } else {
                list.add(
                    0,
                    StudyNoteRecord(
                        id = noteId,
                        userId = LOCAL_UID,
                        title = safeTitle,
                        body = safeBody,
                        level = safeLevel,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
        }
        saveNotes(list.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L })
        return Result.success(Unit)
    }

    override suspend fun deleteNote(noteId: String): Result<Unit> {
        val list = _notes.value.filterNot { it.id == noteId }
        saveNotes(list)
        return Result.success(Unit)
    }

    // --- Serialization helpers ---

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).mapNotNull { optString(it).takeIf(String::isNotBlank) }

    private fun loadProfile(): UserProfileRecord? {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            UserProfileRecord(
                id = LOCAL_UID,
                userId = LOCAL_UID,
                displayName = o.optString("displayName", "Pembelajar"),
                activeLevel = o.optString("activeLevel", "N5"),
                dailyTargetQuestions = o.optLong("dailyTargetQuestions", 20L),
                streakDays = o.optLong("streakDays", 0L),
                lastStudyDate = o.optString("lastStudyDate", "").ifBlank { null },
                totalXp = o.optLong("totalXp", 0L),
                totalAnswered = o.optLong("totalAnswered", 0L),
                totalCorrect = o.optLong("totalCorrect", 0L),
                lastLessonTitle = o.optString("lastLessonTitle", "").ifBlank { null },
                unlockedBadges = o.optJSONArray("unlockedBadges")?.toStringList() ?: listOf("WELCOME"),
                reminderEnabled = o.optBoolean("reminderEnabled", false)
            )
        }.getOrNull()
    }

    private fun saveProfile(profile: UserProfileRecord) {
        val o = JSONObject().apply {
            put("displayName", profile.displayName)
            put("activeLevel", profile.activeLevel)
            put("dailyTargetQuestions", profile.dailyTargetQuestions)
            put("streakDays", profile.streakDays)
            put("lastStudyDate", profile.lastStudyDate ?: "")
            put("totalXp", profile.totalXp)
            put("totalAnswered", profile.totalAnswered)
            put("totalCorrect", profile.totalCorrect)
            put("lastLessonTitle", profile.lastLessonTitle ?: "")
            put("unlockedBadges", JSONArray(profile.unlockedBadges))
            put("reminderEnabled", profile.reminderEnabled)
        }
        prefs.edit().putString(KEY_PROFILE, o.toString()).apply()
        _profile.value = profile
    }

    private fun loadBookmarks(): List<BookmarkRecord> {
        val raw = prefs.getString(KEY_BOOKMARKS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                BookmarkRecord(
                    id = o.optString("id"),
                    userId = LOCAL_UID,
                    itemType = o.optString("itemType", "WORD"),
                    term = o.optString("term"),
                    reading = o.optString("reading", "").ifBlank { null },
                    meaningId = o.optString("meaningId"),
                    level = o.optString("level", "N5")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveBookmarks(list: List<BookmarkRecord>) {
        val arr = JSONArray()
        list.forEach { b ->
            arr.put(JSONObject().apply {
                put("id", b.id)
                put("itemType", b.itemType)
                put("term", b.term)
                put("reading", b.reading ?: "")
                put("meaningId", b.meaningId)
                put("level", b.level)
            })
        }
        prefs.edit().putString(KEY_BOOKMARKS, arr.toString()).apply()
        _bookmarks.value = list
    }

    private fun loadExamResults(): List<ExamResultRecord> {
        val raw = prefs.getString(KEY_EXAMS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val tsMillis = o.optLong("createdAtMillis", 0L)
                ExamResultRecord(
                    id = o.optString("id"),
                    userId = LOCAL_UID,
                    title = o.optString("title"),
                    level = o.optString("level", "N5"),
                    mode = o.optString("mode", "RANDOM"),
                    scorePercent = o.optLong("scorePercent", 0L),
                    correctCount = o.optLong("correctCount", 0L),
                    totalCount = o.optLong("totalCount", 1L),
                    durationSeconds = o.optLong("durationSeconds", 0L),
                    wrongQuestionIds = o.optJSONArray("wrongQuestionIds")?.toStringList().orEmpty(),
                    createdAt = if (tsMillis > 0L) Timestamp(Date(tsMillis)) else null
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveExamResults(list: List<ExamResultRecord>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id)
                put("title", r.title)
                put("level", r.level)
                put("mode", r.mode)
                put("scorePercent", r.scorePercent)
                put("correctCount", r.correctCount)
                put("totalCount", r.totalCount)
                put("durationSeconds", r.durationSeconds)
                put("wrongQuestionIds", JSONArray(r.wrongQuestionIds))
                put("createdAtMillis", r.createdAt?.toDate()?.time ?: System.currentTimeMillis())
            })
        }
        prefs.edit().putString(KEY_EXAMS, arr.toString()).apply()
        _examResults.value = list
    }

    private fun loadSrsCards(): List<SrsCardRecord> {
        val raw = prefs.getString(KEY_SRS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SrsCardRecord(
                    id = o.optString("id"),
                    userId = LOCAL_UID,
                    cardKey = o.optString("cardKey"),
                    term = o.optString("term"),
                    reading = o.optString("reading", "").ifBlank { null },
                    meaningId = o.optString("meaningId"),
                    level = o.optString("level", "N5"),
                    cardType = o.optString("cardType", "VOCAB"),
                    repetitions = o.optLong("repetitions", 0L),
                    intervalDays = o.optLong("intervalDays", 0L),
                    easeFactor = o.optDouble("easeFactor", 2.5),
                    lapses = o.optLong("lapses", 0L),
                    nextReviewAtMillis = o.optLong("nextReviewAtMillis", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveSrsCards(list: List<SrsCardRecord>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("cardKey", c.cardKey)
                put("term", c.term)
                put("reading", c.reading ?: "")
                put("meaningId", c.meaningId)
                put("level", c.level)
                put("cardType", c.cardType)
                put("repetitions", c.repetitions)
                put("intervalDays", c.intervalDays)
                put("easeFactor", c.easeFactor)
                put("lapses", c.lapses)
                put("nextReviewAtMillis", c.nextReviewAtMillis)
            })
        }
        prefs.edit().putString(KEY_SRS, arr.toString()).apply()
        _srsCards.value = list
    }

    private fun loadNotes(): List<StudyNoteRecord> {
        val raw = prefs.getString(KEY_NOTES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val tsMillis = o.optLong("updatedAtMillis", 0L)
                StudyNoteRecord(
                    id = o.optString("id"),
                    userId = LOCAL_UID,
                    title = o.optString("title"),
                    body = o.optString("body"),
                    level = o.optString("level", "N5"),
                    updatedAt = if (tsMillis > 0L) Timestamp(Date(tsMillis)) else null
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveNotes(list: List<StudyNoteRecord>) {
        val arr = JSONArray()
        list.forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("body", n.body)
                put("level", n.level)
                put("updatedAtMillis", n.updatedAt?.toDate()?.time ?: System.currentTimeMillis())
            })
        }
        prefs.edit().putString(KEY_NOTES, arr.toString()).apply()
        _notes.value = list
    }

    private fun loadActivityDays(): List<ActivityDayRecord> {
        val raw = prefs.getString(KEY_ACTIVITY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ActivityDayRecord(
                    id = o.optString("id"),
                    userId = LOCAL_UID,
                    dateKey = o.optString("dateKey"),
                    questionsAnswered = o.optLong("questionsAnswered", 0L),
                    correctCount = o.optLong("correctCount", 0L),
                    xpEarned = o.optLong("xpEarned", 0L)
                )
            }.sortedBy { it.dateKey }
        }.getOrDefault(emptyList())
    }

    private fun saveActivityDays(list: List<ActivityDayRecord>) {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(JSONObject().apply {
                put("id", d.id)
                put("dateKey", d.dateKey)
                put("questionsAnswered", d.questionsAnswered)
                put("correctCount", d.correctCount)
                put("xpEarned", d.xpEarned)
            })
        }
        prefs.edit().putString(KEY_ACTIVITY, arr.toString()).apply()
        _activityDays.value = list
    }

    private fun loadWeaknesses(): List<WeaknessStatRecord> {
        val raw = prefs.getString(KEY_WEAKNESSES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                WeaknessStatRecord(
                    id = o.optString("id"),
                    userId = LOCAL_UID,
                    category = o.optString("category"),
                    level = o.optString("level", "N5"),
                    attemptCount = o.optLong("attemptCount", 0L),
                    wrongCount = o.optLong("wrongCount", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveWeaknesses(list: List<WeaknessStatRecord>) {
        val arr = JSONArray()
        list.forEach { w ->
            arr.put(JSONObject().apply {
                put("id", w.id)
                put("category", w.category)
                put("level", w.level)
                put("attemptCount", w.attemptCount)
                put("wrongCount", w.wrongCount)
            })
        }
        prefs.edit().putString(KEY_WEAKNESSES, arr.toString()).apply()
        _weaknesses.value = list
    }

    companion object {
        const val LOCAL_UID = "local_guest"
        private const val PREFS_NAME = "nihonverse_local_progress"
        private const val KEY_PROFILE = "profile"
        private const val KEY_BOOKMARKS = "bookmarks"
        private const val KEY_EXAMS = "exam_results"
        private const val KEY_SRS = "srs_cards"
        private const val KEY_NOTES = "notes"
        private const val KEY_ACTIVITY = "activity_days"
        private const val KEY_WEAKNESSES = "weaknesses"
        private val VALID_LEVELS = setOf("N5", "N4", "N3", "N2", "N1", "JFT")
    }
}
