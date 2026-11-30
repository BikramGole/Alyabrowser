package com.alya.browser.voice

enum class SpeechSpeed(val rate: Float, val label: String) {
    SLOW(rate = 0.8f, label = "Slow"),
    MEDIUM(rate = 1.0f, label = "Medium"),
    FAST(rate = 1.35f, label = "Fast"),
}

enum class VoicePhase {
    IDLE,
    REQUESTING_PERMISSION,
    LISTENING,
    PROCESSING,
    SPEAKING,
    ERROR,
}

data class VoiceUiState(
    val phase: VoicePhase = VoicePhase.IDLE,
    val statusText: String = "Ready when you are",
    val ttsEnabled: Boolean = true,
    val speechSpeed: SpeechSpeed = SpeechSpeed.MEDIUM,
    val isSpeechPaused: Boolean = false,
    val speechProgress: Float = 0f,
) {
    val isListening: Boolean
        get() = phase == VoicePhase.LISTENING || phase == VoicePhase.PROCESSING

    val isSpeaking: Boolean
        get() = phase == VoicePhase.SPEAKING

    val hasActiveSpeech: Boolean
        get() = isSpeaking || isSpeechPaused
}

/**
 * Pure state machine for Alya voice input/output lifecycle.
 * Prevents overlapping recognition requests and keeps interim vs. final states explicit.
 */
class VoiceStateMachine(
    initialState: VoiceUiState = VoiceUiState(),
) {
    var state: VoiceUiState = initialState
        private set

    fun canStartListening(): Boolean =
        state.phase == VoicePhase.IDLE || state.phase == VoicePhase.ERROR || state.phase == VoicePhase.SPEAKING

    fun onPermissionRequested() {
        state = state.copy(
            phase = VoicePhase.REQUESTING_PERMISSION,
            statusText = "Microphone permission needed…",
        )
    }

    fun onPermissionDenied() {
        state = state.copy(
            phase = VoicePhase.ERROR,
            statusText = "Microphone permission is needed for voice input",
        )
    }

    fun onRecognitionStarting() {
        state = state.copy(
            phase = VoicePhase.LISTENING,
            isSpeechPaused = false,
            speechProgress = 0f,
            statusText = "Starting voice input…",
        )
    }

    fun onReadyForSpeech() {
        if (state.phase == VoicePhase.LISTENING) {
            state = state.copy(statusText = "Listening… Speak now")
        }
    }

    fun onEndOfSpeech() {
        if (state.phase == VoicePhase.LISTENING) {
            state = state.copy(
                phase = VoicePhase.PROCESSING,
                statusText = "Processing speech…",
            )
        }
    }

    fun onFinalResult(phrase: String) {
        state = state.copy(
            phase = VoicePhase.IDLE,
            statusText = "Heard: $phrase",
        )
    }

    fun onCancelled() {
        state = state.copy(
            phase = VoicePhase.IDLE,
            statusText = "Voice input stopped",
        )
    }

    fun onError(message: String) {
        state = state.copy(
            phase = VoicePhase.ERROR,
            statusText = message,
        )
    }

    fun onSpeakingStarted(summary: String, resetProgress: Boolean = true) {
        if (!state.ttsEnabled) return
        state = state.copy(
            phase = VoicePhase.SPEAKING,
            isSpeechPaused = false,
            speechProgress = if (resetProgress) 0f else state.speechProgress,
            statusText = summary,
        )
    }

    fun onSpeechProgress(progress: Float) {
        if (state.phase == VoicePhase.SPEAKING) {
            state = state.copy(speechProgress = progress.coerceIn(0f, 1f))
        }
    }

    fun onSpeakingPaused() {
        if (state.phase == VoicePhase.SPEAKING) {
            state = state.copy(
                phase = VoicePhase.IDLE,
                isSpeechPaused = true,
                statusText = "Playback paused",
            )
        }
    }

    fun onSpeakingFinished() {
        if (state.phase == VoicePhase.SPEAKING || state.isSpeechPaused) {
            state = state.copy(
                phase = VoicePhase.IDLE,
                isSpeechPaused = false,
                speechProgress = 0f,
                statusText = "Ready when you are",
            )
        }
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        state = state.copy(speechSpeed = speed)
    }

    fun setTtsEnabled(enabled: Boolean) {
        state = state.copy(ttsEnabled = enabled)
        if (!enabled && (state.phase == VoicePhase.SPEAKING || state.isSpeechPaused)) {
            state = state.copy(
                phase = VoicePhase.IDLE,
                isSpeechPaused = false,
                speechProgress = 0f,
                statusText = "Ready when you are",
            )
        }
    }

    fun reset() {
        state = state.copy(
            phase = VoicePhase.IDLE,
            isSpeechPaused = false,
            speechProgress = 0f,
            statusText = "Ready when you are",
        )
    }
}
