package com.elroi.lemurloop.domain.manager

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

interface TtsEngine {
    val onSpeechCompleted: SharedFlow<Unit>
    fun initializeIfNeeded()
    suspend fun speak(text: String, personaId: String? = null)

    /** Returns true only when the full briefing utterance reaches onDone. */
    suspend fun speakBriefingAndAwait(text: String, personaId: String? = null): Boolean

    /**
     * Speak [text] and suspend until the engine actually finishes speaking it
     * (UtteranceProgressListener.onDone for this specific utterance, or onError), plus a short
     * acoustic-settling gap. Unlike [speak] — which returns as soon as speaking is *queued* — this
     * lets a caller start listening only after the app has stopped talking, so the microphone does
     * not pick up the app's own voice (voice challenge, see docs/voice-challenge-plan.md).
     * Returns promptly (without awaiting) if the utterance could not be queued, so a caller never
     * hangs on a broken engine.
     */
    suspend fun speakAndAwait(
        text: String,
        personaId: String? = null,
        settlingGapMs: Long = 350L,
    )

    fun stop()
    fun shutdown()
}

@Singleton
class TextToSpeechManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsManager: SettingsManager
) : TextToSpeech.OnInitListener, TtsEngine {

    private var tts: TextToSpeech? = null
    private var availableVoices: Set<android.speech.tts.Voice>? = null
    
    // Use an atomic state/flow to wait for initialization
    private val isInitialized = MutableStateFlow(false)
    
    private val _onSpeechCompleted = MutableSharedFlow<Unit>()
    override val onSpeechCompleted: SharedFlow<Unit> = _onSpeechCompleted.asSharedFlow()

    /** Per-utterance completion signals for [speakAndAwait], keyed by utterance id. */
    private val pendingUtterances =
        java.util.concurrent.ConcurrentHashMap<String, kotlinx.coroutines.CompletableDeferred<Unit>>()
    private val pendingBriefingUtterances =
        java.util.concurrent.ConcurrentHashMap<String, kotlinx.coroutines.CompletableDeferred<Boolean>>()

    init {
        initializeIfNeeded()
    }

    override fun initializeIfNeeded() {
        if (tts == null) {
            Log.d("TTS_DEBUG", "Initializing new TTS instance")
            isInitialized.value = false
            tts = TextToSpeech(context, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            Log.d("TTS_DEBUG", "TextToSpeech.SUCCESS. Setting language...")
            val result = tts?.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS_DEBUG", "The Language specified is not supported! result=$result")
            } else {
                Log.d("TTS_DEBUG", "TTS Language set successfully. isInitialized = true")
                try {
                    availableVoices = tts?.voices
                    Log.d("TTS_DEBUG", "Loaded ${availableVoices?.size ?: 0} TTS voices")
                } catch (e: Exception) {
                    Log.w("TTS_DEBUG", "Failed to read available voices: ${e.message}")
                }
                
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        Log.d("TTS_DEBUG", "TTS started speaking")
                    }

                    override fun onDone(utteranceId: String?) {
                        Log.d("TTS_DEBUG", "TTS finished speaking")
                        utteranceId?.let { pendingUtterances.remove(it)?.complete(Unit) }
                        utteranceId?.let { pendingBriefingUtterances.remove(it)?.complete(true) }
                        // Only the briefing utterance drives the briefing state machine. A voice-challenge
                        // utterance completes its own deferred above; emitting here would make AlarmService
                        // treat the spoken math question as a finished briefing and dismiss the alarm.
                        if (notifiesBriefingComplete(utteranceId)) {
                            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default).launch {
                                _onSpeechCompleted.emit(Unit)
                            }
                        }
                    }

                    override fun onError(utteranceId: String?) {
                        Log.e("TTS_DEBUG", "TTS encountered an error")
                        // Complete the awaiting caller so speakAndAwait never hangs on an error.
                        utteranceId?.let { pendingUtterances.remove(it)?.complete(Unit) }
                        utteranceId?.let { pendingBriefingUtterances.remove(it)?.complete(false) }
                        // Same guard as onDone: don't let a voice-challenge utterance's error trip the
                        // briefing-complete path. The briefing still fires completion on its own error.
                        if (notifiesBriefingComplete(utteranceId)) {
                            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default).launch {
                                _onSpeechCompleted.emit(Unit)
                            }
                        }
                    }
                })
                
                isInitialized.value = true
            }
        } else {
            Log.e("TTS_DEBUG", "Initialization Failed! status=$status")
        }
    }

    override suspend fun speak(text: String, personaId: String?) {
        initializeIfNeeded()
        Log.d("TTS_DEBUG", "speak() requested")
        Log.d("TTS_DEBUG", "Waiting for isInitialized to be true... currently=${isInitialized.value}")
        // Wait until TTS engine signals it's ready
        isInitialized.first { it }
        Log.d("TTS_DEBUG", "isInitialized is true! Calling tts?.speak()")

        applyPersonaVoiceConfig(personaId)
        // Briefing plays on the media stream (its historical route, boosted in handleDismiss).
        setTtsStream(android.media.AudioAttributes.USAGE_MEDIA)

        // Strip emojis using regex so the TTS doesn't read them out loud
        // This covers most standard emoji blocks
        val cleanText = text.replace(Regex("""[\x{1F600}-\x{1F64F}\x{1F300}-\x{1F5FF}\x{1F680}-\x{1F6FF}\x{1F700}-\x{1F77F}\x{1F780}-\x{1F7FF}\x{1F800}-\x{1F8FF}\x{1F900}-\x{1F9FF}\x{1FA00}-\x{1FA6F}\x{1FA70}-\x{1FAFF}\x{2600}-\x{26FF}\x{2700}-\x{27BF}\x{2300}-\x{23FF}]"""), "")

        // Pass the briefing utteranceId so the progress listener drives the briefing state machine.
        val params = android.os.Bundle()
        params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, BRIEFING_UTTERANCE_ID)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, BRIEFING_UTTERANCE_ID)
        } else {
            val hashmap = java.util.HashMap<String, String>()
            hashmap[TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID] = BRIEFING_UTTERANCE_ID
            @Suppress("DEPRECATION")
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, hashmap)
        }
    }

    override suspend fun speakBriefingAndAwait(text: String, personaId: String?): Boolean {
        initializeIfNeeded()
        val ready = kotlinx.coroutines.withTimeoutOrNull(TTS_INIT_TIMEOUT_MS) {
            isInitialized.first { it }
            true
        } ?: false
        if (!ready) return false

        applyPersonaVoiceConfig(personaId)
        setTtsStream(android.media.AudioAttributes.USAGE_MEDIA)
        val cleanText = text.replace(Regex("""[\x{1F600}-\x{1F64F}\x{1F300}-\x{1F5FF}\x{1F680}-\x{1F6FF}\x{1F700}-\x{1F77F}\x{1F780}-\x{1F7FF}\x{1F800}-\x{1F8FF}\x{1F900}-\x{1F9FF}\x{1FA00}-\x{1FA6F}\x{1FA70}-\x{1FAFF}\x{2600}-\x{26FF}\x{2700}-\x{27BF}\x{2300}-\x{23FF}]"""), "")
        val utteranceId = "$BRIEFING_AWAIT_UTTERANCE_PREFIX${java.util.UUID.randomUUID()}"
        val completion = kotlinx.coroutines.CompletableDeferred<Boolean>()
        pendingBriefingUtterances[utteranceId] = completion
        val params = android.os.Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        }
        val queued = tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (queued == null || queued == TextToSpeech.ERROR) {
            pendingBriefingUtterances.remove(utteranceId)
            return false
        }

        val completed = kotlinx.coroutines.withTimeoutOrNull(FULL_BRIEFING_TIMEOUT_MS) {
            completion.await()
        } ?: false
        pendingBriefingUtterances.remove(utteranceId)
        return completed
    }

    override suspend fun speakAndAwait(text: String, personaId: String?, settlingGapMs: Long) {
        initializeIfNeeded()
        isInitialized.first { it }
        applyPersonaVoiceConfig(personaId)
        // Voice-challenge prompt plays on the ALARM stream so it is audible over a firing alarm
        // (media volume is often 0). The ring is ducked separately while this speaks.
        setTtsStream(android.media.AudioAttributes.USAGE_ALARM)

        val cleanText = text.replace(Regex("""[\x{1F600}-\x{1F64F}\x{1F300}-\x{1F5FF}\x{1F680}-\x{1F6FF}\x{1F700}-\x{1F77F}\x{1F780}-\x{1F7FF}\x{1F800}-\x{1F8FF}\x{1F900}-\x{1F9FF}\x{1FA00}-\x{1FA6F}\x{1FA70}-\x{1FAFF}\x{2600}-\x{26FF}\x{2700}-\x{27BF}\x{2300}-\x{23FF}]"""), "")

        val utteranceId = "$VOICE_CHALLENGE_UTTERANCE_PREFIX${java.util.UUID.randomUUID()}"
        val completion = kotlinx.coroutines.CompletableDeferred<Unit>()
        pendingUtterances[utteranceId] = completion

        val params = android.os.Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        }
        val queued = tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (queued == null || queued == TextToSpeech.ERROR) {
            Log.w("TTS_DEBUG", "speakAndAwait: speak() was not queued (result=$queued); not awaiting")
            pendingUtterances.remove(utteranceId)
            return
        }

        // onDone/onError complete the deferred; the timeout is a safety net for an engine that
        // reports neither, so the challenge loop can never stall here.
        kotlinx.coroutines.withTimeoutOrNull(SPEAK_TIMEOUT_MS) { completion.await() }
        pendingUtterances.remove(utteranceId)

        // Short acoustic-settling gap so the tail of the app's speech is not captured by the mic.
        if (settlingGapMs > 0) kotlinx.coroutines.delay(settlingGapMs)
    }

    override fun stop() {
        Log.d("TTS_DEBUG", "stop() called")
        tts?.stop()
    }

    override fun shutdown() {
        Log.d("TTS_DEBUG", "shutdown() called")
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized.value = false
        // Release any speakAndAwait callers so they don't hang after the engine is gone.
        pendingUtterances.values.forEach { it.complete(Unit) }
        pendingUtterances.clear()
        pendingBriefingUtterances.values.forEach { it.complete(false) }
        pendingBriefingUtterances.clear()
    }

    companion object {
        /** Safety net for an engine that reports neither onDone nor onError. */
        private const val SPEAK_TIMEOUT_MS = 15_000L
        private const val TTS_INIT_TIMEOUT_MS = 10_000L
        private const val FULL_BRIEFING_TIMEOUT_MS = 120_000L
        private const val BRIEFING_AWAIT_UTTERANCE_PREFIX = "briefing_utterance_"

        /**
         * Utterance id for the spoken wake-up briefing. Only this utterance's completion drives
         * the briefing state machine ([onSpeechCompleted] -> AlarmService -> dismiss). Voice-challenge
         * utterances use [VOICE_CHALLENGE_UTTERANCE_PREFIX] and must NOT trip that path, or speaking
         * the math question would dismiss the alarm.
         */
        const val BRIEFING_UTTERANCE_ID = "briefing_utterance"

        /** Prefix for [speakAndAwait] utterances (voice challenge); each gets a unique UUID suffix. */
        const val VOICE_CHALLENGE_UTTERANCE_PREFIX = "voice_challenge_"

        /**
         * Whether an utterance's completion should notify the briefing state machine. True only for
         * the briefing utterance; false for voice-challenge utterances (which complete their own
         * per-utterance deferred) and anything unrecognized.
         */
        fun notifiesBriefingComplete(utteranceId: String?): Boolean =
            utteranceId == BRIEFING_UTTERANCE_ID
    }

    /**
     * Route subsequent TTS utterances to the given [android.media.AudioAttributes] usage. The voice
     * challenge uses USAGE_ALARM so its prompt is audible over a firing alarm (device media volume is
     * often 0); the briefing uses USAGE_MEDIA (its historical stream, which handleDismiss boosts).
     */
    private fun setTtsStream(usage: Int) {
        tts?.setAudioAttributes(
            android.media.AudioAttributes.Builder()
                .setUsage(usage)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
    }

    private suspend fun applyPersonaVoiceConfig(explicitPersonaId: String?) {
        val personaId = explicitPersonaId ?: try {
            settingsManager.alarmDefaultsFlow.first().aiPersona
        } catch (e: Exception) {
            Log.w("TTS_DEBUG", "Failed to read aiPersona from settings: ${e.message}")
            null
        }

        val config = PersonaVoiceConfig.forPersona(personaId)

        try {
            val ttsInstance = tts
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP && ttsInstance != null) {
                val voices = availableVoices ?: ttsInstance.voices
                val bestVoice = selectBestVoice(voices, config)
                if (bestVoice != null) {
                    ttsInstance.voice = bestVoice
                    Log.d("TTS_DEBUG", "Applied persona voice: ${bestVoice.name} for persona=$personaId")
                } else {
                    ttsInstance.language = Locale.US
                    Log.d("TTS_DEBUG", "No matching persona voice, falling back to Locale.US for persona=$personaId")
                }
            } else {
                ttsInstance?.language = Locale.US
            }
        } catch (e: Exception) {
            Log.w("TTS_DEBUG", "Failed to apply persona voice config: ${e.message}")
        }

        try {
            val ttsInstance = tts
            ttsInstance?.setPitch(config.pitch)
            ttsInstance?.setSpeechRate(config.speechRate)
            Log.d("TTS_DEBUG", "Applied persona pitch=${config.pitch}, rate=${config.speechRate} for persona=$personaId")
        } catch (e: Exception) {
            Log.w("TTS_DEBUG", "Failed to apply pitch/speechRate: ${e.message}")
        }
    }

    private fun selectBestVoice(
        voices: Set<android.speech.tts.Voice>?,
        config: PersonaVoiceConfig
    ): android.speech.tts.Voice? {
        if (voices.isNullOrEmpty()) return null

        val filtered = voices.filter { voice ->
            val isEnglish = voice.locale.language == Locale.ENGLISH.language
            val isOffline = !voice.isNetworkConnectionRequired
            isEnglish && isOffline
        }

        val candidates = if (filtered.isNotEmpty()) filtered else voices.toList()

        val pattern = config.preferredVoiceNamePattern?.lowercase()
        val withPattern = pattern?.let { p ->
            candidates.filter { voice -> voice.name.lowercase().contains(p) }
        } ?: emptyList()

        val preferredList = if (withPattern.isNotEmpty()) withPattern else candidates

        return preferredList.minByOrNull { voice ->
            val qualityScore = when (voice.quality) {
                android.speech.tts.Voice.QUALITY_VERY_HIGH -> 0
                android.speech.tts.Voice.QUALITY_HIGH -> 1
                android.speech.tts.Voice.QUALITY_NORMAL -> 2
                else -> 3
            }
            val latencyScore = when (voice.latency) {
                android.speech.tts.Voice.LATENCY_VERY_LOW -> 0
                android.speech.tts.Voice.LATENCY_LOW -> 1
                android.speech.tts.Voice.LATENCY_NORMAL -> 2
                else -> 3
            }
            qualityScore * 10 + latencyScore
        }
    }
}
