package com.elroi.lemurloop.di

import android.app.Application
import androidx.room.Room
import com.elroi.lemurloop.data.local.AppDatabase
import com.elroi.lemurloop.data.local.dao.AlarmDao
import com.elroi.lemurloop.data.local.dao.DiagnosticLogDao
import com.elroi.lemurloop.data.repository.AlarmRepositoryImpl
import com.elroi.lemurloop.data.repository.AppDataRepositoryImpl
import com.elroi.lemurloop.data.repository.DiagnosticLogRepositoryImpl
import com.elroi.lemurloop.data.repository.quickAlarmSettingsDataStore
import com.elroi.lemurloop.data.repository.stopwatchSettingsDataStore
import com.elroi.lemurloop.data.repository.timerSettingsDataStore
import com.elroi.lemurloop.domain.repository.AlarmRepository
import com.elroi.lemurloop.domain.repository.AppDataRepository
import com.elroi.lemurloop.domain.repository.DiagnosticLogRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(app: Application): AppDatabase {
        return Room.databaseBuilder(
            app,
            AppDatabase::class.java,
            "alarm_pal_db"
        )
            .addMigrations(
                com.elroi.lemurloop.data.local.MIGRATION_6_7,
                com.elroi.lemurloop.data.local.MIGRATION_7_8,
                com.elroi.lemurloop.data.local.MIGRATION_8_9,
                com.elroi.lemurloop.data.local.MIGRATION_9_10,
                com.elroi.lemurloop.data.local.MIGRATION_10_11,
                com.elroi.lemurloop.data.local.MIGRATION_11_12,
                com.elroi.lemurloop.data.local.MIGRATION_12_13,
                com.elroi.lemurloop.data.local.MIGRATION_13_14,
                com.elroi.lemurloop.data.local.MIGRATION_14_15,
                com.elroi.lemurloop.data.local.MIGRATION_15_16,
                com.elroi.lemurloop.data.local.MIGRATION_16_17,
                com.elroi.lemurloop.data.local.MIGRATION_17_18,
                com.elroi.lemurloop.data.local.MIGRATION_18_19,
                com.elroi.lemurloop.data.local.MIGRATION_19_20,
                com.elroi.lemurloop.data.local.MIGRATION_20_21,
                com.elroi.lemurloop.data.local.MIGRATION_21_22,
                com.elroi.lemurloop.data.local.MIGRATION_22_23,
                com.elroi.lemurloop.data.local.MIGRATION_23_24,
                com.elroi.lemurloop.data.local.MIGRATION_24_25,
                com.elroi.lemurloop.data.local.MIGRATION_25_26,
                com.elroi.lemurloop.data.local.MIGRATION_26_27,
                com.elroi.lemurloop.data.local.MIGRATION_27_28,
                com.elroi.lemurloop.data.local.MIGRATION_28_29,
                com.elroi.lemurloop.data.local.MIGRATION_29_30,
                com.elroi.lemurloop.data.local.MIGRATION_30_31,
                com.elroi.lemurloop.data.local.MIGRATION_31_32
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideAlarmDao(db: AppDatabase): AlarmDao {
        return db.alarmDao()
    }

    @Provides
    @Singleton
    fun provideDiagnosticLogDao(db: AppDatabase): DiagnosticLogDao {
        return db.diagnosticLogDao()
    }

    @Provides
    @Singleton
    fun provideAlarmRepository(dao: AlarmDao): AlarmRepository {
        return AlarmRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideDiagnosticLogRepository(
        diagnosticLogDao: DiagnosticLogDao
    ): DiagnosticLogRepository {
        return DiagnosticLogRepositoryImpl(diagnosticLogDao)
    }

    @Provides
    @Singleton
    fun provideTimerDao(db: AppDatabase): com.elroi.lemurloop.data.local.dao.TimerDao {
        return db.timerDao()
    }

    @Provides
    @Singleton
    fun provideTimerRepository(
        dao: com.elroi.lemurloop.data.local.dao.TimerDao
    ): com.elroi.lemurloop.domain.repository.TimerRepository {
        return com.elroi.lemurloop.data.repository.TimerRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideReminderDao(db: AppDatabase): com.elroi.lemurloop.data.local.dao.ReminderDao {
        return db.reminderDao()
    }

    @Provides
    @Singleton
    fun provideReminderRepository(
        dao: com.elroi.lemurloop.data.local.dao.ReminderDao
    ): com.elroi.lemurloop.domain.repository.ReminderRepository {
        return com.elroi.lemurloop.data.repository.ReminderRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideReminderScheduler(
        app: Application
    ): com.elroi.lemurloop.domain.scheduler.ReminderScheduler {
        return com.elroi.lemurloop.data.scheduler.AndroidReminderScheduler(app)
    }

    @Provides
    @Singleton
    fun provideReminderPresenter(
        app: Application
    ): com.elroi.lemurloop.domain.reminder.ReminderPresenter {
        return com.elroi.lemurloop.data.reminder.AndroidReminderPresenter(app)
    }

    @Provides
    @Singleton
    fun provideReminderRing(
        app: Application
    ): com.elroi.lemurloop.domain.reminder.ReminderRing {
        return com.elroi.lemurloop.data.reminder.AndroidReminderRing(app)
    }

    @Provides
    @Singleton
    fun provideReminderFireHandler(
        app: Application,
        reminderRepository: com.elroi.lemurloop.domain.repository.ReminderRepository,
        reminderScheduler: com.elroi.lemurloop.domain.scheduler.ReminderScheduler,
        reminderPresenter: com.elroi.lemurloop.domain.reminder.ReminderPresenter,
        reminderRing: com.elroi.lemurloop.domain.reminder.ReminderRing
    ): com.elroi.lemurloop.domain.reminder.ReminderFireHandler {
        val deviceState = com.elroi.lemurloop.data.reminder.AndroidReminderDeviceState(app)
        return com.elroi.lemurloop.domain.reminder.ReminderFireHandler(
            repository = reminderRepository,
            scheduler = reminderScheduler,
            presenter = reminderPresenter,
            ring = reminderRing,
            deviceState = { deviceState.current() }
        )
    }

    @Provides
    @Singleton
    fun provideReminderReconciler(
        reminderRepository: com.elroi.lemurloop.domain.repository.ReminderRepository,
        reminderScheduler: com.elroi.lemurloop.domain.scheduler.ReminderScheduler,
        reminderPresenter: com.elroi.lemurloop.domain.reminder.ReminderPresenter
    ): com.elroi.lemurloop.domain.reminder.ReminderReconciler {
        return com.elroi.lemurloop.domain.reminder.ReminderReconciler(
            repository = reminderRepository,
            scheduler = reminderScheduler,
            presenter = reminderPresenter,
            onRowError = { id, error ->
                android.util.Log.e("ReminderReconciler", "row id=$id failed", error)
            }
        )
    }

    @Provides
    @Singleton
    fun provideReminderNotificationStatus(
        app: Application
    ): com.elroi.lemurloop.domain.reminder.ReminderNotificationStatus {
        return com.elroi.lemurloop.data.reminder.AndroidReminderNotificationStatus(app)
    }

    @Provides
    @Singleton
    fun provideReminderArming(
        reminderRepository: com.elroi.lemurloop.domain.repository.ReminderRepository,
        reminderScheduler: com.elroi.lemurloop.domain.scheduler.ReminderScheduler
    ): com.elroi.lemurloop.domain.reminder.ReminderArming {
        return com.elroi.lemurloop.domain.reminder.ReminderArming(
            repository = reminderRepository,
            scheduler = reminderScheduler
        )
    }

    @Provides
    @Singleton
    fun provideReminderDataWiper(
        reminderRepository: com.elroi.lemurloop.domain.repository.ReminderRepository,
        reminderScheduler: com.elroi.lemurloop.domain.scheduler.ReminderScheduler,
        reminderPresenter: com.elroi.lemurloop.domain.reminder.ReminderPresenter,
        reminderRing: com.elroi.lemurloop.domain.reminder.ReminderRing
    ): com.elroi.lemurloop.data.repository.ReminderDataWiper {
        return com.elroi.lemurloop.data.repository.ReminderDataWiper(
            reminderRepository = reminderRepository,
            reminderScheduler = reminderScheduler,
            reminderPresenter = reminderPresenter,
            ring = reminderRing
        )
    }

    @Provides
    @Singleton
    fun provideTimerSettingsRepository(
        app: Application
    ): com.elroi.lemurloop.domain.repository.TimerSettingsRepository {
        return com.elroi.lemurloop.data.repository.TimerSettingsRepositoryImpl(
            app.timerSettingsDataStore
        )
    }

    @Provides
    @Singleton
    fun provideTimerScheduler(
        app: Application
    ): com.elroi.lemurloop.domain.scheduler.TimerScheduler {
        return com.elroi.lemurloop.data.scheduler.AndroidTimerScheduler(app)
    }

    @Provides
    @Singleton
    fun provideTimerVoiceCueScheduler(
        app: Application
    ): com.elroi.lemurloop.domain.scheduler.TimerVoiceCueScheduler {
        return com.elroi.lemurloop.data.scheduler.AndroidTimerVoiceCueScheduler(app)
    }

    @Provides
    @Singleton
    fun provideTimerVoiceCueSpeaker(
        app: Application
    ): com.elroi.lemurloop.domain.timer.TimerVoiceCueSpeaker {
        return com.elroi.lemurloop.data.voice.AndroidTimerVoiceCueSpeaker(app)
    }

    @Provides
    @Singleton
    fun provideTimerVoiceCueCoordinator(
        repository: com.elroi.lemurloop.domain.repository.TimerRepository,
        settingsRepository: com.elroi.lemurloop.domain.repository.TimerSettingsRepository,
        scheduler: com.elroi.lemurloop.domain.scheduler.TimerVoiceCueScheduler,
        speaker: com.elroi.lemurloop.domain.timer.TimerVoiceCueSpeaker
    ): com.elroi.lemurloop.domain.timer.TimerVoiceCueCoordinatorPort {
        return com.elroi.lemurloop.domain.timer.TimerVoiceCueCoordinator(
            settings = {
                kotlinx.coroutines.runBlocking {
                    settingsRepository.get().toVoiceCueGlobals()
                }
            },
            loadTimer = { id ->
                kotlinx.coroutines.runBlocking { repository.getById(id) }
            },
            loadRunningTimers = {
                kotlinx.coroutines.runBlocking {
                    repository.getAll().filter {
                        it.phase == com.elroi.lemurloop.domain.timer.TimerPhase.Running
                    }
                }
            },
            scheduler = scheduler,
            speaker = speaker,
            now = System::currentTimeMillis
        )
    }

    @Provides
    @Singleton
    fun provideTimerBootReconciler(
        repository: com.elroi.lemurloop.domain.repository.TimerRepository,
        scheduler: com.elroi.lemurloop.domain.scheduler.TimerScheduler,
        notifier: com.elroi.lemurloop.domain.timer.TimerFinishedNotifier,
        voiceCues: com.elroi.lemurloop.domain.timer.TimerVoiceCueCoordinatorPort
    ): com.elroi.lemurloop.domain.timer.TimerBootReconciler {
        return com.elroi.lemurloop.domain.timer.TimerBootReconciler(
            repository = repository,
            scheduler = scheduler,
            notifier = notifier,
            ringRunning = { com.elroi.lemurloop.domain.timer.TimerRingSession.isRunning() },
            voiceCues = voiceCues
        )
    }

    @Provides
    @Singleton
    fun provideTimerFinishedNotifier(
        app: Application
    ): com.elroi.lemurloop.domain.timer.TimerFinishedNotifier {
        return com.elroi.lemurloop.data.timer.AndroidTimerFinishedNotifier(app)
    }

    @Provides
    @Singleton
    fun provideTimerRingStop(
        app: Application
    ): com.elroi.lemurloop.domain.timer.TimerRingStop {
        return com.elroi.lemurloop.data.timer.AndroidTimerRingStop(app)
    }

    @Provides
    @Singleton
    fun provideTimerRingControls(
        app: Application
    ): com.elroi.lemurloop.domain.timer.TimerRingControls {
        return com.elroi.lemurloop.data.timer.AndroidTimerRingControls(app)
    }

    @Provides
    @Singleton
    fun provideTimerTrackGrantReleaser(
        app: Application
    ): com.elroi.lemurloop.domain.timer.TimerTrackGrantReleaser {
        return com.elroi.lemurloop.data.timer.AndroidTimerTrackGrantReleaser(app)
    }

    @Provides
    @Singleton
    fun provideTimerDataWiper(
        timerRepository: com.elroi.lemurloop.domain.repository.TimerRepository,
        timerSettingsRepository: com.elroi.lemurloop.domain.repository.TimerSettingsRepository,
        timerScheduler: com.elroi.lemurloop.domain.scheduler.TimerScheduler,
        timerVoiceCues: com.elroi.lemurloop.domain.timer.TimerVoiceCueCoordinatorPort,
        timerRingStop: com.elroi.lemurloop.domain.timer.TimerRingStop,
        timerTrackGrantReleaser: com.elroi.lemurloop.domain.timer.TimerTrackGrantReleaser
    ): com.elroi.lemurloop.data.repository.TimerDataWiper {
        return com.elroi.lemurloop.data.repository.TimerDataWiper(
            timerRepository = timerRepository,
            timerSettingsRepository = timerSettingsRepository,
            timerScheduler = timerScheduler,
            timerVoiceCues = timerVoiceCues,
            timerRingStop = timerRingStop,
            timerTrackGrantReleaser = timerTrackGrantReleaser
        )
    }

    @Provides
    @Singleton
    fun provideStopwatchSessionDao(
        db: AppDatabase
    ): com.elroi.lemurloop.data.local.dao.StopwatchSessionDao {
        return db.stopwatchSessionDao()
    }

    @Provides
    @Singleton
    fun provideStopwatchRepository(
        dao: com.elroi.lemurloop.data.local.dao.StopwatchSessionDao
    ): com.elroi.lemurloop.domain.repository.StopwatchRepository {
        return com.elroi.lemurloop.data.repository.StopwatchRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideStopwatchSettingsRepository(
        app: Application
    ): com.elroi.lemurloop.domain.repository.StopwatchSettingsRepository {
        return com.elroi.lemurloop.data.repository.StopwatchSettingsRepositoryImpl(
            app.stopwatchSettingsDataStore
        )
    }

    @Provides
    @Singleton
    fun provideStopwatchSessionShade(
        app: Application
    ): com.elroi.lemurloop.domain.stopwatch.StopwatchSessionShade {
        return com.elroi.lemurloop.data.stopwatch.AndroidStopwatchSessionShade(app)
    }

    @Provides
    @Singleton
    fun provideStopwatchController(
        repository: com.elroi.lemurloop.domain.repository.StopwatchRepository,
        shade: com.elroi.lemurloop.domain.stopwatch.StopwatchSessionShade
    ): com.elroi.lemurloop.domain.stopwatch.StopwatchController {
        return com.elroi.lemurloop.domain.stopwatch.StopwatchController(
            repository = repository,
            shade = shade,
            nowElapsedRealtime = android.os.SystemClock::elapsedRealtime
        )
    }

    @Provides
    @Singleton
    fun provideStopwatchBootClearStore(
        app: Application
    ): com.elroi.lemurloop.domain.stopwatch.StopwatchBootClearStore {
        return com.elroi.lemurloop.data.repository.StopwatchBootClearStoreImpl(
            app.stopwatchSettingsDataStore
        )
    }

    @Provides
    @Singleton
    fun provideStopwatchBootClearCoordinator(
        controller: com.elroi.lemurloop.domain.stopwatch.StopwatchController,
        store: com.elroi.lemurloop.domain.stopwatch.StopwatchBootClearStore
    ): com.elroi.lemurloop.domain.stopwatch.StopwatchBootClearCoordinator {
        return com.elroi.lemurloop.domain.stopwatch.StopwatchBootClearCoordinator(
            actions = com.elroi.lemurloop.domain.stopwatch.StopwatchBootClearActions {
                controller.forceClear()
            },
            store = store
        )
    }

    @Provides
    @Singleton
    fun provideStopwatchDataWiper(
        controller: com.elroi.lemurloop.domain.stopwatch.StopwatchController,
        settingsRepository: com.elroi.lemurloop.domain.repository.StopwatchSettingsRepository
    ): com.elroi.lemurloop.data.repository.StopwatchDataWiper {
        return com.elroi.lemurloop.data.repository.StopwatchDataWiper(
            controller = controller,
            settingsRepository = settingsRepository
        )
    }

    @Provides
    @Singleton
    fun provideQuickAlarmSettingsRepository(
        app: Application
    ): com.elroi.lemurloop.domain.repository.QuickAlarmSettingsRepository {
        return com.elroi.lemurloop.data.repository.QuickAlarmSettingsRepositoryImpl(
            app.quickAlarmSettingsDataStore
        )
    }

    @Provides
    @Singleton
    fun provideQuickAlarmDataWiper(
        settingsRepository: com.elroi.lemurloop.domain.repository.QuickAlarmSettingsRepository
    ): com.elroi.lemurloop.data.repository.QuickAlarmDataWiper {
        return com.elroi.lemurloop.data.repository.QuickAlarmDataWiper(settingsRepository)
    }

    @Provides
    @Singleton
    fun provideAppDataRepository(
        appDatabase: AppDatabase,
        settingsManager: com.elroi.lemurloop.domain.manager.SettingsManager,
        timerDataWiper: com.elroi.lemurloop.data.repository.TimerDataWiper,
        stopwatchDataWiper: com.elroi.lemurloop.data.repository.StopwatchDataWiper,
        quickAlarmDataWiper: com.elroi.lemurloop.data.repository.QuickAlarmDataWiper,
        reminderDataWiper: com.elroi.lemurloop.data.repository.ReminderDataWiper,
    ): AppDataRepository {
        // Dual construction: Hilt also @Inject-constructs AppDataRepositoryImpl; keep args in sync.
        return AppDataRepositoryImpl(
            appDatabase,
            settingsManager,
            timerDataWiper,
            stopwatchDataWiper,
            quickAlarmDataWiper,
            reminderDataWiper,
        )
    }

    @Provides
    @Singleton
    fun provideAlarmScheduler(
        app: Application,
        briefingGenerator: com.elroi.lemurloop.domain.generator.BriefingGenerator
    ): com.elroi.lemurloop.domain.scheduler.AlarmScheduler {
        return com.elroi.lemurloop.data.scheduler.AndroidAlarmScheduler(app, briefingGenerator)
    }

    @Provides
    @Singleton
    fun provideDemoAlarmSeeder(
        alarmRepository: AlarmRepository,
        alarmScheduler: com.elroi.lemurloop.domain.scheduler.AlarmScheduler
    ): com.elroi.lemurloop.domain.manager.DemoAlarmSeeder {
        return com.elroi.lemurloop.domain.manager.DemoAlarmSeeder(alarmRepository, alarmScheduler)
    }

    @Provides
    @Singleton
    fun provideTtsEngine(
        manager: com.elroi.lemurloop.domain.manager.TextToSpeechManager
    ): com.elroi.lemurloop.domain.manager.TtsEngine = manager

    @Provides
    @Singleton
    fun provideGoogleCloudTtsEngine(
        app: Application,
        settingsManager: com.elroi.lemurloop.domain.manager.SettingsManager
    ): com.elroi.lemurloop.data.local.GoogleCloudTtsEngine {
        return com.elroi.lemurloop.data.local.GoogleCloudTtsEngine(app, settingsManager)
    }

    @Provides
    @Singleton
    fun provideSmsSender(
        impl: com.elroi.lemurloop.domain.manager.AndroidSmsSender
    ): com.elroi.lemurloop.domain.manager.SmsSender = impl

    @Provides
    @Singleton
    fun provideMainThreadPoster(
        impl: com.elroi.lemurloop.domain.manager.HandlerMainThreadPoster
    ): com.elroi.lemurloop.domain.manager.MainThreadPoster = impl
}
