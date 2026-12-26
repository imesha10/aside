package app.aside.domain

import app.aside.NewYork
import app.aside.at
import org.junit.Assert.assertEquals
import org.junit.Test

class TimelineTest {
    private val now = at("2026-12-25T12:00")

    /** "stamp O C" per text: O opens a group, C closes one, "-" means no stamp. */
    private fun shape(vararg times: String): String =
        buildTimeline(times.mapIndexed { i, t -> TextInput(i.toLong(), "x", at(t)) }, now, NewYork, false)
            .joinToString(" / ") { (it.stamp ?: "-") + (if (it.opensGroup) " O" else "") + (if (it.closesGroup) " C" else "") }

    @Test fun noTexts() = assertEquals("", shape())

    @Test fun oneText() = assertEquals("Friday, Dec 4 • 3:42 PM O C", shape("2026-12-04T15:42"))

    @Test fun threeInARowJoin() =
        assertEquals("Today • 9:00 AM O / - / - C", shape("2026-12-25T09:00", "2026-12-25T09:01", "2026-12-25T09:02"))

    @Test fun fiveMinutesOpensAGroup() {
        assertEquals("Today • 9:00 AM O / - C", shape("2026-12-25T09:00", "2026-12-25T09:04:59"))
        assertEquals("Today • 9:00 AM O C / - O C", shape("2026-12-25T09:00", "2026-12-25T09:05"))
    }

    @Test fun anHourShowsATimestamp() {
        assertEquals("Yesterday • 9:00 AM O C / - O C", shape("2026-12-24T09:00", "2026-12-24T09:59:59"))
        assertEquals(
            "Yesterday • 9:00 AM O C / Yesterday • 10:00 AM O C",
            shape("2026-12-24T09:00", "2026-12-24T10:00"),
        )
    }

    @Test fun stampsByAge() {
        assertEquals("Saturday • 9:00 AM", stampText(at("2026-12-19T09:00"), now, NewYork, false))
        assertEquals("Friday, Dec 18 • 9:00 AM", stampText(at("2026-12-18T09:00"), now, NewYork, false))
        assertEquals("Dec 18, 2025 • 21:05", stampText(at("2025-12-18T21:05"), now, NewYork, true))
    }

    @Test fun listTimes() {
        fun time(t: String) = listTime(at(t), now, NewYork, false)
        assertEquals("Now", time("2026-12-25T11:59:30"))
        assertEquals("Now", time("2026-12-25T12:03"))
        assertEquals("2 min", time("2026-12-25T11:58"))
        assertEquals("59 min", time("2026-12-25T11:00:30"))
        assertEquals("11:00 AM", time("2026-12-25T11:00"))
        assertEquals("Thu", time("2026-12-24T23:00"))
        assertEquals("Sat", time("2026-12-19T09:02"))
        assertEquals("Dec 18", time("2026-12-18T09:02"))
        assertEquals("Dec 18, 2025", time("2025-12-18T09:02"))
        assertEquals("20 min", listTime(at("2026-12-24T23:50"), at("2026-12-25T00:10"), NewYork, false))
    }

    @Test fun names() {
        assertEquals("Quit in March?", displayTopic("  Quit in March?\n", null, ""))
        assertEquals(
            "what if the whole reason I like airports…",
            displayTopic("", "what if the whole reason I like airports is waiting", ""),
        )
        assertEquals("half a thou", displayTopic("", null, "half a thou"))
        assertEquals("Untitled", displayTopic("", null, ""))
    }

    @Test fun glyphs() = assertEquals(
        listOf("W", "Q", "🌱", "4", "M", "?"),
        listOf("why", "“quoted”", "🌱 garden", "42 things", "(maybe)", "").map(::avatarGlyph),
    )
}
