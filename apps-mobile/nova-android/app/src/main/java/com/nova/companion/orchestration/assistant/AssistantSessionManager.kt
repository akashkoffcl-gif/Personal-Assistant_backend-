package com.nova.companion.orchestration.assistant

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

enum class AssistantInputMode {
    VOICE,
    TEXT
}

data class AssistantRequest(
    val requestId: String = UUID.randomUUID().toString(),
    val input: String,
    val inputMode: AssistantInputMode = AssistantInputMode.TEXT,
    val conversationId: String = "default",
    val approvalToken: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class AssistantResponse(
    val requestId: String,
    val responseText: String,
    val intent: String,
    val requiresApproval: Boolean = false,
    val approvalToken: String? = null,
    val executedSubsystems: List<String> = emptyList(),
    val isDuplicateRejected: Boolean = false,
    val latencyMs: Long = 0L
)

/**
 * AssistantSessionManager
 *
 * Manages assistant sessions, cancellation, and duplicate request prevention.
 */
object AssistantSessionManager {

    private val processedRequestIds = ConcurrentHashMap.newKeySet<String>()
    private val cancelledSessions = ConcurrentHashMap.newKeySet<String>()

    fun tryStartRequest(requestId: String, conversationId: String): Boolean {
        if (cancelledSessions.contains(conversationId)) {
            return false
        }
        return processedRequestIds.add(requestId)
    }

    fun cancelSession(conversationId: String) {
        cancelledSessions.add(conversationId)
    }

    fun resumeSession(conversationId: String) {
        cancelledSessions.remove(conversationId)
    }

    fun clearAll() {
        processedRequestIds.clear()
        cancelledSessions.clear()
    }
}
