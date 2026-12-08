package com.nova.companion.intelligence.nlp

/**
 * IntentClassificationEngine
 *
 * Multi-signal NLP intent classifier supporting:
 * - Natural English, Tamil, and Tamil-English (Tanglish) mixed utterances
 * - Informal phrasing and common misspellings
 * - Multi-intent detection
 * - Strict separation from permission/action authorization
 */
object IntentClassificationEngine {

    private data class IntentRule(
        val intent: NLPIntent,
        val strongKeywords: List<String>,
        val weakKeywords: List<String> = emptyList(),
        val regexPatterns: List<Regex> = emptyList()
    )

    private val rules = listOf(
        IntentRule(
            intent = NLPIntent.CREATE_REMINDER,
            strongKeywords = listOf(
                "remind me", "reminder", "set a reminder", "nyabagam", "nyabagapaduthu",
                "marakkama", "remind pannu", "remaind", "reminde"
            ),
            weakKeywords = listOf("remind", "alarm", "alert me"),
            regexPatterns = listOf(Regex("""\bremind\s+(?:me|us)\b""", RegexOption.IGNORE_CASE))
        ),
        IntentRule(
            intent = NLPIntent.CREATE_TASK,
            strongKeywords = listOf(
                "add task", "create task", "new task", "add to my tasks", "to-do", "todo",
                "task add pannu", "put on my list", "add to list"
            ),
            weakKeywords = listOf("need to", "have to", "must finish", "task"),
            regexPatterns = listOf(Regex("""\b(?:add|create|make)\s+(?:a\s+)?task\b""", RegexOption.IGNORE_CASE))
        ),
        IntentRule(
            intent = NLPIntent.UPDATE_TASK,
            strongKeywords = listOf(
                "update task", "mark task", "complete task", "finish task", "reschedule task",
                "change task", "task mudichiten", "task update pannu", "mark as done"
            ),
            weakKeywords = listOf("completed", "done with", "postpone")
        ),
        IntentRule(
            intent = NLPIntent.DELETE_TASK,
            strongKeywords = listOf(
                "delete task", "remove task", "cancel task", "drop task", "task delete pannu",
                "remove from my list"
            ),
            weakKeywords = listOf("delete", "remove", "cancel")
        ),
        IntentRule(
            intent = NLPIntent.QUERY_COMMITMENT,
            strongKeywords = listOf(
                "what did i promise", "my commitments", "promises", "what do i owe",
                "pending commitments", "naan enna promise", "commitment"
            ),
            weakKeywords = listOf("promise", "promised", "owed", "committed")
        ),
        IntentRule(
            intent = NLPIntent.QUERY_CALENDAR,
            strongKeywords = listOf(
                "my calendar", "my schedule", "upcoming meetings", "any meetings",
                "when is my meeting", "calendar check pannu", "inniku enna meeting",
                "meetings today", "meetings tomorrow"
            ),
            weakKeywords = listOf("calendar", "meeting", "schedule", "appointment", "event")
        ),
        IntentRule(
            intent = NLPIntent.SEND_MESSAGE_REQUEST,
            strongKeywords = listOf(
                "send a message", "send message", "reply to", "message pannu", "msg pannu",
                "whatsapp pannu", "text ", "tell ", "sollu"
            ),
            weakKeywords = listOf("whatsapp", "message", "reply", "send"),
            regexPatterns = listOf(
                Regex("""\b(?:send|text|message|reply|tell)\s+(?:to\s+)?[A-Za-z]+""", RegexOption.IGNORE_CASE)
            )
        ),
        IntentRule(
            intent = NLPIntent.READ_NOTIFICATION,
            strongKeywords = listOf(
                "read notification", "read last message", "what did ", "tell me",
                "enna sonnanga", "last message", "recent notifications", "any messages",
                "read messages"
            ),
            weakKeywords = listOf("notification", "notifications", "unread")
        ),
        IntentRule(
            intent = NLPIntent.FOLLOW_UP,
            strongKeywords = listOf(
                "follow up", "followup", "who am i waiting for", "waiting for reply",
                "check back with", "follow-up", "waiting on"
            ),
            weakKeywords = listOf("waiting", "pending reply")
        ),
        IntentRule(
            intent = NLPIntent.DAILY_PLANNING,
            strongKeywords = listOf(
                "daily plan", "daily briefing", "morning briefing", "what should i do next",
                "what's on my plate", "plan my day", "inniku enna plan", "today's plan",
                "what is pending", "next step"
            ),
            weakKeywords = listOf("briefing", "overview", "today", "plan")
        ),
        IntentRule(
            intent = NLPIntent.MEMORY_RECALL,
            strongKeywords = listOf(
                "do you remember", "what did i say about", "recall", "nyabagam irukka",
                "memory", "remember that", "where did i"
            ),
            weakKeywords = listOf("remember", "forgot")
        ),
        IntentRule(
            intent = NLPIntent.WORKFLOW_CREATION,
            strongKeywords = listOf(
                "create workflow", "prepare for meeting", "meeting prep", "automate",
                "start workflow", "run workflow", "workflow"
            ),
            weakKeywords = listOf("prepare", "automate")
        ),
        IntentRule(
            intent = NLPIntent.QUESTION_ANSWERING,
            strongKeywords = listOf(
                "what is", "who is", "how do i", "why is", "when is", "can you explain",
                "enna", "epdi", "yaaru"
            ),
            weakKeywords = listOf("?", "explain", "define")
        ),
        IntentRule(
            intent = NLPIntent.GENERAL_CONVERSATION,
            strongKeywords = listOf(
                "hello", "hi nova", "hey nova", "good morning", "good evening",
                "how are you", "thanks", "thank you", "vanakkam", "nandri", "bye"
            ),
            weakKeywords = listOf("hi", "hey", "ok", "cool")
        )
    )

    fun classify(utterance: String): IntentPrediction {
        val clean = utterance.trim()
        if (clean.isBlank()) {
            return IntentPrediction(NLPIntent.UNKNOWN_INTENT, 0.0f)
        }
        val lower = clean.lowercase()

        val scores = mutableMapOf<NLPIntent, Float>()
        val signals = mutableMapOf<NLPIntent, MutableList<String>>()

        for (rule in rules) {
            var score = 0.0f
            val matched = mutableListOf<String>()

            for (kw in rule.strongKeywords) {
                if (lower.contains(kw)) {
                    score += 0.55f
                    matched.add("strong:$kw")
                }
            }
            for (kw in rule.weakKeywords) {
                if (lower.contains(kw)) {
                    score += 0.22f
                    matched.add("weak:$kw")
                }
            }
            for (regex in rule.regexPatterns) {
                if (regex.containsMatchIn(clean)) {
                    score += 0.35f
                    matched.add("regex:${regex.pattern}")
                }
            }

            if (score > 0.0f) {
                scores[rule.intent] = minOf(0.98f, score)
                signals[rule.intent] = matched
            }
        }

        if (scores.isEmpty()) {
            return IntentPrediction(NLPIntent.UNKNOWN_INTENT, 0.25f)
        }

        val sorted = scores.entries.sortedByDescending { it.value }
        val primary = sorted.first()
        val secondary = sorted.drop(1)
            .filter { it.value >= 0.45f }
            .map { it.key }

        return IntentPrediction(
            intent = primary.key,
            confidence = primary.value,
            secondaryIntents = secondary,
            matchedSignals = signals[primary.key] ?: emptyList()
        )
    }
}
