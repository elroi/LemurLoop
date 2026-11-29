package com.elroi.lemurloop.domain.manager

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Locks the utterance-routing rule behind the self-dismiss fix: only the briefing utterance may
 * drive the briefing state machine (onSpeechCompleted -> AlarmService -> dismiss). A voice-challenge
 * utterance completing must NOT, or speaking the math question dismisses the firing alarm (the bug
 * reproduced on-device: TTS onDone for a voice_challenge_* utterance tripped the briefing-complete
 * path and destroyed AlarmActivity mid-listen).
 */
class TextToSpeechManagerUtteranceTest {

    @Test
    fun `notifiesBriefingComplete_briefingUtterance_returnsTrue`() {
        assertTrue(
            TextToSpeechManager.notifiesBriefingComplete(
                TextToSpeechManager.BRIEFING_UTTERANCE_ID
            )
        )
    }

    @Test
    fun `notifiesBriefingComplete_voiceChallengeUtterance_returnsFalse`() {
        val voiceId = "${TextToSpeechManager.VOICE_CHALLENGE_UTTERANCE_PREFIX}123e4567-e89b-12d3-a456-426614174000"
        assertFalse(TextToSpeechManager.notifiesBriefingComplete(voiceId))
    }

    @Test
    fun `notifiesBriefingComplete_null_returnsFalse`() {
        assertFalse(TextToSpeechManager.notifiesBriefingComplete(null))
    }

    @Test
    fun `notifiesBriefingComplete_unknownId_returnsFalse`() {
        assertFalse(TextToSpeechManager.notifiesBriefingComplete("some_other_utterance"))
    }
}
