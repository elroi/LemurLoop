package com.elroi.lemurloop.util

/**
 * Utility for processing briefing text for display and speech.
 */
object BriefingUtils {

    /**
     * Filters the briefing text for Text-to-Speech by removing visual-only headers.
     *
     * Specifically, it removes:
     * 1. Lines starting with # or * (Markdown headers/lists)
     * 2. The persona title line (e.g., "🤡 The Sarcastic Friend" plus any source emoji ✅/✈/☁️)
     * 3. The "[draft]" tag (kept for backward compatibility with older cached scripts)
     */
    fun filterBriefingForTts(text: String?): String {
        if (text.isNullOrBlank()) return ""

        val personaTitles = listOf(
            "The Sarcastic Friend",
            "The Zen Master",
            "The Hype-Man",
            "Surprise Me",
            "The Drill Sergeant",
            "No-Nonsense Coach",
            "Dry Best Friend",
            "Calm Oddball",
            "Excited Teammate"
        )

        val lines = text.lines()
        val firstContent = lines.indexOfFirst { line ->
            val trimmed = line.trim()
            trimmed.isNotEmpty() && !trimmed.startsWith("#") && !trimmed.startsWith("*") &&
                !trimmed.equals("[draft]", ignoreCase = true)
        }
        return lines
            .filterIndexed { index, line ->
                val trimmedLine = line.trim()
                
                // 1. Skip Markdown headers/bullets
                if (trimmedLine.startsWith("#") || trimmedLine.startsWith("*")) return@filterIndexed false
                
                // 2. Skip persona titles (with or without emoji)
                val header = trimmedLine.trim { !it.isLetterOrDigit() }
                val isTitleLine = index == firstContent && personaTitles.any { title ->
                    header.equals(title, ignoreCase = true)
                }
                
                // 3. Skip lines that are just "[draft]"
                val isDraftOnly = trimmedLine.equals("[draft]", ignoreCase = true)
                
                !isTitleLine && !isDraftOnly
            }
            .joinToString("\n")
            .trim()
    }
}
