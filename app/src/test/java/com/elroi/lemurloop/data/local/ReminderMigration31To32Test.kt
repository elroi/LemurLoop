package com.elroi.lemurloop.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

/** Locks lastScheduledEpochMillis migration endpoints (31→32). */
class ReminderMigration31To32Test {

    @Test
    fun migration_isRegisteredAt31to32() {
        assertEquals(31, MIGRATION_31_32.startVersion)
        assertEquals(32, MIGRATION_31_32.endVersion)
    }
}
