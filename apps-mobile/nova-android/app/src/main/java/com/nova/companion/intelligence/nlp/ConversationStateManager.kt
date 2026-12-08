package com.nova.companion.intelligence.nlp

import java.util.concurrent.ConcurrentHashMap

/**
 * ConversationStateManager
 *
 * Tracks multi-turn conversation state per conversationId without mixing unrelated conversations.
 */
object ConversationStateManager {

    data class ConversationState(
        val conversationId: String,
        val activeIntent: NLPIntent? = null,
        val pendingMissingSlots: List<String> = emptyList(),
        val collectedEntities: MutableList<ExtractedEntity> = mutableListOf(),
        val lastActiveContact: String? = null,
        val lastReferencedTask: String? = null,
        val turnCount: Int = 0,
        val updatedAt: Long = System.currentTimeMillis()
    )

    private val states = ConcurrentHashMap<String, ConversationState>()

    fun getState(conversationId: String): ConversationState {
        return states.getOrPut(conversationId) { ConversationState(conversationId) }
    }

    fun updateState(
        conversationId: String,
        intent: NLPIntent,
        entities: List<ExtractedEntity>,
        missingSlots: List<String> = emptyList()
    ): ConversationState {
        val current = getState(conversationId)
        val mergedEntities = current.collectedEntities.toMutableList()
        for (e in entities) {
            mergedEntities.removeAll { it.type == e.type }
            mergedEntities.add(e)
        }

        val contact = entities.firstOrNull { it.type == EntityType.PERSON || it.type == EntityType.MESSAGE_RECIPIENT }?.normalizedValue
            ?: current.lastActiveContact

        val updated = current.copy(
            activeIntent = intent,
            pendingMissingSlots = missingSlots,
            collectedEntities = mergedEntities,
            lastActiveContact = contact,
            turnCount = current.turnCount + 1,
            updatedAt = System.currentTimeMillis()
        )
        states[conversationId] = updated
        return updated
    }

    fun clearConversation(conversationId: String) {
        states.remove(conversationId)
    }

    fun clearAll() {
        states.clear()
    }
}
