package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val activeLevel: String = "N5",
    val dailyTargetQuestions: Long = 20L,
    val streakDays: Long = 0L,
    val lastStudyDate: String? = null,
    val totalXp: Long = 0L,
    val totalAnswered: Long = 0L,
    val totalCorrect: Long = 0L,
    val lastLessonTitle: String? = null,
    val unlockedBadges: List<String> = emptyList(),
    val reminderEnabled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookmarkRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "WORD",
    val term: String = "",
    val reading: String? = null,
    val meaningId: String = "",
    val level: String = "N5",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamResultRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val level: String = "N5",
    val mode: String = "RANDOM",
    val scorePercent: Long = 0L,
    val correctCount: Long = 0L,
    val totalCount: Long = 1L,
    val durationSeconds: Long = 0L,
    val wrongQuestionIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SrsCardRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val cardKey: String = "",
    val term: String = "",
    val reading: String? = null,
    val meaningId: String = "",
    val level: String = "N5",
    val cardType: String = "VOCAB",
    val repetitions: Long = 0L,
    val intervalDays: Long = 0L,
    val easeFactor: Double = 2.5,
    val lapses: Long = 0L,
    val nextReviewAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNoteRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val level: String = "N5",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ActivityDayRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val questionsAnswered: Long = 0L,
    val correctCount: Long = 0L,
    val xpEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WeaknessStatRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "",
    val level: String = "N5",
    val attemptCount: Long = 0L,
    val wrongCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
