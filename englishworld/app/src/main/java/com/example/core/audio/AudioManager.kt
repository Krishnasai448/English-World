package com.example.core.audio

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

sealed interface AudioStatus {
    data object Initializing : AudioStatus
    data object Ready : AudioStatus
    data class Speaking(val text: String) : AudioStatus
    data class Unavailable(val message: String) : AudioStatus
}

class AudioManager(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var muted = false
    private var speechRate = 0.9f
    private var lastSpokenText: String? = null

    private val _status = MutableStateFlow<AudioStatus>(AudioStatus.Initializing)
    val status: StateFlow<AudioStatus> = _status.asStateFlow()

    init {
        initTts()
    }

    private fun initTts() {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { code ->
                if (code == TextToSpeech.SUCCESS) {
                    val engine = tts
                    val resultIN = engine?.setLanguage(Locale.forLanguageTag("en-IN"))
                    val result = if (resultIN == TextToSpeech.LANG_MISSING_DATA || resultIN == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine?.setLanguage(Locale.US)
                    } else resultIN

                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        isInitialized = false
                        _status.value = AudioStatus.Unavailable(
                            "English voice data is missing. Install a voice pack in Settings or read the pronunciation guide."
                        )
                    } else {
                        isInitialized = true
                        engine?.setSpeechRate(speechRate)
                        engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {}
                            override fun onDone(utteranceId: String?) {
                                _status.value = AudioStatus.Ready
                            }
                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                _status.value = AudioStatus.Ready
                            }
                        })
                        _status.value = AudioStatus.Ready
                    }
                } else {
                    isInitialized = false
                    _status.value = AudioStatus.Unavailable(
                        "Text-to-speech engine is unavailable on this device. Pronunciation guides are still shown."
                    )
                }
            }
        }.onFailure {
            _status.value = AudioStatus.Unavailable("Audio playback is unavailable on this device.")
        }
    }

    fun setMuted(muted: Boolean) {
        this.muted = muted
        if (muted) stop()
    }

    fun setSpeechRate(rate: Float) {
        this.speechRate = rate.coerceIn(0.6f, 1.3f)
        tts?.setSpeechRate(this.speechRate)
    }

    fun speak(text: String, slow: Boolean = false) {
        lastSpokenText = text
        if (muted) return
        if (!isInitialized) {
            _status.value = AudioStatus.Unavailable(
                "English voice playback is not installed. You can read the pronunciation guide or install a voice pack in Settings."
            )
            return
        }
        val engine = tts ?: return
        engine.setSpeechRate(if (slow) 0.65f else speechRate)
        _status.value = AudioStatus.Speaking(text)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun replay() {
        lastSpokenText?.let { speak(it) }
    }

    fun stop() {
        tts?.stop()
        if (isInitialized) _status.value = AudioStatus.Ready
    }

    fun openVoicePackInstaller(): Boolean = runCatching {
        val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isInitialized = false
    }
}
