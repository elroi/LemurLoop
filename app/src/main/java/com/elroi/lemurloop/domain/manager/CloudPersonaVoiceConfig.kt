package com.elroi.lemurloop.domain.manager

import java.security.MessageDigest
import java.util.Locale

data class CloudPersonaVoiceConfig(
    val voiceName: String,
    val speakingRate: Double,
    val pitch: Double?,
    val profileVersion: Int = 0,
    val languageCode: String = "en-US"
) {
    internal fun previewFileName(appLanguage: String, text: String): String {
        val input = listOf(profileVersion, voiceName, languageCode, appLanguage, speakingRate, pitch, text)
            .joinToString("\n")
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) } + ".mp3"
    }
}

private val englishCastVoices = mapOf(
    "COACH" to CloudPersonaVoiceConfig("en-US-Chirp3-HD-Orus", 1.05, pitch = null, profileVersion = 1),
    "COMEDIAN" to CloudPersonaVoiceConfig("en-US-Chirp3-HD-Aoede", 1.0, pitch = null, profileVersion = 1),
    "ZEN" to CloudPersonaVoiceConfig("en-US-Chirp3-HD-Iapetus", 0.92, pitch = null, profileVersion = 1),
    "HYPEMAN" to CloudPersonaVoiceConfig("en-US-Chirp3-HD-Fenrir", 1.12, pitch = null, profileVersion = 1)
)

internal fun isEnglishPersonaLanguage(languageTag: String): Boolean =
    Locale.forLanguageTag(languageTag.replace('_', '-')).language == Locale.ENGLISH.language

fun getCloudPersonaVoiceConfig(personaId: String, uiLanguage: String): CloudPersonaVoiceConfig {
    val persona = if (personaId == "SURPRISE") englishCastVoices.keys.random() else personaId
    if (isEnglishPersonaLanguage(uiLanguage)) {
        englishCastVoices[persona]?.let { return it }
    }
    return when (persona) {
        "COMEDIAN" -> CloudPersonaVoiceConfig("en-US-Wavenet-H", 1.15, pitch = 1.0)
        "ZEN" -> CloudPersonaVoiceConfig("en-US-Wavenet-F", 0.85, pitch = 0.0)
        "HYPEMAN" -> CloudPersonaVoiceConfig("en-US-Wavenet-D", 1.35, pitch = 2.0)
        "COACH" -> CloudPersonaVoiceConfig("en-US-Wavenet-D", 1.25, pitch = -2.0)
        else -> CloudPersonaVoiceConfig("en-US-Wavenet-D", 1.0, pitch = 0.0)
    }
}
