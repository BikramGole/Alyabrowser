package com.alya.browser.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
    private val mainHandler = Handler(Looper.getMainLooper())
    private val stateMachine = VoiceStateMachine()
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private var activeUtteranceId: String? = null
    private var currentFullText: String = ""
    private var utteranceBaseOffset: Int = 0
    private var currentCharInUtterance: Int = 0
    private var pausedOffset: Int = 0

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
                mainHandler.post {
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.language = Locale.getDefault()
                        tts?.setSpeechRate(stateMachine.state.speechSpeed.rate)
                        ttsReady = true
                    }
                }
            }.apply {
                setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                        mainHandler.post {
                            if (utteranceId != activeUtteranceId) return@post
                            currentCharInUtterance = end.coerceAtLeast(start)
                            val total = currentFullText.length.coerceAtLeast(1)
                            val progress = (utteranceBaseOffset + currentCharInUtterance).toFloat() / total
                            stateMachine.onSpeechProgress(progress)
                            syncState()
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        mainHandler.post {
                            if (utteranceId != activeUtteranceId) return@post
                            clearUtteranceTracking()
                            stateMachine.onSpeakingFinished()
                            syncState()
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post {
                            if (utteranceId != activeUtteranceId) return@post
                            clearUtteranceTracking()
                            stateMachine.onSpeakingFinished()
                            syncState()
                        }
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
        val clean = text.trim().take(MAX_SPEAK_CHARS)
        if (clean.isEmpty() || !uiState.ttsEnabled || !ttsReady) return
        beginSpeaking(text = clean, fromOffset = 0, resetProgress = true)
    }

    fun speakExplicit(text: String) {
        val clean = text.trim().take(MAX_SPEAK_CHARS)
        if (clean.isEmpty()) return
        if (!uiState.ttsEnabled) {
            stateMachine.setTtsEnabled(true)
            syncState()
        }
        if (!ttsReady) return
        beginSpeaking(text = clean, fromOffset = 0, resetProgress = true)
    }

    fun pauseSpeaking() {
        if (!uiState.isSpeaking) return
        pausedOffset = (utteranceBaseOffset + currentCharInUtterance).coerceIn(0, currentFullText.length)
        activeUtteranceId = null
        if (ttsReady) {
            tts?.stop()
        }
        stateMachine.onSpeakingPaused()
        syncState()
    }

    fun resumeOrPlay(fallbackText: String?) {
        when {
            uiState.isSpeaking -> pauseSpeaking()
            uiState.isSpeechPaused && currentFullText.isNotBlank() -> {
                if (!uiState.ttsEnabled) {
                    stateMachine.setTtsEnabled(true)
                }
                if (!ttsReady) return
                val offset = if (pausedOffset >= currentFullText.length) 0 else pausedOffset
                beginSpeaking(text = currentFullText, fromOffset = offset, resetProgress = offset == 0)
            }
            !fallbackText.isNullOrBlank() -> speakExplicit(fallbackText)
        }
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        val wasSpeaking = uiState.isSpeaking
        val resumeFrom = (utteranceBaseOffset + currentCharInUtterance).coerceIn(0, currentFullText.length)
        stateMachine.setSpeechSpeed(speed)
        syncState()
        if (ttsReady) {
            tts?.setSpeechRate(speed.rate)
            if (wasSpeaking && currentFullText.isNotBlank() && resumeFrom < currentFullText.length) {
                beginSpeaking(text = currentFullText, fromOffset = resumeFrom, resetProgress = false)
            }
        }
    }

    fun stopSpeaking() {
        clearUtteranceTracking()
        if (ttsReady) {
            tts?.stop()
        }
        stateMachine.onSpeakingFinished()
        syncState()
    }

    fun toggleTts() {
        val next = !uiState.ttsEnabled
        if (!next) {
            clearUtteranceTracking()
            if (ttsReady) {
                tts?.stop()
            }
        }
        stateMachine.setTtsEnabled(next)
        syncState()
    }

    fun resetStatus() {
        stateMachine.reset()
        syncState()
    }

    fun destroy() {
        mainHandler.removeCallbacksAndMessages(null)
        clearUtteranceTracking()

        runCatching { recognizer?.cancel() }
        runCatching { recognizer?.destroy() }
        recognizer = null

        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
    }

    private fun beginSpeaking(text: String, fromOffset: Int, resetProgress: Boolean) {
        val activeTts = tts ?: return
        val safeOffset = fromOffset.coerceIn(0, text.length)
        val remaining = text.substring(safeOffset).trimStart()
        if (remaining.isEmpty()) {
            clearUtteranceTracking()
            stateMachine.onSpeakingFinished()
            syncState()
            return
        }
        currentFullText = text
        utteranceBaseOffset = text.length - remaining.length
        currentCharInUtterance = 0
        pausedOffset = utteranceBaseOffset

        val utteranceId = UUID.randomUUID().toString()
        activeUtteranceId = utteranceId
        stateMachine.onSpeakingStarted("Speaking…", resetProgress = resetProgress)
        syncState()

        activeTts.setSpeechRate(uiState.speechSpeed.rate)
        activeTts.speak(remaining, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    private fun clearUtteranceTracking() {
        activeUtteranceId = null
        currentCharInUtterance = 0
        utteranceBaseOffset = 0
        pausedOffset = 0
        currentFullText = ""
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

    private companion object {
        const val MAX_SPEAK_CHARS = 1200
    }
}
