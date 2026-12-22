package com.elroi.lemurloop.domain.manager

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CloudPersonaVoiceConfigTest {

    @Test
    fun getCloudPersonaVoiceConfig_english_usesApprovedDistinctSpeakersAtAuditionPaces() {
        val approved = mapOf(
            "COACH" to ("Orus" to 1.05),
            "COMEDIAN" to ("Aoede" to 1.0),
            "ZEN" to ("Iapetus" to 0.92),
            "HYPEMAN" to ("Fenrir" to 1.12)
        )
        for ((id, voice) in approved) {
            val config = getCloudPersonaVoiceConfig(personaId = id, uiLanguage = "en")
            assertEquals("en-US-Chirp3-HD-${voice.first}", config.voiceName)
            assertEquals(voice.second, config.speakingRate, 0.0)
            assertNull(config.pitch)
        }
    }

    @Test
    fun getCloudPersonaVoiceConfig_hebrewLocales_keepPreviousProfile() {
        for (locale in listOf("he", "iw", "he-IL")) {
            val config = getCloudPersonaVoiceConfig(personaId = "COACH", uiLanguage = locale)
            assertEquals("en-US-Wavenet-D", config.voiceName)
            assertEquals(1.25, config.speakingRate, 0.0)
            assertEquals(-2.0, config.pitch ?: Double.NaN, 0.0)
        }
    }

    @Test
    fun `unknown persona falls back to neutral english voice`() {
        val config = getCloudPersonaVoiceConfig(personaId = "UNKNOWN", uiLanguage = "en")

        assertEquals("en-US-Wavenet-D", config.voiceName)
        assertEquals(1.0, config.speakingRate, 0.01)
        assertEquals(0.0, config.pitch ?: Double.NaN, 0.0)
    }

    @Test
    fun getCloudPersonaVoiceConfig_surpriseRequiresEarlierResolution() {
        val config = getCloudPersonaVoiceConfig(personaId = "SURPRISE", uiLanguage = "en")

        assertEquals("en-US-Wavenet-D", config.voiceName)
        assertEquals(1.0, config.speakingRate, 0.01)
    }

    @Test
    fun previewFileName_changedSynthesisInputs_useNewCacheEntry() {
        val voice = getCloudPersonaVoiceConfig("COACH", "en-US")
        val text = PersonaPreviewSamples.getPreviewText("COACH", "en-US")
        val key = voice.previewFileName("en-US", text)
        assertEquals(key, voice.previewFileName("en-US", text))
        assertNotEquals(key, voice.copy(profileVersion = 2).previewFileName("en-US", text))
        assertNotEquals(key, voice.copy(voiceName = "different").previewFileName("en-US", text))
        assertNotEquals(key, voice.copy(speakingRate = 1.0).previewFileName("en-US", text))
        assertNotEquals(key, voice.copy(pitch = 1.0).previewFileName("en-US", text))
        assertNotEquals(key, voice.copy(languageCode = "en-GB").previewFileName("en-US", text))
        assertNotEquals(key, voice.previewFileName("he", text))
        assertNotEquals(key, voice.previewFileName("en-US", "Different preview"))
    }

    @Test
    fun getPreviewText_hebrewSetting_preservesLegacySample() {
        assertEquals("Rise and shine. No excuses, just results.", PersonaPreviewSamples.getPreviewText("COACH", "he"))
        assertNotEquals(
            PersonaPreviewSamples.getPreviewText("COACH", "en"),
            PersonaPreviewSamples.getPreviewText("COACH", "he")
        )
    }
}

