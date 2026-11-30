package com.alya.browser.voice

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
) {
    val isListening: Boolean
        get() = phase == VoicePhase.LISTENING || phase == VoicePhase.PROCESSING

    val isSpeaking: Boolean
        get() = phase == VoicePhase.SPEAKING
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

    fun onSpeakingStarted(summary: String) {
        if (!state.ttsEnabled) return
        state = state.copy(
            phase = VoicePhase.SPEAKING,
            statusText = summary,
        )
    }

    fun onSpeakingFinished() {
        if (state.phase == VoicePhase.SPEAKING) {
            state = state.copy(
                phase = VoicePhase.IDLE,
                statusText = "Ready when you are",
            )
        }
    }

    fun setTtsEnabled(enabled: Boolean) {
        state = state.copy(ttsEnabled = enabled)
        if (!enabled && state.phase == VoicePhase.SPEAKING) {
            state = state.copy(phase = VoicePhase.IDLE, statusText = "Ready when you are")
        }
    }

    fun reset() {
        state = state.copy(phase = VoicePhase.IDLE, statusText = "Ready when you are")
    }
}
