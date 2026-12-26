package app.aside.data

import app.aside.TestApp
import app.aside.at
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class RepositoryTest {
    private lateinit var app: TestApp
    private lateinit var threads: ThreadRepository

    @Before fun setUp() {
        app = RuntimeEnvironment.getApplication() as TestApp
        threads = app.container.threads
    }

    private fun tick(minutes: Int = 1) { app.now += minutes * 60_000L }
    private suspend fun names() = threads.active().first().map { it.thread.topic }

    @Test fun newestActivityComesFirst() = runBlocking {
        val a = threads.create("a"); tick()
        val b = threads.create("b"); tick()
        threads.send(a, "hello")
        assertEquals(listOf("a", "b"), names())
        tick(); threads.send(b, "there")
        assertEquals(listOf("b", "a"), names())
    }

    @Test fun archiveThenUndoKeepsThePlace() = runBlocking {
        val ids = listOf("a", "b", "c").map { threads.create(it).also { tick() } }
        threads.archive(ids[1])
        assertEquals(listOf("c", "a"), names())
        assertEquals(listOf("b"), threads.archived().first().map { it.thread.topic })
        threads.setArchivedAt(ids[1], null)
        assertEquals(listOf("c", "b", "a"), names())
    }

    @Test fun sendingBringsAnArchivedThreadBackAndClearsTheDraft() = runBlocking {
        val a = threads.create("a", "half")
        threads.archive(a)
        threads.send(a, "  back  ")
        val row = threads.active().first().single()
        assertEquals("back", row.lastText)
        assertEquals("", row.thread.draft)
    }

    @Test fun blankTextIsNotSent() = runBlocking {
        val a = threads.create("a")
        assertNull(threads.send(a, " \n "))
        assertEquals(0, threads.textCount(a))
    }

    @Test fun orderSurvivesAClockThatJumpsBack() = runBlocking {
        val a = threads.create("a")
        threads.send(a, "one"); app.now -= 3_600_000; threads.send(a, "two")
        assertEquals(listOf("one", "two"), threads.texts(a).first().map { it.body })
    }

    @Test fun deletingTheNewestTextAndUndoing() = runBlocking {
        val a = threads.create("a")
        threads.send(a, "one"); tick(); threads.send(a, "two")
        val before = threads.texts(a).first()
        val deleted = threads.deleteText(before.last())!!
        assertEquals("one", threads.active().first().single().lastText)
        assertEquals(before.first().createdAt, threads.find(a)!!.updatedAt)
        threads.restoreText(deleted)
        assertEquals(before, threads.texts(a).first())
        assertEquals(before.last().createdAt, threads.find(a)!!.updatedAt)
    }

    @Test fun undoWorksEvenIfTheThreadIsGone() = runBlocking {
        val a = threads.create("")
        threads.send(a, "only")
        val deleted = threads.deleteText(threads.texts(a).first().single())!!
        threads.deleteThreadIfEmpty(a)
        assertNull(threads.find(a))
        threads.restoreText(deleted)
        assertEquals("only", threads.active().first().single().lastText)
    }

    @Test fun onlyTrulyEmptyThreadsAreCleanedUp() = runBlocking {
        val named = threads.create("x"); val drafted = threads.create("", "y"); val texted = threads.create(""); val empty = threads.create(" ")
        threads.send(texted, "hi")
        listOf(named, drafted, texted, empty).forEach { threads.deleteThreadIfEmpty(it) }
        assertNotNull(threads.find(named)); assertNotNull(threads.find(drafted)); assertNotNull(threads.find(texted))
        assertNull(threads.find(empty))
    }

    @Test fun colorsRotate() = runBlocking {
        repeat(9) { threads.create("$it") }
        assertEquals((0..7).toList() + 0, app.container.database.dao().allThreads().map { it.color })
    }

    @Test fun searchTreatsWildcardsAsPlainCharacters() = runBlocking {
        val a = threads.create("50% done")
        threads.send(a, "gate 100% sure"); threads.send(a, "snake_case"); threads.send(a, "back\\slash")
        assertEquals(1, threads.searchTexts("100%").size)
        assertEquals(1, threads.searchTexts("_").size)
        assertEquals(1, threads.searchTexts("\\").size)
        assertEquals(1, threads.searchTopics("%").size)
        assertTrue(threads.searchTexts("nothing").isEmpty())
    }

    @Test fun editingKeepsThePlace() = runBlocking {
        val a = threads.create("a")
        val one = threads.send(a, "one")!!
        tick(); threads.send(a, "two"); tick()
        threads.editText(one, "won")
        val texts = threads.texts(a).first()
        assertEquals(listOf("won", "two"), texts.map { it.body })
        assertNotEquals(null, texts.first().editedAt)
    }

    @Test fun topicsAreOneLine() = runBlocking {
        val a = threads.create("one\n two")
        assertEquals("one two", threads.find(a)!!.topic)
        assertEquals(at("2026-12-25T09:41"), threads.find(a)!!.createdAt)
    }
}
