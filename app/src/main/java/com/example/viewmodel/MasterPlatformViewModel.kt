package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Difficulty
import com.example.data.QuizQuestion
import com.example.data.SkillCategory
import com.example.data.StudyLevel
import com.example.firebase.AnnouncementRecord
import com.example.firebase.CustomDictionaryRecord
import com.example.firebase.CustomMaterialRecord
import com.example.firebase.CustomQuestionRecord
import com.example.firebase.LeaderboardEntry
import com.example.firebase.MasterPlatformRepository
import com.example.firebase.PlanConfigRecord
import com.example.firebase.SearchHistoryRecord
import com.example.firebase.UserProfileRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MasterPlatformViewModel(
    private val repo: MasterPlatformRepository
) : ViewModel() {

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast.asStateFlow()

    val leaderboard: StateFlow<List<LeaderboardEntry>> = repo.observeLeaderboard()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customQuestionRecords: StateFlow<List<CustomQuestionRecord>> = repo.observeCustomQuestions()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customQuestions: StateFlow<List<QuizQuestion>> = customQuestionRecords
        .map { list -> list.mapNotNull { it.toQuizQuestionOrNull() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customMaterials: StateFlow<List<CustomMaterialRecord>> = repo.observeCustomMaterials()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customDictionary: StateFlow<List<CustomDictionaryRecord>> = repo.observeCustomDictionary()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementRecord>> = repo.observeAnnouncements()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val planConfig: StateFlow<PlanConfigRecord?> = repo.observePlanConfig()
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val searchHistory: StateFlow<List<SearchHistoryRecord>> = repo.observeSearchHistory()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearToast() {
        _toast.value = null
    }

    fun recordSearch(query: String) {
        viewModelScope.launch {
            repo.recordSearchQuery(query)
        }
    }

    fun issueCertificate(profile: UserProfileRecord?, examsCount: Int) {
        viewModelScope.launch {
            val res = repo.issueInternalCertificate(profile, examsCount)
            _toast.value = if (res.isSuccess) {
                "Arsip sertifikat internal berhasil disimpan."
            } else {
                "Gagal menyimpan sertifikat: ${res.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun addCustomQuestion(
        id: String,
        level: String,
        category: String,
        difficulty: String,
        chapterTag: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        explanationId: String
    ) {
        viewModelScope.launch {
            val res = repo.addCustomQuestion(
                id, level, category, difficulty, chapterTag, prompt, options, correctIndex, explanationId
            )
            _toast.value = if (res.isSuccess) {
                "Soal baru berhasil ditambahkan ke database."
            } else {
                "Gagal menambah soal: ${res.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun deleteCustomQuestion(id: String) {
        viewModelScope.launch {
            val res = repo.deleteCustomQuestion(id)
            _toast.value = if (res.isSuccess) "Soal dihapus." else "Gagal menghapus soal."
        }
    }

    fun bulkImportJson(jsonText: String) {
        viewModelScope.launch {
            val res = repo.bulkImportQuestionsJson(jsonText)
            _toast.value = res.fold(
                onSuccess = { count -> "$count soal berhasil diimpor dari JSON." },
                onFailure = { e -> "Format JSON gagal diproses: ${e.localizedMessage}" }
            )
        }
    }

    fun addAnnouncement(title: String, body: String, pinned: Boolean) {
        viewModelScope.launch {
            val res = repo.addAnnouncement(title, body, pinned)
            _toast.value = if (res.isSuccess) "Pengumuman diterbitkan." else "Gagal menerbitkan: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun deleteAnnouncement(id: String) {
        viewModelScope.launch {
            val res = repo.deleteAnnouncement(id)
            _toast.value = if (res.isSuccess) "Pengumuman dihapus." else "Gagal menghapus pengumuman."
        }
    }

    fun addDictionaryEntry(word: String, reading: String, romaji: String, meaningId: String, level: String) {
        viewModelScope.launch {
            val res = repo.addDictionaryEntry(word, reading, romaji, meaningId, level)
            _toast.value = if (res.isSuccess) "Entri kamus ditambahkan." else "Gagal menambah kamus: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun updatePlanConfig(freeLimit: Long, priceIdr: Long, highlight: String) {
        viewModelScope.launch {
            val res = repo.updatePlanConfig(freeLimit, priceIdr, highlight)
            _toast.value = if (res.isSuccess) "Konfigurasi paket diperbarui." else "Gagal memperbarui konfigurasi."
        }
    }

    private fun CustomQuestionRecord.toQuizQuestionOrNull(): QuizQuestion? {
        if (prompt.isBlank() || options.size < 2) return null
        val lvl = StudyLevel.entries.firstOrNull { it.code == level } ?: StudyLevel.N5
        val cat = SkillCategory.entries.firstOrNull { it.code == category } ?: SkillCategory.GOI
        val diff = Difficulty.entries.firstOrNull { it.code == difficulty } ?: Difficulty.EASY
        return QuizQuestion(
            id = id.ifBlank { "custom_${prompt.hashCode()}" },
            level = lvl,
            category = cat,
            difficulty = diff,
            chapterTag = chapterTag,
            prompt = prompt,
            contextPassage = contextPassage,
            audioScriptJp = audioScriptJp,
            options = options,
            correctIndex = correctIndex.toInt().coerceIn(0, options.lastIndex),
            explanationId = explanationId.ifBlank { "Pembahasan belum ditambahkan." }
        )
    }
}
