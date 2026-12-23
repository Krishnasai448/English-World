package com.example.core.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.example.domain.models.SpeechComparisonResult
import com.example.domain.models.SpeechFeedbackCategory
import com.example.domain.models.WordDiff
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface SpeechState {
    data object Idle : SpeechState
    data object Listening : SpeechState
    data class Result(val text: String) : SpeechState
    data class Error(val message: String, val isUnavailable: Boolean = false) : SpeechState
}

class SpeechInputManager(private val context: Context) {

    private var recognizer: SpeechRecognizer? = null
    private val _state = MutableStateFlow<SpeechState>(SpeechState.Idle)
    val state: StateFlow<SpeechState> = _state.asStateFlow()

    fun isAvailable(): Boolean = runCatching {
        SpeechRecognizer.isRecognitionAvailable(context)
    }.getOrDefault(false)

    fun startListening(languageTag: String) {
        stop()
        if (!isAvailable()) {
            _state.value = SpeechState.Error(
                "Speech recognition is not available on this device. Please type your sentence instead.",
                isUnavailable = true
            )
            return
        }
        runCatching {
            recognizer = SpeechRecognizer.createSpeechRecognizer(context.applicationContext).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _state.value = SpeechState.Listening
                    }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onError(error: Int) {
                        val msg = when (error) {
                            SpeechRecognizer.ERROR_AUDIO -> "Could not hear audio clearly. Please try again or type."
                            SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected. Speak slowly or type your text."
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out. Tap the mic to try again."
                            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                                "Speech recognition needs a connection on this device. You can type offline anytime."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                                "Microphone permission is required for voice input. You can still type."
                            else -> "Speech service could not start right now. Please type instead."
                        }
                        _state.value = SpeechState.Error(msg)
                    }
                    override fun onResults(results: Bundle?) {
                        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                        if (text.isBlank()) {
                            _state.value = SpeechState.Error("We did not catch any words. Please try again.")
                        } else {
                            _state.value = SpeechState.Result(text)
                        }
                    }
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak clearly...")
            }
            _state.value = SpeechState.Listening
            recognizer?.startListening(intent)
        }.onFailure {
            _state.value = SpeechState.Error(
                "Could not open the speech recognizer. Please type your sentence instead.",
                isUnavailable = true
            )
        }
    }

    fun stop() {
        runCatching {
            recognizer?.stopListening()
            recognizer?.cancel()
            recognizer?.destroy()
        }
        recognizer = null
        if (_state.value is SpeechState.Listening) {
            _state.value = SpeechState.Idle
        }
    }

    fun clearState() {
        _state.value = SpeechState.Idle
    }

    companion object {
        /**
         * Transparent word-level comparison without claiming phonetic precision or fake percentages.
         */
        fun compareSentence(expected: String, recognized: String): SpeechComparisonResult {
            val expectedTokens = tokenize(expected)
            val recognizedSet = tokenize(recognized).map { it.lowercase() }.toSet()
            val diffs = expectedTokens.map { word ->
                WordDiff(word = word, matched = recognizedSet.contains(word.lowercase()))
            }
            val matchedCount = diffs.count { it.matched }
            val category = when {
                recognized.isBlank() -> SpeechFeedbackCategory.TRY_AGAIN
                expectedTokens.isEmpty() -> SpeechFeedbackCategory.TRY_AGAIN
                matchedCount == expectedTokens.size -> SpeechFeedbackCategory.UNDERSTOOD
                matchedCount >= ((expectedTokens.size + 1) / 2) && matchedCount > 0 -> SpeechFeedbackCategory.PARTIAL
                matchedCount > 0 -> SpeechFeedbackCategory.TRY_CLEARER
                else -> SpeechFeedbackCategory.TRY_AGAIN
            }
            return SpeechComparisonResult(
                expected = expected,
                recognized = recognized,
                category = category,
                wordDiffs = diffs
            )
        }

        private fun tokenize(text: String): List<String> =
            text.replace(Regex("[^A-Za-z0-9\\s']"), " ")
                .trim()
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() }
    }
}
