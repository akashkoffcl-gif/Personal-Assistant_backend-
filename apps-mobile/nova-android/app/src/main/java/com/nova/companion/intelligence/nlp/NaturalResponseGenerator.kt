package com.nova.companion.intelligence.nlp

/**
 * NaturalResponseGenerator
 *
 * Generates natural, context-aware responses for confirmations, clarifications,
 * memory/context retrieval, and low-confidence fallbacks.
 */
object NaturalResponseGenerator {

    fun generate(
        intent: NLPIntent,
        confidenceLevel: ConfidenceLevel,
        entities: List<ExtractedEntity>,
        missingSlots: List<String>
    ): String {
        if (confidenceLevel == ConfidenceLevel.LOW || intent == NLPIntent.UNKNOWN_INTENT) {
            return "I'm not quite sure what you meant. Could you please rephrase that?"
        }

        if (missingSlots.isNotEmpty()) {
            return when {
                intent == NLPIntent.CREATE_REMINDER && "TIME" in missingSlots ->
                    "What time should I remind you?"
                intent == NLPIntent.SEND_MESSAGE_REQUEST && "RECIPIENT" in missingSlots ->
                    "Who would you like me to message?"
                else -> "Could you provide a bit more detail?"
            }
        }

        return when (intent) {
            NLPIntent.CREATE_REMINDER -> {
                val date = entities.firstOrNull { it.type == EntityType.DATE }?.rawValue ?: ""
                val time = entities.firstOrNull { it.type == EntityType.TIME }?.rawValue ?: ""
                val whenStr = listOf(date, time).filter { it.isNotBlank() }.joinToString(" at ")
                if (whenStr.isNotBlank()) "I'll remind you $whenStr." else "I've set that reminder for you."
            }
            NLPIntent.DAILY_PLANNING -> ContextResolutionEngine.getActionableNextStepsSummary()
            NLPIntent.GENERAL_CONVERSATION -> "Hello! How can I help you today?"
            else -> "Got it. Processing your request."
        }
    }
}
