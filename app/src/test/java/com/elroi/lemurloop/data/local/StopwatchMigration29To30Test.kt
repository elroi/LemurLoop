package com.elroi.lemurloop.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

/** Locks recreate migration endpoints for multi-row AUTOINCREMENT (29→30). */
class StopwatchMigration29To30Test {

    @Test
    fun migration_isRegisteredAt29to30() {
        assertEquals(29, MIGRATION_29_30.startVersion)
        assertEquals(30, MIGRATION_29_30.endVersion)
    }
}
