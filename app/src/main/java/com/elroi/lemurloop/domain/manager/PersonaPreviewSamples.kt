package com.elroi.lemurloop.domain.manager

/**
 * Short sample phrases for each persona, used for both on-device and Cloud TTS previews.
 * These are intentionally brief so users can quickly compare voices without hearing
 * a full briefing.
 */
object PersonaPreviewSamples {

    fun getPreviewText(personaId: String, uiLanguage: String): String {
        if (isEnglishPersonaLanguage(uiLanguage)) {
            return when (personaId) {
                "COACH" -> "Morning. Feet on the floor. Sunny, eighteen degrees. Weather has done its part. Take the first step."
                "COMEDIAN" -> "Morning. Sunny and heading for eighteen degrees, which feels unnecessarily competent. First event at nine thirty. You have time."
                "ZEN" -> "Good morning. Your first event is at nine thirty. Before the calendar starts making suggestions, begin with one small movement."
                "HYPEMAN" -> "You’re up! Two events today, with open space again at eleven. That’s a two-round morning with recovery time. Pick your first move!"
                "SURPRISE" -> "Good morning. Today has plenty of surprises."
                else -> "Good morning. This is how your LemurLoop briefing will sound."
            }
        }
        return when (personaId) {
            "COMEDIAN" -> "Oh, you're awake. Impressive."
            "ZEN" -> "Breathe in, breathe out. The day awaits."
            "HYPEMAN" -> "Let's go! You absolutely got this."
            // SURPRISE is a mode, not a fixed persona. Reuse the coach-style tone.
            "SURPRISE" -> "Good morning. Today has plenty of surprises."
            else -> "Rise and shine. No excuses, just results."
        }
    }
}

