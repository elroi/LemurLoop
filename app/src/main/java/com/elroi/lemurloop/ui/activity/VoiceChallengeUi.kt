package com.elroi.lemurloop.ui.activity

import android.content.Context
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.dismissal.VoiceChallengeInteractor
import com.elroi.lemurloop.domain.dismissal.VoiceChallengeOutcome
import com.elroi.lemurloop.domain.dismissal.VoiceChallengeState
import com.elroi.lemurloop.domain.dismissal.VoiceRecognitionResult
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

/** Status shown while the voice challenge runs. Shared by the alarm and the wake-up check. */
enum class VoicePhase { SPEAKING, LISTENING, TYPED, DONE }

/**
 * Whether the alarm ringtone should be ducked (muted) for this phase. True while the app is speaking
 * the question or listening for the answer, so the prompt is audible and the ringtone is not fed into
 * the recognizer; false once it has dropped to the typed pad or finished.
 */
fun VoicePhase.needsRingDucked(): Boolean =
    this == VoicePhase.SPEAKING || this == VoicePhase.LISTENING

/** Turn a generated math question like "7 + 5" into speakable words ("7 plus 5"). */
fun String.toSpokenWords(): String =
    replace("+", " plus ")
        .replace("-", " minus ")
        .replace("*", " times ")
        .replace("(", "")
        .replace(")", "")
        .replace(Regex("\\s+"), " ")
        .trim()

/**
 * Runs the spoken loop for a single math question: speak the prompt, listen, parse, compare, up to
 * the [interactor]'s attempt budget. Drives [setPhase] for the UI and, on a correct spoken answer,
 * speaks the confirmation and invokes [onCorrect]. Returns when the loop ends — phase is [VoicePhase.DONE]
 * on success, or [VoicePhase.TYPED] when it falls back to the number pad (budget exhausted, a hard
 * recognizer error, or a hang). The caller owns the per-listen timeout (via [listen] returning null).
 *
 * This is the one implementation used by both [WakeupCheckActivity] and the alarm's math dismissal,
 * so the retry/fallback behaviour can never drift between the two surfaces.
 */
suspend fun runSpokenMathLoop(
    context: Context,
    spokenQuestion: String,
    expectedAnswer: Int,
    initialPrompt: String,
    interactor: VoiceChallengeInteractor,
    speak: suspend (String) -> Unit,
    listen: suspend () -> VoiceRecognitionResult?,
    setPhase: (VoicePhase) -> Unit,
    onCorrect: suspend () -> Unit,
) {
    var state = VoiceChallengeState()
    var prompt = initialPrompt
    while (currentCoroutineContext().isActive) {
        setPhase(VoicePhase.SPEAKING)
        speak(prompt)
        setPhase(VoicePhase.LISTENING)
        val result = listen()
        if (result == null) {
            // Unavailable or hung past the timeout -> drop to the number pad immediately.
            setPhase(VoicePhase.TYPED)
            return
        }
        val (next, outcome) = when (result) {
            is VoiceRecognitionResult.Heard ->
                interactor.onSpokenResult(state, result.candidates, expectedAnswer)
            is VoiceRecognitionResult.Failed ->
                interactor.onRecognizerError(state, result.errorCode)
        }
        state = next
        when (outcome) {
            is VoiceChallengeOutcome.Correct -> {
                setPhase(VoicePhase.DONE)
                speak(context.getString(R.string.voice_challenge_correct_spoken))
                onCorrect()
                return
            }
            is VoiceChallengeOutcome.Retry ->
                prompt = context.getString(R.string.voice_challenge_reprompt, spokenQuestion)
            is VoiceChallengeOutcome.Fallback -> {
                // Both ATTEMPTS_EXHAUSTED and RECOGNIZER_UNAVAILABLE land on the pad.
                setPhase(VoicePhase.TYPED)
                return
            }
        }
    }
}
