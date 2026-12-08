package com.nova.companion.voice

import com.nova.companion.voice.arbitration.UtterancePriority

/**
 * BargeInInterruptionManager
 *
 * Manages reliable barge-in when the user starts speaking while NOVA is responding.
 * Preserves EMERGENCY-priority utterances unless explicitly overridden.
 */
object BargeInInterruptionManager {

    data class BargeInResult(
        val interrupted: Boolean,
        val reason: String,
        val newState: VoiceLifecycleState
    )

    /**
     * Evaluates whether active speech should be interrupted for user barge-in.
     */
    fun handleUserSpeechDetected(
        activePriority: UtterancePriority?,
        onStopTts: () -> Unit = {}
    ): BargeInResult {
        val state = VoiceStateMachine.getState()
        if (state != VoiceLifecycleState.RESPONDING && state != VoiceLifecycleState.WAITING_FOR_INPUT) {
            VoiceStateMachine.transitionTo(VoiceLifecycleState.LISTENING, "User speech detected from $state")
            return BargeInResult(false, "Not currently responding", VoiceStateMachine.getState())
        }

        // Preserve emergency-priority handling
        if (activePriority == UtterancePriority.EMERGENCY) {
            return BargeInResult(
                interrupted = false,
                reason = "Preserved EMERGENCY priority speech",
                newState = state
            )
        }

        // Stop active TTS, cancel stale callbacks, and transition to INTERRUPTED -> LISTENING
        onStopTts()
        VoiceStateMachine.transitionTo(VoiceLifecycleState.INTERRUPTED, "User barge-in")
        VoiceStateMachine.transitionTo(VoiceLifecycleState.LISTENING, "Capture new utterance after barge-in")

        return BargeInResult(
            interrupted = true,
            reason = "Barge-in accepted; stale TTS cancelled",
            newState = VoiceStateMachine.getState()
        )
    }
}
