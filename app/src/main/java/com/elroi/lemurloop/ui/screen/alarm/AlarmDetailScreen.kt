package com.elroi.lemurloop.ui.screen.alarm

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.provider.Settings
import android.provider.ContactsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.*
import com.elroi.lemurloop.ui.components.BuddySelectionDialog
import com.elroi.lemurloop.ui.components.SettingHelpIcon
import com.elroi.lemurloop.ui.components.VibrationPatternGallery
import com.elroi.lemurloop.util.BuddyLifecycleSmsPreview
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.elroi.lemurloop.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.elroi.lemurloop.domain.model.Alarm
import com.elroi.lemurloop.ui.viewmodel.AlarmViewModel
import com.elroi.lemurloop.domain.manager.AlarmDefaults
import com.elroi.lemurloop.ui.components.ImprovedDaySelector
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// ─────────────────────────────────────────────────────────────────────────────
// Main screen
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmDetailScreen(
    alarmId: String?,
    onNavigateUp: () -> Unit,
    onSwitchToWizard: () -> Unit,
    viewModel: AlarmViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val defaultSettings by viewModel.defaultAlarmSettings.collectAsState()
    var time           by remember { mutableStateOf<LocalTime>(LocalTime.now()) }
    var label          by remember { mutableStateOf<String>("") }
    var isGentleWake   by remember { mutableStateOf<Boolean>(defaultSettings.isGentleWake) }
    var buddyPhone     by remember { mutableStateOf<String>("") }
    var buddyName      by remember { mutableStateOf<String>("") }
    var buddyUserName  by remember { mutableStateOf<String>("") }
    var buddyMessage   by remember { mutableStateOf<String>("") }
    var buddyLifecycleSetMessage by remember { mutableStateOf<String>("") }
    var buddyLifecycleScheduleChangedMessage by remember { mutableStateOf<String>("") }
    var buddyLifecycleDismissedMessage by remember { mutableStateOf<String>("") }
    var buddyEnabled   by remember { mutableStateOf<Boolean>(false) }
    var buddyAlertDelay by remember { mutableStateOf<Int>(5) }
    var notifyBuddyOnSet by remember { mutableStateOf(false) }
    var notifyBuddyOnChangeOrDismiss by remember { mutableStateOf(false) }
    var daysOfWeek     by remember { mutableStateOf<List<Int>>(emptyList<Int>()) }
    var mathDifficulty by remember { mutableStateOf<Int>(defaultSettings.mathDifficulty) }
    var mathProblemCount by remember { mutableIntStateOf(defaultSettings.mathProblemCount) }
    var mathGraduallyIncreaseDifficulty by remember { mutableStateOf<Boolean>(defaultSettings.mathGraduallyIncreaseDifficulty) }
    var mathEnabled    by remember { mutableStateOf<Boolean>(defaultSettings.mathDifficulty > 0) }
    var smileToDismiss by remember { mutableStateOf<Boolean>(false) }
    var smileFallbackMethod by remember { mutableStateOf<String>(defaultSettings.smileFallbackMethod) }
    var snoozeDuration by remember { mutableStateOf<Int>(defaultSettings.snoozeDurationMinutes) }
    var isSnoozeEnabled by remember { mutableStateOf<Boolean>(defaultSettings.isSnoozeEnabled) }
    var crescendoDuration by remember { mutableIntStateOf(defaultSettings.crescendoDurationMinutes) } // minutes, 0=instant
    var isBriefingEnabled by remember { mutableStateOf<Boolean>(defaultSettings.isBriefingEnabled) }
    /** Null = follow the global default persona; non-null pins this alarm to a specific persona. */
    var aiPersona      by remember { mutableStateOf<String?>(null) }
    var isTtsEnabled   by remember { mutableStateOf<Boolean>(defaultSettings.isTtsEnabled) }
    var isEvasiveSnooze by remember { mutableStateOf<Boolean>(defaultSettings.isEvasiveSnooze) }
    var evasiveSnoozesBeforeMoving by remember { mutableIntStateOf(defaultSettings.evasiveSnoozesBeforeMoving) }
    var isSmoothFadeOut by remember { mutableStateOf<Boolean>(defaultSettings.isSmoothFadeOut) }
    var isVibrate      by remember { mutableStateOf<Boolean>(defaultSettings.isVibrate) }
    var isSoundEnabled by remember { mutableStateOf<Boolean>(defaultSettings.isSoundEnabled) }
    var soundUri       by remember { mutableStateOf<String?>(null) }
    var soundName      by remember { mutableStateOf(context.getString(R.string.settings_sound_default)) }
    var isSmartWakeupEnabled by remember { mutableStateOf<Boolean>(false) }
    var isVoiceChallengeEnabled by remember { mutableStateOf<Boolean>(false) }
    var hasRecordAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasRecordAudioPermission = isGranted
        // Keep the user's "answer out loud" intent even if they deny — the wake-up
        // check falls back to the typed number pad until permission is granted.
    }
    var wakeupCheckDelayMinutes by remember { mutableIntStateOf(3) }
    var wakeupCheckTimeoutSeconds by remember { mutableIntStateOf(60) }
    var briefingTimeoutSeconds by remember { mutableIntStateOf(defaultSettings.briefingTimeoutSeconds) }
    var vibrationPattern by remember { mutableStateOf(defaultSettings.vibrationPattern) }
    var vibrationCrescendoStartGapSeconds by remember { mutableIntStateOf(defaultSettings.vibrationCrescendoStartGapSeconds) }
    val weekendDays    = defaultSettings.weekendDays
    var currentAlarm   by remember { mutableStateOf<Alarm?>(null) }
    var initialState by remember { mutableStateOf<AlarmStateSnapshot?>(null) }
    var showDiscardDialog by remember { mutableStateOf<Boolean>(false) }
    var draftAppliedFromSession by remember(alarmId) { mutableStateOf(false) }

    val hasChanges = remember(
        initialState, time, label, isGentleWake, buddyPhone, buddyName,
        buddyUserName, buddyMessage, buddyLifecycleSetMessage, buddyLifecycleScheduleChangedMessage, buddyLifecycleDismissedMessage, buddyEnabled, buddyAlertDelay,
        notifyBuddyOnSet, notifyBuddyOnChangeOrDismiss,
        daysOfWeek, mathDifficulty, mathProblemCount, mathGraduallyIncreaseDifficulty, mathEnabled, smileToDismiss, smileFallbackMethod,
        snoozeDuration, isSnoozeEnabled, crescendoDuration, isBriefingEnabled, aiPersona, isTtsEnabled, isEvasiveSnooze,
        evasiveSnoozesBeforeMoving, isSmoothFadeOut, isVibrate, isSoundEnabled, soundUri, isSmartWakeupEnabled,
        wakeupCheckDelayMinutes, wakeupCheckTimeoutSeconds, briefingTimeoutSeconds,
        vibrationPattern, vibrationCrescendoStartGapSeconds, isVoiceChallengeEnabled
    ) {
        val current = AlarmStateSnapshot(
            time, label, isGentleWake, buddyPhone, buddyName,
            buddyUserName, buddyMessage, buddyLifecycleSetMessage, buddyLifecycleScheduleChangedMessage, buddyLifecycleDismissedMessage, buddyEnabled, buddyAlertDelay,
            notifyBuddyOnSet, notifyBuddyOnChangeOrDismiss,
            daysOfWeek, mathDifficulty, mathProblemCount, mathGraduallyIncreaseDifficulty, mathEnabled, smileToDismiss, smileFallbackMethod,
            snoozeDuration, isSnoozeEnabled, crescendoDuration, isBriefingEnabled, aiPersona, isTtsEnabled, isEvasiveSnooze,
            evasiveSnoozesBeforeMoving, isSmoothFadeOut, isVibrate, isSoundEnabled, soundUri, isSmartWakeupEnabled,
            wakeupCheckDelayMinutes, wakeupCheckTimeoutSeconds, briefingTimeoutSeconds,
            vibrationPattern, vibrationCrescendoStartGapSeconds, isVoiceChallengeEnabled
        )
        initialState != null && current != initialState
    }

    val geminiApiKey by viewModel.geminiApiKey.collectAsState()
    val isCloudAiEnabled by viewModel.isCloudAiEnabled.collectAsState()
    val creationDraft by viewModel.creationDraft.collectAsState()
    var showCloudAiSetupDialog by remember { mutableStateOf(false) }

    // Preview — launches AlarmActivity in preview mode + plays audio
    // When AlarmActivity is dismissed, the MediaPlayer stops automatically
    var isPreviewPlaying by remember { mutableStateOf(false) }
    var previewPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    
    val stopPreviewAudio = {
        previewPlayer?.stop()
        previewPlayer?.release()
        previewPlayer = null
        isPreviewPlaying = false
    }
    
    val previewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { stopPreviewAudio() } 
    
    DisposableEffect(Unit) {
        onDispose { stopPreviewAudio() }
    }

    BackHandler(enabled = hasChanges) {
        showDiscardDialog = true
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.dialog_discard_title)) },
            text = { Text(stringResource(R.string.dialog_discard_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardDialog = false
                    onNavigateUp()
                }) {
                    Text(stringResource(R.string.btn_discard), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.btn_keep_editing))
                }
            }
        )
    }
    
    val togglePreview = {
        if (isPreviewPlaying) {
            stopPreviewAudio()
        } else {
            // Start audio
                val uri = if (soundUri != null) {
                    try { Uri.parse(soundUri) } 
                    catch (e: Exception) { RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE) }
                } else {
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                }
                try {
                    val mp = MediaPlayer().apply {
                        setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setLegacyStreamType(AudioManager.STREAM_MUSIC)
                            .build()
                    )
                    setDataSource(context, uri)
                    isLooping = true  // loop until alarm screen is dismissed
                    prepare()
                    start()
                }
                previewPlayer = mp
                isPreviewPlaying = true
            } catch (_: Exception) { }

            // Launch AlarmActivity in preview mode
            val intent = Intent(context, com.elroi.lemurloop.ui.activity.AlarmActivity::class.java).apply {
                putExtra("IS_PREVIEW", true)
                putExtra("ALARM_LABEL", label.ifBlank { "Preview" })
                putExtra("ALARM_MATH_DIFFICULTY", if (mathEnabled) mathDifficulty else 0)
                putExtra("ALARM_MATH_PROBLEM_COUNT", mathProblemCount)
                putExtra("ALARM_MATH_GRADUAL_DIFFICULTY", mathGraduallyIncreaseDifficulty)
                putExtra(com.elroi.lemurloop.service.AlarmIntentExtras.EXTRA_VOICE_CHALLENGE_ENABLED, isVoiceChallengeEnabled)
                putExtra("ALARM_SMILE_TO_DISMISS", smileToDismiss)
                putExtra("ALARM_SNOOZE_DURATION", snoozeDuration)
                putExtra("ALARM_IS_EVASIVE_SNOOZE", isEvasiveSnooze)
                putExtra("ALARM_EVASIVE_SNOOZES_BEFORE_MOVING", evasiveSnoozesBeforeMoving)
                putExtra("ALARM_SOUND_URI", soundUri)
                putExtra("ALARM_IS_SMOOTH_FADE_OUT", isSmoothFadeOut)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            previewLauncher.launch(intent)
        }
    }

    // Time picker dialog state — created fresh from current `time` each open
    // so editing an existing alarm shows its saved time, not "now"
    var showTimePicker by remember { mutableStateOf(false) }
    var timePickerState by remember { mutableStateOf<TimePickerState?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(alarmId, defaultSettings, creationDraft, draftAppliedFromSession) {
        if (!alarmId.isNullOrBlank()) {
            if (currentAlarm == null) {
                currentAlarm = viewModel.getAlarm(alarmId)
                currentAlarm?.let {
                    time          = it.time
                    label         = it.label ?: ""
                    isGentleWake  = it.isGentleWake
                    buddyPhone    = it.buddyPhoneNumber ?: ""
                    buddyName     = it.buddyName ?: ""
                    buddyUserName = it.userName ?: ""
                    buddyMessage  = it.buddyMessage ?: ""
                    buddyLifecycleSetMessage = it.buddyLifecycleSetMessage ?: ""
                    buddyLifecycleScheduleChangedMessage = it.buddyLifecycleScheduleChangedMessage ?: ""
                    buddyLifecycleDismissedMessage = it.buddyLifecycleDismissedMessage ?: ""
                    buddyEnabled  = !it.buddyPhoneNumber.isNullOrBlank()
                    buddyAlertDelay = it.buddyAlertDelayMinutes
                    notifyBuddyOnSet = it.notifyBuddyOnSet
                    notifyBuddyOnChangeOrDismiss = it.notifyBuddyOnChangeOrDismiss
                    daysOfWeek    = it.daysOfWeek
                    smileToDismiss = it.smileToDismiss
                    smileFallbackMethod = it.smileFallbackMethod
                    mathDifficulty = if (it.smileToDismiss && it.smileFallbackMethod == "NONE") 0 else it.mathDifficulty
                    mathProblemCount = it.mathProblemCount
                    mathGraduallyIncreaseDifficulty = it.mathGraduallyIncreaseDifficulty
                    mathEnabled    = it.mathDifficulty > 0 && !(it.smileToDismiss && it.smileFallbackMethod == "NONE")
                    snoozeDuration = it.snoozeDurationMinutes
                    isSnoozeEnabled = it.isSnoozeEnabled
                    crescendoDuration = it.crescendoDurationMinutes
                    isBriefingEnabled = it.isBriefingEnabled
                    aiPersona      = it.aiPersona
                    isTtsEnabled   = it.isTtsEnabled
                    isEvasiveSnooze = it.isEvasiveSnooze
                    evasiveSnoozesBeforeMoving = it.evasiveSnoozesBeforeMoving
                    isSmoothFadeOut = it.isSmoothFadeOut
                    isVibrate      = it.isVibrate
                    isSoundEnabled = it.isSoundEnabled
                    isSmartWakeupEnabled = it.isSmartWakeupEnabled
                    isVoiceChallengeEnabled = it.isVoiceChallengeEnabled
                    hasRecordAudioPermission = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    wakeupCheckDelayMinutes = it.wakeupCheckDelayMinutes
                    wakeupCheckTimeoutSeconds = it.wakeupCheckTimeoutSeconds
                    briefingTimeoutSeconds = it.briefingTimeoutSeconds
                    soundUri       = it.soundUri
                    // Must load before initialState snapshot / Save — omit → general defaults overwrite row.
                    vibrationPattern = it.vibrationPattern
                    vibrationCrescendoStartGapSeconds = it.vibrationCrescendoStartGapSeconds
                    
                    if (initialState == null) {
                        initialState = AlarmStateSnapshot(
                            time, label, isGentleWake, buddyPhone, buddyName,
                            buddyUserName, buddyMessage, buddyLifecycleSetMessage, buddyLifecycleScheduleChangedMessage, buddyLifecycleDismissedMessage, buddyEnabled, buddyAlertDelay,
                            notifyBuddyOnSet, notifyBuddyOnChangeOrDismiss,
                            daysOfWeek, mathDifficulty, mathProblemCount, mathGraduallyIncreaseDifficulty, mathEnabled, smileToDismiss, smileFallbackMethod,
                            snoozeDuration, isSnoozeEnabled, crescendoDuration, isBriefingEnabled, aiPersona, isTtsEnabled, isEvasiveSnooze,
                            evasiveSnoozesBeforeMoving, isSmoothFadeOut, isVibrate, isSoundEnabled, soundUri, isSmartWakeupEnabled,
                            wakeupCheckDelayMinutes, wakeupCheckTimeoutSeconds, briefingTimeoutSeconds,
                            vibrationPattern, vibrationCrescendoStartGapSeconds, isVoiceChallengeEnabled
                        )
                    }
                }
            }
        } else {
            // Apply defaults for a new alarm once they load
            if (!draftAppliedFromSession && creationDraft != null) {
                creationDraft?.let { d ->
                    time = d.time
                    label = d.label ?: ""
                    daysOfWeek = d.daysOfWeek
                }
                draftAppliedFromSession = true
            }
            isGentleWake = defaultSettings.isGentleWake
            mathDifficulty = defaultSettings.mathDifficulty
            mathProblemCount = defaultSettings.mathProblemCount
            mathGraduallyIncreaseDifficulty = defaultSettings.mathGraduallyIncreaseDifficulty
            mathEnabled = mathDifficulty > 0
            smileFallbackMethod = defaultSettings.smileFallbackMethod
            snoozeDuration = defaultSettings.snoozeDurationMinutes
            isSnoozeEnabled = defaultSettings.isSnoozeEnabled
            crescendoDuration = defaultSettings.crescendoDurationMinutes
            isBriefingEnabled = defaultSettings.isBriefingEnabled
            isTtsEnabled = defaultSettings.isTtsEnabled
            isEvasiveSnooze = defaultSettings.isEvasiveSnooze
            evasiveSnoozesBeforeMoving = defaultSettings.evasiveSnoozesBeforeMoving
            isSmoothFadeOut = defaultSettings.isSmoothFadeOut
            isVibrate = defaultSettings.isVibrate
            isSoundEnabled = defaultSettings.isSoundEnabled
            soundUri = defaultSettings.defaultSoundUri
            
            if (initialState == null) {
                initialState = AlarmStateSnapshot(
                    time, label, isGentleWake, buddyPhone, buddyName,
                    buddyUserName, buddyMessage, buddyLifecycleSetMessage, buddyLifecycleScheduleChangedMessage, buddyLifecycleDismissedMessage, buddyEnabled, buddyAlertDelay,
                    notifyBuddyOnSet, notifyBuddyOnChangeOrDismiss,
                    daysOfWeek, mathDifficulty, mathProblemCount, mathGraduallyIncreaseDifficulty, mathEnabled, smileToDismiss, smileFallbackMethod,
                    snoozeDuration, isSnoozeEnabled, crescendoDuration, isBriefingEnabled, aiPersona, isTtsEnabled, isEvasiveSnooze,
                    evasiveSnoozesBeforeMoving, isSmoothFadeOut, isVibrate, isSoundEnabled, soundUri, isSmartWakeupEnabled,
                    wakeupCheckDelayMinutes, wakeupCheckTimeoutSeconds, briefingTimeoutSeconds,
                    vibrationPattern, vibrationCrescendoStartGapSeconds, isVoiceChallengeEnabled
                )
            }
        }
    }

    // Attempt to load the ringtone name if we have a URI
    LaunchedEffect(soundUri) {
        if (soundUri != null) {
            try {
                val ringtone = RingtoneManager.getRingtone(context, Uri.parse(soundUri))
                soundName = ringtone?.getTitle(context) ?: context.getString(R.string.settings_sound_unknown)
            } catch (e: Exception) {
                soundName = context.getString(R.string.settings_sound_custom)
            }
        } else {
            soundName = context.getString(R.string.settings_sound_default)
        }
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val uri: Uri? = if (android.os.Build.VERSION.SDK_INT >= 33) {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            soundUri = uri?.toString()
        }
    }

    // "fires in" label
    val firesInLabel: String = remember(time, daysOfWeek) {
        val now = LocalDateTime.now()
        val candidate = now.with(time).let { if (it.isBefore(now) || it == now) it.plusDays(1) else it }
        val minutes = Duration.between(now, candidate).toMinutes()
        val h = minutes / 60
        val m = minutes % 60
        when {
            h == 0L -> "Fires in ${m}m"
            m == 0L -> "Fires in ${h}h"
            else    -> "Fires in ${h}h ${m}m"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (alarmId.isNullOrBlank()) "New Alarm" else "Edit Alarm") },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.btn_back))
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            viewModel.updateAlarmCreationStyle("WIZARD")
                            onSwitchToWizard()
                        }
                    ) {
                        Text(stringResource(R.string.alarm_detail_guided_wizard), color = MaterialTheme.colorScheme.primary)
                    }
                    if (alarmId != null) {
                        IconButton(onClick = {
                            currentAlarm?.let { viewModel.deleteAlarm(it) }
                            onNavigateUp()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.content_desc_delete))
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            androidx.compose.animation.AnimatedVisibility(
                visible = hasChanges || alarmId == null, // Always show for new alarms, or if changes exist for existing
                enter = androidx.compose.animation.scaleIn() + androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.scaleOut() + androidx.compose.animation.fadeOut()
            ) {
                FloatingActionButton(
                    onClick = {
                        val alarm = currentAlarm ?: Alarm(time = time)
                        val updatedAlarm = alarm.copy(
                            time = time,
                            label = label.takeIf { it.isNotBlank() },
                            isGentleWake = isGentleWake,
                            buddyPhoneNumber = if (buddyEnabled && buddyPhone.isNotBlank()) buddyPhone else null,
                            buddyName = if (buddyEnabled) buddyName else null,
                            userName = if (buddyEnabled) buddyUserName else null,
                            buddyMessage = if (buddyEnabled) buddyMessage else null,
                            buddyLifecycleSetMessage = if (buddyEnabled) buddyLifecycleSetMessage.ifBlank { null } else null,
                            buddyLifecycleScheduleChangedMessage = if (buddyEnabled) buddyLifecycleScheduleChangedMessage.ifBlank { null } else null,
                            buddyLifecycleDismissedMessage = if (buddyEnabled) buddyLifecycleDismissedMessage.ifBlank { null } else null,
                            buddyAlertDelayMinutes = buddyAlertDelay,
                            notifyBuddyOnSet = buddyEnabled && notifyBuddyOnSet,
                            notifyBuddyOnChangeOrDismiss = buddyEnabled && notifyBuddyOnChangeOrDismiss,
                            daysOfWeek = daysOfWeek,
                            mathDifficulty = if (smileToDismiss && smileFallbackMethod == "NONE") 0 else mathDifficulty,
                            mathProblemCount = mathProblemCount,
                            mathGraduallyIncreaseDifficulty = mathGraduallyIncreaseDifficulty,
                            smileToDismiss = smileToDismiss,
                            smileFallbackMethod = smileFallbackMethod,
                            snoozeDurationMinutes = snoozeDuration,
                            isSnoozeEnabled = isSnoozeEnabled,
                            crescendoDurationMinutes = crescendoDuration,
                            isTtsEnabled = isTtsEnabled,
                            isBriefingEnabled = isBriefingEnabled,
                            isEvasiveSnooze = isEvasiveSnooze,
                            evasiveSnoozesBeforeMoving = evasiveSnoozesBeforeMoving,
                            isSmoothFadeOut = isSmoothFadeOut,
                            isVibrate = isVibrate,
                            isSoundEnabled = isSoundEnabled,
                            soundUri = soundUri,
                            isSmartWakeupEnabled = isSmartWakeupEnabled,
                            isVoiceChallengeEnabled = isVoiceChallengeEnabled,
                            wakeupCheckDelayMinutes = wakeupCheckDelayMinutes,
                            wakeupCheckTimeoutSeconds = wakeupCheckTimeoutSeconds,
                            briefingTimeoutSeconds = briefingTimeoutSeconds,
                            vibrationPattern = vibrationPattern,
                            vibrationCrescendoStartGapSeconds = vibrationCrescendoStartGapSeconds,
                            isEnabled = true
                        )
                        viewModel.addAlarm(updatedAlarm)
                        onNavigateUp()
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Check, contentDescription = stringResource(R.string.content_desc_save_alarm))
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── ⏰ Time card ─────────────────────────────────────────────

            SectionCard(emoji = "⏰", title = stringResource(R.string.alarm_detail_section_time)) {
                // Large time display — tap to open picker
                val is24Hour = android.text.format.DateFormat.is24HourFormat(context)
                val pattern = if (is24Hour) "HH:mm" else "hh:mm a"
                val timeText = time.format(DateTimeFormatter.ofPattern(pattern))
                OutlinedButton(
                    onClick = {
                        timePickerState = TimePickerState(
                            initialHour   = time.hour,
                            initialMinute = time.minute,
                            is24Hour      = is24Hour
                        )
                        showTimePicker = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text       = timeText,
                        fontSize   = 42.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text  = firesInLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    // Preview alarm sound button
                    OutlinedButton(
                        onClick = { togglePreview() },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            if (isPreviewPlaying) Icons.Default.Close else Icons.Default.PlayArrow,
                            contentDescription = if (isPreviewPlaying) "Stop preview" else "Preview alarm",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (isPreviewPlaying) "Stop" else "Preview",
                            fontSize = 13.sp
                        )
                    }
                }
                OutlinedTextField(
                    value         = label,
                    onValueChange = { label = it },
                    label         = { Text(stringResource(R.string.alarm_detail_label_optional)) },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth()
                )
            }

            // ── 📅 Repeat card ───────────────────────────────────────────
            SectionCard(emoji = "📅", title = stringResource(R.string.alarm_detail_section_repeat)) {
                ImprovedDaySelector(
                    selectedDays    = daysOfWeek,
                    weekendDays     = weekendDays,
                    onSelectionChanged = { daysOfWeek = it }
                )
            }

            // ── 🔔 Wake-up card ──────────────────────────────────────────
            SectionCard(emoji = "🔔", title = stringResource(R.string.alarm_detail_section_wakeup)) {
                
                // Sound Toggle
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_alarm_sound), fontWeight = FontWeight.Medium)
                        Text(if (isSoundEnabled) "Sound is on" else "Sound is off", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = isSoundEnabled, onCheckedChange = { isSoundEnabled = it })
                }

                // Vibration Toggle
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_vibrate), fontWeight = FontWeight.Medium)
                        Text(if (isVibrate) "Haptic feedback enabled" else "Silent wake", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = isVibrate, onCheckedChange = { isVibrate = it })
                }

                // Sound Selection (Only if sound enabled)
                AnimatedVisibility(visible = isSoundEnabled) {
                    Column {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                                    val existingUri = soundUri?.let { Uri.parse(it) } ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
                                }
                                ringtonePickerLauncher.launch(intent)
                            }.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(stringResource(R.string.alarm_detail_select_sound), fontWeight = FontWeight.Medium)
                                Text(soundName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // Unified Gentle Wake (Visible if either sound OR vibrate is enabled)
                AnimatedVisibility(visible = isSoundEnabled || isVibrate) {
                    Column {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.settings_gentle_wake), fontWeight = FontWeight.Medium)
                                Text(stringResource(R.string.alarm_detail_gentle_wake_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = isGentleWake, onCheckedChange = { isGentleWake = it })
                        }

                        AnimatedVisibility(visible = isGentleWake, enter = expandVertically(), exit = shrinkVertically()) {
                            Column(modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(stringResource(R.string.alarm_detail_crescendo_duration), style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        if (crescendoDuration == 0) "Instant" else "${crescendoDuration} min",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = crescendoDuration.toFloat(),
                                    onValueChange = { crescendoDuration = it.toInt() },
                                    valueRange = 0f..20f,
                                    steps = 19
                                )

                                AnimatedVisibility(visible = isVibrate) {
                                    Column {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            stringResource(R.string.vibration_advanced_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))
                                        VibrationPatternGallery(
                                            selectedPattern = vibrationPattern,
                                            onPatternSelected = { vibrationPattern = it }
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(stringResource(R.string.vibration_initial_gap_label), style = MaterialTheme.typography.bodyMedium)
                                            Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.secondaryContainer) {
                                                Text(
                                                    stringResource(R.string.vibration_initial_gap_unit, vibrationCrescendoStartGapSeconds),
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }
                                        }
                                        Slider(
                                            value = vibrationCrescendoStartGapSeconds.toFloat(),
                                            onValueChange = { vibrationCrescendoStartGapSeconds = it.toInt() },
                                            valueRange = 1f..60f,
                                            steps = 59
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = isSoundEnabled || isVibrate) {
                    Column {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.wizard_2_smooth_fade), fontWeight = FontWeight.Medium)
                                Text(stringResource(R.string.alarm_detail_smooth_fade_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = isSmoothFadeOut, onCheckedChange = { isSmoothFadeOut = it })
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.alarm_detail_snooze_label), fontWeight = FontWeight.Medium)
                        Text(if (isSnoozeEnabled) "Allowed to rest more" else "No snooze today", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = isSnoozeEnabled, onCheckedChange = { isSnoozeEnabled = it })
                }

                AnimatedVisibility(visible = isSnoozeEnabled, enter = expandVertically(), exit = shrinkVertically()) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stringResource(R.string.alarm_detail_snooze_duration), style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text     = stringResource(R.string.alarm_detail_snooze_min_value, snoozeDuration),
                                style    = MaterialTheme.typography.labelLarge,
                                color    = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = snoozeDuration.toFloat(),
                            onValueChange = { 
                                snoozeDuration = it.toInt()
                            },
                            valueRange = 1f..60f,
                            steps = 58
                        )
                    }
                }
                
                AnimatedVisibility(visible = isSnoozeEnabled, enter = expandVertically(), exit = shrinkVertically()) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(stringResource(R.string.settings_evasive_snooze), fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SettingHelpIcon(title = stringResource(R.string.alarm_detail_evasive_help_title), content = stringResource(R.string.alarm_detail_evasive_help_content))
                                }
                                Text(stringResource(R.string.alarm_detail_evasive_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = isEvasiveSnooze, onCheckedChange = { isEvasiveSnooze = it })
                        }
                        
                        AnimatedVisibility(visible = isEvasiveSnooze, enter = expandVertically(), exit = shrinkVertically()) {
                            Column(modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(stringResource(R.string.alarm_detail_starts_moving_after), style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        if (evasiveSnoozesBeforeMoving == 0) stringResource(R.string.alarm_detail_evasive_1st_snooze) else stringResource(R.string.alarm_detail_evasive_snoozes, evasiveSnoozesBeforeMoving + 1),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = evasiveSnoozesBeforeMoving.toFloat(),
                                    onValueChange = { evasiveSnoozesBeforeMoving = it.toInt() },
                                    valueRange = 0f..5f,
                                    steps = 4
                                )
                            }
                        }
                    }
                }
            }

            // ── 🧩 Dismissal challenge card ──────────────────────────────
            SectionCard(emoji = "🧩", title = stringResource(R.string.alarm_detail_section_dismissal)) {

                // Math challenge row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.wizard_3_math_title), fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.width(8.dp))
                            SettingHelpIcon(title = stringResource(R.string.wizard_3_math_title), content = stringResource(R.string.alarm_detail_math_help_content))
                        }
                        Text(stringResource(R.string.wizard_3_math_desc), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = mathEnabled,
                        onCheckedChange = {
                            mathEnabled = it
                            if (!it) mathDifficulty = 0
                            else if (mathDifficulty == 0) mathDifficulty = 1
                        }
                    )
                }

                AnimatedVisibility(visible = mathEnabled && !smileToDismiss, enter = expandVertically(), exit = shrinkVertically()) {
                    Column {
                        MathDifficultyChips(
                            difficulty = mathDifficulty,
                            onSelected = { mathDifficulty = it }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.alarm_detail_math_problems_count, mathProblemCount), style = MaterialTheme.typography.bodyMedium)
                        }
                        Slider(
                            value = mathProblemCount.toFloat(),
                            onValueChange = { mathProblemCount = it.toInt() },
                            valueRange = 1f..10f,
                            steps = 8
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.settings_gradual_difficulty), fontWeight = FontWeight.Medium)
                                Text(stringResource(R.string.alarm_detail_gradual_difficulty_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = mathGraduallyIncreaseDifficulty,
                                onCheckedChange = { mathGraduallyIncreaseDifficulty = it }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                // Answer out loud — spoken answer to the math challenge. Applies to the alarm's math
                // dismissal and the Smart Wakeup check; English only, microphone required. Decoupled
                // from Smart Wakeup; voice only activates at runtime when math is on.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.wizard_3_voice_challenge), fontWeight = FontWeight.Medium)
                        Text(
                            stringResource(R.string.wizard_3_voice_challenge_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isVoiceChallengeEnabled,
                        onCheckedChange = { checked ->
                            isVoiceChallengeEnabled = checked
                            if (checked && !hasRecordAudioPermission) {
                                recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    )
                }
                if (isVoiceChallengeEnabled) {
                    Text(
                        stringResource(R.string.voice_challenge_bedside_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                if (isVoiceChallengeEnabled && !hasRecordAudioPermission) {
                    Text(
                        stringResource(R.string.wizard_voice_permission_required),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.clickable {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.wizard_3_face_title), fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.width(8.dp))
                            SettingHelpIcon(title = stringResource(R.string.wizard_3_face_title), content = stringResource(R.string.wizard_3_face_help))
                        }
                        Text(stringResource(R.string.wizard_3_face_desc), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = smileToDismiss,
                        onCheckedChange = { 
                            smileToDismiss = it 
                            if (it && smileFallbackMethod == "MATH" && mathDifficulty == 0) {
                                mathDifficulty = 1
                            }
                        }
                    )
                }
                
                AnimatedVisibility(visible = smileToDismiss, enter = expandVertically(), exit = shrinkVertically()) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = stringResource(R.string.alarm_detail_fallback_method_label),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = stringResource(R.string.alarm_detail_fallback_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val fallbackOptions = listOf("NONE", "MATH")
                            fallbackOptions.forEachIndexed { index, option ->
                                SegmentedButton(
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = fallbackOptions.size),
                                    onClick = { 
                                        smileFallbackMethod = option 
                                        if (option == "MATH" && mathDifficulty == 0) {
                                            mathDifficulty = 1
                                        }
                                    },
                                    selected = smileFallbackMethod == option,
                                    label = { Text(if (option == "NONE") stringResource(R.string.wizard_3_face_fallback_none) else stringResource(R.string.wizard_fallback_math_short)) }
                                )
                            }
                        }
                        
                        AnimatedVisibility(visible = smileFallbackMethod == "MATH", enter = expandVertically(), exit = shrinkVertically()) {
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                Text(stringResource(R.string.alarm_detail_fallback_math_difficulty), style = MaterialTheme.typography.bodyMedium)
                                MathDifficultyChips(
                                    difficulty = mathDifficulty,
                                    onSelected = { mathDifficulty = it }
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                // Smart Wakeup Check row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
Text(stringResource(R.string.wizard_3_smart_check), fontWeight = FontWeight.Medium)
                                Text(stringResource(R.string.alarm_detail_smart_check_desc), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = isSmartWakeupEnabled, onCheckedChange = { isSmartWakeupEnabled = it })
                }

                AnimatedVisibility(visible = isSmartWakeupEnabled, enter = expandVertically(), exit = shrinkVertically()) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stringResource(R.string.alarm_detail_delay_before_check), style = MaterialTheme.typography.bodyMedium)
                            Text(stringResource(R.string.settings_crescendo_unit_min, wakeupCheckDelayMinutes), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = wakeupCheckDelayMinutes.toFloat(),
                            onValueChange = { wakeupCheckDelayMinutes = it.toInt() },
                            valueRange = 1f..10f,
                            steps = 8
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stringResource(R.string.alarm_detail_response_timeout), style = MaterialTheme.typography.bodyMedium)
                            Text(stringResource(R.string.settings_seconds_value, wakeupCheckTimeoutSeconds), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = wakeupCheckTimeoutSeconds.toFloat(),
                            onValueChange = { wakeupCheckTimeoutSeconds = it.toInt() },
                            valueRange = 10f..120f,
                            steps = 10
                        )

                    }
                }
            }

            // ── 🧠 LemurLoop Intelligence card ──────────────────────────
            SectionCard(emoji = "🧠", title = stringResource(R.string.alarm_detail_section_intelligence)) {
                // Wake-up Briefing (Gen AI element)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
Text(stringResource(R.string.alarm_detail_briefing_title), fontWeight = FontWeight.Medium)
                                Text(stringResource(R.string.alarm_detail_briefing_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = isBriefingEnabled, onCheckedChange = { enabled -> 
                        if (enabled && isCloudAiEnabled && geminiApiKey.isBlank()) {
                            showCloudAiSetupDialog = true
                        } else {
                            isBriefingEnabled = enabled
                        }
                    })
                }
                
                AnimatedVisibility(visible = isBriefingEnabled, enter = expandVertically(), exit = shrinkVertically()) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.settings_read_aloud_tts), fontWeight = FontWeight.Medium)
                                Text(stringResource(R.string.alarm_detail_tts_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = isTtsEnabled, onCheckedChange = { isTtsEnabled = it })
                        }

                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text(stringResource(R.string.alarm_detail_persona_title), fontWeight = FontWeight.Medium)
                            Text(stringResource(R.string.alarm_detail_persona_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))

                            val personaOptions = listOf<Pair<String, String?>>(
                                stringResource(R.string.alarm_detail_persona_global_default) to null,
                                stringResource(R.string.persona_name_comedian) to "COMEDIAN",
                                stringResource(R.string.persona_name_zen) to "ZEN",
                                stringResource(R.string.persona_name_hypeman) to "HYPEMAN",
                                stringResource(R.string.persona_name_coach) to "COACH",
                                stringResource(R.string.persona_name_surprise) to "SURPRISE"
                            )
                            var personaMenuExpanded by remember { mutableStateOf(false) }
                            val selectedPersonaLabel = personaOptions.find { it.second == aiPersona }?.first
                                ?: personaOptions[0].first

                            ExposedDropdownMenuBox(
                                expanded = personaMenuExpanded,
                                onExpandedChange = { personaMenuExpanded = !personaMenuExpanded },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = selectedPersonaLabel,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = personaMenuExpanded) },
                                    modifier = Modifier.fillMaxWidth().menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = personaMenuExpanded,
                                    onDismissRequest = { personaMenuExpanded = false }
                                ) {
                                    personaOptions.forEach { (optionLabel, optionValue) ->
                                        DropdownMenuItem(
                                            text = { Text(optionLabel) },
                                            onClick = {
                                                aiPersona = optionValue
                                                personaMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stringResource(R.string.settings_briefing_timeout), style = MaterialTheme.typography.bodySmall)
                                Text(stringResource(R.string.settings_seconds_value, briefingTimeoutSeconds), color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = briefingTimeoutSeconds.toFloat(),
                                onValueChange = { briefingTimeoutSeconds = it.toInt() },
                                valueRange = 10f..120f,
                                steps = 11
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                }

                val confirmedBuddies by viewModel.confirmedBuddyNumbers.collectAsState()
                val pendingCodes by viewModel.pendingBuddyCodes.collectAsState()
                val globalBuddies by viewModel.globalBuddies.collectAsState()

                // Accountability Buddy
                AccountabilityBuddyContent(
                    enabled               = buddyEnabled,
                    onEnabledChange       = { buddyEnabled = it },
                    phoneNumber           = buddyPhone,
                    onPhoneNumberChange   = { buddyPhone = it },
                    contactName           = buddyName,
                    onContactNameChange   = { buddyName = it },
                    userName              = buddyUserName,
                    onUserNameChange      = { 
                        buddyUserName = it 
                        viewModel.updateUserName(it)
                    },
                    customMessage         = buddyMessage,
                    onCustomMessageChange = { buddyMessage = it },
                    alertDelayMinutes     = buddyAlertDelay,
                    onAlertDelayChange    = { buddyAlertDelay = it },
                    notifyBuddyOnSet      = notifyBuddyOnSet,
                    onNotifyBuddyOnSetChange      = { notifyBuddyOnSet = it },
                    notifyBuddyOnChangeOrDismiss = notifyBuddyOnChangeOrDismiss,
                    onNotifyBuddyOnChangeDismissChange = { notifyBuddyOnChangeOrDismiss = it },
                    buddyLifecycleSetMessage       = buddyLifecycleSetMessage,
                    onBuddyLifecycleSetChange      = { buddyLifecycleSetMessage = it },
                    buddyLifecycleScheduleChangedMessage = buddyLifecycleScheduleChangedMessage,
                    onBuddyLifecycleScheduleChangedChange = { buddyLifecycleScheduleChangedMessage = it },
                    buddyLifecycleDismissedMessage = buddyLifecycleDismissedMessage,
                    onBuddyLifecycleDismissedChange = { buddyLifecycleDismissedMessage = it },
                    alarmLabel                = label.ifBlank { "your alarm" },
                    buddyLifecycleSchedulePreviewLabel = label.takeIf { it.isNotBlank() },
                    buddyLifecyclePreviewTime       = time,
                    buddyLifecyclePreviewDaysOfWeek = daysOfWeek,
                    confirmedBuddyNumbers = confirmedBuddies,
                    pendingBuddyCodes     = pendingCodes,
                    globalBuddies         = globalBuddies,
                    onSendOptInRequest    = { phone, bName, uName ->
                        viewModel.sendBuddyOptInRequest(phone, bName, uName)
                    },
                    onAddGlobalBuddy      = { name, phone ->
                        viewModel.addGlobalBuddy(name, phone)
                    }
                )
            }

            // ── Save button ──────────────────────────────────────────────
            val coroutineScope = rememberCoroutineScope()
            Button(
                onClick = {
                    val newAlarm = currentAlarm?.copy(
                        time                  = time,
                        label                 = label,
                        isGentleWake          = isGentleWake,
                        crescendoDurationMinutes = crescendoDuration,
                        buddyPhoneNumber      = if (buddyEnabled) buddyPhone else null,
                        buddyAlertDelayMinutes = buddyAlertDelay,
                        notifyBuddyOnSet      = buddyEnabled && notifyBuddyOnSet,
                        notifyBuddyOnChangeOrDismiss = buddyEnabled && notifyBuddyOnChangeOrDismiss,
                        buddyName             = if (buddyEnabled) buddyName.ifBlank { null } else null,
                        userName              = buddyUserName.ifBlank { null },
                        buddyMessage          = buddyMessage.ifBlank { null },
                        buddyLifecycleSetMessage = if (buddyEnabled) buddyLifecycleSetMessage.ifBlank { null } else null,
                        buddyLifecycleScheduleChangedMessage = if (buddyEnabled) buddyLifecycleScheduleChangedMessage.ifBlank { null } else null,
                        buddyLifecycleDismissedMessage = if (buddyEnabled) buddyLifecycleDismissedMessage.ifBlank { null } else null,
                        daysOfWeek            = daysOfWeek,
                        mathDifficulty        = mathDifficulty,
                        smileToDismiss        = smileToDismiss,
                        snoozeDurationMinutes = snoozeDuration,
                        isBriefingEnabled     = isBriefingEnabled,
                        aiPersona             = aiPersona,
                        isTtsEnabled          = isTtsEnabled,
                        isEvasiveSnooze       = isEvasiveSnooze,
                        evasiveSnoozesBeforeMoving = evasiveSnoozesBeforeMoving,
                        soundUri              = soundUri,
                        isSmoothFadeOut       = isSmoothFadeOut,
                        isVibrate             = isVibrate,
                        isSoundEnabled        = isSoundEnabled,
                        isSmartWakeupEnabled  = isSmartWakeupEnabled,
                        isVoiceChallengeEnabled = isVoiceChallengeEnabled,
                        wakeupCheckDelayMinutes = wakeupCheckDelayMinutes,
                        wakeupCheckTimeoutSeconds = wakeupCheckTimeoutSeconds,
                        briefingTimeoutSeconds = briefingTimeoutSeconds
                    ) ?: Alarm(
                        time                  = time,
                        label                 = label,
                        isGentleWake          = isGentleWake,
                        crescendoDurationMinutes = crescendoDuration,
                        buddyPhoneNumber      = if (buddyEnabled) buddyPhone else null,
                        buddyAlertDelayMinutes = buddyAlertDelay,
                        notifyBuddyOnSet      = buddyEnabled && notifyBuddyOnSet,
                        notifyBuddyOnChangeOrDismiss = buddyEnabled && notifyBuddyOnChangeOrDismiss,
                        buddyName             = if (buddyEnabled) buddyName.ifBlank { null } else null,
                        userName              = buddyUserName.ifBlank { null },
                        buddyMessage          = buddyMessage.ifBlank { null },
                        buddyLifecycleSetMessage = if (buddyEnabled) buddyLifecycleSetMessage.ifBlank { null } else null,
                        buddyLifecycleScheduleChangedMessage = if (buddyEnabled) buddyLifecycleScheduleChangedMessage.ifBlank { null } else null,
                        buddyLifecycleDismissedMessage = if (buddyEnabled) buddyLifecycleDismissedMessage.ifBlank { null } else null,
                        daysOfWeek            = daysOfWeek,
                        mathDifficulty        = mathDifficulty,
                        smileToDismiss        = smileToDismiss,
                        snoozeDurationMinutes = snoozeDuration,
                        isBriefingEnabled     = isBriefingEnabled,
                        aiPersona             = aiPersona,
                        isTtsEnabled          = isTtsEnabled,
                        isEvasiveSnooze       = isEvasiveSnooze,
                        evasiveSnoozesBeforeMoving = evasiveSnoozesBeforeMoving,
                        soundUri              = soundUri,
                        isVibrate             = isVibrate,
                        isSoundEnabled        = isSoundEnabled,
                        isSmartWakeupEnabled  = isSmartWakeupEnabled,
                        isVoiceChallengeEnabled = isVoiceChallengeEnabled,
                        wakeupCheckDelayMinutes = wakeupCheckDelayMinutes,
                        wakeupCheckTimeoutSeconds = wakeupCheckTimeoutSeconds,
                        briefingTimeoutSeconds = briefingTimeoutSeconds
                    )
                    viewModel.addAlarm(newAlarm)
                    onNavigateUp()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(stringResource(R.string.alarm_detail_btn_save_alarm), fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // Time picker dialog — state is seeded from current `time` at open-time, so
    // editing an existing alarm always shows its saved time rather than "now"
    val tps = timePickerState
    if (showTimePicker && tps != null) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.alarm_detail_set_time)) },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = tps)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    time = LocalTime.of(tps.hour, tps.minute)
                    showTimePicker = false
                }) { Text(stringResource(R.string.btn_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.btn_cancel)) }
            }
        )
    }

    if (showCloudAiSetupDialog) {
        CloudAiSetupDialog(
            currentKey = geminiApiKey,
            onDismiss = { showCloudAiSetupDialog = false },
            onSave = { key ->
                viewModel.updateGeminiApiKey(key)
                viewModel.updateCloudAiEnabled(true)
                isBriefingEnabled = true
                showCloudAiSetupDialog = false
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Section card wrapper
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SectionCard(
    emoji: String,
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(emoji, fontSize = 18.sp)
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            content()
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Day selector — Sunday-first, 2-letter abbreviations, quick-select row
// ─────────────────────────────────────────────────────────────────────────────

// ImprovedDaySelector moved to AlarmComponents.kt

// ─────────────────────────────────────────────────────────────────────────────
// Snooze duration chips
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnoozeChips(selectedMinutes: Int, onSelected: (Int) -> Unit) {
    // This function is still here for backwards compatibility, but not used in the UI anymore
}

// ─────────────────────────────────────────────────────────────────────────────
// Math difficulty chips
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathDifficultyChips(difficulty: Int, onSelected: (Int) -> Unit) {
    val options = listOf(1 to "Easy", 2 to "Medium", 3 to "Hard")
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
    ) {
        options.forEach { (level, label) ->
            Surface(
                selected = difficulty == level,
                onClick = { onSelected(level) },
                shape = RoundedCornerShape(8.dp),
                color = if (difficulty == level) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                border = if (difficulty == level) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.weight(1f).height(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (difficulty == level) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Accountability Buddy card (unchanged logic, kept here)
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountabilityBuddyContent(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    contactName: String,
    onContactNameChange: (String) -> Unit,
    userName: String,
    onUserNameChange: (String) -> Unit,
    customMessage: String,
    onCustomMessageChange: (String) -> Unit,
    alertDelayMinutes: Int,
    onAlertDelayChange: (Int) -> Unit,
    notifyBuddyOnSet: Boolean,
    onNotifyBuddyOnSetChange: (Boolean) -> Unit,
    notifyBuddyOnChangeOrDismiss: Boolean,
    onNotifyBuddyOnChangeDismissChange: (Boolean) -> Unit,
    buddyLifecycleSetMessage: String,
    onBuddyLifecycleSetChange: (String) -> Unit,
    buddyLifecycleScheduleChangedMessage: String,
    onBuddyLifecycleScheduleChangedChange: (String) -> Unit,
    buddyLifecycleDismissedMessage: String,
    onBuddyLifecycleDismissedChange: (String) -> Unit,
    alarmLabel: String,
    /** Used for localized lifecycle SMS starter text when label is unset; misses card still uses [alarmLabel] for preview. */
    buddyLifecycleSchedulePreviewLabel: String? = null,
    buddyLifecyclePreviewTime: LocalTime,
    buddyLifecyclePreviewDaysOfWeek: List<Int> = emptyList(),
    confirmedBuddyNumbers: Set<String>,
    pendingBuddyCodes: Set<String>,
    globalBuddies: Set<String>,
    onSendOptInRequest: (String, String?, String?) -> Unit,
    onAddGlobalBuddy: (String, String) -> Unit
) {
    val context = LocalContext.current
    val smsPermissions = listOf(Manifest.permission.SEND_SMS, Manifest.permission.RECEIVE_SMS)
    var hasSmsPermissions by remember {
        mutableStateOf(
            smsPermissions.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }
    // SMS rationale dialog: show this BEFORE the system permission dialog
    var showSmsRationale by remember { mutableStateOf(false) }

    // Derive status from ViewModel flows
    val normalizedPhone = phoneNumber.replace(Regex("[^\\d+]"), "")
    val isConfirmed = confirmedBuddyNumbers.any { it.replace(Regex("[^\\d+]"), "").endsWith(normalizedPhone) || normalizedPhone.endsWith(it.replace(Regex("[^\\d+]"), "")) }
    val pendingEntry = pendingBuddyCodes.find { it.replace(Regex("[^\\d+]"), "").endsWith(normalizedPhone) || normalizedPhone.endsWith(it.replace(Regex("[^\\d+]"), "")) }
    val pendingCode = pendingEntry?.split(":")?.getOrNull(0)

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasSmsPermissions = result.values.all { it }
        if (hasSmsPermissions) onEnabledChange(true)
    }

    var cooldownRemaining by remember { mutableIntStateOf(0) }

    LaunchedEffect(cooldownRemaining) {
        if (cooldownRemaining > 0) {
            kotlinx.coroutines.delay(1000)
            cooldownRemaining--
        }
    }

    // SMS rationale dialog
    if (showSmsRationale) {
        AlertDialog(
            onDismissRequest = { showSmsRationale = false },
            title = { Text(stringResource(R.string.alarm_detail_sms_permission_title)) },
            text = {
                Text(
                    "LemurLoop needs to send and receive SMS messages on your behalf to:\n\n" +
                    "• Invite your buddy to opt in as your accountability partner\n" +
                    "• Detect their confirmation code automatically\n" +
                    "• Alert them if you miss an alarm\n\n" +
                    "You control when messages are sent. No spam, ever."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSmsRationale = false
                    smsPermissionLauncher.launch(smsPermissions.toTypedArray())
                }) { Text(stringResource(R.string.alarm_detail_allow_sms)) }
            },
            dismissButton = {
                TextButton(onClick = { showSmsRationale = false }) { Text(stringResource(R.string.alarm_detail_not_now)) }
            }
        )
    }


    val whoForSms = userName.ifBlank { stringResource(R.string.buddy_invite_default_user) }
    val alarmDescForSms = alarmLabel.takeIf { it.isNotBlank() } ?: stringResource(R.string.alarm_default_label)
    val missedBuiltInBody = stringResource(R.string.buddy_missed_alarm_sms, whoForSms, alarmDescForSms)
    val trustFooterLine = stringResource(R.string.buddy_sms_trust_footer).trim()
    val hasContact = contactName.isNotBlank()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.alarm_detail_accountability_buddy), fontWeight = FontWeight.Medium)
                Text(
                    if (hasContact && enabled) contactName else "Text someone if you miss this alarm",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasContact && enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = { shouldEnable ->
                    if (shouldEnable) {
                        if (hasSmsPermissions) {
                            onEnabledChange(true)
                        } else {
                            // Show rationale BEFORE the system dialog
                            showSmsRationale = true
                        }
                    } else {
                        onEnabledChange(false)
                    }
                }
            )
        }

        AnimatedVisibility(visible = enabled, enter = expandVertically(), exit = shrinkVertically()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                var showBuddySelection by remember { mutableStateOf(false) }

                if (contactName.isBlank() && phoneNumber.isBlank()) {
                    OutlinedButton(
                        onClick = { showBuddySelection = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.buddy_dialog_title_select))
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(contactName, fontWeight = FontWeight.Bold)
                                Text(phoneNumber, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { onContactNameChange(""); onPhoneNumberChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.alarm_detail_buddy_clear_content_desc))
                            }
                        }
                    }
                    
                    TextButton(
                        onClick = { showBuddySelection = true },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(stringResource(R.string.buddy_btn_change))
                    }
                }

                if (showBuddySelection) {
                    BuddySelectionDialog(
                        onDismiss = { showBuddySelection = false },
                        onBuddySelected = { name, phone ->
                            onContactNameChange(name)
                            onPhoneNumberChange(phone)
                            // If it's a new buddy (not in the list yet), it will be added in the parent/ViewModel
                            // via the callback
                            onAddGlobalBuddy(name, phone)
                            showBuddySelection = false
                        },
                        globalBuddies = globalBuddies
                    )
                }

                OutlinedTextField(
                    value         = phoneNumber,
                    onValueChange = onPhoneNumberChange,
                    label         = { Text(if (hasContact) stringResource(R.string.buddy_dialog_field_phone) else stringResource(R.string.alarm_detail_buddy_field_phone_or_type)) },
                    placeholder   = { Text(stringResource(R.string.alarm_detail_buddy_hint_phone)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value         = userName,
                    onValueChange = onUserNameChange,
                    label         = { Text(stringResource(R.string.alarm_detail_buddy_field_user_name)) },
                    placeholder   = { Text(stringResource(R.string.alarm_detail_buddy_hint_user_name)) },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = customMessage.ifBlank { missedBuiltInBody },
                    onValueChange = { typed ->
                        onCustomMessageChange(if (typed == missedBuiltInBody) "" else typed)
                    },
                    label = { Text(stringResource(R.string.alarm_detail_buddy_field_message)) },
                    supportingText = {
                        Text(
                            stringResource(R.string.alarm_detail_buddy_message_hint),
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    stringResource(R.string.alarm_detail_buddy_trust_footer_lifecycle, trustFooterLine),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.alarm_detail_buddy_alert_after), style = MaterialTheme.typography.bodyMedium)
                    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(
                            text     = stringResource(R.string.alarm_detail_buddy_unit_min, alertDelayMinutes),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style    = MaterialTheme.typography.labelLarge,
                            color    = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Slider(
                    value         = alertDelayMinutes.toFloat(),
                    onValueChange = { onAlertDelayChange(it.toInt()) },
                    valueRange    = 1f..30f,
                    steps         = 29
                )

                if (phoneNumber.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.buddy_notify_on_set), fontWeight = FontWeight.Medium)
                            Text(stringResource(R.string.buddy_notify_on_set_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = notifyBuddyOnSet, onCheckedChange = onNotifyBuddyOnSetChange)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.buddy_notify_on_change_dismiss), fontWeight = FontWeight.Medium)
                            Text(stringResource(R.string.buddy_notify_on_change_dismiss_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = notifyBuddyOnChangeOrDismiss, onCheckedChange = onNotifyBuddyOnChangeDismissChange)
                    }

                    val lifecycleLbl = buddyLifecycleSchedulePreviewLabel
                    val previewHeadsUp = remember(userName, lifecycleLbl, buddyLifecyclePreviewTime, buddyLifecyclePreviewDaysOfWeek) {
                        BuddyLifecycleSmsPreview.builtInHeadsUp(
                            context,
                            userName.takeIf { it.isNotBlank() },
                            lifecycleLbl,
                            buddyLifecyclePreviewTime,
                            buddyLifecyclePreviewDaysOfWeek
                        )
                    }
                    val previewChanged = remember(userName, lifecycleLbl, buddyLifecyclePreviewTime, buddyLifecyclePreviewDaysOfWeek) {
                        BuddyLifecycleSmsPreview.builtInScheduleChanged(
                            context,
                            userName.takeIf { it.isNotBlank() },
                            lifecycleLbl,
                            buddyLifecyclePreviewTime,
                            buddyLifecyclePreviewDaysOfWeek
                        )
                    }
                    val previewDismissed = remember(userName, lifecycleLbl) {
                        BuddyLifecycleSmsPreview.builtInDismissed(
                            context,
                            userName.takeIf { it.isNotBlank() },
                            lifecycleLbl
                        )
                    }
                    val headsUpShown = buddyLifecycleSetMessage.ifBlank { previewHeadsUp }
                    val scheduleShown = buddyLifecycleScheduleChangedMessage.ifBlank { previewChanged }
                    val dismissedShown = buddyLifecycleDismissedMessage.ifBlank { previewDismissed }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        stringResource(R.string.buddy_lifecycle_templates_section_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        stringResource(R.string.buddy_lifecycle_templates_section_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = headsUpShown,
                        onValueChange = { typed ->
                            onBuddyLifecycleSetChange(if (typed == previewHeadsUp) "" else typed)
                        },
                        label = { Text(stringResource(R.string.buddy_lifecycle_heads_up_message_label)) },
                        supportingText = { Text(stringResource(R.string.buddy_lifecycle_heads_up_message_hint)) },
                        minLines = 2,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            stringResource(R.string.buddy_lifecycle_templates_changed_dismiss_heading),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    OutlinedTextField(
                        value = scheduleShown,
                        onValueChange = { typed ->
                            onBuddyLifecycleScheduleChangedChange(if (typed == previewChanged) "" else typed)
                        },
                        label = { Text(stringResource(R.string.buddy_lifecycle_schedule_changed_message_label)) },
                        supportingText = { Text(stringResource(R.string.buddy_lifecycle_schedule_changed_message_hint)) },
                        minLines = 2,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = dismissedShown,
                        onValueChange = { typed ->
                            onBuddyLifecycleDismissedChange(if (typed == previewDismissed) "" else typed)
                        },
                        label = { Text(stringResource(R.string.buddy_lifecycle_dismissed_message_label)) },
                        supportingText = { Text(stringResource(R.string.buddy_lifecycle_dismissed_message_hint)) },
                        minLines = 2,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                if (!hasSmsPermissions) {
                    Text(
                        stringResource(R.string.alarm_detail_buddy_permissions_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // Buddy opt-in section — shown when phone number is entered
                if (phoneNumber.isNotBlank() && hasSmsPermissions) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    isConfirmed -> stringResource(R.string.alarm_detail_buddy_status_confirmed)
                                    pendingCode != null -> stringResource(R.string.alarm_detail_buddy_status_awaiting_code, pendingCode)
                                    else -> stringResource(R.string.alarm_detail_buddy_status_notify)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = when {
                                    isConfirmed -> MaterialTheme.colorScheme.primary
                                    pendingCode != null -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = when {
                                    isConfirmed -> stringResource(R.string.alarm_detail_buddy_desc_confirmed)
                                    pendingCode != null -> stringResource(R.string.alarm_detail_buddy_desc_awaiting_code)
                                    else -> stringResource(R.string.alarm_detail_buddy_desc_notify)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(R.string.buddy_opt_in_help_footer),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        if (!isConfirmed && pendingCode == null) {
                            OutlinedButton(
                                onClick = {
                                    if (cooldownRemaining == 0) {
                                        onSendOptInRequest(phoneNumber, contactName, userName)
                                        // Auto-save to global buddies if not already there
                                        if (globalBuddies.none { it.endsWith("|$phoneNumber") }) {
                                            onAddGlobalBuddy(contactName.ifBlank { "Buddy" }, phoneNumber)
                                        }
                                        cooldownRemaining = 30
                                    }
                                },
                                enabled = cooldownRemaining == 0,
                                modifier = Modifier.padding(start = 12.dp)
                            ) {
                                Text(if (cooldownRemaining > 0) stringResource(R.string.wizard_wait_seconds, cooldownRemaining) else stringResource(R.string.btn_add))
                            }
                        } else if (pendingCode != null) {
                            TextButton(
                                onClick = {
                                    if (cooldownRemaining == 0) {
                                        onSendOptInRequest(phoneNumber, contactName, userName)
                                        cooldownRemaining = 30
                                    }
                                },
                                enabled = cooldownRemaining == 0,
                                modifier = Modifier.padding(start = 12.dp)
                            ) {
                                Text(if (cooldownRemaining > 0) stringResource(R.string.wizard_wait_seconds, cooldownRemaining) else stringResource(R.string.alarm_detail_buddy_btn_resend), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// Legacy DaySelector kept for backward compatibility (not used in new screen)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun DaySelector(selectedDays: List<Int>, onSelectionChanged: (List<Int>) -> Unit) {
    ImprovedDaySelector(selectedDays = selectedDays, weekendDays = setOf(6, 7), onSelectionChanged = onSelectionChanged)
}

/** Helper data class to capture the state of an alarm for change detection */
private data class AlarmStateSnapshot(
    val time: LocalTime,
    val label: String,
    val isGentleWake: Boolean,
    val buddyPhone: String,
    val buddyName: String,
    val buddyUserName: String,
    val buddyMessage: String,
    val buddyLifecycleSetMessage: String,
    val buddyLifecycleScheduleChangedMessage: String,
    val buddyLifecycleDismissedMessage: String,
    val buddyEnabled: Boolean,
    val buddyAlertDelay: Int,
    val notifyBuddyOnSet: Boolean,
    val notifyBuddyOnChangeOrDismiss: Boolean,
    val daysOfWeek: List<Int>,
    val mathDifficulty: Int,
    val mathProblemCount: Int,
    val mathGraduallyIncreaseDifficulty: Boolean,
    val mathEnabled: Boolean,
    val smileToDismiss: Boolean,
    val smileFallbackMethod: String,
    val snoozeDuration: Int,
    val isSnoozeEnabled: Boolean,
    val crescendoDuration: Int,
    val isBriefingEnabled: Boolean,
    val aiPersona: String?,
    val isTtsEnabled: Boolean,
    val isEvasiveSnooze: Boolean,
    val evasiveSnoozesBeforeMoving: Int,
    val isSmoothFadeOut: Boolean,
    val isVibrate: Boolean,
    val isSoundEnabled: Boolean,
    val soundUri: String?,
    val isSmartWakeupEnabled: Boolean,
    val wakeupCheckDelayMinutes: Int,
    val wakeupCheckTimeoutSeconds: Int,
    val briefingTimeoutSeconds: Int,
    val vibrationPattern: String,
    val vibrationCrescendoStartGapSeconds: Int,
    val isVoiceChallengeEnabled: Boolean
)
