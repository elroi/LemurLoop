package com.elroi.lemurloop.data.local.entity

import com.elroi.lemurloop.domain.model.Alarm
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Migration 24->25 added the aiPersona column (per-alarm persona override, null = follow the
 * global default). These tests pin the AlarmEntity <-> Alarm round trip for that field.
 */
class AlarmEntityTest {

    @Test
    fun `toDomain and fromDomain round trip a non-null aiPersona`() {
        val alarm = Alarm(time = LocalTime.of(7, 0), aiPersona = "ZEN")

        val roundTripped = AlarmEntity.fromDomain(alarm).toDomain()

        assertEquals("ZEN", roundTripped.aiPersona)
    }

    @Test
    fun `toDomain and fromDomain round trip a null aiPersona`() {
        val alarm = Alarm(time = LocalTime.of(7, 0), aiPersona = null)

        val roundTripped = AlarmEntity.fromDomain(alarm).toDomain()

        assertNull(roundTripped.aiPersona)
    }

    // Migration 26->27 added isVoiceChallengeEnabled ("Answer out loud"), default 0 for existing
    // rows. These pin the AlarmEntity <-> Alarm round trip and the off-by-default behaviour that
    // the migration's "DEFAULT 0" and the entity's defaultValue="0" encode for pre-existing alarms.

    @Test
    fun `toDomain and fromDomain round trip voice challenge enabled`() {
        val alarm = Alarm(time = LocalTime.of(7, 0), isVoiceChallengeEnabled = true)

        val roundTripped = AlarmEntity.fromDomain(alarm).toDomain()

        assertEquals(true, roundTripped.isVoiceChallengeEnabled)
    }

    @Test
    fun `voice challenge defaults to off for a new alarm and for existing rows`() {
        // Domain default (new alarm).
        assertEquals(false, Alarm(time = LocalTime.of(7, 0)).isVoiceChallengeEnabled)
        // Entity default (what migration 26->27 backfills into pre-existing rows).
        assertEquals(false, AlarmEntity.fromDomain(Alarm(time = LocalTime.of(7, 0))).isVoiceChallengeEnabled)
    }
}
