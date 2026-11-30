package com.elroi.lemurloop.domain.stopwatch

/**
 * Serializes laps into one Room TEXT column (gate G5).
 *
 * Wire format: `number,splitMillis,totalMillis` records joined by `;`, newest first.
 * Example: `2,500,1500;1,1000,1000`
 *
 * Corrupt or partial TEXT → empty list (caller keeps phase/accumulated unless phase itself is bad).
 */
object StopwatchLapCodec {

    fun encode(laps: List<StopwatchLap>): String {
        if (laps.isEmpty()) return ""
        return laps.joinToString(separator = ";") { lap ->
            "${lap.number},${lap.splitMillis},${lap.totalMillis}"
        }
    }

    fun decode(text: String?): List<StopwatchLap> {
        if (text.isNullOrEmpty()) return emptyList()
        val parts = text.split(';')
        if (parts.isEmpty()) return emptyList()
        val laps = ArrayList<StopwatchLap>(parts.size)
        for (part in parts) {
            val fields = part.split(',')
            if (fields.size != 3) return emptyList()
            val number = fields[0].toIntOrNull() ?: return emptyList()
            val split = fields[1].toLongOrNull() ?: return emptyList()
            val total = fields[2].toLongOrNull() ?: return emptyList()
            laps += StopwatchLap(number = number, splitMillis = split, totalMillis = total)
        }
        return laps
    }
}
