package com.nova.companion.intelligence.nlp

/**
 * Supported Phase 70 NLP Intents.
 * Separated from permission and action authorization.
 */
enum class NLPIntent {
    GENERAL_CONVERSATION,
    QUESTION_ANSWERING,
    CREATE_TASK,
    UPDATE_TASK,
    DELETE_TASK,
    CREATE_REMINDER,
    QUERY_COMMITMENT,
    QUERY_CALENDAR,
    SEND_MESSAGE_REQUEST,
    READ_NOTIFICATION,
    FOLLOW_UP,
    DAILY_PLANNING,
    MEMORY_RECALL,
    WORKFLOW_CREATION,
    UNKNOWN_INTENT
}

enum class EntityType {
    PERSON,
    DATE,
    TIME,
    DEADLINE,
    LOCATION,
    TASK_DESCRIPTION,
    MESSAGE_RECIPIENT,
    APPLICATION,
    MEETING_REFERENCE,
    RELATIVE_TIME,
    CONVERSATIONAL_REFERENCE
}

enum class ConfidenceLevel {
    HIGH,   // >= 0.75: continue with validated intent
    MEDIUM, // 0.45 .. 0.74: clarify missing information
    LOW     // < 0.45: ask user to rephrase
}

data class ExtractedEntity(
    val type: EntityType,
    val rawValue: String,
    val normalizedValue: String,
    val confidence: Float = 0.9f
)

data class IntentPrediction(
    val intent: NLPIntent,
    val confidence: Float,
    val secondaryIntents: List<NLPIntent> = emptyList(),
    val matchedSignals: List<String> = emptyList()
)

data class NLPResolutionResult(
    val originalUtterance: String,
    val intent: NLPIntent,
    val confidenceScore: Float,
    val confidenceLevel: ConfidenceLevel,
    val entities: List<ExtractedEntity>,
    val resolvedReferences: Map<String, String> = emptyMap(),
    val secondaryIntents: List<NLPIntent> = emptyList(),
    val requiresClarification: Boolean = false,
    val missingSlots: List<String> = emptyList(),
    val responseText: String = "",
    val isActionAuthorized: Boolean = false,
    val latencyMs: Long = 0L
)
