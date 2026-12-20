package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RoleplayScenario
import com.example.data.StudyLevel
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiSenseiVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class ChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val streaming: Boolean = false
)

sealed interface AiRunState {
    data object Idle : AiRunState
    data object Loading : AiRunState
    data class Error(val message: String) : AiRunState
}

class AiSenseiViewModel : ViewModel() {

    private fun buildModel(modelName: String, level: ThinkingLevel, systemPrompt: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(systemPrompt) }
        )

    private val senseiSystemPrompt =
        "You are AI Sensei inside Nihonverse, a premium Japanese learning app for Indonesian learners. " +
            "Explain clearly in Bahasa Indonesia while preserving accurate Japanese (Kanji, Furigana/Hiragana, Romaji when helpful) and natural example sentences. " +
            "Adapt depth strictly to the user's selected JLPT/JFT-Basic level. " +
            "Support grammar explanation, JP-ID translation, kanji breakdown, sentence correction, and custom mini-quizzes."

    private val roleplaySystemPrompt =
        "You are a Japanese conversation partner and speaking coach inside Nihonverse. " +
            "Respond FIRST with 1-3 natural Japanese sentences in character (include reading in parentheses if helpful). " +
            "Then include a short section titled 'Koreksi & Saran:' in Bahasa Indonesia evaluating the learner's grammar, politeness (Keigo/Teineigo), and pronunciation tip. " +
            "Keep feedback encouraging, concise, and tailored to the active scenario."

    private val primarySenseiModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, senseiSystemPrompt)
    }

    private val fallbackSenseiModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, senseiSystemPrompt)
    }

    private val primaryRoleplayModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, roleplaySystemPrompt)
    }

    private val fallbackRoleplayModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, roleplaySystemPrompt)
    }

    private val _selectedLevel = MutableStateFlow(StudyLevel.N5)
    val selectedLevel: StateFlow<StudyLevel> = _selectedLevel.asStateFlow()

    private val _senseiMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome_sensei",
                fromUser = false,
                text = "こんにちは！Saya AI Sensei Nihonverse.\nPilih level belajar Anda (N5–N1 / JFT-Basic), lalu tanyakan tata bahasa, terjemahan Jepang–Indonesia, Kanji, koreksi kalimat, atau minta latihan soal khusus."
            )
        )
    )
    val senseiMessages: StateFlow<List<ChatMessage>> = _senseiMessages.asStateFlow()

    private val _senseiState = MutableStateFlow<AiRunState>(AiRunState.Idle)
    val senseiState: StateFlow<AiRunState> = _senseiState.asStateFlow()

    private val _activeScenario = MutableStateFlow<RoleplayScenario?>(null)
    val activeScenario: StateFlow<RoleplayScenario?> = _activeScenario.asStateFlow()

    private val _roleplayMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val roleplayMessages: StateFlow<List<ChatMessage>> = _roleplayMessages.asStateFlow()

    private val _roleplayState = MutableStateFlow<AiRunState>(AiRunState.Idle)
    val roleplayState: StateFlow<AiRunState> = _roleplayState.asStateFlow()

    private val senseiHistory = mutableListOf<Content>()
    private val roleplayHistory = mutableListOf<Content>()

    fun setLevel(level: StudyLevel) {
        _selectedLevel.value = level
    }

    fun sendSenseiPrompt(rawInput: String) {
        val prompt = rawInput.trim()
        if (prompt.isEmpty() || _senseiState.value is AiRunState.Loading) return

        val levelTag = _selectedLevel.value
        val userMsgId = "u_${System.currentTimeMillis()}"
        val botMsgId = "b_${System.currentTimeMillis() + 1}"

        _senseiMessages.value = _senseiMessages.value +
            ChatMessage(userMsgId, fromUser = true, text = prompt) +
            ChatMessage(botMsgId, fromUser = false, text = "", streaming = true)
        _senseiState.value = AiRunState.Loading

        val decoratedPrompt = "[Target Level: ${levelTag.title} (${levelTag.subtitleId})]\n$prompt"

        viewModelScope.launch {
            try {
                val reply = runWithFallback(primarySenseiModel, fallbackSenseiModel) { model ->
                    val chat = model.startChat(history = senseiHistory.toList())
                    val buffer = StringBuilder()
                    chat.sendMessageStream(decoratedPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            updateMessageText(_senseiMessages, botMsgId, buffer.toString(), streaming = true)
                        }
                    }
                    buffer.toString()
                }
                if (reply.isNotBlank()) {
                    senseiHistory.add(content("user") { text(decoratedPrompt) })
                    senseiHistory.add(content("model") { text(reply) })
                    updateMessageText(_senseiMessages, botMsgId, reply, streaming = false)
                    _senseiState.value = AiRunState.Idle
                } else {
                    removeMessage(_senseiMessages, botMsgId)
                    _senseiState.value = AiRunState.Error("AI Sensei tidak mengembalikan jawaban. Silakan coba lagi.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Sensei timed out", e)
                removeMessage(_senseiMessages, botMsgId)
                _senseiState.value = AiRunState.Error("Permintaan melewati batas waktu. Silakan coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Sensei failed", e)
                removeMessage(_senseiMessages, botMsgId)
                _senseiState.value = AiRunState.Error(e.localizedMessage ?: "Gagal menghubungi AI Sensei.")
            }
        }
    }

    fun clearSenseiChat() {
        senseiHistory.clear()
        _senseiState.value = AiRunState.Idle
        _senseiMessages.value = listOf(
            ChatMessage(
                id = "welcome_${System.currentTimeMillis()}",
                fromUser = false,
                text = "Percakapan baru dimulai untuk ${_selectedLevel.value.title}. Apa yang ingin kita pelajari hari ini?"
            )
        )
    }

    fun startScenario(scenario: RoleplayScenario) {
        _activeScenario.value = scenario
        roleplayHistory.clear()
        roleplayHistory.add(content("model") { text(scenario.starterPromptJp) })
        _roleplayState.value = AiRunState.Idle
        _roleplayMessages.value = listOf(
            ChatMessage(
                id = "rp_start_${System.currentTimeMillis()}",
                fromUser = false,
                text = "${scenario.starterPromptJp}\n\n(${scenario.starterPromptId})"
            )
        )
    }

    fun sendRoleplayTurn(userJapaneseOrIndonesian: String) {
        val scenario = _activeScenario.value ?: return
        val input = userJapaneseOrIndonesian.trim()
        if (input.isEmpty() || _roleplayState.value is AiRunState.Loading) return

        val userId = "rpu_${System.currentTimeMillis()}"
        val botId = "rpb_${System.currentTimeMillis() + 1}"
        _roleplayMessages.value = _roleplayMessages.value +
            ChatMessage(userId, fromUser = true, text = input) +
            ChatMessage(botId, fromUser = false, text = "", streaming = true)
        _roleplayState.value = AiRunState.Loading

        val prompt = "[Scenario: ${scenario.title} | Role: ${scenario.roleLabel} | Instructions: ${scenario.systemInstructionAddon}]\nLearner said: $input"

        viewModelScope.launch {
            try {
                val reply = runWithFallback(primaryRoleplayModel, fallbackRoleplayModel) { model ->
                    val chat = model.startChat(history = roleplayHistory.toList())
                    val buffer = StringBuilder()
                    chat.sendMessageStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            updateMessageText(_roleplayMessages, botId, buffer.toString(), streaming = true)
                        }
                    }
                    buffer.toString()
                }
                if (reply.isNotBlank()) {
                    roleplayHistory.add(content("user") { text(prompt) })
                    roleplayHistory.add(content("model") { text(reply) })
                    updateMessageText(_roleplayMessages, botId, reply, streaming = false)
                    _roleplayState.value = AiRunState.Idle
                } else {
                    removeMessage(_roleplayMessages, botId)
                    _roleplayState.value = AiRunState.Error("Partner AI tidak memberikan balasan.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Roleplay timed out", e)
                removeMessage(_roleplayMessages, botId)
                _roleplayState.value = AiRunState.Error("Koneksi AI terlalu lama. Coba ulangi giliran Anda.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Roleplay failed", e)
                removeMessage(_roleplayMessages, botId)
                _roleplayState.value = AiRunState.Error(e.localizedMessage ?: "Gagal terhubung ke AI Roleplay.")
            }
        }
    }

    private fun updateMessageText(
        target: MutableStateFlow<List<ChatMessage>>,
        id: String,
        newText: String,
        streaming: Boolean
    ) {
        target.value = target.value.map { msg ->
            if (msg.id == id) msg.copy(text = newText, streaming = streaming) else msg
        }
    }

    private fun removeMessage(target: MutableStateFlow<List<ChatMessage>>, id: String) {
        target.value = target.value.filterNot { it.id == id }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }
}
