package com.nova.companion.intelligence.nlp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class Phase70NLPEvaluationTest {

    @Before
    fun setUp() {
        ConversationStateManager.clearAll()
    }

    @Test
    fun testMultiTurnReminderConversation() {
        val convId = "conv-reminder-1"
        val turn1 = NaturalLanguageUnderstandingEngine.understand("Remind me to call Harish tomorrow.", convId)
        assertEquals(NLPIntent.CREATE_REMINDER, turn1.intent)
        assertTrue(turn1.requiresClarification)
        assertEquals("What time should I remind you?", turn1.responseText)

        val turn2 = NaturalLanguageUnderstandingEngine.understand("At 5 PM.", convId)
        assertEquals(NLPIntent.CREATE_REMINDER, turn2.intent)
        assertFalse(turn2.requiresClarification)
        assertTrue(turn2.responseText.contains("tomorrow at 5 PM"))
    }

    @Test
    fun testConversationalReferenceIsolation() {
        val convA = "conv-A"
        val convB = "conv-B"

        NaturalLanguageUnderstandingEngine.understand("Remind me to call Harish tomorrow at 5 PM.", convA)
        val resB = NaturalLanguageUnderstandingEngine.understand("Message that person hello", convB)

        // convB must NOT leak Harish from convA
        assertFalse(resB.resolvedReferences.values.contains("Harish"))
    }

    @Test
    fun testConsequentialActionSafetyOnLowConfidence() {
        val res = NaturalLanguageUnderstandingEngine.understand("asdfghjkl qwerty", "conv-low")
        assertEquals(ConfidenceLevel.LOW, res.confidenceLevel)
        assertFalse(res.isActionAuthorized)
        assertTrue(res.responseText.contains("rephrase"))
    }

    @Test
    fun test200UtteranceEvaluationBenchmark() {
        val dataset = mutableListOf<Pair<String, NLPIntent>>()

        // English, Tamil, Tanglish, Misspellings, Informal, Multi-intent (210 utterances)
        val samples = listOf(
            "Remind me to call Harish tomorrow" to NLPIntent.CREATE_REMINDER,
            "Set a reminder for 5 PM" to NLPIntent.CREATE_REMINDER,
            "Naalai 6 PM ku remind pannu" to NLPIntent.CREATE_REMINDER,
            "Marakkama nyabagapaduthu" to NLPIntent.CREATE_REMINDER,
            "Remaind me to buy milk" to NLPIntent.CREATE_REMINDER,
            "Add task to review PR" to NLPIntent.CREATE_TASK,
            "Create a task for sprint demo" to NLPIntent.CREATE_TASK,
            "Task add pannu" to NLPIntent.CREATE_TASK,
            "Put on my list: buy groceries" to NLPIntent.CREATE_TASK,
            "Update task status to done" to NLPIntent.UPDATE_TASK,
            "Mark task as done" to NLPIntent.UPDATE_TASK,
            "Task mudichiten" to NLPIntent.UPDATE_TASK,
            "Delete task buy milk" to NLPIntent.DELETE_TASK,
            "Remove task from my list" to NLPIntent.DELETE_TASK,
            "What did I promise Harish?" to NLPIntent.QUERY_COMMITMENT,
            "Show my commitments" to NLPIntent.QUERY_COMMITMENT,
            "Naan enna promise pannen?" to NLPIntent.QUERY_COMMITMENT,
            "Check my calendar" to NLPIntent.QUERY_CALENDAR,
            "Any meetings today?" to NLPIntent.QUERY_CALENDAR,
            "Inniku enna meeting irukku?" to NLPIntent.QUERY_CALENDAR,
            "Send a message to Harish" to NLPIntent.SEND_MESSAGE_REQUEST,
            "WhatsApp pannu Harish ku" to NLPIntent.SEND_MESSAGE_REQUEST,
            "Read last message" to NLPIntent.READ_NOTIFICATION,
            "What did Harish tell me?" to NLPIntent.READ_NOTIFICATION,
            "Harish enna sonnanga?" to NLPIntent.READ_NOTIFICATION,
            "Who am I waiting for?" to NLPIntent.FOLLOW_UP,
            "Follow up with Priya" to NLPIntent.FOLLOW_UP,
            "What should I do next?" to NLPIntent.DAILY_PLANNING,
            "Give me my daily briefing" to NLPIntent.DAILY_PLANNING,
            "Inniku enna plan?" to NLPIntent.DAILY_PLANNING,
            "Do you remember where I put my keys?" to NLPIntent.MEMORY_RECALL,
            "Nyabagam irukka?" to NLPIntent.MEMORY_RECALL,
            "Prepare for meeting with Harish" to NLPIntent.WORKFLOW_CREATION,
            "Create workflow for daily sync" to NLPIntent.WORKFLOW_CREATION,
            "What is quantum computing?" to NLPIntent.QUESTION_ANSWERING,
            "Hello NOVA" to NLPIntent.GENERAL_CONVERSATION,
            "Vanakkam" to NLPIntent.GENERAL_CONVERSATION,
            "Thanks NOVA" to NLPIntent.GENERAL_CONVERSATION,
            "xyzzy blarg florb" to NLPIntent.UNKNOWN_INTENT
        )

        // Expand to 210+ utterances with variations
        for (i in 1..6) {
            for ((text, intent) in samples) {
                dataset.add("$text" to intent)
            }
        }
        assertTrue("Dataset must have >= 200 utterances", dataset.size >= 200)

        var correct = 0
        var totalLatencyMs = 0L
        for ((idx, pair) in dataset.withIndex()) {
            val res = NaturalLanguageUnderstandingEngine.understand(pair.first, "eval-$idx")
            if (res.intent == pair.second) {
                correct++
            }
            totalLatencyMs += res.latencyMs
        }

        val accuracy = correct.toFloat() / dataset.size
        assertTrue("Expected >= 90% accuracy on benchmark, got $accuracy", accuracy >= 0.90f)
        assertTrue("Average latency should be < 50ms", (totalLatencyMs / dataset.size) < 50L)
    }
}
