package com.example.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray

const val MASTER_ADMIN_EMAIL = "oyhdhfgk@gmail.com"

fun isVerifiedAdmin(): Boolean {
    val user = Firebase.auth.currentUser ?: return false
    return user.isEmailVerified && user.email.equals(MASTER_ADMIN_EMAIL, ignoreCase = true)
}

class MasterPlatformRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Harus login dengan Google terlebih dahulu.")

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { "item" }

    private fun <T> Flow<T>.wrapPlatformFlow(path: String, op: OperationType, uid: String): Flow<T> =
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

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("leaderboard")
                .orderBy("totalXp", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap -> snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapPlatformFlow("leaderboard", OperationType.LIST, uid)
        )
    }

    fun observeCustomQuestions(): Flow<List<CustomQuestionRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("questions")
                .limit(500)
                .snapshots()
                .map { snap -> snap.toObjects(CustomQuestionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapPlatformFlow("questions", OperationType.LIST, uid)
        )
    }

    fun observeCustomMaterials(): Flow<List<CustomMaterialRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("materials")
                .limit(200)
                .snapshots()
                .map { snap -> snap.toObjects(CustomMaterialRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapPlatformFlow("materials", OperationType.LIST, uid)
        )
    }

    fun observeCustomDictionary(): Flow<List<CustomDictionaryRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("dictionary")
                .limit(300)
                .snapshots()
                .map { snap -> snap.toObjects(CustomDictionaryRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapPlatformFlow("dictionary", OperationType.LIST, uid)
        )
    }

    fun observeAnnouncements(): Flow<List<AnnouncementRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("announcements")
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AnnouncementRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<AnnouncementRecord> { it.pinned }.thenByDescending { it.createdAt?.toDate()?.time ?: 0L })
                }
                .wrapPlatformFlow("announcements", OperationType.LIST, uid)
        )
    }

    fun observePlanConfig(): Flow<PlanConfigRecord?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("appConfig").document("plans").snapshots()
                .map { it.toObject(PlanConfigRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapPlatformFlow("appConfig/plans", OperationType.GET, uid)
        )
    }

    fun observeSearchHistory(): Flow<List<SearchHistoryRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("searchHistory")
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SearchHistoryRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .wrapPlatformFlow("users/$uid/searchHistory", OperationType.LIST, uid)
        )
    }

    suspend fun recordSearchQuery(query: String): Result<Unit> {
        val safe = query.trim().take(80)
        if (safe.length < 2) return Result.success(Unit)
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        val docId = sanitizeDocId(safe.lowercase())
        val ref = db.collection("users").document(uid).collection("searchHistory").document(docId)
        return try {
            ref.set(
                mapOf(
                    "userId" to uid,
                    "query" to safe,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun issueInternalCertificate(profile: UserProfileRecord?, examsCount: Int): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        val totalAns = profile?.totalAnswered ?: 0L
        val totalCor = profile?.totalCorrect ?: 0L
        val acc = if (totalAns > 0) (totalCor * 100L) / totalAns else 0L
        val ref = db.collection("users").document(uid).collection("certificates").document()
        return try {
            ref.set(
                mapOf(
                    "userId" to uid,
                    "displayName" to (profile?.displayName ?: "Pembelajar").take(100),
                    "level" to (profile?.activeLevel ?: "N5"),
                    "totalXp" to (profile?.totalXp ?: 0L),
                    "accuracyPercent" to acc,
                    "examsCompleted" to examsCount.toLong(),
                    "note" to "Sertifikat Internal 日本語 MASTER — Bukan Sertifikat Resmi JLPT/JFT-Basic",
                    "issuedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    // --- ADMIN CRUD (protected strictly by Firestore rules isAdmin()) ---

    suspend fun addCustomQuestion(
        id: String,
        level: String,
        category: String,
        difficulty: String,
        chapterTag: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        explanationId: String
    ): Result<Unit> {
        val uid = requireUserId()
        val safeId = sanitizeDocId(id.ifBlank { "q_${System.currentTimeMillis()}" })
        val ref = db.collection("questions").document(safeId)
        return try {
            require(prompt.trim().isNotEmpty()) { "Pertanyaan wajib diisi." }
            require(options.size in 2..4 && options.all { it.isNotBlank() }) { "Sediakan 2–4 pilihan jawaban lengkap." }
            ref.set(
                mapOf(
                    "level" to level,
                    "category" to category,
                    "difficulty" to difficulty,
                    "chapterTag" to chapterTag.take(60).ifBlank { "Umum" },
                    "prompt" to prompt.trim().take(500),
                    "options" to options.map { it.trim().take(200) },
                    "correctIndex" to correctIndex.coerceIn(0, options.lastIndex).toLong(),
                    "explanationId" to explanationId.trim().take(800),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomQuestion(questionId: String): Result<Unit> {
        val ref = db.collection("questions").document(questionId)
        return try {
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun bulkImportQuestionsJson(jsonText: String): Result<Int> {
        val uid = requireUserId()
        return try {
            val arr = JSONArray(jsonText.trim())
            var imported = 0
            val batch = db.batch()
            val maxBatch = minOf(arr.length(), 100)
            for (i in 0 until maxBatch) {
                val obj = arr.getJSONObject(i)
                val rawId = obj.optString("id").ifBlank { "imp_${System.currentTimeMillis()}_$i" }
                val safeId = sanitizeDocId(rawId)
                val optsArr = obj.getJSONArray("options")
                val opts = List(optsArr.length()) { idx -> optsArr.getString(idx).trim() }
                if (opts.size < 2) continue
                val ref = db.collection("questions").document(safeId)
                batch.set(
                    ref,
                    mapOf(
                        "level" to obj.optString("level", "N5"),
                        "category" to obj.optString("category", "GOI"),
                        "difficulty" to obj.optString("difficulty", "EASY"),
                        "chapterTag" to obj.optString("chapterTag", "Import JSON"),
                        "prompt" to obj.getString("prompt").take(500),
                        "options" to opts,
                        "correctIndex" to obj.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex).toLong(),
                        "explanationId" to obj.optString("explanationId", "").take(800),
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                imported++
            }
            if (imported > 0) batch.commit().await()
            Result.success(imported)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "questions")
            Result.failure(e)
        }
    }

    suspend fun addAnnouncement(title: String, body: String, pinned: Boolean): Result<Unit> {
        val uid = requireUserId()
        val ref = db.collection("announcements").document()
        return try {
            require(title.isNotBlank() && body.isNotBlank()) { "Judul dan isi pengumuman wajib diisi." }
            ref.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "body" to body.trim().take(1000),
                    "pinned" to pinned,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(id: String): Result<Unit> {
        val ref = db.collection("announcements").document(id)
        return try {
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun addDictionaryEntry(
        word: String,
        reading: String,
        romaji: String,
        meaningId: String,
        level: String
    ): Result<Unit> {
        val ref = db.collection("dictionary").document()
        return try {
            require(word.isNotBlank() && meaningId.isNotBlank()) { "Kata dan arti wajib diisi." }
            ref.set(
                mapOf(
                    "word" to word.trim().take(100),
                    "reading" to reading.trim().take(100),
                    "romaji" to romaji.trim().take(100),
                    "meaningId" to meaningId.trim().take(300),
                    "partOfSpeech" to "Nomina",
                    "level" to level,
                    "exampleJp" to "",
                    "exampleId" to "",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun updatePlanConfig(freeLimit: Long, priceIdr: Long, highlight: String): Result<Unit> {
        val ref = db.collection("appConfig").document("plans")
        return try {
            ref.set(
                mapOf(
                    "freeDailyQuizLimit" to freeLimit.coerceIn(1L, 100L),
                    "premiumMonthlyPriceIdr" to priceIdr.coerceIn(0L, 10_000_000L),
                    "premiumHighlight" to highlight.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            Result.failure(e)
        }
    }
}
