package com.elroi.lemurloop.ui.activity

import android.content.Context
import android.speech.SpeechRecognizer
import com.elroi.lemurloop.domain.dismissal.RecognizerErrorClassifier
import com.elroi.lemurloop.domain.dismissal.SpokenNumberParser
import com.elroi.lemurloop.domain.dismissal.VoiceChallengeInteractor
import com.elroi.lemurloop.domain.dismissal.VoiceRecognitionResult
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The spoken math loop shared by [WakeupCheckActivity] and [AlarmActivity]'s math dismissal. Both
 * surfaces call [runSpokenMathLoop], so the retry/fallback contract is locked here once. Uses the
 * real [VoiceChallengeInteractor] (real parser + classifier) and scripts the recognizer via the
 * [listen] callback; [Context.getString] is mocked since only the spoken strings pass through it.
 */
class VoiceChallengeUiTest {

    private fun interactor() =
        VoiceChallengeInteractor(SpokenNumberParser(), RecognizerErrorClassifier())

    private fun context(): Context = mockk {
        every { getString(any()) } returns "ok"
        every { getString(any(), *anyVararg()) } returns "reprompt"
    }

    private class Harness {
        val phases = mutableListOf<VoicePhase>()
        val spoken = mutableListOf<String>()
        var correctCount = 0
    }

    private suspend fun run(
        results: List<VoiceRecognitionResult?>,
        expected: Int = 12,
        h: Harness = Harness(),
    ): Harness {
        val queue = ArrayDeque(results)
        runSpokenMathLoop(
            context = context(),
            spokenQuestion = "7 plus 5",
            expectedAnswer = expected,
            initialPrompt = "say it",
            interactor = interactor(),
            speak = { h.spoken.add(it) },
            listen = { if (queue.isEmpty()) null else queue.removeFirst() },
            setPhase = { h.phases.add(it) },
            onCorrect = { h.correctCount++ },
        )
        return h
    }

    @Test
    fun `needsRingDucked_trueWhileSpeakingOrListening_falseOtherwise`() {
        // Ducking spans the whole speak+listen window so the prompt is audible and the ring is not
        // fed to the recognizer; it must release once the pad shows or the challenge finishes.
        assertTrue(VoicePhase.SPEAKING.needsRingDucked())
        assertTrue(VoicePhase.LISTENING.needsRingDucked())
        assertFalse(VoicePhase.TYPED.needsRingDucked())
        assertFalse(VoicePhase.DONE.needsRingDucked())
    }

    @Test
    fun `toSpokenWords_convertsOperatorsAndStripsParens`() {
        assertEquals("7 plus 5", "7 + 5".toSpokenWords())
        assertEquals("10 minus 3", "10 - 3".toSpokenWords())
        assertEquals("2 times 3", "(2 * 3)".toSpokenWords())
    }

    @Test
    fun `runSpokenMathLoop_correctOnFirstTry_confirmsAndEndsDone`() = runTest {
        val h = run(listOf(VoiceRecognitionResult.Heard(listOf("twelve"))))
        assertEquals(1, h.correctCount)
        assertEquals(VoicePhase.DONE, h.phases.last())
    }

    @Test
    fun `runSpokenMathLoop_wrongThenCorrect_stillClears`() = runTest {
        val h = run(
            listOf(
                VoiceRecognitionResult.Heard(listOf("eleven")),
                VoiceRecognitionResult.Heard(listOf("twelve")),
            )
        )
        assertEquals(1, h.correctCount)
        assertEquals(VoicePhase.DONE, h.phases.last())
    }

    @Test
    fun `runSpokenMathLoop_twoWrongAnswers_fallsBackToTypedPad`() = runTest {
        val h = run(
            listOf(
                VoiceRecognitionResult.Heard(listOf("eleven")),
                VoiceRecognitionResult.Heard(listOf("ten")),
            )
        )
        assertEquals(0, h.correctCount)
        assertEquals(VoicePhase.TYPED, h.phases.last())
    }

    @Test
    fun `runSpokenMathLoop_listenReturnsNull_fallsBackImmediately`() = runTest {
        val h = run(listOf(null))
        assertEquals(0, h.correctCount)
        assertEquals(VoicePhase.TYPED, h.phases.last())
        // A hang/unavailable drops to the pad without ever reaching a correct state.
        assertFalse(h.phases.contains(VoicePhase.DONE))
    }

    @Test
    fun `runSpokenMathLoop_hardRecognizerError_fallsBackWithoutSpendingTries`() = runTest {
        val h = run(listOf(VoiceRecognitionResult.Failed(SpeechRecognizer.ERROR_NETWORK)))
        assertEquals(0, h.correctCount)
        assertEquals(VoicePhase.TYPED, h.phases.last())
        assertTrue(h.phases.contains(VoicePhase.LISTENING))
    }
}
