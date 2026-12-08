package com.nova.companion.intelligence.nlp

import com.nova.companion.memory.PersonalMemoryEngine
import com.nova.companion.task.commitment.CommitmentLedgerManager
import com.nova.companion.task.orchestration.PersonalTaskOrchestrator

/**
 * ContextResolutionEngine
 *
 * Resolves conversational references ("that person", "the previous message", "the pending task")
 * against conversation state, tasks, commitments, and personal memory.
 */
object ContextResolutionEngine {

    fun resolveReferences(
        conversationId: String,
        entities: List<ExtractedEntity>
    ): Map<String, String> {
        val resolved = mutableMapOf<String, String>()
        val state = ConversationStateManager.getState(conversationId)

        for (entity in entities) {
            if (entity.type == EntityType.CONVERSATIONAL_REFERENCE) {
                val ref = entity.normalizedValue.lowercase()
                when {
                    ref in listOf("that person", "him", "her", "them") -> {
                        state.lastActiveContact?.let { resolved[entity.rawValue] = it }
                    }
                    ref in listOf("the pending task", "that task", "my task") -> {
                        val pending = PersonalTaskOrchestrator.getPendingTasks().firstOrNull()
                        if (pending != null) {
                            resolved[entity.rawValue] = pending.title
                        } else {
                            state.lastReferencedTask?.let { resolved[entity.rawValue] = it }
                        }
                    }
                    ref in listOf("the previous message", "last message", "that message") -> {
                        val mem = PersonalMemoryEngine.findMemory("message").lastOrNull()
                        if (mem != null) {
                            resolved[entity.rawValue] = mem.value
                        }
                    }
                }
            }
        }
        return resolved
    }

    fun getActionableNextStepsSummary(): String {
        val tasks = PersonalTaskOrchestrator.getPendingTasks()
        val commitments = CommitmentLedgerManager.getPendingCommitments()
        return buildString {
            if (tasks.isNotEmpty()) {
                append("You have ${tasks.size} pending task(s), starting with '${tasks.first().title}'. ")
            }
            if (commitments.isNotEmpty()) {
                append("You also have ${commitments.size} open commitment(s), including '${commitments.first().description}'.")
            }
            if (isEmpty()) {
                append("Your schedule is clear right now with no pending tasks or commitments.")
            }
        }.trim()
    }
}
