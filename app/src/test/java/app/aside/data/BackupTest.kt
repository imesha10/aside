package app.aside.data

import androidx.room.Room
import app.aside.TestApp
import app.aside.ui.settings.SettingsViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class BackupTest {
    private lateinit var app: TestApp

    @Before fun setUp() { app = RuntimeEnvironment.getApplication() as TestApp }

    private suspend fun fill() {
        val threads = app.container.threads
        val a = threads.create("a", ""); threads.send(a, "one"); threads.send(a, "“two” 🌱\nlines"); threads.saveDraft(a, "half")
        val b = threads.create("b"); threads.send(b, "three"); threads.archive(b)
    }

    private suspend fun AsideDatabase.everything() =
        dao().allThreads().map { t -> t.copy(id = 0) to dao().textsOf(t.id).map { it.copy(id = 0, threadId = 0) } }

    @Test fun roundTrip() = runBlocking {
        fill()
        val other = Room.inMemoryDatabaseBuilder(app, AsideDatabase::class.java).allowMainThreadQueries().build()
        val backup = Backup(other) { 0 }
        val content = app.container.backup.export()
        assertEquals(RestoreResult.Added(2, 3), backup.restore(content))
        assertEquals(app.container.database.everything(), other.everything())
        assertEquals(RestoreResult.Added(0, 0), backup.restore(content))
        other.close()
    }

    @Test fun restoringBringsBackADeletedThreadAndKeepsTheRest() = runBlocking {
        fill()
        val content = app.container.backup.export()
        val first = app.container.database.dao().allThreads().first()
        app.container.threads.deleteThread(first.id)
        val extra = app.container.threads.create("new since"); app.container.threads.send(extra, "keep me")
        assertEquals(RestoreResult.Added(1, 2), app.container.backup.restore(content))
        assertEquals(setOf("a", "b", "new since"), app.container.database.dao().allThreads().map { it.topic }.toSet())
    }

    @Test fun otherFilesAreRefused() = runBlocking {
        for (bad in listOf("", "hello", "{}", "[1]", """{"app":"x","format":1,"exportedAt":0,"threads":[]}""", """{"app":"aside","format":2,"exportedAt":0,"threads":[]}""")) {
            assertEquals(bad, RestoreResult.NotABackup, app.container.backup.restore(bad))
        }
    }

    @Test fun wording() {
        assertEquals("Added 1 thread and 41 texts", SettingsViewModel.describe(RestoreResult.Added(1, 41)))
        assertEquals("Everything in that backup is already here", SettingsViewModel.describe(RestoreResult.Added(0, 0)))
    }
}
