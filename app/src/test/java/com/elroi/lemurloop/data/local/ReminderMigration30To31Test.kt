package com.elroi.lemurloop.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

/** Locks reminders table migration endpoints (30→31). */
class ReminderMigration30To31Test {

    @Test
    fun migration_isRegisteredAt30to31() {
        assertEquals(30, MIGRATION_30_31.startVersion)
        assertEquals(31, MIGRATION_30_31.endVersion)
    }
}
