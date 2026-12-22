package com.example.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NihonverseRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus login dengan Google terlebih dahulu.")
    }

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86_400_000L))

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { "item" }

    private fun <T> Flow<T>.wrapFirestoreFlow(path: String, op: OperationType, uid: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    fun observeProfile(): Flow<UserProfileRecord?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid).snapshots()
                .map { it.toObject(UserProfileRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreFlow(path, OperationType.GET, uid)
        )
    }

    fun observeBookmarks(): Flow<List<BookmarkRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks").snapshots()
                .map { snap -> snap.toObjects(BookmarkRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreFlow(path, OperationType.LIST, uid)
        )
    }

    fun observeExamResults(): Flow<List<ExamResultRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/examResults"
        emitAll(
            db.collection("users").document(uid).collection("examResults").snapshots()
                .map { snap ->
                    snap.toObjects(ExamResultRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .wrapFirestoreFlow(path, OperationType.LIST, uid)
        )
    }

    fun observeSrsCards(): Flow<List<SrsCardRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/srsCards"
        emitAll(
            db.collection("users").document(uid).collection("srsCards").snapshots()
                .map { snap -> snap.toObjects(SrsCardRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreFlow(path, OperationType.LIST, uid)
        )
    }

    fun observeNotes(): Flow<List<StudyNoteRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notes"
        emitAll(
            db.collection("users").document(uid).collection("notes").snapshots()
                .map { snap ->
                    snap.toObjects(StudyNoteRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .wrapFirestoreFlow(path, OperationType.LIST, uid)
        )
    }

    fun observeActivityDays(): Flow<List<ActivityDayRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/activity"
        emitAll(
            db.collection("users").document(uid).collection("activity").snapshots()
                .map { snap ->
                    snap.toObjects(ActivityDayRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.dateKey }
                }
                .wrapFirestoreFlow(path, OperationType.LIST, uid)
        )
    }

    fun observeWeaknesses(): Flow<List<WeaknessStatRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/weaknesses"
        emitAll(
            db.collection("users").document(uid).collection("weaknesses").snapshots()
                .map { snap -> snap.toObjects(WeaknessStatRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreFlow(path, OperationType.LIST, uid)
        )
    }

    suspend fun ensureProfileExists(displayName: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val snapshot = ref.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName.trim().ifBlank { "Learner" }.take(100)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "activeLevel" to "N5",
                    "dailyTargetQuestions" to 20L,
                    "streakDays" to 0L,
                    "totalXp" to 0L,
                    "totalAnswered" to 0L,
                    "totalCorrect" to 0L,
                    "unlockedBadges" to listOf("WELCOME"),
                    "reminderEnabled" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        activeLevel: String? = null,
        dailyTargetQuestions: Long? = null,
        displayName: String? = null,
        lastLessonTitle: String? = null,
        reminderEnabled: Boolean? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            activeLevel?.let { if (it in setOf("N5", "N4", "N3", "N2", "N1", "JFT")) updates["activeLevel"] = it }
            dailyTargetQuestions?.let { updates["dailyTargetQuestions"] = it.coerceIn(1L, 500L) }
            displayName?.let { updates["displayName"] = it.trim().ifBlank { "Learner" }.take(100) }
            lastLessonTitle?.let { updates["lastLessonTitle"] = it.take(200) }
            reminderEnabled?.let { updates["reminderEnabled"] = it }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(
        docKey: String,
        itemType: String,
        term: String,
        reading: String?,
        meaningId: String,
        level: String,
        remove: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$docKey"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(docKey)
            val ref = db.collection("users").document(uid).collection("bookmarks").document(docId)
            docPath = ref.path
            if (remove) {
                ref.delete().await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "itemType" to itemType,
                    "term" to term.take(200),
                    "reading" to reading?.take(200),
                    "meaningId" to meaningId.take(400),
                    "level" to if (level in setOf("N5", "N4", "N3", "N2", "N1", "JFT")) level else "N5",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (remove) OperationType.DELETE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordExamCompletion(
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
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/examResults"
        return try {
            val uid = requireUserId()
            val safeTotal = totalCount.coerceIn(1, 500)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val scorePercent = (safeCorrect * 100) / safeTotal
            val xpEarned = safeCorrect * 12 + (safeTotal - safeCorrect) * 3 + if (scorePercent >= 80) 25 else 0
            val today = todayDateKey()
            val yesterday = yesterdayDateKey()

            // 1. Save exam result
            val resRef = db.collection("users").document(uid).collection("examResults").document()
            docPath = resRef.path
            resRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.take(120).ifBlank { "Latihan" },
                    "level" to level,
                    "mode" to mode,
                    "scorePercent" to scorePercent.toLong(),
                    "correctCount" to safeCorrect.toLong(),
                    "totalCount" to safeTotal.toLong(),
                    "durationSeconds" to durationSeconds.coerceIn(0, 18000).toLong(),
                    "wrongQuestionIds" to wrongQuestionIds.take(100),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // 2. Update daily activity
            val actRef = db.collection("users").document(uid).collection("activity").document(today)
            val actSnap = actRef.get().await()
            if (actSnap.exists()) {
                actRef.update(
                    mapOf(
                        "questionsAnswered" to FieldValue.increment(safeTotal.toLong()),
                        "correctCount" to FieldValue.increment(safeCorrect.toLong()),
                        "xpEarned" to FieldValue.increment(xpEarned.toLong()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                actRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to today,
                        "questionsAnswered" to safeTotal.toLong(),
                        "correctCount" to safeCorrect.toLong(),
                        "xpEarned" to xpEarned.toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // 3. Update weakness stats per category
            categoryStats.forEach { (category, pair) ->
                val (attempts, wrongs) = pair
                val wId = sanitizeDocId("${level}_$category")
                val wRef = db.collection("users").document(uid).collection("weaknesses").document(wId)
                val wSnap = wRef.get().await()
                if (wSnap.exists()) {
                    wRef.update(
                        mapOf(
                            "attemptCount" to FieldValue.increment(attempts.toLong()),
                            "wrongCount" to FieldValue.increment(wrongs.toLong()),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    wRef.set(
                        mapOf(
                            "userId" to uid,
                            "category" to category.take(40),
                            "level" to level,
                            "attemptCount" to attempts.toLong(),
                            "wrongCount" to wrongs.toLong(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 4. Update user profile streak, totals, and badges
            val profileRef = db.collection("users").document(uid)
            val profileSnap = profileRef.get().await()
            if (profileSnap.exists()) {
                val prevStreak = (profileSnap.getLong("streakDays") ?: currentProfile?.streakDays ?: 0L)
                val prevDate = profileSnap.getString("lastStudyDate") ?: currentProfile?.lastStudyDate
                val newStreak = when (prevDate) {
                    today -> maxOf(1L, prevStreak)
                    yesterday -> prevStreak + 1L
                    else -> 1L
                }
                val newAnswered = (profileSnap.getLong("totalAnswered") ?: 0L) + safeTotal
                val newXp = (profileSnap.getLong("totalXp") ?: 0L) + xpEarned
                val existingBadges = currentProfile?.unlockedBadges.orEmpty().toMutableSet()
                existingBadges.add("WELCOME")
                if (newAnswered >= 5) existingBadges.add("FIRST_QUIZ")
                if (newAnswered >= 50) existingBadges.add("SCHOLAR_50")
                if (scorePercent >= 90) existingBadges.add("SHARPSHOOTER")
                if (newStreak >= 3) existingBadges.add("STREAK_3")
                if (newStreak >= 7) existingBadges.add("STREAK_7")
                if (newXp >= 500) existingBadges.add("GOLD_500")
                if (mode == "EXAM_JLPT" || mode == "EXAM_JFT") existingBadges.add("EXAM_CHALLENGER")

                val newCorrect = (profileSnap.getLong("totalCorrect") ?: 0L) + safeCorrect
                val newAccuracy = if (newAnswered > 0) (newCorrect * 100L) / newAnswered else 0L
                val safeDisplayName = (profileSnap.getString("displayName") ?: currentProfile?.displayName ?: "Pembelajar").take(100)
                val safeActiveLevel = profileSnap.getString("activeLevel") ?: level

                profileRef.update(
                    mapOf(
                        "streakDays" to newStreak,
                        "lastStudyDate" to today,
                        "totalXp" to FieldValue.increment(xpEarned.toLong()),
                        "totalAnswered" to FieldValue.increment(safeTotal.toLong()),
                        "totalCorrect" to FieldValue.increment(safeCorrect.toLong()),
                        "totalStudySeconds" to FieldValue.increment(durationSeconds.coerceIn(0, 18000).toLong()),
                        "lastLessonTitle" to title.take(200),
                        "unlockedBadges" to existingBadges.toList().take(30),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                // 5. Sync public summary to /leaderboard/{uid}
                db.collection("leaderboard").document(uid).set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeDisplayName,
                        "activeLevel" to safeActiveLevel,
                        "totalXp" to newXp,
                        "streakDays" to newStreak,
                        "accuracyPercent" to newAccuracy,
                        "totalAnswered" to newAnswered,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordSrsReview(
        cardKey: String,
        term: String,
        reading: String?,
        meaningId: String,
        level: String,
        cardType: String,
        existing: SrsCardRecord?,
        quality: Int // 1=Again, 3=Hard, 4=Good, 5=Easy
    ): Result<Unit> {
        val docId = sanitizeDocId(cardKey)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/srsCards/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("srsCards").document(docId)
            docPath = ref.path

            val prevReps = existing?.repetitions?.toInt() ?: 0
            val prevInterval = existing?.intervalDays?.toInt() ?: 0
            val prevEase = existing?.easeFactor ?: 2.5
            val prevLapses = existing?.lapses?.toInt() ?: 0

            val (newReps, newInterval, newEase, newLapses) = if (quality < 3) {
                Quad(0, 0, (prevEase - 0.2).coerceAtLeast(1.3), prevLapses + 1)
            } else {
                val interval = when (prevReps) {
                    0 -> if (quality == 5) 3 else 1
                    1 -> if (quality == 3) 4 else 6
                    else -> (prevInterval * prevEase * if (quality == 5) 1.25 else if (quality == 3) 0.85 else 1.0).toInt().coerceAtLeast(1)
                }
                val easeDelta = 0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)
                Quad(prevReps + 1, interval.coerceAtMost(3650), (prevEase + easeDelta).coerceIn(1.3, 5.0), prevLapses)
            }

            val nextReviewMillis = if (newInterval == 0) {
                System.currentTimeMillis() + 60_000L * 5
            } else {
                System.currentTimeMillis() + newInterval * 86_400_000L
            }

            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "repetitions" to newReps.toLong(),
                        "intervalDays" to newInterval.toLong(),
                        "easeFactor" to newEase,
                        "lapses" to newLapses.toLong(),
                        "nextReviewAtMillis" to nextReviewMillis,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "cardKey" to cardKey.take(120),
                    "term" to term.take(100),
                    "reading" to reading?.take(120),
                    "meaningId" to meaningId.take(300),
                    "level" to level,
                    "cardType" to cardType,
                    "repetitions" to newReps.toLong(),
                    "intervalDays" to newInterval.toLong(),
                    "easeFactor" to newEase,
                    "lapses" to newLapses.toLong(),
                    "nextReviewAtMillis" to nextReviewMillis,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveNote(noteId: String?, title: String, body: String, level: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes"
        return try {
            val uid = requireUserId()
            val safeTitle = title.trim().take(120)
            require(safeTitle.isNotEmpty()) { "Judul catatan wajib diisi." }
            val safeBody = body.trim().take(4000)
            val safeLevel = if (level in setOf("N5", "N4", "N3", "N2", "N1", "JFT")) level else "N5"
            val col = db.collection("users").document(uid).collection("notes")
            if (noteId.isNullOrBlank()) {
                val ref = col.document()
                docPath = ref.path
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "title" to safeTitle,
                        "body" to safeBody,
                        "level" to safeLevel,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = col.document(noteId)
                docPath = ref.path
                ref.update(
                    mapOf(
                        "title" to safeTitle,
                        "body" to safeBody,
                        "level" to safeLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (noteId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notes").document(noteId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private data class Quad(val a: Int, val b: Int, val c: Double, val d: Int)
}
