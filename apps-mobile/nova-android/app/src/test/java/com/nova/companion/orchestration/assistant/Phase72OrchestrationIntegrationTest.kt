package com.nova.companion.orchestration.assistant

import com.nova.companion.intelligence.nlp.ConversationStateManager
import com.nova.companion.memory.PersonalMemoryCategory
import com.nova.companion.memory.PersonalMemoryEngine
import com.nova.companion.memory.PersonalMemoryEntry
import com.nova.companion.task.orchestration.PersonalTask
import com.nova.companion.task.orchestration.PersonalTaskOrchestrator
import com.nova.companion.task.orchestration.TaskCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class Phase72OrchestrationIntegrationTest {

    @Before
    fun setUp() {
        AssistantSessionManager.clearAll()
        AssistantActionPolicy.clearTokens()
        ConversationStateManager.clearAll()
        PersonalTaskOrchestrator.clear()
        PersonalMemoryEngine.clearAll()
    }

    @Test
    fun testWhatShouldIDoNext_CrossSubsystem() {
        PersonalTaskOrchestrator.addTask(
            PersonalTask(
                id = "t1",
                title = "Review Phase 72 PR",
                category = TaskCategory.WORK,
                associatedContact = "Harish",
                priorityRank = 1
            )
        )

        val res = NovaAssistantOrchestrator.handleRequest(
            AssistantRequest(input = "What should I do next?", inputMode = AssistantInputMode.VOICE)
        )

        assertEquals("DAILY_PLANNING", res.intent)
        assertFalse(res.requiresApproval)
        assertTrue(res.responseText.contains("Review Phase 72 PR"))
    }

    @Test
    fun testMemoryAndContactResolution() {
        PersonalMemoryEngine.recordMemory(
            PersonalMemoryEntry(
                id = "m1",
                category = PersonalMemoryCategory.EPISODIC,
                key = "Harish",
                value = "Harish said he will join at 5 PM",
                sourceContact = "Harish"
            )
        )

        val res = NovaAssistantOrchestrator.handleRequest(
            AssistantRequest(input = "What did Harish tell me?", inputMode = AssistantInputMode.TEXT)
        )

        assertEquals("READ_NOTIFICATION", res.intent)
        assertTrue(res.responseText.contains("Harish said he will join at 5 PM"))
    }

    @Test
    fun testExternalWriteRequiresApprovalAndPreventsDuplicate() {
        val req1 = AssistantRequest(
            requestId = "req-send-1",
            input = "Send a message to Harish saying hello",
            inputMode = AssistantInputMode.VOICE
        )
        val res1 = NovaAssistantOrchestrator.handleRequest(req1)
        assertTrue(res1.requiresApproval)
        assertNotNull(res1.approvalToken)

        // Execute with valid approval token
        val req2 = AssistantRequest(
            requestId = "req-send-2",
            input = "Send a message to Harish saying hello",
            inputMode = AssistantInputMode.VOICE,
            approvalToken = res1.approvalToken
        )
        val res2 = NovaAssistantOrchestrator.handleRequest(req2)
        assertFalse(res2.requiresApproval)

        // Reuse of same approval token must be blocked
        val req3 = AssistantRequest(
            requestId = "req-send-3",
            input = "Send a message to Harish saying hello",
            inputMode = AssistantInputMode.VOICE,
            approvalToken = res1.approvalToken
        )
        val res3 = NovaAssistantOrchestrator.handleRequest(req3)
        assertTrue(res3.responseText.contains("already consumed"))
    }

    @Test
    fun testDuplicateRequestAndSessionCancellation() {
        val req = AssistantRequest(requestId = "dup-1", input = "Hello NOVA", conversationId = "s1")
        val first = NovaAssistantOrchestrator.handleRequest(req)
        assertFalse(first.isDuplicateRejected)

        val duplicate = NovaAssistantOrchestrator.handleRequest(req)
        assertTrue(duplicate.isDuplicateRejected)

        AssistantSessionManager.cancelSession("s2")
        val cancelled = NovaAssistantOrchestrator.handleRequest(
            AssistantRequest(requestId = "c-1", input = "Hello NOVA", conversationId = "s2")
        )
        assertTrue(cancelled.isDuplicateRejected)
    }
}
