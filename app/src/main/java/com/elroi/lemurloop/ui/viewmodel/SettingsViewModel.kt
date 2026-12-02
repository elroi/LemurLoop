package com.elroi.lemurloop.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elroi.lemurloop.domain.lemurdigits.FigurativeDigitSizeStep
import com.elroi.lemurloop.domain.lemurdigits.FigurativeDigitsConfig
import com.elroi.lemurloop.domain.manager.SettingsManager
import com.elroi.lemurloop.domain.manager.AlarmDefaults
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import java.util.Locale
import javax.inject.Inject
import com.elroi.lemurloop.domain.manager.GeminiManager
import com.elroi.lemurloop.domain.manager.GeminiNanoStatus
import com.elroi.lemurloop.domain.manager.DemoAlarmSeeder
import android.content.ClipboardManager
import android.content.Context
import com.elroi.lemurloop.util.BriefingUtils
import com.elroi.lemurloop.domain.repository.AppDataRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import com.elroi.lemurloop.domain.manager.SettingSearchItem
import com.elroi.lemurloop.domain.manager.SettingsSearchRegistry
import com.elroi.lemurloop.domain.manager.searchSettings
import com.elroi.lemurloop.domain.manager.SettingSearchTarget
import com.elroi.lemurloop.R

/**
 * Toast message for UI to show via [android.content.Context.getString].
 * Use [resId] and [formatArgs] so toasts can be localized.
 */
data class ToastMessage(val resId: Int, val formatArgs: Array<out Any> = emptyArray())

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsManager: SettingsManager,
    private val geminiManager: GeminiManager,
    private val briefingGenerator: com.elroi.lemurloop.domain.generator.BriefingGenerator,
    private val localLLMManager: com.elroi.lemurloop.domain.manager.LocalLLMManager,
    private val appDataRepository: AppDataRepository,
    private val ttsManager: com.elroi.lemurloop.domain.manager.TtsEngine,
    private val cloudTtsEngine: com.elroi.lemurloop.data.local.GoogleCloudTtsEngine,
    private val demoAlarmSeeder: DemoAlarmSeeder
) : ViewModel() {

    private val _draftLocation = MutableStateFlow("")
    val location = _draftLocation.asStateFlow()

    private val _draftIsCelsius = MutableStateFlow(true)
    val isCelsius = _draftIsCelsius.asStateFlow()

    private val _draftIsAutoLocation = MutableStateFlow(false)
    val isAutoLocation = _draftIsAutoLocation.asStateFlow()

    private val _draftAlarmDefaults = MutableStateFlow(AlarmDefaults())
    val alarmDefaults = _draftAlarmDefaults.asStateFlow()

    private val _draftGeminiApiKey = MutableStateFlow("")
    val geminiApiKey = _draftGeminiApiKey.asStateFlow()

    private val _draftIsCloudAiEnabled = MutableStateFlow(false)
    val isCloudAiEnabled = _draftIsCloudAiEnabled.asStateFlow()

    private val _draftCloudTtsApiKey = MutableStateFlow("")
    val cloudTtsApiKey = _draftCloudTtsApiKey.asStateFlow()

    private val _draftIsCloudTtsEnabled = MutableStateFlow(false)
    val isCloudTtsEnabled = _draftIsCloudTtsEnabled.asStateFlow()

    private val _draftPreferredAiTier = MutableStateFlow("STANDARD")
    val preferredAiTier = _draftPreferredAiTier.asStateFlow()

    private val _isAdvancedAiSupported = MutableStateFlow(GeminiNanoStatus.CHECKING)
    val isAdvancedAiSupported = _isAdvancedAiSupported.asStateFlow()

    private val _draftAiFallbackOrder = MutableStateFlow("CLOUD_THEN_LOCAL")
    val aiFallbackOrder = _draftAiFallbackOrder.asStateFlow()

    private val _message = MutableSharedFlow<ToastMessage>()
    val message = _message.asSharedFlow()

    private val _previewBriefingScript = MutableStateFlow<String?>(null)
    val previewBriefingScript = _previewBriefingScript.asStateFlow()

    // Quick Gemini brain test status (lean health check, separate from full pipeline test)
    private val _briefingBrainTestResult = MutableStateFlow<String?>(null)
    val briefingBrainTestResult: StateFlow<String?> = _briefingBrainTestResult.asStateFlow()

    private val _briefingBrainTesting = MutableStateFlow(false)
    val briefingBrainTesting: StateFlow<Boolean> = _briefingBrainTesting.asStateFlow()

    private val _draftAlarmCreationStyle = MutableStateFlow("WIZARD")
    val alarmCreationStyle = _draftAlarmCreationStyle.asStateFlow()

    val userName: StateFlow<String> = alarmDefaults.map { it.briefingUserName }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _isKeyValidating = MutableStateFlow(false)
    val isKeyValidating = _isKeyValidating.asStateFlow()

    private val _keyValidationResult = MutableStateFlow<Boolean?>(null)
    val keyValidationResult = _keyValidationResult.asStateFlow()

    private val _keyValidationError = MutableStateFlow<String?>(null)
    val keyValidationError = _keyValidationError.asStateFlow()

    private val _isCloudTtsKeyTesting = MutableStateFlow(false)
    val isCloudTtsKeyTesting = _isCloudTtsKeyTesting.asStateFlow()

    private val _cloudTtsKeyTestResult = MutableStateFlow<String?>(null)
    val cloudTtsKeyTestResult: StateFlow<String?> = _cloudTtsKeyTestResult.asStateFlow()

    private val _detectedClipboardKey = MutableStateFlow<String?>(null)
    val detectedClipboardKey = _detectedClipboardKey.asStateFlow()

    private val _isBriefingGenerating = MutableStateFlow(false)
    val isBriefingGenerating = _isBriefingGenerating.asStateFlow()

    private val _isPreviewingPersonaVoice = MutableStateFlow(false)
    val isPreviewingPersonaVoice = _isPreviewingPersonaVoice.asStateFlow()

    val generatingProgress = com.elroi.lemurloop.domain.manager.BriefingStateManager.briefingState
        .map { (it as? com.elroi.lemurloop.domain.manager.BriefingState.Generating)?.message ?: "Generating..." }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Generating...")

    val briefingStatus = settingsManager.lastGenStatusFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "waiting:pending")
    val liveHealth = com.elroi.lemurloop.domain.manager.BriefingStateManager.liveHealth
    
    val combinedHealthStatus = combine(briefingStatus, isBriefingGenerating, liveHealth) { persistent, generating, live ->
        if (generating && live.isNotEmpty()) {
            val parts = persistent.split("|").associate { 
                val kv = it.split(":")
                kv[0] to (kv.getOrNull(1) ?: "unknown")
            }.toMutableMap()
            
            live.forEach { (k, v) -> parts[k] = v }
            parts.map { "${it.key}:${it.value}" }.joinToString("|")
        } else {
            persistent
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "waiting:pending")

    val briefingError = settingsManager.lastGenErrorFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val lastBriefingScript = settingsManager.lastBriefingScriptFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _expandedSections = MutableStateFlow<Set<String>>(emptySet())
    val expandedSections = _expandedSections.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SettingSearchItem>>(emptyList())
    val searchResults: StateFlow<List<SettingSearchItem>> = _searchResults.asStateFlow()

    val isSearching: StateFlow<Boolean> = searchQuery
        .map { it.isNotBlank() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _events = MutableSharedFlow<SettingsUiEvent>()
    val events = _events.asSharedFlow()

    fun toggleSection(sectionId: String) {
        _expandedSections.value = if (_expandedSections.value.contains(sectionId)) {
            _expandedSections.value - sectionId
        } else {
            _expandedSections.value + sectionId
        }
    }

    fun openSection(sectionId: String) {
        _expandedSections.value = _expandedSections.value + sectionId
    }

    val globalBuddies: StateFlow<Set<String>> = settingsManager.globalBuddiesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val confirmedBuddyNumbers: StateFlow<Set<String>> = settingsManager.confirmedBuddyNumbersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val appLanguage: StateFlow<String> = settingsManager.appLanguageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "system")

    /** Live toggle; missing-key / cold start uses [FigurativeDigitsConfig.DEFAULT_ENABLED]. Not part of Save draft. */
    val isFigurativeLemurDigitsEnabled: StateFlow<Boolean> =
        settingsManager.isFigurativeLemurDigitsEnabledFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FigurativeDigitsConfig.DEFAULT_ENABLED)

    /** Live size step; applied only when figurative digits are ON. Not part of Save draft. */
    val figurativeLemurDigitSizeStep: StateFlow<FigurativeDigitSizeStep> =
        settingsManager.figurativeLemurDigitSizeStepFlow
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                FigurativeDigitSizeStep.Default
            )

    fun updateIsFigurativeLemurDigitsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.saveIsFigurativeLemurDigitsEnabled(enabled)
        }
    }

    fun updateFigurativeLemurDigitSizeStep(step: FigurativeDigitSizeStep) {
        viewModelScope.launch {
            settingsManager.saveFigurativeLemurDigitSizeStep(step)
        }
    }

    fun setAppLanguage(value: String) {
        viewModelScope.launch {
            settingsManager.setAppLanguage(value)
        }
    }

    /**
     * Persists the app language and completes only after DataStore has written.
     * Use this before restarting the activity so attachBaseContext reads the new value.
     */
    suspend fun setAppLanguageAndAwait(value: String) {
        settingsManager.setAppLanguage(value)
    }

    // Original values to detect changes
    private val _originalLocation = MutableStateFlow("")
    private val _originalIsCelsius = MutableStateFlow(true)
    private val _originalIsAutoLocation = MutableStateFlow(false)
    private val _originalAlarmDefaults = MutableStateFlow(AlarmDefaults())
    private val _originalGeminiApiKey = MutableStateFlow("")
    private val _originalIsCloudAiEnabled = MutableStateFlow(false)
    private val _originalCloudTtsApiKey = MutableStateFlow("")
    private val _originalIsCloudTtsEnabled = MutableStateFlow(false)
    private val _originalPreferredAiTier = MutableStateFlow("STANDARD")
    private val _originalAiFallbackOrder = MutableStateFlow("CLOUD_THEN_LOCAL")
    private val _originalAlarmCreationStyle = MutableStateFlow("WIZARD")

    val hasChanges: StateFlow<Boolean> = combine(
        listOf(
            _draftLocation, _originalLocation,
            _draftIsCelsius, _originalIsCelsius,
            _draftIsAutoLocation, _originalIsAutoLocation,
            _draftAlarmDefaults, _originalAlarmDefaults,
            _draftGeminiApiKey, _originalGeminiApiKey,
            _draftIsCloudAiEnabled, _originalIsCloudAiEnabled,
            _draftCloudTtsApiKey, _originalCloudTtsApiKey,
            _draftIsCloudTtsEnabled, _originalIsCloudTtsEnabled,
            _draftPreferredAiTier, _originalPreferredAiTier,
            _draftAiFallbackOrder, _originalAiFallbackOrder,
            _draftAlarmCreationStyle, _originalAlarmCreationStyle
        )
    ) { args ->
        val loc = args[0] as String
        val oLoc = args[1] as String
        val cel = args[2] as Boolean
        val oCel = args[3] as Boolean
        val auto = args[4] as Boolean
        val oAuto = args[5] as Boolean
        val def = args[6] as AlarmDefaults
        val oDef = args[7] as AlarmDefaults
        val gemini = args[8] as String
        val oGemini = args[9] as String
        val cloud = args[10] as Boolean
        val oCloud = args[11] as Boolean
        val cloudApi = args[12] as String
        val oCloudApi = args[13] as String
        val cloudTts = args[14] as Boolean
        val oCloudTts = args[15] as Boolean
        val tier = args[16] as String
        val oTier = args[17] as String
        val order = args[18] as String
        val oOrder = args[19] as String
        val style = args[20] as String
        val oStyle = args[21] as String
        loc != oLoc ||
            cel != oCel ||
            auto != oAuto ||
            def != oDef ||
            gemini != oGemini ||
            cloud != oCloud ||
            cloudApi != oCloudApi ||
            cloudTts != oCloudTts ||
            tier != oTier ||
            order != oOrder ||
            style != oStyle
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        // Initialize original values from flow, but only update drafts once to avoid race conditions
        // where a DataStore write triggers an emission that overwrites the user's manual changes
        // while they are interacting with the UI.
        viewModelScope.launch {
            settingsManager.locationFlow.collectLatest { valValue ->
                _originalLocation.value = valValue
                if (_draftLocation.value == "") _draftLocation.value = valValue
            }
        }
        viewModelScope.launch {
            settingsManager.isCelsiusFlow.collectLatest { valValue ->
                val prevOriginal = _originalIsCelsius.value
                _originalIsCelsius.value = valValue
                // Only update draft if it hasn't been touched by user (draft matches old original)
                if (_draftIsCelsius.value == prevOriginal) {
                    _draftIsCelsius.value = valValue
                }
            }
        }
        viewModelScope.launch {
            settingsManager.isAutoLocationFlow.collectLatest { valValue ->
                val prevOriginal = _originalIsAutoLocation.value
                _originalIsAutoLocation.value = valValue
                if (_draftIsAutoLocation.value == prevOriginal) {
                    _draftIsAutoLocation.value = valValue
                }
            }
        }
        viewModelScope.launch {
            settingsManager.alarmDefaultsFlow.collectLatest { valValue ->
                val prevOriginal = _originalAlarmDefaults.value
                _originalAlarmDefaults.value = valValue
                if (_draftAlarmDefaults.value == prevOriginal) {
                    _draftAlarmDefaults.value = valValue
                }
            }
        }
        viewModelScope.launch {
            settingsManager.geminiApiKeyFlow.collectLatest { valValue ->
                val prevOriginal = _originalGeminiApiKey.value
                _originalGeminiApiKey.value = valValue
                if (_draftGeminiApiKey.value == prevOriginal) {
                    _draftGeminiApiKey.value = valValue
                }
            }
        }
        viewModelScope.launch {
            settingsManager.isCloudAiEnabledFlow.collectLatest { valValue ->
                val prevOriginal = _originalIsCloudAiEnabled.value
                _originalIsCloudAiEnabled.value = valValue
                if (_draftIsCloudAiEnabled.value == prevOriginal) {
                    _draftIsCloudAiEnabled.value = valValue
                }
            }
        }
        viewModelScope.launch {
            settingsManager.preferredAiTierFlow.collectLatest { valValue ->
                val prevOriginal = _originalPreferredAiTier.value
                _originalPreferredAiTier.value = valValue
                if (_draftPreferredAiTier.value == prevOriginal) {
                    _draftPreferredAiTier.value = valValue
                }
            }
        }
        viewModelScope.launch {
            settingsManager.aiFallbackOrderFlow.collectLatest { valValue ->
                val prevOriginal = _originalAiFallbackOrder.value
                _originalAiFallbackOrder.value = valValue
                if (_draftAiFallbackOrder.value == prevOriginal) {
                    _draftAiFallbackOrder.value = valValue
                }
            }
        }
        viewModelScope.launch {
            settingsManager.alarmCreationStyleFlow.collectLatest { valValue ->
                val prevOriginal = _originalAlarmCreationStyle.value
                _originalAlarmCreationStyle.value = valValue
                if (_draftAlarmCreationStyle.value == prevOriginal) {
                    _draftAlarmCreationStyle.value = valValue
                }
            }
        }
        viewModelScope.launch {
            settingsManager.cloudTtsApiKeyFlow.collectLatest { valValue ->
                val prevOriginal = _originalCloudTtsApiKey.value
                _originalCloudTtsApiKey.value = valValue
                if (_draftCloudTtsApiKey.value == prevOriginal) {
                    _draftCloudTtsApiKey.value = valValue
                }
            }
        }
        viewModelScope.launch {
            settingsManager.isCloudTtsEnabledFlow.collectLatest { valValue ->
                val prevOriginal = _originalIsCloudTtsEnabled.value
                _originalIsCloudTtsEnabled.value = valValue
                if (_draftIsCloudTtsEnabled.value == prevOriginal) {
                    _draftIsCloudTtsEnabled.value = valValue
                }
            }
        }
        
        // Hardware support check for Gemini Nano — use lightweight file check only.
        // DO NOT call localLLMManager.checkStatus() here: it loads the native Gemma model
        // into memory which crashes (SIGABRT) when concurrent API calls touch it.
        viewModelScope.launch {
            val modelExists = localLLMManager.isModelDownloaded()
            _isAdvancedAiSupported.value = if (modelExists) {
                GeminiNanoStatus.SUPPORTED
            } else {
                GeminiNanoStatus.DOWNLOAD_REQUIRED
            }
        }
    }

    fun updateLocation(newLocation: String) {
        _draftLocation.value = newLocation
    }

    fun updateIsCelsius(celsius: Boolean) {
        _draftIsCelsius.value = celsius
    }

    fun updateIsAutoLocation(isAuto: Boolean, context: android.content.Context? = null) {
        _draftIsAutoLocation.value = isAuto
        if (isAuto && context != null) {
            viewModelScope.launch {
                fetchAndSaveCurrentLocation(context)
            }
        }
    }

    fun updateAlarmDefaults(defaults: AlarmDefaults) {
        _draftAlarmDefaults.value = defaults
    }

    /** Call after calendar permission is granted to enable Include calendar in briefing. */
    fun enableBriefingIncludeCalendar() {
        _draftAlarmDefaults.value = _draftAlarmDefaults.value.copy(briefingIncludeCalendar = true)
    }

    /** Call after location permission is granted to enable Include weather in briefing. */
    fun enableBriefingIncludeWeather() {
        _draftAlarmDefaults.value = _draftAlarmDefaults.value.copy(briefingIncludeWeather = true)
    }

    fun updateUserName(name: String) {
        updateAlarmDefaults(alarmDefaults.value.copy(briefingUserName = name))
    }

    fun updateGeminiApiKey(apiKey: String) {
        _draftGeminiApiKey.value = apiKey
        _keyValidationResult.value = null
        _keyValidationError.value = null
        // Persist immediately so the briefing generator always reads the latest key,
        // even if the user navigates away without tapping Save.
        viewModelScope.launch {
            settingsManager.saveGeminiApiKey(apiKey.trim())
            _originalGeminiApiKey.value = apiKey
        }
    }

    fun updateIsCloudAiEnabled(isEnabled: Boolean) {
        _draftIsCloudAiEnabled.value = isEnabled
        // Persist immediately — this is a live toggle, not a form field.
        // BriefingGenerator reads from DataStore directly; it must see this immediately.
        viewModelScope.launch {
            settingsManager.saveIsCloudAiEnabled(isEnabled)
            _originalIsCloudAiEnabled.value = isEnabled
        }
    }

    fun updatePreferredAiTier(tier: String) {
        _draftPreferredAiTier.value = tier
    }

    fun updateAiFallbackOrder(order: String) {
        _draftAiFallbackOrder.value = order
    }

    fun updateAlarmCreationStyle(style: String) {
        _draftAlarmCreationStyle.value = style
    }

    fun validateApiKey() {
        val key = _draftGeminiApiKey.value.trim()
        if (key.isBlank()) return

        viewModelScope.launch {
            _isKeyValidating.value = true
            val error = geminiManager.testApiKey(key)
            _keyValidationResult.value = error == null
            _keyValidationError.value = error
            _isKeyValidating.value = false
        }
    }

    fun checkClipboardForKey(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = clipboard.primaryClip
        if (clipData != null && clipData.itemCount > 0) {
            val text = clipData.getItemAt(0).text?.toString()?.trim() ?: ""
            // Gemini API keys are usually 39 characters and start with AIza
            // Example: AIzaSyD-m... (39 chars)
            val keyRegex = Regex("^AIza[0-9A-Za-z_-]{35,}$")
            if (keyRegex.matches(text) && text != _draftGeminiApiKey.value) {
                _detectedClipboardKey.value = text
            }
        }
    }

    fun useDetectedKey() {
        _detectedClipboardKey.value?.let {
            updateGeminiApiKey(it)
            _detectedClipboardKey.value = null
            validateApiKey()
        }
    }

    fun dismissDetectedKey() {
        _detectedClipboardKey.value = null
    }

    fun updateCloudTtsApiKey(key: String) {
        _draftCloudTtsApiKey.value = key
    }

    fun updateIsCloudTtsEnabled(enabled: Boolean) {
        _draftIsCloudTtsEnabled.value = enabled
    }

    /**
     * Plays a short preview phrase for a specific persona in the picker.
     * Uses Cloud TTS with cached audio when available, and falls back to
     * on-device TTS otherwise.
     */
    fun playPersonaPreview(personaId: String) {
        viewModelScope.launch {
            // Make sure latest settings (including Cloud TTS toggles) are persisted.
            performSaveSettings()
            ttsManager.stop()

            val uiLanguage = java.util.Locale.getDefault().language

            val useCloud = isCloudTtsEnabled.value && cloudTtsApiKey.value.isNotBlank()
            if (useCloud) {
                try {
                    val cached = cloudTtsEngine.getOrCreatePersonaPreviewFile(personaId, uiLanguage)
                    if (cached != null && cached.exists()) {
                        try {
                            val player = android.media.MediaPlayer().apply {
                                setDataSource(cached.absolutePath)
                                setOnCompletionListener { mp ->
                                    mp.release()
                                }
                                setOnErrorListener { mp, _, _ ->
                                    mp.release()
                                    true
                                }
                                prepare()
                                start()
                            }
                            // We intentionally do not keep a reference; MediaPlayer manages its own lifecycle above.
                            return@launch
                        } catch (e: Exception) {
                            // Fall back to on-device TTS below.
                        }
                    }
                } catch (_: Exception) {
                    // Fall through to on-device TTS.
                }
            }

            // Fallback: use on-device TTS with persona-specific config.
            val sample = com.elroi.lemurloop.domain.manager.PersonaPreviewSamples.getPreviewText(personaId)
            ttsManager.speak(sample, personaId)
        }
    }

    fun launchTestBriefing() {
        viewModelScope.launch {
            _isBriefingGenerating.value = true
            // Save draft settings so the test briefing reflects the current UI state immediately
            performSaveSettings() 
            
            val script = briefingGenerator.refreshBriefing()
            _isBriefingGenerating.value = false
            
            if (!script.isNullOrBlank()) {
                _previewBriefingScript.value = script
                val filteredScript = BriefingUtils.filterBriefingForTts(script)
                ttsManager.stop()
                val useCloud = isCloudTtsEnabled.value && cloudTtsApiKey.value.isNotBlank()
                if (useCloud) {
                    val persona = _draftAlarmDefaults.value.aiPersona
                    val uiLanguage = java.util.Locale.getDefault().language
                    try {
                        // GoogleCloudTtsEngine will handle playback and cleanup
                        cloudTtsEngine.speakOnce(filteredScript, persona, uiLanguage)
                    } catch (_: Exception) {
                        ttsManager.speak(filteredScript)
                    }
                } else {
                    ttsManager.speak(filteredScript)
                }
            } else {
                _message.emit(ToastMessage(R.string.settings_toast_briefing_failed))
            }
        }
    }

    /**
     * Plays a short phrase in the current persona voice (cloud or on-device) so the user can
     * hear the voice without generating or playing the full briefing. Like Quick Gemini Test
     * but for TTS.
     */
    fun previewPersonaVoiceShort() {
        viewModelScope.launch {
            _isPreviewingPersonaVoice.value = true
            performSaveSettings()
            ttsManager.stop()
            val shortPhrase = context.getString(R.string.settings_tts_test_phrase)
            val useCloud = isCloudTtsEnabled.value && cloudTtsApiKey.value.isNotBlank()
            if (useCloud) {
                val persona = _draftAlarmDefaults.value.aiPersona
                val uiLanguage = java.util.Locale.getDefault().language
                try {
                    cloudTtsEngine.speakOnce(shortPhrase, persona, uiLanguage)
                } catch (_: Exception) {
                    ttsManager.speak(shortPhrase)
                }
            } else {
                ttsManager.speak(shortPhrase)
            }
            _isPreviewingPersonaVoice.value = false
        }
    }

    fun testCloudTtsApiKey() {
        val key = _draftCloudTtsApiKey.value.trim()
        if (key.isBlank() || _isCloudTtsKeyTesting.value) return

        viewModelScope.launch {
            _isCloudTtsKeyTesting.value = true
            _cloudTtsKeyTestResult.value = context.getString(R.string.settings_cloud_tts_testing)
            try {
                val persona = _draftAlarmDefaults.value.aiPersona
                val uiLanguage = java.util.Locale.getDefault().language
                val ok = cloudTtsEngine.testKey(
                    text = context.getString(R.string.settings_tts_test_phrase),
                    personaId = persona,
                    uiLanguage = uiLanguage,
                    apiKey = key
                )
                _cloudTtsKeyTestResult.value = if (ok) {
                    context.getString(R.string.settings_cloud_tts_success)
                } else {
                    context.getString(R.string.settings_cloud_tts_no_audio)
                }
            } catch (e: Exception) {
                _cloudTtsKeyTestResult.value = context.getString(R.string.settings_cloud_tts_failed, e.message ?: "unknown error")
            } finally {
                _isCloudTtsKeyTesting.value = false
            }
        }
    }

    fun testIntelligenceHealth() {
        viewModelScope.launch {
            _isBriefingGenerating.value = true
            performSaveSettings()
            
            val script = briefingGenerator.refreshBriefing()
            _isBriefingGenerating.value = false
            
            if (script.isNullOrBlank()) {
                _message.emit(ToastMessage(R.string.settings_toast_health_failed))
            }
        }
    }

    fun testGeminiQuick() {
        val key = _draftGeminiApiKey.value.trim()
        if (key.isBlank()) {
            viewModelScope.launch {
                _briefingBrainTestResult.value = context.getString(R.string.settings_no_key_configured)
            }
            return
        }

        viewModelScope.launch {
            _briefingBrainTesting.value = true
            _briefingBrainTestResult.value = null
            val error = geminiManager.testApiKey(key)
            _briefingBrainTestResult.value = if (error == null) {
                context.getString(R.string.settings_gemini_success)
            } else {
                context.getString(R.string.settings_gemini_error, error.take(80))
            }
            _briefingBrainTesting.value = false
        }
    }

    fun clearBriefingPreview() {
        _previewBriefingScript.value = null
        ttsManager.stop()
    }

    fun triggerLocalModelDownload() {
        viewModelScope.launch {
            _isAdvancedAiSupported.value = GeminiNanoStatus.DOWNLOADING
            val success = localLLMManager.downloadModel()
            if (success) {
                // Double check status after download
                _isAdvancedAiSupported.value = localLLMManager.checkStatus()
            } else {
                _isAdvancedAiSupported.value = GeminiNanoStatus.DOWNLOAD_REQUIRED
            }
        }
    }

    fun saveSettings() {
        viewModelScope.launch {
            performSaveSettings()
        }
    }

    private suspend fun performSaveSettings() {
        settingsManager.saveLocation(_draftLocation.value)
        settingsManager.saveIsCelsius(_draftIsCelsius.value)
        settingsManager.saveIsAutoLocation(_draftIsAutoLocation.value)
        settingsManager.saveAlarmDefaults(_draftAlarmDefaults.value)
        settingsManager.saveGeminiApiKey(_draftGeminiApiKey.value)
        settingsManager.saveIsCloudAiEnabled(_draftIsCloudAiEnabled.value)
        settingsManager.saveCloudTtsApiKey(_draftCloudTtsApiKey.value)
        settingsManager.saveIsCloudTtsEnabled(_draftIsCloudTtsEnabled.value)
        settingsManager.savePreferredAiTier(_draftPreferredAiTier.value)
        settingsManager.saveAiFallbackOrder(_draftAiFallbackOrder.value)
        settingsManager.saveAlarmCreationStyle(_draftAlarmCreationStyle.value)
        
        // Update original values
        _originalLocation.value = _draftLocation.value
        _originalIsCelsius.value = _draftIsCelsius.value
        _originalIsAutoLocation.value = _draftIsAutoLocation.value
        _originalAlarmDefaults.value = _draftAlarmDefaults.value
        _originalGeminiApiKey.value = _draftGeminiApiKey.value
        _originalIsCloudAiEnabled.value = _draftIsCloudAiEnabled.value
        _originalCloudTtsApiKey.value = _draftCloudTtsApiKey.value
        _originalIsCloudTtsEnabled.value = _draftIsCloudTtsEnabled.value
        _originalPreferredAiTier.value = _draftPreferredAiTier.value
        _originalAiFallbackOrder.value = _draftAiFallbackOrder.value
        _originalAlarmCreationStyle.value = _draftAlarmCreationStyle.value
        
        _message.emit(ToastMessage(R.string.settings_toast_saved))
    }

    private suspend fun fetchAndSaveCurrentLocation(context: android.content.Context) = withContext(Dispatchers.IO) {
        try {
            val locationManager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
            val hasPermission = context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!hasPermission) return@withContext

            val lastKnownLocation = locationManager.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER)
                ?: locationManager.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER)

            if (lastKnownLocation != null) {
                val geocoder = android.location.Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lastKnownLocation.latitude, lastKnownLocation.longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    val city = addr.locality ?: addr.subAdminArea
                    if (city != null) {
                        _draftLocation.value = city
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore failure, falls back to whatever was manually typed or Default.
        }
    }

    fun addGlobalBuddy(name: String, phoneNumber: String) {
        viewModelScope.launch {
            settingsManager.addGlobalBuddy(name, phoneNumber)
        }
    }

    fun removeGlobalBuddy(name: String, phoneNumber: String) {
        viewModelScope.launch {
            settingsManager.removeGlobalBuddy(name, phoneNumber)
        }
    }

    fun wipeBrainMemory() {
        viewModelScope.launch {
            settingsManager.saveBriefingCache(
                script = "",
                timestamp = 0L,
                weather = null,
                fact = null,
                status = "waiting:pending",
                error = null
            )
        }
    }

    fun wipeAllData() {
        viewModelScope.launch(Dispatchers.IO) {
            appDataRepository.wipeAll()

            // Reset local in-memory drafts to sane defaults after wiping persisted data.
            _draftLocation.value = "New York"
            _draftIsCelsius.value = true
            _draftIsAutoLocation.value = false
        }
    }

    fun seedDemoAlarms() {
        viewModelScope.launch {
            val labels = listOf(
                context.getString(R.string.demo_alarm_weekday),
                context.getString(R.string.demo_alarm_gym),
                context.getString(R.string.demo_alarm_weekend),
                context.getString(R.string.demo_alarm_smart),
                context.getString(R.string.demo_alarm_face)
            )
            val inserted = demoAlarmSeeder.seedDemoAlarms(labels)
            val msg = if (inserted > 0) {
                ToastMessage(R.string.settings_toast_demo_created, arrayOf(inserted))
            } else {
                ToastMessage(R.string.settings_toast_demo_exist)
            }
            _message.emit(msg)
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        _searchResults.value = if (query.isBlank()) {
            emptyList()
        } else {
            searchSettings(query, SettingsSearchRegistry.allItems)
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    fun handleSearchResultClick(item: SettingSearchItem) {
        viewModelScope.launch {
            // Clear search so the user sees the underlying destination immediately.
            clearSearch()

            when (val target = item.target) {
                is SettingSearchTarget.Section -> {
                    openSection(target.sectionId)
                    _events.emit(SettingsUiEvent.OpenSection(target.sectionId))
                }
                is SettingSearchTarget.SubScreen -> {
                    _events.emit(SettingsUiEvent.OpenSubScreen(target.route))
                }
                is SettingSearchTarget.InlineAction -> {
                    // For inline actions, allow the UI to both expand the right
                    // section and scroll the specific row into view.
                    when (target.actionId) {
                        "scroll_morning_personality",
                        "scroll_briefing_content" -> openSection("MORNING")
                        "scroll_snooze",
                        "scroll_math",
                        "scroll_face_game" -> openSection("WAKEUP")
                        "scroll_figurative_digit_size" -> openSection("HELP")
                    }
                    _events.emit(SettingsUiEvent.PerformInlineAction(target.actionId))
                }
            }
        }
    }
}

sealed class SettingsUiEvent {
    data class OpenSection(val sectionId: String) : SettingsUiEvent()
    data class OpenSubScreen(val route: String) : SettingsUiEvent()
    data class PerformInlineAction(val actionId: String) : SettingsUiEvent()
}

