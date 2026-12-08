package com.nova.companion.orchestration.assistant

import com.nova.companion.intelligence.nlp.NaturalLanguageUnderstandingEngine

/**
 * NovaAssistantOrchestrator
 *
 * Unified entry point connecting NLP, Voice, Context, Memory, Tasks, Commitments, and Workflows.
 */
object NovaAssistantOrchestrator {

    fun handleRequest(request: AssistantRequest): AssistantResponse {
        val startNs = System.nanoTime()

        // 1. Duplicate / Cancelled session check
        if (!AssistantSessionManager.tryStartRequest(request.requestId, request.conversationId)) {
            return AssistantResponse(
                requestId = request.requestId,
                responseText = "Request ignored: duplicate or cancelled session.",
                intent = "CANCELLED_OR_DUPLICATE",
                isDuplicateRejected = true,
                latencyMs = (System.nanoTime() - startNs) / 1_000_000L
            )
        }

        // 2. Sanitize untrusted input
        val safeInput = AssistantActionPolicy.sanitizeUntrustedInput(request.input)

        // 3. NLP Understanding
        val nlpResult = NaturalLanguageUnderstandingEngine.understand(
            utterance = safeInput,
            conversationId = request.conversationId
        )

        // 4. Clarification check (before any execution)
        if (nlpResult.requiresClarification) {
            return AssistantResponse(
                requestId = request.requestId,
                responseText = AssistantResponseCoordinator.formatForDelivery(nlpResult.responseText, request.inputMode),
                intent = nlpResult.intent.name,
                executedSubsystems = listOf("NLP"),
                latencyMs = (System.nanoTime() - startNs) / 1_000_000L
            )
        }

        // 5. Permission & Safety Policy Check
        val policy = AssistantActionPolicy.evaluate(nlpResult.intent, request.approvalToken)
        if (!policy.allowed) {
            val msg = if (policy.requiresApproval) {
                "Approval required before executing ${nlpResult.intent.name}. Please confirm."
            } else {
                policy.reason
            }
            return AssistantResponse(
                requestId = request.requestId,
                responseText = AssistantResponseCoordinator.formatForDelivery(msg, request.inputMode),
                intent = nlpResult.intent.name,
                requiresApproval = policy.requiresApproval,
                approvalToken = policy.issuedApprovalToken,
                executedSubsystems = listOf("NLP", "ActionPolicy"),
                latencyMs = (System.nanoTime() - startNs) / 1_000_000L
            )
        }

        // 6. Cross-Subsystem Context Resolution & Routing
        val context = AssistantContextResolver.resolve(nlpResult)
        val routed = AssistantRequestRouter.route(nlpResult, context)
        val finalText = AssistantResponseCoordinator.formatForDelivery(routed.responseText, request.inputMode)

        return AssistantResponse(
            requestId = request.requestId,
            responseText = finalText,
            intent = nlpResult.intent.name,
            executedSubsystems = routed.executedSubsystems,
            latencyMs = (System.nanoTime() - startNs) / 1_000_000L
        )
    }
}
