package com.elroi.lemurloop.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.elroi.lemurloop.data.local.dao.AlarmDao
import com.elroi.lemurloop.data.local.dao.ReminderDao
import com.elroi.lemurloop.data.local.dao.TimerDao
import com.elroi.lemurloop.data.local.entity.AlarmEntity
import com.elroi.lemurloop.data.local.entity.ReminderEntity
import com.elroi.lemurloop.data.local.entity.TimerEntity

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN crescendoDurationMinutes INTEGER NOT NULL DEFAULT 1")
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Room maps Kotlin Booleans to INTEGER (0 for false, 1 for true)
        db.execSQL("ALTER TABLE alarms ADD COLUMN isTtsEnabled INTEGER NOT NULL DEFAULT 1")
    }
}

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN isEvasiveSnooze INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE alarms ADD COLUMN evasiveSnoozesBeforeMoving INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN isSmoothFadeOut INTEGER NOT NULL DEFAULT 1")
    }
}

val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN isVibrateOnly INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN isSoundEnabled INTEGER NOT NULL DEFAULT 1")
    }
}

val MIGRATION_12_13 = object : Migration(12, 13) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN isSmartWakeupEnabled INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_13_14 = object : Migration(13, 14) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN wakeupCheckDelayMinutes INTEGER NOT NULL DEFAULT 3")
        db.execSQL("ALTER TABLE alarms ADD COLUMN wakeupCheckTimeoutSeconds INTEGER NOT NULL DEFAULT 60")
    }
}

val MIGRATION_14_15 = object : Migration(14, 15) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN smileFallbackMethod TEXT NOT NULL DEFAULT 'MATH'")
    }
}

val MIGRATION_15_16 = object : Migration(15, 16) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN mathProblemCount INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE alarms ADD COLUMN mathGraduallyIncreaseDifficulty INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_16_17 = object : Migration(16, 17) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN isBriefingEnabled INTEGER NOT NULL DEFAULT 1")
    }
}

val MIGRATION_17_18 = object : Migration(17, 18) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN isSnoozeEnabled INTEGER NOT NULL DEFAULT 1")
    }
}

val MIGRATION_18_19 = object : Migration(18, 19) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN briefingTimeoutSeconds INTEGER NOT NULL DEFAULT 30")
    }
}

val MIGRATION_19_20 = object : Migration(19, 20) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `diagnostic_logs` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, 
                `timestamp` INTEGER NOT NULL, 
                `tag` TEXT NOT NULL, 
                `message` TEXT NOT NULL, 
                `level` TEXT NOT NULL
            )
        """.trimIndent())
    }
}

val MIGRATION_20_21 = object : Migration(20, 21) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN vibrationPattern TEXT NOT NULL DEFAULT 'BASIC'")
        db.execSQL("ALTER TABLE alarms ADD COLUMN vibrationCrescendoStartGapSeconds INTEGER NOT NULL DEFAULT 30")
    }
}

val MIGRATION_21_22 = object : Migration(21, 22) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN notifyBuddyOnSet INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE alarms ADD COLUMN notifyBuddyOnChangeOrDismiss INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_22_23 = object : Migration(22, 23) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN buddyLifecycleSetMessage TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE alarms ADD COLUMN buddyLifecycleFollowUpMessage TEXT DEFAULT NULL")
    }
}

val MIGRATION_23_24 = object : Migration(23, 24) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN buddyLifecycleScheduleChangedMessage TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE alarms ADD COLUMN buddyLifecycleDismissedMessage TEXT DEFAULT NULL")
        db.execSQL(
            """
            UPDATE alarms SET buddyLifecycleScheduleChangedMessage = buddyLifecycleFollowUpMessage
            WHERE buddyLifecycleFollowUpMessage IS NOT NULL
            """.trimIndent()
        )
        db.execSQL(
            """
            UPDATE alarms SET buddyLifecycleDismissedMessage = buddyLifecycleFollowUpMessage
            WHERE buddyLifecycleFollowUpMessage IS NOT NULL
            """.trimIndent()
        )
    }
}

val MIGRATION_24_25 = object : Migration(24, 25) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN aiPersona TEXT DEFAULT NULL")
    }
}

val MIGRATION_25_26 = object : Migration(25, 26) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `timers` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `label` TEXT NOT NULL,
                `originalDurationMillis` INTEGER NOT NULL,
                `endsAtEpochMillis` INTEGER,
                `pausedRemainingMillis` INTEGER,
                `phase` TEXT NOT NULL,
                `createdAtEpochMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}

val MIGRATION_26_27 = object : Migration(26, 27) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE timers ADD COLUMN voiceCueStartOverride INTEGER DEFAULT NULL;")
        db.execSQL("ALTER TABLE timers ADD COLUMN voiceCueMidRemainingOverride INTEGER DEFAULT NULL;")
        db.execSQL("ALTER TABLE timers ADD COLUMN voiceCueLastTenOverride INTEGER DEFAULT NULL;")
    }
}

val MIGRATION_27_28 = object : Migration(27, 28) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Voice challenge opt-in ("Answer out loud"). Existing rows default to 0 (off).
        // Renumbered from a colliding 26->27 after the timer voice-cue 26->27 migration
        // landed on main; alarms voice challenge now upgrades at 27->28.
        db.execSQL("ALTER TABLE alarms ADD COLUMN isVoiceChallengeEnabled INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_28_29 = object : Migration(28, 29) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `stopwatch_session` (
                `id` INTEGER NOT NULL,
                `phase` TEXT NOT NULL,
                `accumulatedMillis` INTEGER NOT NULL,
                `runStartedElapsedRealtime` INTEGER,
                `lapsText` TEXT NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
    }
}

/**
 * Singleton stopwatch_session → multi-row with AUTOINCREMENT id + optional label.
 * SQLite cannot ALTER a non-AUTOINCREMENT PK into AUTOINCREMENT; recreate-copy-drop-rename only.
 */
val MIGRATION_29_30 = object : Migration(29, 30) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `stopwatch_session_new` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `label` TEXT,
                `phase` TEXT NOT NULL,
                `accumulatedMillis` INTEGER NOT NULL,
                `runStartedElapsedRealtime` INTEGER,
                `lapsText` TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO `stopwatch_session_new` (
                `id`, `label`, `phase`, `accumulatedMillis`, `runStartedElapsedRealtime`, `lapsText`
            )
            SELECT
                `id`, NULL, `phase`, `accumulatedMillis`, `runStartedElapsedRealtime`, `lapsText`
            FROM `stopwatch_session`
            """.trimIndent()
        )
        db.execSQL("DROP TABLE `stopwatch_session`")
        db.execSQL("ALTER TABLE `stopwatch_session_new` RENAME TO `stopwatch_session`")
    }
}

/** Adds the reminders table (ACX-shaped Reminder subsystem). */
val MIGRATION_30_31 = object : Migration(30, 31) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `reminders` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `title` TEXT NOT NULL,
                `iconId` TEXT NOT NULL,
                `isEnabled` INTEGER NOT NULL,
                `priority` TEXT NOT NULL,
                `soundUri` TEXT,
                `isSoundEnabled` INTEGER NOT NULL,
                `isVibrate` INTEGER NOT NULL,
                `repeatMode` TEXT NOT NULL,
                `timeOfDayHour` INTEGER,
                `timeOfDayMinute` INTEGER,
                `daysOfWeek` TEXT NOT NULL,
                `dayOfMonth` INTEGER,
                `monthOfYear` INTEGER,
                `intervalHours` INTEGER,
                `nHoursAnchorEpochMillis` INTEGER,
                `dailyTimes` TEXT NOT NULL,
                `activeFromEpochMillis` INTEGER,
                `activeTillEpochMillis` INTEGER,
                `createdAtEpochMillis` INTEGER NOT NULL,
                `updatedAtEpochMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}

/** Persists last armed AlarmManager trigger for missed-fire reconcile (PR2). */
val MIGRATION_31_32 = object : Migration(31, 32) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `reminders` ADD COLUMN `lastScheduledEpochMillis` INTEGER"
        )
    }
}

@Database(entities = [
    AlarmEntity::class,
    com.elroi.lemurloop.data.local.entity.SleepRecordEntity::class,
    com.elroi.lemurloop.data.local.entity.DiagnosticLogEntity::class,
    TimerEntity::class,
    com.elroi.lemurloop.data.local.entity.StopwatchSessionEntity::class,
    ReminderEntity::class
], version = 32, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun sleepRecordDao(): com.elroi.lemurloop.data.local.dao.SleepRecordDao
    abstract fun diagnosticLogDao(): com.elroi.lemurloop.data.local.dao.DiagnosticLogDao
    abstract fun timerDao(): TimerDao
    abstract fun stopwatchSessionDao(): com.elroi.lemurloop.data.local.dao.StopwatchSessionDao
    abstract fun reminderDao(): ReminderDao
}
