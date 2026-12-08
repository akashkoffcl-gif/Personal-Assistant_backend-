package com.nova.companion.orchestration.assistant

import com.nova.companion.intelligence.nlp.ContextResolutionEngine
import com.nova.companion.intelligence.nlp.NLPResolutionResult
import com.nova.companion.memory.PersonalMemoryEngine
import com.nova.companion.task.commitment.CommitmentLedgerManager
import com.nova.companion.task.orchestration.PersonalTaskOrchestrator

/**
 * AssistantContextResolver
 *
 * Resolves cross-subsystem context from tasks, commitments, memory, and NLP references.
 */
object AssistantContextResolver {

    data class AggregatedContext(
        val pendingTaskCount: Int,
        val pendingCommitmentCount: Int,
        val nextActionSummary: String,
        val memoryMatches: List<String>
    )

    fun resolve(nlpResult: NLPResolutionResult): AggregatedContext {
        val tasks = PersonalTaskOrchestrator.getPendingTasks()
        val commitments = CommitmentLedgerManager.getPendingCommitments()
        val nextSummary = ContextResolutionEngine.getActionableNextStepsSummary()

        val contact = nlpResult.entities
            .firstOrNull { it.type.name == "PERSON" }
            ?.normalizedValue

        val memories = if (contact != null) {
            PersonalMemoryEngine.findMemory(contact).map { it.value }
        } else {
            emptyList()
        }

        return AggregatedContext(
            pendingTaskCount = tasks.size,
            pendingCommitmentCount = commitments.size,
            nextActionSummary = nextSummary,
            memoryMatches = memories
        )
    }
}
