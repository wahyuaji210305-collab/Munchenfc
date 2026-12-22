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
    val plan: String = "FREE",
    val totalStudySeconds: Long = 0L,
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

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Pembelajar",
    val activeLevel: String = "N5",
    val totalXp: Long = 0L,
    val streakDays: Long = 0L,
    val accuracyPercent: Long = 0L,
    val totalAnswered: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomQuestionRecord(
    @DocumentId val id: String = "",
    val level: String = "N5",
    val category: String = "GOI",
    val difficulty: String = "EASY",
    val chapterTag: String = "Umum",
    val prompt: String = "",
    val contextPassage: String? = null,
    val audioScriptJp: String? = null,
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanationId: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomMaterialRecord(
    @DocumentId val id: String = "",
    val level: String = "N5",
    val category: String = "GOI",
    val title: String = "",
    val summaryId: String = "",
    val contentJp: String = "",
    val reading: String = "",
    val meaningId: String = "",
    val mediaUrl: String? = null,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomDictionaryRecord(
    @DocumentId val id: String = "",
    val word: String = "",
    val reading: String = "",
    val romaji: String = "",
    val meaningId: String = "",
    val partOfSpeech: String = "Nomina",
    val level: String = "N5",
    val exampleJp: String = "",
    val exampleId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnnouncementRecord(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val pinned: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlanConfigRecord(
    @DocumentId val id: String = "plans",
    val freeDailyQuizLimit: Long = 5L,
    val premiumMonthlyPriceIdr: Long = 49000L,
    val premiumHighlight: String = "Akses penuh materi tambahan, simulasi ujian ekstra, dan analisis mendalam.",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CertificateRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val level: String = "N5",
    val totalXp: Long = 0L,
    val accuracyPercent: Long = 0L,
    val examsCompleted: Long = 0L,
    val note: String = "Sertifikat Internal 日本語 MASTER — Bukan Sertifikat Resmi JLPT/JFT-Basic",
    @ServerTimestamp val issuedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SearchHistoryRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val query: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
