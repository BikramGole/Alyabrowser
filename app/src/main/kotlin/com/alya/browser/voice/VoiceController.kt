package com.alya.browser.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale
import java.util.UUID

/**
 * Owns Android SpeechRecognizer and TextToSpeech lifecycles on the main thread.
 * All state transitions flow through [VoiceStateMachine].
 */
class VoiceController(
    context: Context,
    private val onRecognizedCommand: (String) -> Unit,
) {
    private val appContext = context.applicationContext
    private val stateMachine = VoiceStateMachine()
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    var uiState by mutableStateOf(stateMachine.state)
        private set

    val isRecognitionAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(appContext)

    init {
        if (isRecognitionAvailable) {
            recognizer = runCatching { SpeechRecognizer.createSpeechRecognizer(appContext) }
                .getOrNull()
                ?.also(::attachRecognitionListener)
        }
        tts = runCatching {
            TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.getDefault()
                    ttsReady = true
                }
            }.apply {
                setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        stateMachine.onSpeakingFinished()
                        syncState()
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        stateMachine.onSpeakingFinished()
                        syncState()
                    }
                })
            }
        }.getOrNull()
    }

    fun onPermissionRequested() {
        stateMachine.onPermissionRequested()
        syncState()
    }

    fun onPermissionDenied() {
        stateMachine.onPermissionDenied()
        syncState()
    }

    fun startListening() {
        val activeRecognizer = recognizer
        if (activeRecognizer == null) {
            stateMachine.onError("No speech recognition service is available on this device")
            syncState()
            return
        }
        if (!stateMachine.canStartListening()) return

        stopSpeaking()
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        runCatching {
            stateMachine.onRecognitionStarting()
            syncState()
            activeRecognizer.startListening(intent)
        }.onFailure {
            stateMachine.onError("Could not start voice input on this device")
            syncState()
        }
    }

    fun stopListening() {
        recognizer?.cancel()
        stateMachine.onCancelled()
        syncState()
    }

    fun speak(text: String) {
        val clean = text.trim().take(600)
        if (clean.isEmpty() || !uiState.ttsEnabled || !ttsReady) return
        val activeTts = tts ?: return
        stateMachine.onSpeakingStarted("Speaking…")
        syncState()
        val utteranceId = UUID.randomUUID().toString()
        activeTts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        if (ttsReady) {
            tts?.stop()
        }
        stateMachine.onSpeakingFinished()
        syncState()
    }

    fun toggleTts() {
        val next = !uiState.ttsEnabled
        if (!next && ttsReady) {
            tts?.stop()
        }
        stateMachine.setTtsEnabled(next)
        syncState()
    }

    fun resetStatus() {
        stateMachine.reset()
        syncState()
    }

    fun destroy() {
        runCatching { recognizer?.cancel() }
        runCatching { recognizer?.destroy() }
        recognizer = null

        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
    }

    private fun attachRecognitionListener(target: SpeechRecognizer) {
        target.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                stateMachine.onReadyForSpeech()
                syncState()
            }

            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                stateMachine.onEndOfSpeech()
                syncState()
            }

            override fun onError(error: Int) {
                stateMachine.onError("Voice input ended. Tap the microphone to try again.")
                syncState()
            }

            override fun onResults(results: Bundle?) {
                val phrase = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (phrase.isNullOrBlank()) {
                    stateMachine.onError("No speech heard. Try again.")
                    syncState()
                } else {
                    stateMachine.onFinalResult(phrase)
                    syncState()
                    onRecognizedCommand(phrase)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
    }

    private fun syncState() {
        uiState = stateMachine.state
    }
}
