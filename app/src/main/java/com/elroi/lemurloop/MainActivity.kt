package com.elroi.lemurloop

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.os.LocaleListCompat
import com.elroi.lemurloop.domain.manager.SettingsManager
import com.elroi.lemurloop.domain.reminder.ReminderIntents
import com.elroi.lemurloop.domain.stopwatch.StopwatchIntents
import com.elroi.lemurloop.domain.timer.TimerAlarmIntents
import com.elroi.lemurloop.ui.theme.LemurLoopTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import com.elroi.lemurloop.util.debugLog
import java.util.Locale
import javax.inject.Inject

@EntryPoint
@InstallIn(SingletonComponent::class)
interface MainActivityEntryPoint {
    fun settingsManager(): SettingsManager
}

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    companion object {
        @Volatile
        private var skipNextSplashDelayForLanguageSwitch: Boolean = false

        fun markNextRecreationAsLanguageSwitch() {
            skipNextSplashDelayForLanguageSwitch = true
        }

        private fun consumeSkipNextSplashDelayFlag(): Boolean {
            val shouldSkip = skipNextSplashDelayForLanguageSwitch
            skipNextSplashDelayForLanguageSwitch = false
            return shouldSkip
        }
    }

    @Inject
    lateinit var settingsManager: SettingsManager

    private val openTimerNonce = mutableIntStateOf(0)
    private val openStopwatchNonce = mutableIntStateOf(0)
    private val openRemindersNonce = mutableIntStateOf(0)

    /**
     * When set in attachBaseContext, getResources() returns resources with this configuration
     * so that stringResource() and layout direction use the selected app language.
     */
    private var cachedLocaleConfig: Configuration? = null

    /** Log getResources() override only first few times to confirm it's used without spamming. */
    private var getResourcesCallCount = 0

    override fun attachBaseContext(newBase: Context) {
        val appCompatLocales = AppCompatDelegate.getApplicationLocales()
        val appCompatTags = if (appCompatLocales.isEmpty) "<empty>" else appCompatLocales.toLanguageTags()
        val langFromAppCompat: String? = if (appCompatLocales.isEmpty) null else appCompatLocales[0]?.language

        debugLog(
            newBase.applicationContext,
            "MainActivity",
            "attachBaseContext_start",
            mapOf(
                "appCompatLocalesToTags" to appCompatTags,
                "langFromAppCompat" to (langFromAppCompat ?: "<null>")
            )
        )

        val (base, config) = runCatching {
            val langRaw = langFromAppCompat ?: runBlocking(Dispatchers.IO) {
                EntryPointAccessors.fromApplication(
                    newBase.applicationContext,
                    MainActivityEntryPoint::class.java
                ).settingsManager().appLanguageFlow.first()
            }
            // We store "he" in settings; use "iw" for locale so resources load from values-iw (reliable on all devices).
            val lang = if (langRaw == "iw") "he" else langRaw
            val tagForLocale = when (lang) {
                "he" -> "iw"
                else -> lang
            }
            debugLog(
                newBase.applicationContext,
                "MainActivity",
                "attachBaseContext",
                mapOf(
                    "langFromAppCompat" to (langFromAppCompat ?: "<null>"),
                    "langUsed" to lang,
                    "tagForLocale" to tagForLocale,
                    "willApplyLocale" to (tagForLocale in listOf("iw", "en")).toString()
                )
            )
            when (tagForLocale) {
                "iw", "en" -> {
                    val locale = Locale.forLanguageTag(tagForLocale)
                    Locale.setDefault(locale)
                    val appResources = newBase.applicationContext.resources
                    val config = Configuration(appResources.configuration).apply {
                        setLocale(locale)
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                            setLocales(android.os.LocaleList(locale))
                        }
                    }
                    @Suppress("DEPRECATION")
                    appResources.updateConfiguration(config, appResources.displayMetrics)
                    Pair(newBase.createConfigurationContext(config), config)
                }
                else -> Pair(newBase, null)
            }
        }.getOrElse { e ->
            debugLog(
                newBase.applicationContext,
                "MainActivity",
                "attachBaseContext_getOrElse",
                mapOf("exception" to (e.message ?: e.toString()), "cause" to (e.cause?.message ?: ""))
            )
            Pair(newBase, null)
        }
        cachedLocaleConfig = config
        debugLog(
            newBase.applicationContext,
            "MainActivity",
            "attachBaseContext_done",
            mapOf("cachedLocaleConfigSet" to (config != null).toString())
        )
        super.attachBaseContext(base)
    }

    override fun getResources(): Resources {
        return if (cachedLocaleConfig != null) {
            val res = applicationContext.createConfigurationContext(cachedLocaleConfig!!).resources
            if (getResourcesCallCount < 5) {
                getResourcesCallCount++
                debugLog(
                    applicationContext,
                    "MainActivity",
                    "getResources_override",
                    mapOf(
                        "callCount" to getResourcesCallCount.toString(),
                        "sampleString" to res.getString(R.string.settings_language),
                        "configurationLocales" to res.configuration.locales.toString()
                    )
                )
            }
            res
        } else {
            super.getResources()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        var keepSplash = true
        splashScreen.setKeepOnScreenCondition { keepSplash }
        val skipSplashDelay = consumeSkipNextSplashDelayFlag()

        super.onCreate(savedInstanceState)
        noteTimerTabRequest(intent)
        noteStopwatchTabRequest(intent)
        noteRemindersRequest(intent)

        debugLog(
            this,
            "MainActivity",
            "onCreate",
            mapOf(
                "pid" to android.os.Process.myPid().toString(),
                "configurationLocales" to resources.configuration.locales.toString(),
                "getString(settings_language)" to getString(R.string.settings_language),
                "cachedLocaleConfigSet" to (cachedLocaleConfig != null).toString()
            )
        )

        // Keep the branded splash only on cold/normal opens.
        // For language switches, skip the delay for a smoother transition.
        if (skipSplashDelay) {
            keepSplash = false
        } else {
            lifecycleScope.launch {
                delay(1500)
                keepSplash = false
            }
        }

        // Do not provide LocalContext with a wrapped context: Hilt's hiltViewModel() requires
        // an Activity context. Provide LocalConfiguration so layout/RTL use the correct config.
        // Activity.getResources() is overridden to return localized resources for stringResource().
        setContent {
            CompositionLocalProvider(
                LocalConfiguration provides resources.configuration
            ) {
                LemurLoopTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        com.elroi.lemurloop.ui.MainScreen(
                            openTimerNonce = openTimerNonce.intValue,
                            openStopwatchNonce = openStopwatchNonce.intValue,
                            openRemindersNonce = openRemindersNonce.intValue
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        noteTimerTabRequest(intent)
        noteStopwatchTabRequest(intent)
        noteRemindersRequest(intent)
    }

    private fun noteTimerTabRequest(intent: Intent?) {
        if (intent != null && TimerAlarmIntents.wantsTimerTab(
                intent.action,
                intent.getBooleanExtra(TimerAlarmIntents.EXTRA_OPEN_TIMER_TAB, false)
            )
        ) {
            openTimerNonce.intValue += 1
        }
    }

    private fun noteStopwatchTabRequest(intent: Intent?) {
        if (intent != null && StopwatchIntents.wantsStopwatchTab(
                intent.action,
                intent.getBooleanExtra(StopwatchIntents.EXTRA_OPEN_STOPWATCH_TAB, false)
            )
        ) {
            openStopwatchNonce.intValue += 1
        }
    }

    private fun noteRemindersRequest(intent: Intent?) {
        if (intent != null && ReminderIntents.wantsReminders(
                intent.action,
                intent.getBooleanExtra(ReminderIntents.EXTRA_OPEN_REMINDERS, false)
            )
        ) {
            openRemindersNonce.intValue += 1
        }
    }

    private fun applySavedAppLanguage() {
        runBlocking {
            try {
                val lang = withContext(Dispatchers.IO) {
                    settingsManager.appLanguageFlow.first()
                }
                // Use "iw" for Hebrew so resources load from values-iw.
                val tag = when (lang) {
                    "he", "iw" -> "iw"
                    "en" -> "en"
                    else -> ""
                }
                // #region agent log
                debugLog(this@MainActivity, "C", "applySavedAppLanguage", mapOf("lang" to lang, "tag" to tag))
                // #endregion
                AppCompatDelegate.setApplicationLocales(
                    if (tag.isEmpty()) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag)
                )
            } catch (_: Exception) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
            }
        }
    }
}
