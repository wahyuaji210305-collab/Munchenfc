package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class JapaneseAudioEngine(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var initializing = false
    private var pendingSpeakText: String? = null

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _speechRate = MutableStateFlow(0.95f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private var lastText: String? = null

    private fun ensureInitialized(onReady: (() -> Unit)? = null) {
        if (tts != null) {
            if (_isReady.value) onReady?.invoke()
            return
        }
        if (initializing) return
        initializing = true
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                initializing = false
                if (status == TextToSpeech.SUCCESS) {
                    val langResult = runCatching {
                        tts?.setLanguage(Locale.JAPANESE) ?: TextToSpeech.LANG_MISSING_DATA
                    }.getOrDefault(TextToSpeech.LANG_MISSING_DATA)
                    if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        _isReady.value = false
                        _statusMessage.value = "Suara bahasa Jepang belum terpasang di perangkat. Aktifkan di Pengaturan Text-to-Speech."
                    } else {
                        _isReady.value = true
                        _statusMessage.value = null
                    }
                    runCatching {
                        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                _isSpeaking.value = true
                            }
                            override fun onDone(utteranceId: String?) {
                                _isSpeaking.value = false
                            }
                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                _isSpeaking.value = false
                            }
                            override fun onError(utteranceId: String?, errorCode: Int) {
                                _isSpeaking.value = false
                            }
                        })
                    }
                    val queued = pendingSpeakText
                    pendingSpeakText = null
                    if (_isReady.value && !queued.isNullOrBlank()) {
                        speakInternal(queued)
                    } else {
                        onReady?.invoke()
                    }
                } else {
                    pendingSpeakText = null
                    _isReady.value = false
                    _statusMessage.value = "Mesin audio TTS tidak tersedia di perangkat ini."
                }
            }
        }.onFailure {
            initializing = false
            pendingSpeakText = null
            tts = null
            _isReady.value = false
            _statusMessage.value = "Audio TTS tidak tersedia di perangkat ini."
        }
    }

    fun setRate(rate: Float) {
        val clamped = rate.coerceIn(0.5f, 1.5f)
        _speechRate.value = clamped
        runCatching { tts?.setSpeechRate(clamped) }
    }

    fun speak(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        lastText = clean
        if (tts == null) {
            pendingSpeakText = clean
            ensureInitialized()
            return
        }
        speakInternal(clean)
    }

    private fun speakInternal(clean: String) {
        val engine = tts ?: return
        runCatching {
            if (!_isReady.value) {
                val langResult = engine.setLanguage(Locale.JAPANESE)
                if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    _statusMessage.value = "Paket suara Jepang (ja-JP) perlu diunduh di Pengaturan TTS Android."
                    return
                }
                _isReady.value = true
                _statusMessage.value = null
            }
            engine.setSpeechRate(_speechRate.value)
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
        }.onFailure {
            _isSpeaking.value = false
            _statusMessage.value = "Gagal memutar audio TTS di perangkat ini."
        }
    }

    fun replay() {
        lastText?.let { speak(it) }
    }

    fun stop() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
    }

    fun release() {
        pendingSpeakText = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        initializing = false
        _isReady.value = false
        _isSpeaking.value = false
    }
}
