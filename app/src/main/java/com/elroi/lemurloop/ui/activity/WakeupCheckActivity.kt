package com.elroi.lemurloop.ui.activity

import android.Manifest
import android.app.KeyguardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.dismissal.MathProblemGenerator
import com.elroi.lemurloop.domain.dismissal.VoiceAnswerRecognizer
import com.elroi.lemurloop.domain.dismissal.VoiceChallengeInteractor
import com.elroi.lemurloop.domain.dismissal.VoiceChallengeOutcome
import com.elroi.lemurloop.domain.dismissal.VoiceChallengeState
import com.elroi.lemurloop.domain.dismissal.VoiceRecognitionResult
import com.elroi.lemurloop.service.AlarmIntentExtras
import com.elroi.lemurloop.ui.theme.LemurLoopTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import javax.inject.Inject

/**
 * The Smart Wakeup re-check (~3 min after dismissal). By default this is a countdown + "I'm
 * awake" button. When the alarm opts into the voice challenge ("Answer out loud",
 * [AlarmIntentExtras.EXTRA_VOICE_CHALLENGE_ENABLED]) and the app locale is English and the mic
 * permission is granted, it instead speaks a math question and listens for the spoken answer,
 * falling back to a typed number pad after two misses / a hard recognizer error / a hang, and
 * re-triggering the alarm on timeout exactly as before. A voice-opted alarm that cannot use
 * voice right now (no permission, non-English UI) drops straight to the typed number pad, so a
 * groggy user is never stuck and never prompted for a permission over the lockscreen.
 */
@AndroidEntryPoint
class WakeupCheckActivity : ComponentActivity() {

    @Inject lateinit var mathProblemGenerator: MathProblemGenerator
    @Inject lateinit var voiceChallengeInteractor: VoiceChallengeInteractor
    @Inject lateinit var ttsManager: com.elroi.lemurloop.domain.manager.TtsEngine
    @Inject lateinit var settingsManager: com.elroi.lemurloop.domain.manager.SettingsManager

    private var recognizer: VoiceAnswerRecognizer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        turnScreenOnAndKeyguardOff()

        val timeoutSeconds = intent.getIntExtra(AlarmIntentExtras.EXTRA_WAKEUP_CHECK_TIMEOUT, 60)
        val voiceEnabled = intent.getBooleanExtra(AlarmIntentExtras.EXTRA_VOICE_CHALLENGE_ENABLED, false)
        val mathDifficulty = intent.getIntExtra(AlarmIntentExtras.EXTRA_MATH_DIFFICULTY, 0)

        val isEnglish = resources.configuration.locales[0].language == Locale.ENGLISH.language
        val micGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        val canSpeak = voiceEnabled && isEnglish && micGranted
        if (canSpeak) recognizer = VoiceAnswerRecognizer(this)

        setContent {
            CompositionLocalProvider(LocalConfiguration provides resources.configuration) {
                LemurLoopTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        if (!voiceEnabled) {
                            PlainWakeupCheckScreen(
                                timeoutSeconds = timeoutSeconds,
                                onConfirmed = { finish() },
                                onExpired = { retriggerAlarm() }
                            )
                        } else {
                            VoiceChallengeWakeupScreen(
                                timeoutSeconds = timeoutSeconds,
                                startInVoiceMode = canSpeak,
                                difficulty = maxOf(mathDifficulty, 1),
                                generator = mathProblemGenerator,
                                interactor = voiceChallengeInteractor,
                                getUserName = {
                                    runCatching {
                                        settingsManager.alarmDefaultsFlow.first().briefingUserName
                                    }.getOrDefault("")
                                },
                                speak = { text -> ttsManager.speakAndAwait(text) },
                                listen = {
                                    withTimeoutOrNull(LISTEN_TIMEOUT_MS) { recognizer?.listenOnce() }
                                },
                                onConfirmed = { finish() },
                                onExpired = { retriggerAlarm() }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        recognizer?.destroy()
        recognizer = null
        ttsManager.stop()
    }

    private fun retriggerAlarm() {
        val retriggerIntent = Intent(this, com.elroi.lemurloop.receiver.AlarmReceiver::class.java).apply {
            putExtras(intent)
        }
        sendBroadcast(retriggerIntent)
        finish()
    }

    private fun turnScreenOnAndKeyguardOff() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
            km.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }

    companion object {
        /** How long to wait for one spoken answer before the recognizer is treated as hung. */
        private const val LISTEN_TIMEOUT_MS = 10_000L
    }
}

/** Status shown while the voice challenge runs. */
private enum class VoicePhase { SPEAKING, LISTENING, TYPED, DONE }

@Composable
fun VoiceChallengeWakeupScreen(
    timeoutSeconds: Int,
    startInVoiceMode: Boolean,
    difficulty: Int,
    generator: MathProblemGenerator,
    interactor: VoiceChallengeInteractor,
    getUserName: suspend () -> String,
    speak: suspend (String) -> Unit,
    /** Returns a result, or null when recognition is unavailable or hangs past the timeout. */
    listen: suspend () -> VoiceRecognitionResult?,
    onConfirmed: () -> Unit,
    onExpired: () -> Unit,
) {
    val context = LocalContext.current
    val problem = remember { generator.generateProblem(difficulty.coerceAtLeast(1)) }
    var phase by remember { mutableStateOf(if (startInVoiceMode) VoicePhase.SPEAKING else VoicePhase.TYPED) }
    var timeLeft by remember { mutableIntStateOf(timeoutSeconds) }

    // Overall timeout runs regardless of mode: an ignored check re-triggers the alarm (unchanged).
    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        onExpired()
    }

    // The spoken loop: speak -> listen -> parse -> compare, up to the attempt budget, then fall
    // back to the typed number pad. Only runs when we can actually use the microphone.
    if (startInVoiceMode) {
        LaunchedEffect(Unit) {
            val name = getUserName()
            val spokenQuestion = problem.question.toSpokenWords()
            var state = VoiceChallengeState()
            var prompt = if (name.isBlank()) {
                context.getString(R.string.voice_challenge_greeting_anon, spokenQuestion)
            } else {
                context.getString(R.string.voice_challenge_greeting_named, name, spokenQuestion)
            }

            while (isActive && phase != VoicePhase.TYPED && phase != VoicePhase.DONE) {
                phase = VoicePhase.SPEAKING
                speak(prompt)
                phase = VoicePhase.LISTENING
                val result = listen()
                if (result == null) {
                    // Unavailable or hung -> drop to the number pad immediately.
                    phase = VoicePhase.TYPED
                    break
                }
                val (next, outcome) = when (result) {
                    is VoiceRecognitionResult.Heard ->
                        interactor.onSpokenResult(state, result.candidates, problem.answer)
                    is VoiceRecognitionResult.Failed ->
                        interactor.onRecognizerError(state, result.errorCode)
                }
                state = next
                when (outcome) {
                    is VoiceChallengeOutcome.Correct -> {
                        phase = VoicePhase.DONE
                        speak(context.getString(R.string.voice_challenge_correct_spoken))
                        onConfirmed()
                    }
                    is VoiceChallengeOutcome.Retry ->
                        prompt = context.getString(R.string.voice_challenge_reprompt, spokenQuestion)
                    is VoiceChallengeOutcome.Fallback -> {
                        // Both ATTEMPTS_EXHAUSTED and RECOGNIZER_UNAVAILABLE land on the pad.
                        phase = VoicePhase.TYPED
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (phase == VoicePhase.TYPED) Icons.Default.Notifications else Icons.Default.Mic,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.voice_challenge_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = problem.question,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        if (phase == VoicePhase.TYPED) {
            TypedAnswerFallback(expectedAnswer = problem.answer, onCorrect = onConfirmed)
        } else {
            val status = when (phase) {
                VoicePhase.SPEAKING -> stringResource(R.string.voice_challenge_speaking)
                VoicePhase.LISTENING -> stringResource(R.string.voice_challenge_listening)
                else -> stringResource(R.string.voice_challenge_say_answer_hint)
            }
            Text(
                text = status,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(32.dp))

        Text(
            text = "$timeLeft ${stringResource(R.string.wakeup_check_seconds_remaining)}",
            style = MaterialTheme.typography.labelLarge,
            color = if (timeLeft <= 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TypedAnswerFallback(expectedAnswer: Int, onCorrect: () -> Unit) {
    var answer by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.voice_challenge_type_heading),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = answer,
            onValueChange = { answer = it; isError = false },
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            textStyle = TextStyle(fontSize = 24.sp, textAlign = TextAlign.Center),
            modifier = Modifier.fillMaxWidth(0.7f)
        )
        if (isError) {
            Text(
                text = stringResource(R.string.alarm_activity_incorrect_try_again),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (answer.trim().toIntOrNull() == expectedAnswer) {
                    isError = false
                    onCorrect()
                } else {
                    isError = true
                    answer = ""
                }
            },
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text(stringResource(R.string.alarm_activity_submit_answer), fontSize = 16.sp)
        }
    }
}

/** Turn a generated math question like "7 + 5" into speakable words ("7 plus 5"). */
private fun String.toSpokenWords(): String =
    replace("+", " plus ")
        .replace("-", " minus ")
        .replace("*", " times ")
        .replace("(", "")
        .replace(")", "")
        .replace(Regex("\\s+"), " ")
        .trim()

@Composable
fun PlainWakeupCheckScreen(
    timeoutSeconds: Int,
    onConfirmed: () -> Unit,
    onExpired: () -> Unit
) {
    var timeLeft by remember { mutableIntStateOf(timeoutSeconds) }

    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        onExpired()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Notifications,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.wakeup_check_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.wakeup_check_message),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = timeLeft.toString(),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Black,
            color = if (timeLeft <= 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )

        Text(
            text = stringResource(R.string.wakeup_check_seconds_remaining),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(64.dp))

        Button(
            onClick = onConfirmed,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Text(
                stringResource(R.string.wakeup_check_btn),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
