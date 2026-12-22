package com.elroi.lemurloop.domain.generator

import com.elroi.lemurloop.domain.manager.AlarmDefaults
import java.security.MessageDigest
import java.time.LocalDate
import java.util.Locale

internal data class BriefingRequest(
    val alarmId: String?,
    val persona: String,
    val settings: AlarmDefaults,
    val locale: Locale,
    val date: LocalDate,
    val location: String,
    val autoLocation: Boolean,
    val celsius: Boolean,
    val cloudEnabled: Boolean,
    val calendarReadable: Boolean,
    val requestedPersona: String = persona
) {
    val english: Boolean get() = locale.language == Locale.ENGLISH.language
    val personaInstruction: String = when (persona) {
        "COMEDIAN" -> settings.promptComedian
        "ZEN" -> settings.promptZen
        "HYPEMAN" -> settings.promptHypeman
        else -> settings.promptCoach
    }

    // English copy cannot reuse a script for a different character, alarm, or set of briefing inputs.
    val cacheKey: String? = if (!english) null else {
        val cachePersona = if (requestedPersona == "SURPRISE") requestedPersona else persona
        val cachePersonaInstruction = if (requestedPersona == "SURPRISE") {
            listOf(
                settings.promptCoach,
                settings.promptComedian,
                settings.promptZen,
                settings.promptHypeman
            ).joinToString("\n")
        } else {
            personaInstruction
        }
        val parts = listOf(
            "english-briefing-v3", alarmId, cachePersona, locale.toLanguageTag(), date,
            location, autoLocation, celsius, cloudEnabled, calendarReadable, settings.briefingUserName,
            settings.briefingIncludeWeather, settings.briefingIncludeCalendar, settings.briefingIncludeFact,
            cachePersonaInstruction
        ).joinToString("") { value ->
            val text = value?.toString()
            if (text == null) "-1:" else "${text.length}:$text"
        }
        MessageDigest.getInstance("SHA-256").digest(parts.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}
