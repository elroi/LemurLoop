package com.elroi.lemurloop.domain.generator

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Keeps the date, weather, calendar and fact lines owned by the app in both writing modes. */
internal class EnglishBriefing private constructor(
    private val greeting: String,
    private val factLines: List<String>,
    private val persona: EnglishPersona,
    private val date: LocalDate
) {
    fun localScript(): String {
        val opening = persona.openings[Math.floorMod(date.toEpochDay(), persona.openings.size.toLong()).toInt()]
        val closing = persona.closings[Math.floorMod(date.toEpochDay(), persona.closings.size.toLong()).toInt()]
        return render(opening, closing)
    }

    fun cloudPrompt(personaInstructions: String): String = """
        Write two short spoken lines for an English wake-up briefing.
        Character: ${persona.direction}
        Delivery preferences: $personaInstructions

        The app inserts the greeting, date, weather, calendar, and fact itself.
        Write an opening after the greeting and a closing after the briefing.
        Use at most two gentle joke beats about ordinary mornings. Be warm and vary the phrasing.
        Avoid mocking the listener, shouting, specific claims or promises, identifying details, and sensitive topics.
        Use plain English and complete sentences, at most 20 words per line. Do not ask questions.

        Return exactly two lines with these labels, without quotes, headings, or formatting:
        OPEN: an opening line
        CLOSE: a closing line
    """.trimIndent()

    fun withCloudLines(response: String): String? {
        val lines = response.trim().lines()
        if (lines.size != 2) return null
        val opening = extractLine(lines[0], "OPEN:") ?: return null
        val closing = extractLine(lines[1], "CLOSE:") ?: return null
        return render(opening, closing)
    }

    private fun render(opening: String, closing: String): String =
        (listOf("$greeting $opening") + factLines + closing).joinToString("\n\n")

    companion object {
        fun compose(
            personaId: String,
            name: String,
            date: LocalDate,
            location: String,
            weather: String,
            calendar: String,
            funFact: String
        ): EnglishBriefing {
            val persona = EnglishPersona.entries.find { it.name == personaId } ?: EnglishPersona.COACH
            val shortName = name.trim().replace(Regex("\\s+"), " ")
            val greeting = if (shortName.isBlank()) "${persona.greeting}." else "${persona.greeting}, $shortName."
            val factLines = buildList {
                add("Today is ${date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.ENGLISH))}.")
                if (weather.isNotBlank()) {
                    val weatherLine = if (location.isBlank()) weather.trim()
                    else "${persona.weatherLead} $location: ${weather.trim()}"
                    add(sentence(weatherLine))
                }
                if (calendar.isNotBlank()) add(sentence(calendar.trim()))
                if (funFact.isNotBlank()) add(sentence("${persona.factLead} ${funFact.trim()}"))
            }
            return EnglishBriefing(greeting, factLines, persona, date)
        }

        private fun sentence(text: String): String =
            if (text.lastOrNull() in listOf('.', '!', '?')) text else "$text."

        private fun extractLine(line: String, prefix: String): String? {
            if (!line.startsWith("$prefix ")) return null
            val text = line.removePrefix(prefix).trim()
            return text.takeIf {
                it.length in 4..140 && it.split(Regex("\\s+")).size <= 20 &&
                    (it.endsWith('.') || it.endsWith('!')) &&
                    it.none { c -> c.isDigit() || c.isISOControl() || c in "#*_`[]<>?" }
            }
        }
    }
}

private enum class EnglishPersona(
    val greeting: String,
    val direction: String,
    val weatherLead: String,
    val factLead: String,
    val openings: List<String>,
    val closings: List<String>
) {
    COACH(
        "Morning",
        "No-Nonsense Coach. Supportive and direct, with short sentences and lightly mock-serious accountability.",
        "Weather check for", "One fact for the road.",
        listOf(
            "Feet on the floor. That's the whole first assignment.",
            "Start small. The blanket can file an appeal later.",
            "Sit up first. We can build the rest from there."
        ),
        listOf(
            "Water first. Then pick the first thing that matters.",
            "That's the plan. Give yourself a minute to get moving.",
            "One thing at a time. You've got the first one.",
            "Pick a small next step and make it yours."
        )
    ),
    COMEDIAN(
        "Hey",
        "Dry Best Friend. Affectionate and conversational, with understatement and quiet timing.",
        "A report from the outdoors in", "One small fact.",
        listOf(
            "Morning has arrived without consulting either of us.",
            "The day is open for business. Its hours were never up for discussion.",
            "Here we are again. I brought the briefing. You can bring the coffee."
        ),
        listOf(
            "That's the news. Take a minute for yourself.",
            "Coffee can be your first meeting if you want.",
            "Consider yourself briefed. Everything else can wait until you sit up.",
            "That's the shape of the day. Start wherever you can."
        )
    ),
    ZEN(
        "Good morning",
        "Calm Oddball. Grounded and gently strange, with clean pauses and one unexpectedly concrete image.",
        "Outside in", "Small curiosity for the morning.",
        listOf(
            "Take a breath. Think of the morning as a drawer you can open an inch at a time.",
            "You can start slowly. A kettle never apologizes for warming up.",
            "Let the room come into focus. The rest of the day can wait at the door."
        ),
        listOf(
            "Begin with one small movement. The morning can meet you there.",
            "Leave a little space between knowing what comes next and doing it.",
            "Put your feet somewhere steady. That's enough to begin.",
            "Take the next thing at the pace you can manage."
        )
    ),
    HYPEMAN(
        "You're up",
        "Excited Teammate. Bright and affectionate, with one sports-style exaggeration and a clear energetic peak.",
        "Conditions on the field in", "A quick fact from the sidelines.",
        listOf(
            "First win of the morning. No replay needed.",
            "An opening move from the home team! Sitting up counts.",
            "Welcome to the first round. The bar is one foot on the floor, and I like our chances."
        ),
        listOf(
            "Pick your first move and take the field!",
            "Take a sip of water and call that a warm-up.",
            "That's our lineup. One move at a time is still a game plan.",
            "Start with whatever is closest. I'm cheering for that."
        )
    )
}
