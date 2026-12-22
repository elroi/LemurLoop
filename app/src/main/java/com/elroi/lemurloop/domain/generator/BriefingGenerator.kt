package com.elroi.lemurloop.domain.generator

import android.content.Context
import android.location.Geocoder
import android.location.LocationManager
import android.os.SystemClock
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.manager.SettingsManager
import com.elroi.lemurloop.domain.manager.BriefingStateManager
import com.elroi.lemurloop.domain.manager.CalendarManager
import com.elroi.lemurloop.domain.manager.GeminiManager
import com.elroi.lemurloop.domain.manager.LocalLLMManager
import com.elroi.lemurloop.domain.repository.AlarmRepository
import com.elroi.lemurloop.domain.briefing.BriefingPersonaSelection
import com.elroi.lemurloop.domain.briefing.PreparedBriefing
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import android.os.Build
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Indicates how the briefing was produced: cloud AI, local (on-device) AI, or non-AI draft. */
private enum class BriefingSource { CLOUD_AI, LOCAL_AI, NON_AI }

@Singleton
class BriefingGenerator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val calendarManager: CalendarManager,
    private val settingsManager: SettingsManager,
    private val geminiManager: GeminiManager,
    private val scriptBuilder: BriefingScriptBuilder,
    private val localLLMManager: LocalLLMManager,
    private val alarmRepository: AlarmRepository
) {
    private val generationLock = Mutex()

    /** [alarmId] resolves that alarm's persona override, if any; null uses the global default persona. */
    suspend fun generateBriefing(alarmId: String? = null): String = prepareBriefing(alarmId).script

    /** Prepares one script/persona pair so Surprise stays stable through synthesis and playback. */
    suspend fun prepareBriefing(alarmId: String? = null): PreparedBriefing = withContext(Dispatchers.IO) {
        val request = readRequest(alarmId)
        val cached = getCachedBriefing(request.cacheKey)
        if (cached != null) {
            android.util.Log.d("BriefingGenerator", "Using cached briefing script.")
            return@withContext cached
        }

        val script = generationLock.withLock {
            val postLockCached = getCachedBriefing(request.cacheKey)
            if (postLockCached != null) return@withLock postLockCached

            BriefingStateManager.updateStatus("Activating LemurLoop brain cells...")
            PreparedBriefing(generateFullBriefing(request), request.persona)
        }

        if (script.script.isNotBlank() && !script.script.startsWith("ERROR:")) {
            return@withContext script.copy(script = script.script.trim())
        }

        BriefingStateManager.updateStatus("AI is sleeping... using standard backup script.")
        PreparedBriefing("Rise and shine! Your day is waiting for you.", request.persona)
    }

    /** [alarmId] resolves that alarm's persona override, if any; null uses the global default persona. */
    suspend fun refreshBriefing(alarmId: String? = null): String? =
        refreshPreparedBriefing(alarmId)?.script

    suspend fun refreshPreparedBriefing(alarmId: String? = null): PreparedBriefing? = withContext(Dispatchers.IO) {
        generationLock.withLock {
            val request = readRequest(alarmId)
            generateFullBriefing(request).takeIf { it.isNotBlank() }
                ?.let { PreparedBriefing(it.trim(), request.persona) }
        }
    }

    private suspend fun getCachedBriefing(requestKey: String?): PreparedBriefing? =
        settingsManager.briefingCacheFlow.first().preparedFor(requestKey, System.currentTimeMillis())

    private suspend fun readRequest(alarmId: String?): BriefingRequest {
        val settings = settingsManager.alarmDefaultsFlow.first()
        val alarmPersona = alarmId?.let { alarmRepository.getAlarmById(it)?.aiPersona }
        val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales.get(0) ?: Locale.getDefault()
        } else {
            @Suppress("DEPRECATION")
            context.resources.configuration.locale
        }
        val autoLocation = settingsManager.isAutoLocationFlow.first()
        val savedCity = settingsManager.locationFlow.first().trim()
        val deviceCity = if (settings.briefingIncludeWeather && autoLocation) readDeviceCity(locale) else null
        val requestedPersona = BriefingPersonaSelection.requestedPersona(
            alarmOverride = alarmPersona,
            globalDefault = settings.aiPersona,
            globalSurprise = settings.aiPersonaSurprise
        )
        return BriefingRequest(
            alarmId = alarmId,
            persona = BriefingPersonaSelection.resolve(requestedPersona),
            requestedPersona = requestedPersona,
            settings = settings,
            locale = locale,
            date = LocalDate.now(),
            location = deviceCity ?: savedCity,
            autoLocation = autoLocation,
            celsius = settingsManager.isCelsiusFlow.first(),
            cloudEnabled = settingsManager.isCloudAiEnabledFlow.first(),
            calendarReadable = settings.briefingIncludeCalendar && calendarManager.canReadCalendar()
        )
    }

    private fun readDeviceCity(locale: Locale): String? {
        if (context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return null

        return try {
            val manager = context.getSystemService(LocationManager::class.java) ?: return null
            val now = SystemClock.elapsedRealtimeNanos()
            val maxAge = TimeUnit.HOURS.toNanos(2)
            val fix = manager.getProviders(true)
                .mapNotNull { provider -> manager.getLastKnownLocation(provider) }
                .filter { now - it.elapsedRealtimeNanos in 0L..maxAge }
                .maxByOrNull { it.elapsedRealtimeNanos } ?: return null
            val geocoder = Geocoder(context, locale)
            @Suppress("DEPRECATION")
            val address = geocoder.getFromLocation(fix.latitude, fix.longitude, 1)?.firstOrNull()
            address?.locality?.takeIf { it.isNotBlank() }
                ?: address?.subAdminArea?.takeIf { it.isNotBlank() }
        } catch (_: java.io.IOException) {
            null
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private suspend fun generateFullBriefing(request: BriefingRequest): String {
        val settings = request.settings
        val isCelsius = request.celsius
        val location = request.location

        var weatherStatus = "skipped"
        var weatherText = ""
        if (settings.briefingIncludeWeather && location.isBlank()) {
            weatherStatus = "fail"
            weatherText = context.getString(R.string.briefing_weather_city_missing)
            BriefingStateManager.updateComponentStatus("weather", weatherStatus)
        } else if (settings.briefingIncludeWeather) {
            BriefingStateManager.updateStatus("Querying Open-Meteo for stable weather...")
            weatherStatus = "fail"
            weatherText = try {
                val geocoder = Geocoder(context, request.locale)
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocationName(location, 1)
                if (!addresses.isNullOrEmpty()) {
                    val lat = addresses[0].latitude
                    val lon = addresses[0].longitude
                    val weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true"
                    val connection = URL(weatherUrl).openConnection() as HttpURLConnection
                    try {
                        connection.connectTimeout = 10000
                        connection.readTimeout = 10000
                        if (connection.responseCode == 200) {
                            val response = connection.inputStream.bufferedReader().use { it.readText() }
                            val json = JSONObject(response)
                            val current = json.getJSONObject("current_weather")
                            val temp = current.getDouble("temperature")
                            val code = current.getInt("weathercode")
                            val weatherDesc = getWeatherDescription(code)
                            val displayTemp = if (isCelsius) "${temp}°C" else "${"%.1f".format((temp * 9.0 / 5.0) + 32.0)}°F"
                            weatherStatus = "ok"
                            "$weatherDesc, $displayTemp"
                        } else "Weather unavailable."
                    } finally {
                        connection.disconnect()
                    }
                } else "Location not found."
            } catch (e: Exception) { "Weather service timeout." }

            if (weatherStatus == "fail") {
                val cache = settingsManager.briefingCacheFlow.first()
                cache.weather?.takeIf { !request.english || cache.scriptFor(request.cacheKey, System.currentTimeMillis()) != null }?.let {
                    weatherText = it
                    weatherStatus = "cached"
                }
            }
            BriefingStateManager.updateComponentStatus("weather", weatherStatus)
        }

        var calendarText = ""
        var calendarStatus = "skipped"
        if (settings.briefingIncludeCalendar) {
            BriefingStateManager.updateStatus("Sifting through your digital obligations...")
            val events = if (request.calendarReadable) calendarManager.getUpcomingEvents() else null
            calendarText = if (!events.isNullOrEmpty()) {
                val eventList = events.take(3).joinToString("; ") { event ->
                    val time = java.time.Instant.ofEpochMilli(event.startTime)
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalTime()
                        .format(java.time.format.DateTimeFormatter.ofPattern("h:mm a"))
                    "${event.title} at $time"
                }
                val noun = if (request.english && events.size == 1) "event" else "events"
                "You have ${events.size} $noun today. Highlights: $eventList."
            } else if (request.english && !request.calendarReadable) {
                "Calendar permission is off for LemurLoop."
            } else if (request.english && events == null) {
                "Calendar unavailable."
            } else {
                "No events scheduled for today."
            }
            calendarStatus = if (events == null) "fail" else "ok"
            BriefingStateManager.updateComponentStatus("calendar", calendarStatus)
        }

        var factStatus = "skipped"
        var funFactText = ""
        if (settings.briefingIncludeFact) {
            BriefingStateManager.updateStatus("Raiding the forbidden library of trivia...")
            factStatus = "fail"
            funFactText = try {
                val factUrl = "https://uselessfacts.jsph.pl/api/v2/facts/today"
                val connection = URL(factUrl).openConnection() as HttpURLConnection
                connection.connectTimeout = 5000
                if (connection.responseCode == 200) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(response)
                    factStatus = "ok"
                    json.getString("text")
                } else "No fun fact today."
            } catch (e: Exception) { "Fact service offline." }

            if (factStatus == "fail") {
                settingsManager.lastFactCacheFlow.first()?.let {
                    funFactText = it
                    factStatus = "cached"
                }
            }
        }

        val isCloudEnabled = request.cloudEnabled
        val preferredTier = settingsManager.preferredAiTierFlow.first()
        val persona = request.persona
        
        var aiScript: String? = null
        var aiSuccess = false
        var winningTier: String? = null

        val englishDraft = if (request.english) {
            scriptBuilder.buildEnglishBriefing(
                persona, settings.briefingUserName, request.date, location, weatherText, calendarText,
                funFactText.takeIf { factStatus == "ok" || factStatus == "cached" }.orEmpty()
            )
        } else {
            null
        }
        val localDraft = englishDraft?.localScript()
            ?: scriptBuilder.buildLocalBriefing(persona, location, weatherText, calendarText, funFactText, request.locale)
        val personaInstruction = request.personaInstruction
        val temperament = getPersonaTemperament(persona)
        // Full prompt for Cloud (Gemini Flash handles large context fine)
        val cloudPrompt = englishDraft?.cloudPrompt(personaInstruction)
            ?: buildEnhancementPrompt(personaInstruction, temperament, localDraft, settings.briefingUserName)
        // Short prompt for Local LLM (Gemma 2B has ~1024 token limit; temperament rules overflow it)
        val localPrompt = buildLocalLLMPrompt(personaInstruction, localDraft)
        
        
        // NOTE: LocalLLM (Advanced/Gemma 2B) is deliberately excluded from briefing enhancement.
        // It crashes with a native SIGABRT during output generation that cannot be caught in Kotlin.
        // The BriefingScriptBuilder already produces persona-aware local drafts.
        // AI enhancement is only applied when Cloud (Gemini) is available.
        val attempts = if (isCloudEnabled) listOf("CLOUD") else emptyList()

        for (tier in attempts) {
            if (aiSuccess) break
            
            BriefingStateManager.updateStatus(if (tier == "CLOUD") "Adding persona with Cloud AI..." else "Adding persona locally with Gemma...")
            val finalResult: String? = when (tier) {
                "CLOUD" -> if (isCloudEnabled) {
                    try {
                        var lastResult: String? = null
                        geminiManager.generateContentStreaming(cloudPrompt).collect { partialText ->
                            lastResult = partialText
                            val wordCount = partialText.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }.size
                            BriefingStateManager.updateStatus("AI is writing... ($wordCount words)")
                        }
                        lastResult
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        android.util.Log.w("BriefingGenerator", "Cloud writing failed: ${e.javaClass.simpleName}")
                        null
                    }
                } else null
                "ADVANCED" -> if (preferredTier == "ADVANCED") {
                    try {
                        val status = localLLMManager.checkStatus()
                        if (status == com.elroi.lemurloop.domain.manager.GeminiNanoStatus.SUPPORTED) {
                            localLLMManager.generateContent(localPrompt)  // use compact prompt!
                        } else null
                    } catch (e: Exception) {
                        android.util.Log.e("BriefingGenerator", "Local LLM error", e); null
                    }
                } else null
                else -> null
            }
            
            if (englishDraft != null) {
                aiScript = finalResult?.let(englishDraft::withCloudLines)
                aiSuccess = aiScript != null
                if (aiSuccess) {
                    winningTier = tier
                    BriefingStateManager.updateComponentStatus("ai", "ok")
                } else {
                    android.util.Log.w("BriefingGenerator", "Cloud writing was unavailable or did not fit the English briefing format.")
                }
            } else if (finalResult != null && !finalResult.startsWith("ERROR") && finalResult.isNotBlank()) {
                val draftParagraphs = localDraft.trim().split("\n\n").filter { it.isNotBlank() }
                val aiParagraphs = finalResult.trim().split("\n\n").filter { it.isNotBlank() }
                
                // If the AI dropped paragraphs, accept what it wrote for existing ones but
                // fall back to the draft for the entire script so data is never lost.
                if (aiParagraphs.size >= draftParagraphs.size) {
                    aiScript = finalResult
                    aiSuccess = true
                    winningTier = tier
                    BriefingStateManager.updateComponentStatus("ai", "ok")
                    android.util.Log.d("BriefingGenerator", "AI kept all ${aiParagraphs.size} paragraphs ✓")
                } else {
                    android.util.Log.w("BriefingGenerator", "AI dropped paragraphs (draft=${draftParagraphs.size}, ai=${aiParagraphs.size}). Using local draft.")
                    aiScript = localDraft
                    aiSuccess = false // keep as false so we know it's the draft
                }
            }
        }

        if (!aiSuccess && aiScript.isNullOrBlank()) {
            BriefingStateManager.updateStatus("AI is offline... building a custom local briefing for you.")
        } else if (!aiSuccess) {
            BriefingStateManager.updateStatus("Cloud writing did not fit the briefing. Using the built-in version.")
        }
        
        val healthStatus = "weather:$weatherStatus|calendar:$calendarStatus|fact:$factStatus|ai:${if(aiSuccess) "ok" else "draft"}"
        val title = getPersonaTitleAndEmoji(persona, request.english)
        val briefingSource = when (winningTier) {
            "CLOUD" -> BriefingSource.CLOUD_AI
            "ADVANCED" -> BriefingSource.LOCAL_AI
            else -> BriefingSource.NON_AI
        }
        val emojiTag = emojiForSource(briefingSource)
        val body = if (aiSuccess && aiScript != null) aiScript.trim() else localDraft.trim()
        val finalScript = "$title$emojiTag\n\n$body"
        
        settingsManager.saveBriefingCache(
            script = finalScript,
            timestamp = System.currentTimeMillis(),
            weather = if (weatherStatus == "ok") weatherText else null,
            fact = if (factStatus == "ok") funFactText else null,
            status = healthStatus,
            error = when {
                aiSuccess -> null
                !isCloudEnabled -> "AI skipped: Cloud Enhancement is disabled."
                else -> "Cloud writing unavailable or did not match the expected briefing format."
            },
            inputKey = request.cacheKey,
            personaId = request.persona
        )
        
        return finalScript.trim()
    }

    private fun getPersonaTemperament(persona: String): com.elroi.lemurloop.domain.manager.PersonaTemperament {
        return when(persona) {
            "COMEDIAN" -> com.elroi.lemurloop.domain.manager.PersonaTemperament.COMEDIAN
            "ZEN" -> com.elroi.lemurloop.domain.manager.PersonaTemperament.ZEN
            "HYPEMAN" -> com.elroi.lemurloop.domain.manager.PersonaTemperament.HYPEMAN
            else -> com.elroi.lemurloop.domain.manager.PersonaTemperament.COACH
        }
    }

    private fun getPersonaTitleAndEmoji(persona: String, english: Boolean): String {
        if (english) {
            return context.getString(
                when (persona) {
                    "COMEDIAN" -> R.string.persona_name_comedian
                    "ZEN" -> R.string.persona_name_zen
                    "HYPEMAN" -> R.string.persona_name_hypeman
                    "SURPRISE" -> R.string.persona_name_surprise
                    else -> R.string.persona_name_coach
                }
            )
        }
        return when(persona) {
            "COMEDIAN" -> "🤡 The Sarcastic Friend"
            "ZEN" -> "🧘 The Zen Master"
            "HYPEMAN" -> "🚀 The Hype-Man"
            "SURPRISE" -> "🎲 Surprise Me"
            else -> "🪖 The Drill Sergeant"
        }
    }

    /** Emoji shown in briefing title: ✅ non-AI, ✈ local AI (offline), ☁️ cloud AI. */
    private fun emojiForSource(source: BriefingSource): String = when (source) {
        BriefingSource.NON_AI -> " ✅"
        BriefingSource.LOCAL_AI -> " ✈"
        BriefingSource.CLOUD_AI -> " ☁️"
    }

    private fun buildEnhancementPrompt(
        personaInstruction: String,
        temperament: com.elroi.lemurloop.domain.manager.PersonaTemperament,
        draftBriefing: String,
        userName: String
    ): String {
        val nameInstruction = if (userName.isNotBlank()) "2. Greet the user by their name: $userName." else ""
        val paragraphCount = draftBriefing.trim().split("\n\n").filter { it.isNotBlank() }.size
        return """
            You are a voice actor polishing a draft script. Your job is to rewrite the DRAFT SCRIPT STRICTLY using the PERSONA voice.
            
            PERSONA: $personaInstruction

            TEMPERAMENT STYLE RULES (apply these strictly):
            ${temperament.styleRules}

            EXAMPLE PHRASES (for tone reference only — do NOT copy verbatim):
            "${temperament.examplePhrases}"
            
            TRANSLATION RULES (CRITICAL):
            1. DO NOT add, invent, or remove ANY facts. You MUST include the exact Time, Temperature, Calendar events, and the Daily Fact from the DRAFT SCRIPT.
            $nameInstruction
            3. The DRAFT SCRIPT has exactly $paragraphCount paragraphs. Your FINAL SCRIPT MUST ALSO have exactly $paragraphCount paragraphs separated by blank lines. DO NOT merge paragraphs.
            4. The Daily Fact MUST remain perfectly isolated in the final paragraph.
            5. ONLY alter the tone and vocabulary to fit the PERSONA. You MUST finish every sentence completely. DO NOT cut off mid-sentence.
            6. Do NOT ask questions or offer assistance.
            
            DRAFT SCRIPT:
            $draftBriefing
            
            FINAL SCRIPT:
        """.trimIndent()
    }
    /**
     * Compact prompt for on-device Gemma 2B (Advanced tier).
     * Must stay well under ~800 tokens to avoid native SIGABRT crash.
     * No temperament rules, no examples — just the core persona + draft.
     */
    private fun buildLocalLLMPrompt(personaInstruction: String, draftBriefing: String): String {
        return """Rewrite the SCRIPT below in the voice of: $personaInstruction
Rules: keep all facts exactly as written. Same number of paragraphs. No new info.
SCRIPT:
$draftBriefing
REWRITTEN:""".trimIndent()
    }

    companion object {
        /** The per-alarm persona override wins when set; otherwise the global default persona applies. */
        internal fun resolvePersona(alarmOverride: String?, globalDefault: String): String =
            BriefingPersonaSelection.resolve(
                BriefingPersonaSelection.requestedPersona(
                    alarmOverride = alarmOverride,
                    globalDefault = globalDefault,
                    globalSurprise = false
                )
            )
    }

    private fun getWeatherDescription(code: Int): String {
        return when (code) {
            0 -> "Clear sky"
            1, 2, 3 -> "Mainly clear"
            45, 48 -> "Foggy"
            51, 53, 55 -> "Drizzle"
            61, 63, 65 -> "Rain"
            71, 73, 75 -> "Snow"
            80, 81, 82 -> "Rain showers"
            95 -> "Thunderstorm"
            else -> "Varied conditions"
        }
    }
}
