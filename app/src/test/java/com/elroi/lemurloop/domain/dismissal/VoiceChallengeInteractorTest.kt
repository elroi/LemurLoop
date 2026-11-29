package com.elroi.lemurloop.domain.dismissal

import android.speech.SpeechRecognizer
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pure decision logic for the spoken wake-up challenge: given a recognizer result (or a
 * recognizer error) and how many spoken attempts have been used, decide whether the check
 * clears, the user may speak again, or the typed number pad must appear.
 *
 * Uses the real [SpokenNumberParser] and [RecognizerErrorClassifier] (both pure and already
 * unit-tested) rather than mocks, so the test exercises the same parsing/classification the
 * app does. SpeechRecognizer.ERROR_* are compile-time constants and get inlined, so no Android
 * runtime is required here.
 */
class VoiceChallengeInteractorTest {

    private val interactor = VoiceChallengeInteractor(SpokenNumberParser(), RecognizerErrorClassifier())
    private val start = VoiceChallengeState()

    @Test
    fun `onSpokenResult_matchingWord_clearsTheCheck`() {
        val (_, outcome) = interactor.onSpokenResult(start, listOf("twelve"), expectedAnswer = 12)
        assertEquals(VoiceChallengeOutcome.Correct, outcome)
    }

    @Test
    fun `onSpokenResult_matchingDigits_clearsTheCheck`() {
        val (_, outcome) = interactor.onSpokenResult(start, listOf("12"), expectedAnswer = 12)
        assertEquals(VoiceChallengeOutcome.Correct, outcome)
    }

    @Test
    fun `onSpokenResult_correctHypothesisNotFirst_stillClears`() {
        // Recognizer n-best: the right answer is the second hypothesis.
        val (_, outcome) = interactor.onSpokenResult(start, listOf("twenty", "twelve"), expectedAnswer = 12)
        assertEquals(VoiceChallengeOutcome.Correct, outcome)
    }

    @Test
    fun `onSpokenResult_firstWrongAnswer_asksToRetryWithinBudget`() {
        val (state, outcome) = interactor.onSpokenResult(start, listOf("eleven"), expectedAnswer = 12)
        assertEquals(VoiceChallengeOutcome.Retry(attemptsRemaining = 1), outcome)
        assertEquals(1, state.spokenAttemptsUsed)
    }

    @Test
    fun `onSpokenResult_secondWrongAnswer_fallsBackToNumberPad`() {
        val (afterFirst, _) = interactor.onSpokenResult(start, listOf("eleven"), expectedAnswer = 12)
        val (state, outcome) = interactor.onSpokenResult(afterFirst, listOf("ten"), expectedAnswer = 12)
        assertEquals(VoiceChallengeOutcome.Fallback(FallbackReason.ATTEMPTS_EXHAUSTED), outcome)
        assertEquals(2, state.spokenAttemptsUsed)
    }

    @Test
    fun `onSpokenResult_unparseableJunk_consumesAnAttempt`() {
        val (state, outcome) = interactor.onSpokenResult(start, listOf("banana"), expectedAnswer = 12)
        assertEquals(VoiceChallengeOutcome.Retry(attemptsRemaining = 1), outcome)
        assertEquals(1, state.spokenAttemptsUsed)
    }

    @Test
    fun `onSpokenResult_emptyCandidates_consumesAnAttempt`() {
        val (state, outcome) = interactor.onSpokenResult(start, emptyList(), expectedAnswer = 12)
        assertEquals(VoiceChallengeOutcome.Retry(attemptsRemaining = 1), outcome)
        assertEquals(1, state.spokenAttemptsUsed)
    }

    @Test
    fun `onRecognizerError_noMatch_isRetryableAndConsumesAttempt`() {
        val (state, outcome) = interactor.onRecognizerError(start, SpeechRecognizer.ERROR_NO_MATCH)
        assertEquals(VoiceChallengeOutcome.Retry(attemptsRemaining = 1), outcome)
        assertEquals(1, state.spokenAttemptsUsed)
    }

    @Test
    fun `onRecognizerError_speechTimeoutTwice_fallsBackWhenBudgetSpent`() {
        val (afterFirst, _) = interactor.onRecognizerError(start, SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
        val (_, outcome) = interactor.onRecognizerError(afterFirst, SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
        assertEquals(VoiceChallengeOutcome.Fallback(FallbackReason.ATTEMPTS_EXHAUSTED), outcome)
    }

    @Test
    fun `onRecognizerError_permissionDenied_fallsBackImmediatelyWithoutSpendingBudget`() {
        val (state, outcome) =
            interactor.onRecognizerError(start, SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)
        assertEquals(VoiceChallengeOutcome.Fallback(FallbackReason.RECOGNIZER_UNAVAILABLE), outcome)
        // A hard failure must not burn a retry; the budget is untouched.
        assertEquals(0, state.spokenAttemptsUsed)
    }

    @Test
    fun `onRecognizerError_networkError_fallsBackImmediately`() {
        val (_, outcome) = interactor.onRecognizerError(start, SpeechRecognizer.ERROR_NETWORK)
        assertEquals(VoiceChallengeOutcome.Fallback(FallbackReason.RECOGNIZER_UNAVAILABLE), outcome)
    }

    @Test
    fun `customAttemptBudget_ofOne_fallsBackAfterASingleMiss`() {
        val (_, outcome) = interactor.onSpokenResult(start, listOf("nine"), expectedAnswer = 12, maxSpokenAttempts = 1)
        assertEquals(VoiceChallengeOutcome.Fallback(FallbackReason.ATTEMPTS_EXHAUSTED), outcome)
    }
}
