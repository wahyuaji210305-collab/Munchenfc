package com.example.firebase

import kotlinx.coroutines.flow.Flow

/**
 * Shared storage contract implemented by both [NihonverseRepository] (Firestore,
 * strictly gated behind Google Sign-In) and [com.example.data.LocalProgressStore]
 * (on-device SharedPreferences storage when running without Google Sign-In).
 */
interface NihonverseStore {
    fun observeProfile(): Flow<UserProfileRecord?>
    fun observeBookmarks(): Flow<List<BookmarkRecord>>
    fun observeExamResults(): Flow<List<ExamResultRecord>>
    fun observeSrsCards(): Flow<List<SrsCardRecord>>
    fun observeNotes(): Flow<List<StudyNoteRecord>>
    fun observeActivityDays(): Flow<List<ActivityDayRecord>>
    fun observeWeaknesses(): Flow<List<WeaknessStatRecord>>

    suspend fun ensureProfileExists(displayName: String): Result<Unit>

    suspend fun updateProfilePreferences(
        activeLevel: String? = null,
        dailyTargetQuestions: Long? = null,
        displayName: String? = null,
        lastLessonTitle: String? = null,
        reminderEnabled: Boolean? = null
    ): Result<Unit>

    suspend fun toggleBookmark(
        docKey: String,
        itemType: String,
        term: String,
        reading: String?,
        meaningId: String,
        level: String,
        remove: Boolean
    ): Result<Unit>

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
    ): Result<Unit>

    suspend fun recordSrsReview(
        cardKey: String,
        term: String,
        reading: String?,
        meaningId: String,
        level: String,
        cardType: String,
        existing: SrsCardRecord?,
        quality: Int
    ): Result<Unit>

    suspend fun saveNote(noteId: String?, title: String, body: String, level: String): Result<Unit>

    suspend fun deleteNote(noteId: String): Result<Unit>
}
