package com.elroi.lemurloop.domain.dismissal

import javax.inject.Inject

/** Immutable progress of a spoken wake-up challenge (how many spoken attempts were used). */
data class VoiceChallengeState(val spokenAttemptsUsed: Int = 0)

/** What the challenge UI should do after a spoken turn or a recognizer error. */
sealed interface VoiceChallengeOutcome {
    /** The spoken answer matched the math problem; clear the wakeup check. */
    object Correct : VoiceChallengeOutcome

    /** Speak the re-prompt and listen again; [attemptsRemaining] spoken tries are still left. */
    data class Retry(val attemptsRemaining: Int) : VoiceChallengeOutcome

    /** Stop listening and reveal the typed number pad so the user is never stuck. */
    data class Fallback(val reason: FallbackReason) : VoiceChallengeOutcome
}

enum class FallbackReason {
    /** The spoken-attempt budget is spent (wrong answers and/or retryable errors). */
    ATTEMPTS_EXHAUSTED,

    /** Speaking cannot succeed now (permission, no recognizer/model, network/server, fatal). */
    RECOGNIZER_UNAVAILABLE,
}

/**
 * Pure decision logic for the Stage 1 spoken wake-up challenge (see
 * docs/voice-challenge-plan.md): fold a recognizer result — or a recognizer error — plus the
 * number of spoken attempts already used into the next [VoiceChallengeState] and the
 * [VoiceChallengeOutcome] the UI should act on.
 *
 * Kept Android-free and side-effect-free so the retry-vs-fallback behaviour is unit-tested
 * rather than discovered on-device. The caller owns threading, speaking and listening.
 */
class VoiceChallengeInteractor @Inject constructor(
    private val parser: SpokenNumberParser,
    private val errorClassifier: RecognizerErrorClassifier,
) {

    /**
     * Fold a recognizer success into the next state + outcome.
     *
     * [candidates] are the recognizer's n-best hypotheses (best first); a match on *any* of them
     * clears the check, since the most confident hypothesis is not always the spoken number.
     * An unparseable or empty result is treated as a miss and consumes one spoken attempt.
     */
    fun onSpokenResult(
        state: VoiceChallengeState,
        candidates: List<String>,
        expectedAnswer: Int,
        maxSpokenAttempts: Int = DEFAULT_MAX_ATTEMPTS,
    ): Pair<VoiceChallengeState, VoiceChallengeOutcome> {
        val matched = candidates.any { parser.parse(it) == expectedAnswer }
        return if (matched) {
            state to VoiceChallengeOutcome.Correct
        } else {
            consumeAttempt(state, maxSpokenAttempts)
        }
    }

    /**
     * Fold a [SpeechRecognizer][android.speech.SpeechRecognizer] error into the next state +
     * outcome. Retryable errors (no-match, speech timeout, recognizer busy, audio) spend one
     * attempt; everything else falls back immediately without burning the budget.
     */
    fun onRecognizerError(
        state: VoiceChallengeState,
        errorCode: Int,
        maxSpokenAttempts: Int = DEFAULT_MAX_ATTEMPTS,
    ): Pair<VoiceChallengeState, VoiceChallengeOutcome> =
        when (errorClassifier.classify(errorCode)) {
            RecognizerRecovery.FALLBACK ->
                state to VoiceChallengeOutcome.Fallback(FallbackReason.RECOGNIZER_UNAVAILABLE)
            RecognizerRecovery.RETRY ->
                consumeAttempt(state, maxSpokenAttempts)
        }

    private fun consumeAttempt(
        state: VoiceChallengeState,
        maxSpokenAttempts: Int,
    ): Pair<VoiceChallengeState, VoiceChallengeOutcome> {
        val used = state.spokenAttemptsUsed + 1
        val next = state.copy(spokenAttemptsUsed = used)
        return if (used >= maxSpokenAttempts) {
            next to VoiceChallengeOutcome.Fallback(FallbackReason.ATTEMPTS_EXHAUSTED)
        } else {
            next to VoiceChallengeOutcome.Retry(attemptsRemaining = maxSpokenAttempts - used)
        }
    }

    companion object {
        /** R2 decision: 2 spoken attempts, then the number pad. */
        const val DEFAULT_MAX_ATTEMPTS = 2
    }
}
