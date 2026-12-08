package com.nova.companion.intelligence.nlp

import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * NaturalLanguageUnderstandingEngine
 *
 * Orchestrates Phase 70 NLU pipeline:
 * 1. Multi-turn state check (e.g., answering a pending slot like "At 5 PM")
 * 2. Intent classification
 * 3. Entity extraction (timezone-aware)
 * 4. Context & reference resolution
 * 5. Confidence & ambiguity evaluation
 * 6. Natural response generation
 */
object NaturalLanguageUnderstandingEngine {

    fun understand(
        utterance: String,
        conversationId: String = "default",
        referenceNow: ZonedDateTime = ZonedDateTime.now(ZoneId.systemDefault())
    ): NLPResolutionResult {
        val startNs = System.nanoTime()

        val state = ConversationStateManager.getState(conversationId)
        val entities = EntityExtractionEngine.extract(utterance, referenceNow)

        // Check if user is answering a pending clarification slot (e.g. "At 5 PM")
        val isSlotFollowUp = state.activeIntent != null &&
            state.pendingMissingSlots.isNotEmpty() &&
            entities.any { it.type == EntityType.TIME || it.type == EntityType.RELATIVE_TIME || it.type == EntityType.PERSON }

        val prediction = if (isSlotFollowUp) {
            IntentPrediction(state.activeIntent!!, 0.90f, matchedSignals = listOf("multi-turn-slot-fill"))
        } else {
            IntentClassificationEngine.classify(utterance)
        }

        val mergedEntities = if (isSlotFollowUp) {
            (state.collectedEntities + entities).distinctBy { it.type to it.normalizedValue }
        } else {
            entities
        }

        val resolvedRefs = ContextResolutionEngine.resolveReferences(conversationId, mergedEntities)
        val confidenceLevel = NLPConfidenceEvaluator.evaluate(prediction.confidence)
        val missingSlots = if (confidenceLevel != ConfidenceLevel.LOW) {
            AmbiguityResolutionEngine.findMissingSlots(prediction.intent, mergedEntities)
        } else {
            emptyList()
        }

        val requiresClarification = confidenceLevel == ConfidenceLevel.MEDIUM || missingSlots.isNotEmpty()
        val isAuthorized = confidenceLevel == ConfidenceLevel.HIGH &&
            missingSlots.isEmpty() &&
            !NLPConfidenceEvaluator.isConsequentialAction(prediction.intent)

        ConversationStateManager.updateState(
            conversationId = conversationId,
            intent = prediction.intent,
            entities = mergedEntities,
            missingSlots = missingSlots
        )

        val responseText = NaturalResponseGenerator.generate(
            intent = prediction.intent,
            confidenceLevel = confidenceLevel,
            entities = mergedEntities,
            missingSlots = missingSlots
        )

        val latencyMs = (System.nanoTime() - startNs) / 1_000_000L

        return NLPResolutionResult(
            originalUtterance = utterance,
            intent = prediction.intent,
            confidenceScore = prediction.confidence,
            confidenceLevel = confidenceLevel,
            entities = mergedEntities,
            resolvedReferences = resolvedRefs,
            secondaryIntents = prediction.secondaryIntents,
            requiresClarification = requiresClarification,
            missingSlots = missingSlots,
            responseText = responseText,
            isActionAuthorized = isAuthorized,
            latencyMs = latencyMs
        )
    }
}
