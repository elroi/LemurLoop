package com.elroi.lemurloop.domain.briefing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class BriefingPersonaSelectionTest {

    @Test
    fun requestedPersona_alarmOverride_preservesFixedPersona() {
        assertEquals(
            "ZEN",
            BriefingPersonaSelection.requestedPersona(
                alarmOverride = "ZEN",
                globalDefault = "COACH",
                globalSurprise = true
            )
        )
    }

    @Test
    fun requestedPersona_globalSurprise_usesSurpriseModeWithoutChangingSavedDefault() {
        assertEquals(
            "SURPRISE",
            BriefingPersonaSelection.requestedPersona(
                alarmOverride = null,
                globalDefault = "COMEDIAN",
                globalSurprise = true
            )
        )
    }

    @Test
    fun resolve_fixedPersona_doesNotCallSurprisePicker() {
        var pickerCalled = false

        val resolved = BriefingPersonaSelection.resolve("HYPEMAN") {
            pickerCalled = true
            "COACH"
        }

        assertEquals("HYPEMAN", resolved)
        assertFalse(pickerCalled)
    }

    @Test
    fun resolve_surpriseMode_usesOneConcretePersona() {
        assertEquals(
            "COMEDIAN",
            BriefingPersonaSelection.resolve("SURPRISE") { "COMEDIAN" }
        )
    }
}
