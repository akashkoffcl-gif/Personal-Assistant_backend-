package com.nova.companion.intelligence.nlp

/**
 * AmbiguityResolutionEngine
 *
 * Detects missing required slots for actionable intents (e.g., TIME for CREATE_REMINDER)
 * and prevents execution of consequential actions when intent or entities are ambiguous.
 */
object AmbiguityResolutionEngine {

    fun findMissingSlots(intent: NLPIntent, entities: List<ExtractedEntity>): List<String> {
        val types = entities.map { it.type }.toSet()
        return when (intent) {
            NLPIntent.CREATE_REMINDER -> {
                val missing = mutableListOf<String>()
                if (EntityType.TIME !in types && EntityType.RELATIVE_TIME !in types) {
                    missing.add("TIME")
                }
                missing
            }
            NLPIntent.SEND_MESSAGE_REQUEST -> {
                val missing = mutableListOf<String>()
                if (EntityType.PERSON !in types && EntityType.MESSAGE_RECIPIENT !in types) {
                    missing.add("RECIPIENT")
                }
                missing
            }
            else -> emptyList()
        }
    }
}
