package app.aside.domain

import java.text.BreakIterator
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Everything about time and naming. Pure Kotlin: no Android imports, no clock reads. */

const val SITTING_BREAK_MS = 60 * 60_000L   // an hour or more of silence shows a timestamp
const val BURST_BREAK_MS = 5 * 60_000L      // five minutes or more starts a new group of bubbles

data class TextInput(val id: Long, val body: String, val createdAt: Long)

data class TimelineRow(
    val id: Long,
    val body: String,
    val createdAt: Long,
    val stamp: String?,        // centered timestamp above this text, or null
    val opensGroup: Boolean,   // true: top-right corner 20dp, false: 4dp
    val closesGroup: Boolean,  // true: bottom-right corner 20dp, false: 4dp
)

private fun fmt(pattern: String) = DateTimeFormatter.ofPattern(pattern, Locale.US)

fun clockTime(at: ZonedDateTime, is24h: Boolean): String =
    at.format(fmt(if (is24h) "HH:mm" else "h:mm a"))

fun stampText(atMs: Long, now: Long, zone: ZoneId, is24h: Boolean): String {
    val at = Instant.ofEpochMilli(atMs).atZone(zone)
    val d = at.toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val day = when (ChronoUnit.DAYS.between(d, today)) {
        0L -> "Today"
        1L -> "Yesterday"
        in 2L..6L -> d.format(fmt("EEEE"))
        else -> d.format(fmt(if (d.year == today.year) "EEEE, MMM d" else "MMM d, yyyy"))
    }
    return "$day \u2022 ${clockTime(at, is24h)}"
}

/** [texts] oldest first. Returns rows oldest first; the screen reverses them. */
fun buildTimeline(texts: List<TextInput>, now: Long, zone: ZoneId, is24h: Boolean): List<TimelineRow> {
    fun gapBefore(i: Int) = if (i == 0) Long.MAX_VALUE else texts[i].createdAt - texts[i - 1].createdAt
    return texts.mapIndexed { i, text ->
        TimelineRow(
            id = text.id,
            body = text.body,
            createdAt = text.createdAt,
            stamp = if (gapBefore(i) >= SITTING_BREAK_MS) stampText(text.createdAt, now, zone, is24h) else null,
            opensGroup = gapBefore(i) >= BURST_BREAK_MS,
            closesGroup = i == texts.lastIndex || gapBefore(i + 1) >= BURST_BREAK_MS,
        )
    }
}

/** Time at the right of a thread row: Now, 12 min, 3:42 PM, Wed, Feb 27, Feb 27, 2025. */
fun listTime(atMs: Long, now: Long, zone: ZoneId, is24h: Boolean): String {
    val at = Instant.ofEpochMilli(atMs).atZone(zone)
    val d = at.toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val minutes = (now - atMs).coerceAtLeast(0) / 60_000
    val days = ChronoUnit.DAYS.between(d, today)
    return when {
        minutes < 1 -> "Now"
        minutes < 60 -> "$minutes min"
        days <= 0L -> clockTime(at, is24h)
        days < 7 -> d.format(fmt("EEE"))
        d.year == today.year -> d.format(fmt("MMM d"))
        else -> d.format(fmt("MMM d, yyyy"))
    }
}

/** The name shown for a thread. A thread may have no topic; then its first text names it. */
fun displayTopic(topic: String, firstText: String?, draft: String): String {
    val source = listOf(topic, firstText.orEmpty(), draft)
        .map { it.trim().lineSequence().first().trim() }
    if (source[0].isNotEmpty()) return source[0]
    val line = source.drop(1).firstOrNull { it.isNotEmpty() } ?: return "Untitled"
    if (line.length <= 40) return line
    val cut = line.take(40)
    val space = if (line[40] == ' ') 40 else cut.lastIndexOf(' ')
    return (if (space >= 20) cut.take(space) else cut).trimEnd(' ', ',', '.', ';', ':') + "…"
}

/** First visible character of a name, for the avatar. Handles emoji; skips opening punctuation. */
fun avatarGlyph(name: String): String {
    val s = name.trim()
    if (s.isEmpty()) return "?"
    val it = BreakIterator.getCharacterInstance(Locale.US).apply { setText(s) }
    var start = it.first()
    var end = it.next()
    var fallback: String? = null
    while (end != BreakIterator.DONE) {
        val g = s.substring(start, end)
        if (fallback == null) fallback = g
        val c = g.codePointAt(0)
        if (Character.isLetterOrDigit(c) || c > 0x2190) return g.uppercase(Locale.US)
        start = end
        end = it.next()
    }
    return fallback ?: "?"
}
