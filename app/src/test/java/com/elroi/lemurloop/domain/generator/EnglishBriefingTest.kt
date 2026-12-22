package com.elroi.lemurloop.domain.generator

import com.elroi.lemurloop.util.BriefingUtils
import com.elroi.lemurloop.domain.manager.AlarmDefaults
import com.elroi.lemurloop.domain.manager.BriefingCacheEntry
import com.elroi.lemurloop.domain.manager.resolvePersonaPrompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class EnglishBriefingTest {
    private val personas = listOf("COACH", "COMEDIAN", "ZEN", "HYPEMAN")
    private val thursday = LocalDate.of(2026, 12, 17)
    private val name = "Mara"
    private val location = "Haifa"
    private val calendar = "You have 1 event today. Highlights: Keep the clear Strategy at 9:30 AM."
    private val fact = "Octopuses have three hearts."

    @Test
    fun buildLocalBriefing_calendarContainsClear_retainsTheActualEventText() {
        for (persona in personas) {
            val result = BriefingScriptBuilder().buildLocalBriefing(
                persona, location, "Sunny, 18°C", calendar, fact, Locale.US
            )
            assertTrue("$persona lost an event title or time", result.contains(calendar))
        }
    }

    @Test
    fun filterBriefingForTts_personaTitleInsideEventName_preservesTheEvent() {
        val calendar = "You have 1 event today. Highlights: The Zen Master at 9:30 AM."
        assertEquals(calendar, BriefingUtils.filterBriefingForTts("🧘 The Zen Master ✅\n\n$calendar"))
    }

    @Test
    fun filterBriefingForTts_approvedHeaders_keepsSpokenCopy() {
        for (header in listOf("🪖 No-Nonsense Coach", "🤡 Dry Best Friend", "🧘 Calm Oddball", "🚀 Excited Teammate")) {
            assertEquals(fact, BriefingUtils.filterBriefingForTts("$header ☁️\n\n$fact"))
            assertEquals(fact, BriefingUtils.filterBriefingForTts("[draft]\n$header ✅\n\n$fact"))
        }
    }

    @Test
    fun localScript_sameMorningDifferentCharacters_keepsSharedFactsWithDistinctDelivery() {
        val scripts = personas.map { compose(it).localScript() }
        assertEquals(4, scripts.toSet().size)
        assertEquals(4, scripts.map { it.substringBefore("\n\n") }.toSet().size)
        for (script in scripts) {
            assertTrue(script.contains(name))
            for (detail in listOf("Thursday, December 17", "Haifa: Sunny, 18°C", calendar, fact)) {
                assertEquals(1, Regex(Regex.escape(detail)).findAll(script).count())
            }
        }
    }

    @Test
    fun localScript_busyEmptyRainyAndPartialMornings_preservesOnlySuppliedFacts() {
        val busy = "You have 5 events today. Highlights: Notebook Planning at 8:30 AM; Lab at 10:00 AM; Review at noon."
        val empty = "No events scheduled for today."
        for (persona in personas) {
            val rainy = compose(persona, weather = "Rain, 12°C", calendar = busy).localScript()
            assertTrue(rainy.contains("Rain, 12°C"))
            assertTrue(rainy.contains(busy))
            val weekend = compose(persona, date = thursday.plusDays(2), calendar = empty).localScript()
            assertTrue(weekend.contains("Saturday, December 19"))
            assertTrue(weekend.contains(empty))
            val partial = compose(persona, weather = "", calendar = "", fact = "").localScript()
            assertEquals(3, partial.split("\n\n").size)
            assertFalse(partial.contains(location))
            assertFalse(partial.contains(fact))
        }
    }

    @Test
    fun localScript_consecutiveMornings_variesTheOpeningAndClosing() {
        for (persona in personas) {
            val first = compose(persona).localScript().split("\n\n")
            val next = compose(persona, date = thursday.plusDays(1)).localScript().split("\n\n")
            assertNotEquals(first.first(), next.first())
            assertNotEquals(first.last(), next.last())
        }
    }

    @Test
    fun localScript_weatherNeedsACity_rendersSetupMessageWithoutACityLabel() {
        val setup = "Set a weather city in Morning Experience."
        val script = EnglishBriefing.compose("COACH", name, thursday, "", setup, "", "").localScript()
        assertEquals(setup, script.split("\n\n")[2])
    }

    @Test
    fun cloudPrompt_onlyRequestsFraming_keepsBriefingInputsLocal() {
        val prompt = compose("COMEDIAN").cloudPrompt("Use dry humor.")
        assertTrue(prompt.contains("Use dry humor."))
        for (detail in listOf(name, location, calendar, fact, "18°C")) assertFalse(prompt.contains(detail))
    }

    @Test
    fun withCloudLines_validResponse_changesTheFramingButNotTheFacts() {
        val briefing = compose("ZEN")
        val result = briefing.withCloudLines("OPEN: Give the morning a little room.\nCLOSE: Start with one small thing.")
        assertNotNull(result)
        assertEquals(
            briefing.localScript().split("\n\n").drop(1).dropLast(1),
            result!!.split("\n\n").drop(1).dropLast(1)
        )
        assertTrue(result.startsWith("Good morning, Mara. Give the morning a little room."))
    }

    @Test
    fun withCloudLines_invalidOrIncompleteResponse_rejectsIt() {
        val briefing = compose("COACH")
        for (bad in listOf(
            "OPEN: First step.",
            "OPEN: It is 7 AM.\nCLOSE: Sit up.",
            "OPEN: Good start.\nCLOSE: It’s your day.\nP.S. extra copy.",
            "OPEN: # Start here.\nCLOSE: Sit up.",
            "OPEN: Good start.\nCLOSE: Do you want help?"
        )) assertNull(briefing.withCloudLines(bad))
    }

    @Test
    fun cacheKey_changedEnglishInputs_preventsAStaleBriefingFromWinning() {
        val request = BriefingRequest(
            "alarm-a", "COACH", AlarmDefaults(), Locale.US, thursday, location,
            autoLocation = false, celsius = true, cloudEnabled = true, calendarReadable = true
        )
        val key = request.cacheKey
        assertNotNull(key)
        assertEquals(key, request.copy().cacheKey)
        for (changed in listOf(
            request.copy(alarmId = "alarm-b"),
            request.copy(persona = "ZEN"),
            request.copy(date = thursday.plusDays(1)),
            request.copy(location = "Jerusalem"),
            request.copy(celsius = false),
            request.copy(locale = Locale.UK),
            request.copy(cloudEnabled = false),
            request.copy(calendarReadable = false),
            request.copy(settings = request.settings.copy(briefingIncludeCalendar = false)),
            request.copy(settings = request.settings.copy(briefingUserName = name)),
            request.copy(settings = request.settings.copy(promptCoach = "Speak gently."))
        )) assertNotEquals(key, changed.cacheKey)
        assertNull(request.copy(locale = Locale.forLanguageTag("he")).cacheKey)

        val surprise = request.copy(persona = "COACH", requestedPersona = "SURPRISE")
        assertEquals(
            surprise.cacheKey,
            surprise.copy(persona = "ZEN").cacheKey
        )

        val time = 1000L
        val legacy = BriefingCacheEntry("old draft", time, null)
        val current = BriefingCacheEntry("current draft", time, key, personaId = "COACH")
        assertNull(legacy.scriptFor(key, time))
        assertNull(current.scriptFor(null, time))
        assertEquals("current draft", current.scriptFor(key, time + 1))
        assertEquals("COACH", current.preparedFor(key, time + 1)?.personaId)
        assertNull(legacy.preparedFor(key, time + 1))
        assertNull(current.scriptFor(key, time + 7_200_000))
        assertNull(current.scriptFor(key, time - 1))
    }

    @Test
    fun resolvePersonaPrompt_onlyReplacesAnUntouchedLegacyEnglishDefault() {
        assertEquals("new", resolvePersonaPrompt("old", "old", "new", english = true))
        assertEquals("custom", resolvePersonaPrompt("custom", "old", "new", english = true))
        assertEquals("old", resolvePersonaPrompt("old", "old", "new", english = false))
    }

    private fun compose(
        persona: String,
        date: LocalDate = thursday,
        weather: String = "Sunny, 18°C",
        calendar: String = this.calendar,
        fact: String = this.fact
    ): EnglishBriefing = EnglishBriefing.compose(persona, name, date, location, weather, calendar, fact)
}
