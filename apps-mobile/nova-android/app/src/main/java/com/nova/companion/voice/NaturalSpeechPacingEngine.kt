package com.nova.companion.voice

/**
 * NaturalSpeechPacingEngine
 *
 * Optimizes text for natural TTS delivery:
 * - Language detection (English vs Tamil script)
 * - Long-response segmentation into natural spoken chunks
 * - Pause & pacing normalization
 */
object NaturalSpeechPacingEngine {

    enum class SpokenLanguage {
        ENGLISH,
        TAMIL,
        MIXED
    }

    private val TAMIL_RANGE = Regex("[\u0B80-\u0BFF]+")
    private val LATIN_RANGE = Regex("[A-Za-z]+")

    fun detectLanguage(text: String): SpokenLanguage {
        val hasTamil = TAMIL_RANGE.containsMatchIn(text)
        val hasLatin = LATIN_RANGE.containsMatchIn(text)
        return when {
            hasTamil && hasLatin -> SpokenLanguage.MIXED
            hasTamil -> SpokenLanguage.TAMIL
            else -> SpokenLanguage.ENGLISH
        }
    }

    /**
     * Segments long responses into natural sentence-sized chunks for responsive TTS & barge-in.
     */
    fun segmentForSpeech(text: String, maxChunkLength: Int = 180): List<String> {
        val clean = text.trim().replace(Regex("\\s+"), " ")
        if (clean.isBlank()) return emptyList()
        if (clean.length <= maxChunkLength) return listOf(clean)

        val sentences = clean.split(Regex("(?<=[.!?])\\s+"))
        val chunks = mutableListOf<String>()
        val current = StringBuilder()

        for (sentence in sentences) {
            if (current.isNotEmpty() && current.length + sentence.length + 1 > maxChunkLength) {
                chunks.add(current.toString().trim())
                current.clear()
            }
            if (current.isNotEmpty()) current.append(" ")
            current.append(sentence)
        }
        if (current.isNotEmpty()) {
            chunks.add(current.toString().trim())
        }
        return chunks
    }
}
