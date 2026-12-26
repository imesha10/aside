package app.aside.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextToolsTest {
    @Test fun matchNearTheStartStaysPut() =
        assertEquals(MatchPreview("the gate was open", 4, 8), matchPreview("the gate was open", "GATE"))

    @Test fun distantMatchIsPulledIntoView() {
        val m = matchPreview("0123456789".repeat(4) + " needle end", "needle")
        assertEquals("needle", m.text.substring(m.start, m.end))
        assertEquals('…', m.text.first())
        assertEquals(21, m.start)
    }

    private fun links(s: String) = findLinks(s).map { s.substring(it.start, it.end) to it.url }

    @Test fun realLinks() {
        assertEquals(listOf("https://a.co/x?y=1" to "https://a.co/x?y=1"), links("see https://a.co/x?y=1, ok"))
        assertEquals(listOf("example.com" to "https://example.com"), links("try example.com."))
    }

    @Test fun casualPunctuationIsNotALink() = assertTrue(links("ok.now done.so nope.why me@example.com").isEmpty())

    @Test fun sharedText() {
        fun row(id: Long, body: String, stamp: String?) = TimelineRow(id, body, 0, stamp, true, true)
        assertEquals("X\n\nT1\na\nb\n\nT2\nc", shareText("X", listOf(row(1, "a", "T1"), row(2, "b", null), row(3, "c", "T2"))))
        val long = shareText("X", listOf(row(1, "z".repeat(200_000), "T")))
        assertEquals("(earlier texts left out)", long.lines()[1])
        assertTrue(long.length < SHARE_LIMIT + 100)
    }
}
