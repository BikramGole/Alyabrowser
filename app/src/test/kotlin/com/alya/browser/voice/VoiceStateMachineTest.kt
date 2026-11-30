package com.alya.browser.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceStateMachineTest {
    @Test
    fun transitionsThroughListeningAndFinalResult() {
        val sm = VoiceStateMachine()
        assertEquals(VoicePhase.IDLE, sm.state.phase)
        assertTrue(sm.canStartListening())

        sm.onRecognitionStarting()
        assertEquals(VoicePhase.LISTENING, sm.state.phase)
        assertTrue(sm.state.isListening)
        assertFalse(sm.canStartListening())

        sm.onReadyForSpeech()
        assertEquals("Listening… Speak now", sm.state.statusText)

        sm.onEndOfSpeech()
        assertEquals(VoicePhase.PROCESSING, sm.state.phase)
        assertTrue(sm.state.isListening)

        sm.onFinalResult("open github")
        assertEquals(VoicePhase.IDLE, sm.state.phase)
        assertEquals("Heard: open github", sm.state.statusText)
        assertTrue(sm.canStartListening())
    }

    @Test
    fun handlesPermissionDenialAndCancellation() {
        val sm = VoiceStateMachine()
        sm.onPermissionRequested()
        assertEquals(VoicePhase.REQUESTING_PERMISSION, sm.state.phase)
        assertFalse(sm.canStartListening())

        sm.onPermissionDenied()
        assertEquals(VoicePhase.ERROR, sm.state.phase)
        assertTrue(sm.canStartListening())

        sm.onRecognitionStarting()
        sm.onCancelled()
        assertEquals(VoicePhase.IDLE, sm.state.phase)
        assertEquals("Voice input stopped", sm.state.statusText)
    }

    @Test
    fun respectsTtsToggleDuringSpeaking() {
        val sm = VoiceStateMachine()
        sm.onSpeakingStarted("Speaking summary…")
        assertEquals(VoicePhase.SPEAKING, sm.state.phase)
        assertTrue(sm.state.isSpeaking)

        sm.setTtsEnabled(false)
        assertEquals(VoicePhase.IDLE, sm.state.phase)
        assertFalse(sm.state.ttsEnabled)

        sm.onSpeakingStarted("Should not speak")
        assertEquals(VoicePhase.IDLE, sm.state.phase)
    }
}
