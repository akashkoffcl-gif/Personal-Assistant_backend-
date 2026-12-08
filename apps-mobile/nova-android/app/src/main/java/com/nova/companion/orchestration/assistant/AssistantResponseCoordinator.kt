package com.nova.companion.orchestration.assistant

import com.nova.companion.voice.NaturalSpeechPacingEngine

/**
 * AssistantResponseCoordinator
 *
 * Coordinates final response formatting for Voice or UI delivery.
 */
object AssistantResponseCoordinator {

    fun formatForDelivery(rawText: String, mode: AssistantInputMode): String {
        val clean = rawText.trim()
        if (mode == AssistantInputMode.VOICE) {
            return NaturalSpeechPacingEngine.segmentForSpeech(clean).joinToString(" ")
        }
        return clean
    }
}
