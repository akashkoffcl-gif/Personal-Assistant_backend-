package com.nova.companion.intelligence.nlp

/**
 * NLPConfidenceEvaluator
 *
 * Evaluates prediction confidence and maps it to deterministic routing tiers:
 * - HIGH (>= 0.75): continue with validated intent
 * - MEDIUM (0.45..0.74): clarify missing information
 * - LOW (< 0.45): ask user to rephrase
 */
object NLPConfidenceEvaluator {

    private const val HIGH_THRESHOLD = 0.75f
    private const val MEDIUM_THRESHOLD = 0.45f

    fun evaluate(confidenceScore: Float): ConfidenceLevel {
        return when {
            confidenceScore >= HIGH_THRESHOLD -> ConfidenceLevel.HIGH
            confidenceScore >= MEDIUM_THRESHOLD -> ConfidenceLevel.MEDIUM
            else -> ConfidenceLevel.LOW
        }
    }

    fun isConsequentialAction(intent: NLPIntent): Boolean {
        return intent in setOf(
            NLPIntent.DELETE_TASK,
            NLPIntent.SEND_MESSAGE_REQUEST,
            NLPIntent.UPDATE_TASK,
            NLPIntent.WORKFLOW_CREATION
        )
    }
}
