package com.elroi.lemurloop.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * PR0: on-device briefing TTS must pass the alarm's aiPersona into ttsManager.speak.
 * One-arg speak(text) leaves personaId null and TextToSpeechManager falls back to
 * general AlarmDefaults — so a per-alarm persona (e.g. Quick COACH vs morning ZEN)
 * never reaches the on-device engine (cloud path already resolves persona).
 *
 * Service wiring cannot be exercised on the JVM; this source contract locks the
 * speak call sites.
 */
class AlarmServiceOnDeviceTtsPersonaTest {

    private val serviceSource = File(
        "src/main/java/com/elroi/lemurloop/service/AlarmService.kt"
    ).readText()

    @Test
    fun alarmService_doesNotCallOneArgSpeakForBriefingText() {
        // One-arg speak(...) is the bug; require every ttsManager.speak to pass persona.
        val oneArgSpeak = Regex("""ttsManager\.speak\(\s*[^\s,]+\s*\)""")
        assertFalse(
            "ttsManager.speak must pass personaId (second arg), not text alone",
            oneArgSpeak.containsMatchIn(serviceSource)
        )
    }

    @Test
    fun alarmService_speakSites_passResolvedPersona() {
        assertTrue(
            "Cloud fallback must await the prepared briefing persona through actual playback",
            serviceSource.contains("ttsManager.speakBriefingAndAwait(ready.script, ready.personaId)")
        )
        assertTrue(
            "ACTION_RESUME_TTS must pass persona into speak",
            serviceSource.contains("ttsManager.speak(text, resolveOnDeviceTtsPersona())")
        )
        assertTrue(
            "resolveOnDeviceTtsPersona must prefer alarm.aiPersona then defaults",
            serviceSource.contains("resolveOnDeviceTtsPersona") &&
                serviceSource.contains("currentBriefingPersona") &&
                serviceSource.contains("?.aiPersona") &&
                serviceSource.contains("alarmDefaultsFlow")
        )
    }
}
