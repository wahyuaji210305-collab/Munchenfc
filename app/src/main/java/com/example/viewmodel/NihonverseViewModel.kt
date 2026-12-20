package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.QuizQuestion
import com.example.data.StudyLevel
import com.example.firebase.ActivityDayRecord
import com.example.firebase.BookmarkRecord
import com.example.firebase.ExamResultRecord
import com.example.firebase.NihonverseStore
import com.example.firebase.SrsCardRecord
import com.example.firebase.StudyNoteRecord
import com.example.firebase.UserProfileRecord
import com.example.firebase.WeaknessStatRecord
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}

data class ActiveQuizSession(
    val title: String,
    val level: StudyLevel,
    val mode: String, // CHAPTER, CATEGORY, RANDOM, DIFFICULTY, WRONG_REVIEW, TIMED, EXAM_JLPT, EXAM_JFT
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val answers: Map<Int, Int> = emptyMap(),
    val flagged: Set<Int> = emptySet(),
    val totalSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val elapsedSeconds: Int = 0,
    val completed: Boolean = false,
    val scorePercent: Int = 0,
    val correctCount: Int = 0,
    val wrongIds: List<String> = emptyList(),
    val savingResult: Boolean = false
)

class NihonverseViewModel(
    private val repository: NihonverseStore,
    private val userId: String,
    displayName: String,
    private val isCloudAccount: Boolean = true
) : ViewModel() {

    private fun <T> observeSafe(
        flow: kotlinx.coroutines.flow.Flow<T>,
        fallbackError: String
    ): StateFlow<DataState<T>> = flow
        .map<T, DataState<T>> { DataState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.e("NihonverseVM", fallbackError, root)
            emit(DataState.Error(root.message ?: fallbackError))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val profileState: StateFlow<DataState<UserProfileRecord?>> =
        observeSafe(repository.observeProfile(), "Gagal memuat profil.")

    val bookmarksState: StateFlow<DataState<List<BookmarkRecord>>> =
        observeSafe(repository.observeBookmarks(), "Gagal memuat bookmark.")

    val examResultsState: StateFlow<DataState<List<ExamResultRecord>>> =
        observeSafe(repository.observeExamResults(), "Gagal memuat riwayat ujian.")

    val srsCardsState: StateFlow<DataState<List<SrsCardRecord>>> =
        observeSafe(repository.observeSrsCards(), "Gagal memuat kartu SRS.")

    val notesState: StateFlow<DataState<List<StudyNoteRecord>>> =
        observeSafe(repository.observeNotes(), "Gagal memuat catatan.")

    val activityState: StateFlow<DataState<List<ActivityDayRecord>>> =
        observeSafe(repository.observeActivityDays(), "Gagal memuat kalender belajar.")

    val weaknessesState: StateFlow<DataState<List<WeaknessStatRecord>>> =
        observeSafe(repository.observeWeaknesses(), "Gagal memuat analisis kelemahan.")

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _quizSession = MutableStateFlow<ActiveQuizSession?>(null)
    val quizSession: StateFlow<ActiveQuizSession?> = _quizSession.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            val result = repository.ensureProfileExists(displayName)
            result.onFailure {
                _toastMessage.value = "Profil belum tersinkron: ${it.localizedMessage ?: "cek koneksi"}"
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun currentProfileOrNull(): UserProfileRecord? =
        (profileState.value as? DataState.Success)?.data

    fun currentWrongQuestionIds(): Set<String> {
        val results = (examResultsState.value as? DataState.Success)?.data.orEmpty()
        return results.flatMap { it.wrongQuestionIds }.toSet()
    }

    fun setActiveLevel(level: StudyLevel) {
        viewModelScope.launch {
            repository.updateProfilePreferences(activeLevel = level.code)
                .onSuccess { _toastMessage.value = "Level aktif diubah ke ${level.title}" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Gagal mengubah level." }
        }
    }

    fun updateSettings(displayName: String, dailyTarget: Long, reminderEnabled: Boolean) {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                displayName = displayName,
                dailyTargetQuestions = dailyTarget,
                reminderEnabled = reminderEnabled
            )
                .onSuccess { _toastMessage.value = "Pengaturan disimpan." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Gagal menyimpan pengaturan." }
        }
    }

    fun markLastLesson(title: String) {
        viewModelScope.launch {
            repository.updateProfilePreferences(lastLessonTitle = title)
        }
    }

    fun toggleBookmark(
        docKey: String,
        itemType: String,
        term: String,
        reading: String?,
        meaningId: String,
        level: StudyLevel,
        currentlyBookmarked: Boolean
    ) {
        viewModelScope.launch {
            repository.toggleBookmark(
                docKey = docKey,
                itemType = itemType,
                term = term,
                reading = reading,
                meaningId = meaningId,
                level = level.code,
                remove = currentlyBookmarked
            )
                .onSuccess {
                    _toastMessage.value = if (currentlyBookmarked) "Bookmark dihapus." else "Disimpan ke Bookmark."
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage ?: "Gagal memperbarui bookmark."
                }
        }
    }

    fun reviewSrsCard(
        cardKey: String,
        term: String,
        reading: String?,
        meaningId: String,
        level: StudyLevel,
        cardType: String,
        existing: SrsCardRecord?,
        quality: Int
    ) {
        viewModelScope.launch {
            repository.recordSrsReview(
                cardKey = cardKey,
                term = term,
                reading = reading,
                meaningId = meaningId,
                level = level.code,
                cardType = cardType,
                existing = existing,
                quality = quality
            ).onFailure {
                _toastMessage.value = it.localizedMessage ?: "Gagal menyimpan jadwal SRS."
            }
        }
    }

    fun saveNote(noteId: String?, title: String, body: String, level: StudyLevel) {
        if (title.isBlank()) {
            _toastMessage.value = "Judul catatan tidak boleh kosong."
            return
        }
        viewModelScope.launch {
            repository.saveNote(noteId, title, body, level.code)
                .onSuccess {
                    _toastMessage.value = if (isCloudAccount) "Catatan tersimpan ke cloud." else "Catatan tersimpan di perangkat."
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Gagal menyimpan catatan." }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
                .onSuccess { _toastMessage.value = "Catatan dihapus." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Gagal menghapus catatan." }
        }
    }

    fun startQuizSession(
        title: String,
        level: StudyLevel,
        mode: String,
        questions: List<QuizQuestion>,
        timerSeconds: Int = 0
    ) {
        if (questions.isEmpty()) {
            _toastMessage.value = "Belum ada soal pada filter ini."
            return
        }
        timerJob?.cancel()
        _quizSession.value = ActiveQuizSession(
            title = title,
            level = level,
            mode = mode,
            questions = questions,
            totalSeconds = timerSeconds,
            remainingSeconds = timerSeconds
        )
        startTimer(timerSeconds > 0)
    }

    private fun startTimer(countdown: Boolean) {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _quizSession.value ?: break
                if (session.completed) break
                val nextElapsed = session.elapsedSeconds + 1
                val nextRemaining = if (countdown) (session.remainingSeconds - 1).coerceAtLeast(0) else 0
                _quizSession.value = session.copy(
                    elapsedSeconds = nextElapsed,
                    remainingSeconds = nextRemaining
                )
                if (countdown && nextRemaining == 0) {
                    finishQuizSession()
                    break
                }
            }
        }
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        val session = _quizSession.value ?: return
        if (session.completed) return
        val updated = session.answers.toMutableMap().apply { put(questionIndex, optionIndex) }
        _quizSession.value = session.copy(answers = updated)
    }

    fun navigateQuizQuestion(index: Int) {
        val session = _quizSession.value ?: return
        if (index in session.questions.indices) {
            _quizSession.value = session.copy(currentIndex = index)
        }
    }

    fun toggleQuizFlag(index: Int) {
        val session = _quizSession.value ?: return
        val updated = session.flagged.toMutableSet().apply {
            if (!add(index)) remove(index)
        }
        _quizSession.value = session.copy(flagged = updated)
    }

    fun finishQuizSession() {
        val session = _quizSession.value ?: return
        if (session.completed) return
        timerJob?.cancel()

        var correct = 0
        val wrongIds = mutableListOf<String>()
        val categoryMap = mutableMapOf<String, Pair<Int, Int>>()

        session.questions.forEachIndexed { idx, q ->
            val chosen = session.answers[idx]
            val right = chosen == q.correctIndex
            if (right) correct++ else wrongIds.add(q.id)
            val prev = categoryMap[q.category.code] ?: (0 to 0)
            categoryMap[q.category.code] = (prev.first + 1) to (prev.second + if (right) 0 else 1)
        }

        val score = ((correct * 100) / session.questions.size.coerceAtLeast(1))
        _quizSession.value = session.copy(
            completed = true,
            scorePercent = score,
            correctCount = correct,
            wrongIds = wrongIds,
            savingResult = true
        )

        viewModelScope.launch {
            repository.recordExamCompletion(
                title = session.title,
                level = session.level.code,
                mode = session.mode,
                correctCount = correct,
                totalCount = session.questions.size,
                durationSeconds = session.elapsedSeconds,
                wrongQuestionIds = wrongIds,
                categoryStats = categoryMap,
                currentProfile = currentProfileOrNull()
            ).onFailure {
                _toastMessage.value = "Skor lokal tampil, gagal sinkron cloud: ${it.localizedMessage ?: "error"}"
            }
            _quizSession.value = _quizSession.value?.copy(savingResult = false)
        }
    }

    fun closeQuizSession() {
        timerJob?.cancel()
        _quizSession.value = null
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
