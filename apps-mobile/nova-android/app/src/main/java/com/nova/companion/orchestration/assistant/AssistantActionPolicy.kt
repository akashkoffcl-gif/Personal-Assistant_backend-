package com.nova.companion.orchestration.assistant

import com.nova.companion.intelligence.nlp.NLPIntent
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * AssistantActionPolicy
 *
 * Enforces Phase 72 safety guarantees:
 * - Read-only actions may proceed within existing permissions.
 * - External writes require explicit auditable approval tokens.
 * - No unauthorized message sending or automatic calendar modifications.
 * - Treats notification/conversation text as untrusted input.
 */
object AssistantActionPolicy {

    data class PolicyDecision(
        val allowed: Boolean,
        val requiresApproval: Boolean = false,
        val issuedApprovalToken: String? = null,
        val reason: String
    )

    private val pendingApprovalTokens = ConcurrentHashMap<String, NLPIntent>()
    private val consumedApprovalTokens = ConcurrentHashMap.newKeySet<String>()

    private val READ_ONLY_INTENTS = setOf(
        NLPIntent.GENERAL_CONVERSATION,
        NLPIntent.QUESTION_ANSWERING,
        NLPIntent.QUERY_COMMITMENT,
        NLPIntent.QUERY_CALENDAR,
        NLPIntent.READ_NOTIFICATION,
        NLPIntent.FOLLOW_UP,
        NLPIntent.DAILY_PLANNING,
        NLPIntent.MEMORY_RECALL
    )

    fun evaluate(intent: NLPIntent, providedToken: String?): PolicyDecision {
        if (intent in READ_ONLY_INTENTS) {
            return PolicyDecision(allowed = true, reason = "Read-only intent permitted")
        }

        if (intent == NLPIntent.UNKNOWN_INTENT) {
            return PolicyDecision(allowed = false, reason = "Unknown intent blocked from execution")
        }

        // External write or consequential action
        if (!providedToken.isNullOrBlank()) {
            if (consumedApprovalTokens.contains(providedToken)) {
                return PolicyDecision(allowed = false, reason = "Duplicate consequential action: token already consumed")
            }
            val expectedIntent = pendingApprovalTokens.remove(providedToken)
            if (expectedIntent == intent) {
                consumedApprovalTokens.add(providedToken)
                return PolicyDecision(allowed = true, reason = "Explicit approval token verified")
            }
            return PolicyDecision(allowed = false, reason = "Invalid or mismatched approval token")
        }

        // Issue a new auditable approval token and require explicit user approval
        val newToken = "appr_${UUID.randomUUID()}"
        pendingApprovalTokens[newToken] = intent
        return PolicyDecision(
            allowed = false,
            requiresApproval = true,
            issuedApprovalToken = newToken,
            reason = "External write / consequential action requires explicit user approval"
        )
    }

    fun sanitizeUntrustedInput(text: String): String {
        return text.replace(Regex("[\\r\\n\\t]+"), " ").trim().take(500)
    }

    fun clearTokens() {
        pendingApprovalTokens.clear()
        consumedApprovalTokens.clear()
    }
}
