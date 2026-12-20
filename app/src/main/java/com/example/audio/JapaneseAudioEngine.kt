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

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _speechRate = MutableStateFlow(0.95f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private var lastText: String? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val langResult = tts?.setLanguage(Locale.JAPANESE) ?: TextToSpeech.LANG_MISSING_DATA
                if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    _isReady.value = false
                    _statusMessage.value = "Suara bahasa Jepang belum terpasang di perangkat. Aktifkan di Pengaturan Text-to-Speech."
                } else {
                    _isReady.value = true
                    _statusMessage.value = null
                }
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
            } else {
                _isReady.value = false
                _statusMessage.value = "Mesin audio TTS tidak tersedia di perangkat ini."
            }
        }
    }

    fun setRate(rate: Float) {
        val clamped = rate.coerceIn(0.5f, 1.5f)
        _speechRate.value = clamped
        tts?.setSpeechRate(clamped)
    }

    fun speak(text: String) {
        val engine = tts ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return
        lastText = clean
        if (!_isReady.value) {
            // Attempt Japanese once more in case voice pack finished downloading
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
    }

    fun replay() {
        lastText?.let { speak(it) }
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        _isReady.value = false
        _isSpeaking.value = false
    }
}
