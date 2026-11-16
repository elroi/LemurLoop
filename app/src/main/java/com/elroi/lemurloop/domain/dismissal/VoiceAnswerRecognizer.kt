package com.elroi.lemurloop.domain.dismissal

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Outcome of a single spoken-answer capture. */
sealed interface VoiceRecognitionResult {
    /** The recognizer returned n-best hypotheses (best first); may be empty. */
    data class Heard(val candidates: List<String>) : VoiceRecognitionResult

    /** The recognizer failed; [errorCode] is a [SpeechRecognizer] ERROR_* code. */
    data class Failed(val errorCode: Int) : VoiceRecognitionResult
}

/**
 * Thin wrapper around Android's [SpeechRecognizer] for the Stage 1 voice challenge (see
 * docs/voice-challenge-plan.md), mirroring the sensor wrappers [ShakeDetector] / [SmileDetector].
 *
 * Contract:
 * - **Main thread only.** [SpeechRecognizer] must be created and driven on the main looper;
 *   call [listenOnce] from a Main-dispatcher coroutine (an Activity `lifecycleScope` default).
 * - **English pinned.** Pinned to `en-US`; Stage 1 voice is English-only by design.
 * - **Prefers on-device, accepts server (R2 "pilot, whatever works").** Sets
 *   [RecognizerIntent.EXTRA_PREFER_OFFLINE] so the system uses an on-device model when one is
 *   present and falls back to server recognition otherwise. (Privacy caveat: server recognition
 *   sends wake-up audio to Google — recorded as an open item to revisit before public release.)
 * - **Cancellable / destroyable.** Cancelling the awaiting coroutine cancels the in-flight
 *   recognition; [destroy] releases the recognizer. Both must ultimately run on the main thread,
 *   so cleanup is posted to the main looper when the caller is elsewhere.
 * - **Typed result.** Returns [VoiceRecognitionResult.Heard] or [VoiceRecognitionResult.Failed];
 *   [VoiceChallengeInteractor] + [RecognizerErrorClassifier] decide retry vs. number-pad fallback.
 *   If recognition is unavailable on the device, reports [SpeechRecognizer.ERROR_CLIENT] (a
 *   fallback-class error) rather than throwing, so the caller degrades to the number pad.
 */
class VoiceAnswerRecognizer(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    /**
     * Capture one spoken answer. Suspends until the recognizer returns a result or an error.
     * The caller is responsible for an overall timeout (so the number pad can appear if init or
     * listening hangs), e.g. `withTimeoutOrNull(ms) { listenOnce() }`.
     */
    suspend fun listenOnce(): VoiceRecognitionResult = suspendCancellableCoroutine { cont ->
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Log.w(TAG, "SpeechRecognizer not available on this device")
            cont.resume(VoiceRecognitionResult.Failed(SpeechRecognizer.ERROR_CLIENT))
            return@suspendCancellableCoroutine
        }

        val sr = try {
            createRecognizer()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create SpeechRecognizer: ${e.message}")
            cont.resume(VoiceRecognitionResult.Failed(SpeechRecognizer.ERROR_CLIENT))
            return@suspendCancellableCoroutine
        }
        recognizer = sr

        sr.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val candidates =
                    results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                if (cont.isActive) cont.resume(VoiceRecognitionResult.Heard(candidates))
            }

            override fun onError(error: Int) {
                Log.d(TAG, "Recognizer error: $error")
                if (cont.isActive) cont.resume(VoiceRecognitionResult.Failed(error))
            }

            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        cont.invokeOnCancellation { cancelOnMain() }

        try {
            sr.startListening(buildRecognizerIntent())
        } catch (e: Exception) {
            Log.e(TAG, "startListening failed: ${e.message}")
            if (cont.isActive) cont.resume(VoiceRecognitionResult.Failed(SpeechRecognizer.ERROR_CLIENT))
        }
    }

    private fun createRecognizer(): SpeechRecognizer =
        SpeechRecognizer.createSpeechRecognizer(context)

    private fun buildRecognizerIntent(): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, EN_US)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, EN_US)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, EN_US)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, MAX_RESULTS)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            // Prefer an on-device model when present; accept server recognition otherwise.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            }
        }

    /** Cancel any in-flight recognition without destroying the recognizer. Safe off the main thread. */
    private fun cancelOnMain() = runOnMain {
        try {
            recognizer?.cancel()
        } catch (e: Exception) {
            Log.w(TAG, "cancel() failed: ${e.message}")
        }
    }

    /** Release the recognizer. Call from the owning Activity's onDestroy. Safe off the main thread. */
    fun destroy() = runOnMain {
        try {
            recognizer?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "destroy() failed: ${e.message}")
        } finally {
            recognizer = null
        }
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block() else mainHandler.post(block)
    }

    companion object {
        private const val TAG = "VoiceAnswerRecognizer"
        private const val EN_US = "en-US"
        private const val MAX_RESULTS = 5
    }
}
