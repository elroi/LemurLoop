package com.elroi.lemurloop.data.local

import android.content.Context
import android.media.MediaPlayer
import android.util.Base64
import android.util.Log
import com.elroi.lemurloop.domain.manager.CloudPersonaVoiceConfig
import com.elroi.lemurloop.domain.manager.PersonaPreviewSamples
import com.elroi.lemurloop.domain.manager.SettingsManager
import com.elroi.lemurloop.domain.manager.getCloudPersonaVoiceConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class GoogleCloudTtsEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsManager: SettingsManager
) {
    private val previewCacheLock = Mutex()

    companion object {
        private const val TAG = "GoogleCloudTtsEngine"
        private const val ENDPOINT =
            "https://texttospeech.googleapis.com/v1/text:synthesize"
    }

    /**
     * Pre-computes audio for the given text and persona, returning a temp file that can be
     * played later via MediaPlayer. Returns null if the feature is disabled, the key is missing,
     * or any network/IO error occurs.
     */
    suspend fun synthesizeToFile(
        text: String,
        personaId: String?,
        uiLanguage: String
    ): File? = withContext(Dispatchers.IO) {
        val apiKey = settingsManager.cloudTtsApiKeyFlow.firstOrNullSafe()
        val isEnabled = settingsManager.isCloudTtsEnabledFlow.firstOrNullSafe() ?: false

        if (!isEnabled || apiKey.isNullOrBlank()) {
            Log.d(TAG, "Cloud TTS disabled or API key missing; skipping synthesis.")
            return@withContext null
        }

        synthesizeToFileInternal(
            text = text,
            config = getCloudPersonaVoiceConfig(personaId ?: "COACH", uiLanguage),
            apiKey = apiKey
        )
    }

    /**
     * Used by settings to validate a user-supplied key even when Cloud TTS is not yet enabled.
     * Returns true if Google returns playable audio using the provided key.
     */
    suspend fun testKey(
        text: String,
        personaId: String?,
        uiLanguage: String,
        apiKey: String
    ): Boolean = withContext(Dispatchers.IO) {
        val file = synthesizeToFileInternal(
            text = text,
            config = getCloudPersonaVoiceConfig(personaId ?: "COACH", uiLanguage),
            apiKey = apiKey
        )

        if (file != null && file.exists()) {
            Log.d(TAG, "Cloud TTS testKey succeeded; deleting temp file.")
            file.delete()
            true
        } else {
            false
        }
    }

    private fun synthesizeToFileInternal(
        text: String,
        config: CloudPersonaVoiceConfig,
        apiKey: String
    ): File? {
        var connection: HttpURLConnection? = null
        return try {
            val requestJson = JSONObject().apply {
                put("input", JSONObject().apply {
                    put("text", text)
                })
                put("voice", JSONObject().apply {
                    put("languageCode", config.languageCode)
                    put("name", config.voiceName)
                })
                put("audioConfig", JSONObject().apply {
                    put("audioEncoding", "MP3")
                    put("speakingRate", config.speakingRate)
                    config.pitch?.let { put("pitch", it) }
                })
            }

            val request = (URL(ENDPOINT).openConnection() as HttpURLConnection).also { connection = it }.apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 10_000
                doOutput = true
                instanceFollowRedirects = false
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("x-goog-api-key", apiKey.trim())
            }

            request.outputStream.use { os ->
                os.write(requestJson.toString().toByteArray(Charsets.UTF_8))
            }

            val responseCode = request.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                val errorDetails = runCatching {
                    val body = request.errorStream?.bufferedReader()?.use { it.readText() }
                    val details = body?.let(::JSONObject)?.optJSONObject("error")?.optJSONArray("details")
                    (0 until (details?.length() ?: 0)).mapNotNull { index ->
                        val detail = details?.optJSONObject(index) ?: return@mapNotNull null
                        val reason = detail.optString("reason").takeIf { it.matches(Regex("[A-Z_]{1,64}")) }
                        val project = detail.optJSONObject("metadata")?.optString("consumer")
                            ?.takeIf { it.matches(Regex("projects/[0-9]+")) }
                        listOfNotNull(reason, project).joinToString(" ")
                    }.joinToString("; ")
                }.getOrDefault("")
                Log.w(TAG, "Cloud TTS HTTP $responseCode $errorDetails")
                return null
            }

            val response = request.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(response)
            val audioContent = json.optString("audioContent", "")
            if (audioContent.isBlank()) {
                Log.w(TAG, "Cloud TTS response missing audioContent")
                return null
            }

            val audioBytes = Base64.decode(audioContent, Base64.DEFAULT)
            if (audioBytes.isEmpty()) return null
            val file = File.createTempFile("cloud_tts_", ".mp3", context.cacheDir)
            file.outputStream().use { it.write(audioBytes) }

            Log.d(TAG, "Cloud TTS synthesized audio to ${file.absolutePath}")
            file
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Cloud TTS synthesis failed: ${e.javaClass.simpleName}")
            null
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Lazily generates (if needed) and returns a cached preview file for the given persona.
     * Returns null if Cloud TTS is disabled, the key is missing, or synthesis fails.
     *
     * The preview key covers the effective speaker, delivery, language, and sample copy.
     */
    suspend fun getOrCreatePersonaPreviewFile(
        personaId: String,
        uiLanguage: String
    ): File? = withContext(Dispatchers.IO) {
        val apiKey = settingsManager.cloudTtsApiKeyFlow.firstOrNullSafe()
        val isEnabled = settingsManager.isCloudTtsEnabledFlow.firstOrNullSafe() ?: false

        if (!isEnabled || apiKey.isNullOrBlank()) {
            Log.d(TAG, "Cloud TTS disabled or API key missing; cannot create persona preview.")
            return@withContext null
        }

        previewCacheLock.withLock {
            val resolvedPersona = personaId.ifBlank { "COACH" }
            val config = getCloudPersonaVoiceConfig(resolvedPersona, uiLanguage)
            val text = PersonaPreviewSamples.getPreviewText(resolvedPersona, uiLanguage)
            val previewsDir = File(context.cacheDir, "persona_previews").apply { mkdirs() }
            val targetFile = File(previewsDir, config.previewFileName(uiLanguage, text))
            if (targetFile.isFile && targetFile.length() > 0) return@withLock targetFile
            val synthesized = synthesizeToFileInternal(text, config, apiKey) ?: return@withLock null
            if (synthesized.renameTo(targetFile)) {
                targetFile
            } else {
                synthesized.delete()
                Log.w(TAG, "Could not store persona preview audio.")
                null
            }
        }
    }

    /**
     * Clears all cached persona preview files. Safe to call even if the directory does not exist.
     */
    suspend fun clearPersonaPreviewCache() = withContext(Dispatchers.IO) {
        previewCacheLock.withLock {
            val previewsDir = File(context.cacheDir, "persona_previews")
            previewsDir.listFiles()?.filter { it.isFile }?.forEach { file ->
                file.delete()
            }
        }
    }

    /**
     * Returns true only after playback completes, so the caller can fall back on failure.
     */
    suspend fun speakOnce(
        text: String,
        personaId: String?,
        uiLanguage: String
    ): Boolean {
        val file = synthesizeToFile(text, personaId, uiLanguage) ?: return false
        return try {
            playPreview(file)
        } finally {
            file.delete()
        }
    }

    suspend fun playPreview(file: File): Boolean = withContext(Dispatchers.Main) {
        val player = MediaPlayer()
        try {
            suspendCancellableCoroutine { result ->
                player.setOnCompletionListener {
                    if (result.isActive) result.resume(true)
                }
                player.setOnErrorListener { _, _, _ ->
                    if (result.isActive) result.resume(false)
                    true
                }
                player.setDataSource(file.absolutePath)
                player.setOnPreparedListener {
                    if (result.isActive) {
                        try {
                            it.start()
                        } catch (_: IllegalStateException) {
                            result.resume(false)
                        }
                    }
                }
                player.prepareAsync()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Cloud TTS preview playback failed: ${e.javaClass.simpleName}")
            false
        } finally {
            player.release()
        }
    }
}

private suspend fun <T> Flow<T>.firstOrNullSafe(): T? {
    return try {
        first()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}

