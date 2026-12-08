package com.nova.companion.intelligence.nlp

import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

/**
 * EntityExtractionEngine
 *
 * Extracts structured entities from natural language utterances:
 * - Person names / Message recipients
 * - Dates & Relative time expressions (timezone-aware)
 * - Times & Deadlines
 * - Locations
 * - Applications
 * - Meeting references
 * - Task descriptions
 * - Conversational references ("that person", "the previous message", "the pending task")
 */
object EntityExtractionEngine {

    private val TIME_REGEX = Regex("""\b(\d{1,2})(?::(\d{2}))?\s*(am|pm)\b""", RegexOption.IGNORE_CASE)
    private val IN_HOURS_REGEX = Regex("""\bin\s+(\d+|one|two|three|four|five)\s+(hour|hours|hr|hrs|minute|minutes|min|mins)\b""", RegexOption.IGNORE_CASE)
    private val LOCATION_REGEX = Regex("""\b(?:at|in)\s+([A-Z][a-zA-Z]+(?:\s+[A-Z][a-zA-Z]+)?)\b""")
    private val PERSON_AFTER_PREP_REGEX = Regex("""\b(?:to|from|with|for|call|tell|text|message|remind)\s+([A-Z][a-zA-Z]+)\b""")
    private val DID_PERSON_REGEX = Regex("""\bwhat\s+did\s+([A-Z][a-zA-Z]+)\s+(?:say|tell|send)\b""", RegexOption.IGNORE_CASE)

    private val KNOWN_APPS = listOf("whatsapp", "gmail", "calendar", "instagram", "messages", "slack", "teams")
    private val CONVERSATIONAL_REFS = listOf(
        "that person", "him", "her", "them",
        "the previous message", "last message", "that message",
        "the pending task", "that task", "my task"
    )

    fun extract(
        utterance: String,
        referenceNow: ZonedDateTime = ZonedDateTime.now(ZoneId.systemDefault())
    ): List<ExtractedEntity> {
        val entities = mutableListOf<ExtractedEntity>()
        val lower = utterance.lowercase()

        // 1. Time extraction (e.g., "5 PM", "10:30 am")
        TIME_REGEX.findAll(utterance).forEach { match ->
            val hour = match.groupValues[1].toIntOrNull() ?: 0
            val min = match.groupValues[2].toIntOrNull() ?: 0
            val ampm = match.groupValues[3].uppercase()
            val normalizedHour = when {
                ampm == "PM" && hour < 12 -> hour + 12
                ampm == "AM" && hour == 12 -> 0
                else -> hour
            }
            val formatted = String.format("%02d:%02d", normalizedHour, min)
            entities.add(ExtractedEntity(EntityType.TIME, match.value, formatted, 0.95f))
        }

        // 2. Relative Date & Time expressions (timezone-aware)
        if (lower.contains("tomorrow") || lower.contains("naalai") || lower.contains("nalai")) {
            val targetDate = referenceNow.plusDays(1).toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE)
            entities.add(ExtractedEntity(EntityType.DATE, "tomorrow", targetDate, 0.95f))
        } else if (lower.contains("today") || lower.contains("inniku") || lower.contains("tonight")) {
            val targetDate = referenceNow.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE)
            entities.add(ExtractedEntity(EntityType.DATE, "today", targetDate, 0.95f))
        } else if (lower.contains("next monday")) {
            val targetDate = referenceNow.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE)
            entities.add(ExtractedEntity(EntityType.DATE, "next monday", targetDate, 0.92f))
        }

        IN_HOURS_REGEX.find(utterance)?.let { match ->
            val numStr = match.groupValues[1].lowercase()
            val amount = when (numStr) {
                "one" -> 1L
                "two" -> 2L
                "three" -> 3L
                "four" -> 4L
                "five" -> 5L
                else -> numStr.toLongOrNull() ?: 1L
            }
            val unit = match.groupValues[2].lowercase()
            val target = if (unit.startsWith("min")) referenceNow.plusMinutes(amount) else referenceNow.plusHours(amount)
            entities.add(
                ExtractedEntity(
                    EntityType.RELATIVE_TIME,
                    match.value,
                    target.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                    0.90f
                )
            )
        }

        if (lower.contains("after my meeting") || lower.contains("after the meeting")) {
            entities.add(ExtractedEntity(EntityType.MEETING_REFERENCE, "after my meeting", "POST_MEETING", 0.85f))
        }

        // 3. Applications
        for (app in KNOWN_APPS) {
            if (lower.contains(app)) {
                entities.add(ExtractedEntity(EntityType.APPLICATION, app, app.replaceFirstChar { it.uppercase() }, 0.95f))
            }
        }

        // 4. Conversational References
        for (ref in CONVERSATIONAL_REFS) {
            if (lower.contains(ref)) {
                entities.add(ExtractedEntity(EntityType.CONVERSATIONAL_REFERENCE, ref, ref, 0.90f))
            }
        }

        // 5. Person / Recipient extraction
        val nonPersonWords = setOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday", "Tomorrow", "Today", "WhatsApp", "Nova", "Meeting")
        DID_PERSON_REGEX.find(utterance)?.let { match ->
            val name = match.groupValues[1].trim()
            if (name !in nonPersonWords) {
                entities.add(ExtractedEntity(EntityType.PERSON, name, name, 0.90f))
            }
        }
        PERSON_AFTER_PREP_REGEX.findAll(utterance).forEach { match ->
            val name = match.groupValues[1].trim()
            if (name !in nonPersonWords && entities.none { it.type == EntityType.PERSON && it.normalizedValue == name }) {
                entities.add(ExtractedEntity(EntityType.PERSON, name, name, 0.85f))
            }
        }

        // 6. Location extraction
        LOCATION_REGEX.findAll(utterance).forEach { match ->
            val loc = match.groupValues[1].trim()
            if (loc !in nonPersonWords && entities.none { it.normalizedValue == loc }) {
                entities.add(ExtractedEntity(EntityType.LOCATION, loc, loc, 0.75f))
            }
        }

        return entities
    }
}
