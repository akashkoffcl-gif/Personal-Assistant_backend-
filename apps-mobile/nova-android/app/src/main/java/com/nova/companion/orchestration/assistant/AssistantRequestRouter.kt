package com.nova.companion.orchestration.assistant

import com.nova.companion.intelligence.nlp.NLPIntent
import com.nova.companion.intelligence.nlp.NLPResolutionResult
import com.nova.companion.workflow.template.WorkflowTemplateEngine
import com.nova.companion.workflow.template.WorkflowTemplateType

/**
 * AssistantRequestRouter
 *
 * Routes validated intents to the appropriate NOVA subsystem.
 */
object AssistantRequestRouter {

    data class RoutingResult(
        val responseText: String,
        val executedSubsystems: List<String>
    )

    fun route(
        nlpResult: NLPResolutionResult,
        context: AssistantContextResolver.AggregatedContext
    ): RoutingResult {
        return when (nlpResult.intent) {
            NLPIntent.WORKFLOW_CREATION -> {
                val contact = nlpResult.entities.firstOrNull { it.type.name == "PERSON" }?.normalizedValue ?: "Team"
                val engine = WorkflowTemplateEngine()
                val wf = engine.instantiate(
                    WorkflowTemplateType.MEETING_PREPARATION,
                    mapOf("contact" to contact)
                )
                if (wf.isSuccess) {
                    RoutingResult(
                        responseText = "Prepared meeting workflow '${wf.getOrThrow().title}' with ${wf.getOrThrow().steps.size} steps.",
                        executedSubsystems = listOf("NLP", "WorkflowTemplateEngine", "ContextResolver")
                    )
                } else {
                    RoutingResult(
                        responseText = "Could not create workflow: ${wf.exceptionOrNull()?.message}",
                        executedSubsystems = listOf("NLP", "WorkflowTemplateEngine")
                    )
                }
            }
            NLPIntent.DAILY_PLANNING -> RoutingResult(
                responseText = context.nextActionSummary,
                executedSubsystems = listOf("NLP", "PersonalTaskOrchestrator", "CommitmentLedgerManager")
            )
            NLPIntent.READ_NOTIFICATION, NLPIntent.FOLLOW_UP, NLPIntent.MEMORY_RECALL -> {
                val memText = if (context.memoryMatches.isNotEmpty()) {
                    "Here is what I found: ${context.memoryMatches.joinToString("; ")}"
                } else {
                    nlpResult.responseText.ifBlank { "No recent updates found." }
                }
                RoutingResult(
                    responseText = memText,
                    executedSubsystems = listOf("NLP", "PersonalMemoryEngine", "ContextResolver")
                )
            }
            else -> RoutingResult(
                responseText = nlpResult.responseText,
                executedSubsystems = listOf("NLP", "ContextResolver")
            )
        }
    }
}
