package com.nova.companion.voice

import com.nova.companion.voice.arbitration.UtterancePriority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class Phase71VoiceIntelligenceTest {

    @Before
    fun setUp() {
        VoiceStateMachine.reset()
    }

    @Test
    fun testDeterministicStateTransitions() {
        assertEquals(VoiceLifecycleState.IDLE, VoiceStateMachine.getState())
        assertTrue(VoiceStateMachine.transitionTo(VoiceLifecycleState.LISTENING, "Wake word"))
        assertTrue(VoiceStateMachine.transitionTo(VoiceLifecycleState.PROCESSING, "End of speech"))
        assertTrue(VoiceStateMachine.transitionTo(VoiceLifecycleState.RESPONDING, "Speaking"))
        assertTrue(VoiceStateMachine.transitionTo(VoiceLifecycleState.IDLE, "Done"))
        assertEquals(4, VoiceStateMachine.getHistory().size)
    }

    @Test
    fun testInvalidTransitionRejected() {
        assertEquals(VoiceLifecycleState.IDLE, VoiceStateMachine.getState())
        // Cannot jump directly from IDLE to PROCESSING without LISTENING
        assertFalse(VoiceStateMachine.transitionTo(VoiceLifecycleState.PROCESSING, "Invalid"))
        assertEquals(VoiceLifecycleState.IDLE, VoiceStateMachine.getState())
    }

    @Test
    fun testBargeInInterruptsNormalSpeech() {
        VoiceStateMachine.transitionTo(VoiceLifecycleState.LISTENING, "Wake")
        VoiceStateMachine.transitionTo(VoiceLifecycleState.PROCESSING, "ASR")
        VoiceStateMachine.transitionTo(VoiceLifecycleState.RESPONDING, "TTS")

        var ttsStopped = false
        val result = BargeInInterruptionManager.handleUserSpeechDetected(
            activePriority = UtterancePriority.NOTIFICATION_ANNOUNCEMENT,
            onStopTts = { ttsStopped = true }
        )

        assertTrue(result.interrupted)
        assertTrue(ttsStopped)
        assertEquals(VoiceLifecycleState.LISTENING, VoiceStateMachine.getState())
    }

    @Test
    fun testBargeInPreservesEmergencySpeech() {
        VoiceStateMachine.transitionTo(VoiceLifecycleState.RESPONDING, "Emergency alert")

        var ttsStopped = false
        val result = BargeInInterruptionManager.handleUserSpeechDetected(
            activePriority = UtterancePriority.EMERGENCY,
            onStopTts = { ttsStopped = true }
        )

        assertFalse(result.interrupted)
        assertFalse(ttsStopped)
        assertEquals(VoiceLifecycleState.RESPONDING, VoiceStateMachine.getState())
    }

    @Test
    fun testLanguageDetectionAndSegmentation() {
        assertEquals(NaturalSpeechPacingEngine.SpokenLanguage.ENGLISH, NaturalSpeechPacingEngine.detectLanguage("Hello Akash"))
        assertEquals(NaturalSpeechPacingEngine.SpokenLanguage.TAMIL, NaturalSpeechPacingEngine.detectLanguage("வணக்கம்"))
        assertEquals(NaturalSpeechPacingEngine.SpokenLanguage.MIXED, NaturalSpeechPacingEngine.detectLanguage("வணக்கம் Akash"))

        val longText = "First sentence is here. Second sentence is also here. Third sentence is even longer to test segmentation."
        val chunks = NaturalSpeechPacingEngine.segmentForSpeech(longText, maxChunkLength = 50)
        assertTrue(chunks.size >= 2)
    }
}
