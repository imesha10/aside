package app.aside.ui.thread

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aside.AppContainer
import app.aside.domain.TextInput
import app.aside.domain.TimelineRow
import app.aside.domain.avatarGlyph
import app.aside.domain.buildTimeline
import app.aside.domain.clockTime
import app.aside.domain.displayTopic
import app.aside.domain.shareText
import app.aside.ui.UndoBarState
import app.aside.ui.common.ThreadRowUi
import app.aside.ui.common.ticker
import app.aside.ui.common.toRow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant

@Immutable
data class ThreadUi(
    val loading: Boolean = true,
    val gone: Boolean = false,
    val name: String = "",
    val glyph: String = "",
    val color: Int = 0,
    val archived: Boolean = false,
    val rows: List<TimelineRow> = emptyList(),   // oldest first
    val editedIds: Set<Long> = emptySet(),
    val editingId: Long? = null,
) {
    /** A thread with no texts shows the "To" header, whether or not it exists in the database yet. */
    val isNew: Boolean get() = !loading && rows.isEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
class ThreadViewModel(
    private val container: AppContainer,
    private val saved: SavedStateHandle,
    routeThreadId: Long,
) : ViewModel() {
    private val threads = container.threads

    /** Null until the thread exists in the database. */
    private val threadId = MutableStateFlow(saved.get<Long>(KEY_ID) ?: routeThreadId.takeIf { it > 0 })
    private val creating = Mutex()

    /** Completed once the fields hold what the database had. Nothing is saved before that. */
    private val seeded = CompletableDeferred<Unit>()

    val topic = TextFieldState(saved.get<String>(KEY_TOPIC).orEmpty())
    val composer = TextFieldState(saved.get<String>(KEY_COMPOSER).orEmpty())

    private val editing = MutableStateFlow<Long?>(null)
    private var draftBeforeEditing = ""

    val ui: StateFlow<ThreadUi> = threadId.flatMapLatest { id ->
        if (id == null) flowOf(ThreadUi(loading = false)) else observe(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThreadUi())

    /** Existing threads offered while a new one is being addressed. */
    val matches: StateFlow<List<ThreadRowUi>> = combine(
        threads.active(), threads.archived(), snapshotFlow { topic.text.toString().trim() }, threadId,
    ) { active, archived, typed, own ->
        val now = container.clock()
        val zone = container.zone()
        val is24h = container.is24h()
        (active + archived).asSequence()
            .filter { it.thread.id != own }
            .sortedByDescending { it.thread.updatedAt }
            .map { it.toRow(now, zone, is24h) }
            .filter { it.name.contains(typed, ignoreCase = true) }
            .take(20)
            .toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            val id = threadId.value
            if (id != null && saved.get<String>(KEY_COMPOSER) == null) {
                threads.find(id)?.let {
                    topic.setTextAndPlaceCursorAtEnd(it.topic)
                    composer.setTextAndPlaceCursorAtEnd(it.draft)
                }
            }
            seeded.complete(Unit)
        }
        viewModelScope.launch {
            seeded.await()
            snapshotFlow { composer.text.toString() }.collectLatest { text ->
                if (editing.value != null) return@collectLatest
                saved[KEY_COMPOSER] = text
                delay(SAVE_DELAY)
                threadId.value?.let { threads.saveDraft(it, text) }
            }
        }
        viewModelScope.launch {
            seeded.await()
            snapshotFlow { topic.text.toString() }.collectLatest { text ->
                saved[KEY_TOPIC] = text
                delay(SAVE_DELAY)
                threadId.value?.let { threads.rename(it, text) }
            }
        }
    }

    private fun observe(id: Long): Flow<ThreadUi> =
        combine(threads.thread(id), threads.texts(id), editing, ticker()) { summary, texts, editingId, _ ->
            if (summary == null) return@combine ThreadUi(loading = false, gone = true)
            val name = displayTopic(summary.thread.topic, summary.firstText, summary.thread.draft)
            ThreadUi(
                loading = false,
                name = name,
                glyph = avatarGlyph(name),
                color = summary.thread.color,
                archived = summary.thread.archivedAt != null,
                rows = buildTimeline(
                    texts.map { TextInput(it.id, it.body, it.createdAt) },
                    container.clock(), container.zone(), container.is24h(),
                ),
                editedIds = texts.mapNotNullTo(HashSet()) { t -> t.id.takeIf { t.editedAt != null } },
                editingId = editingId,
            )
        }

    /** The one place a thread is created. The lock stops a send and a save from each making one. */
    private suspend fun ensureThread(draft: String = ""): Long = creating.withLock {
        threadId.value ?: threads.create(topic.text.toString(), draft).also {
            threadId.value = it
            saved[KEY_ID] = it
        }
    }

    /** Sends, or saves an edit. Returns false when there was nothing to send. */
    fun submit(bar: UndoBarState): Boolean {
        val body = composer.text.toString()
        if (body.isBlank()) return false
        val editingId = editing.value
        if (editingId != null) {
            stopEditing()
            container.appScope.launch { threads.editText(editingId, body) }
            return true
        }
        composer.clearText()   // first, so a quick second tap finds nothing
        container.appScope.launch {
            try {
                threads.send(ensureThread(), body)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                val typedSince = composer.text.toString()
                composer.setTextAndPlaceCursorAtEnd(if (typedSince.isBlank()) body else "$body\n$typedSince")
                bar.show("Couldn't save that. Your text is back in the box.")
            }
        }
        return true
    }

    fun startEditing(row: TimelineRow) {
        if (editing.value == null) draftBeforeEditing = composer.text.toString()
        editing.value = row.id
        composer.setTextAndPlaceCursorAtEnd(row.body)
    }

    fun stopEditing() {
        if (editing.value == null) return
        composer.setTextAndPlaceCursorAtEnd(draftBeforeEditing)
        editing.value = null
        draftBeforeEditing = ""
    }

    fun deleteText(textId: Long, bar: UndoBarState) {
        if (editing.value == textId) stopEditing()
        container.appScope.launch {
            val id = threadId.value ?: return@launch
            val text = threads.texts(id).first().firstOrNull { it.id == textId } ?: return@launch
            val deleted = threads.deleteText(text) ?: return@launch
            bar.show("Text deleted", "Undo") { threads.restoreText(deleted) }
        }
    }

    fun rename(name: String) {
        topic.setTextAndPlaceCursorAtEnd(name)
        container.appScope.launch { threadId.value?.let { threads.rename(it, name) } }
    }

    fun topicForRenaming(): String = topic.text.toString()

    fun toggleArchive(bar: UndoBarState) {
        val id = threadId.value ?: return
        val archived = ui.value.archived
        container.appScope.launch {
            val before = threads.find(id)?.archivedAt
            if (archived) threads.setArchivedAt(id, null) else threads.archive(id)
            bar.show(if (archived) "Moved back to your threads" else "Archived", "Undo") {
                threads.setArchivedAt(id, before)
            }
        }
    }

    fun deleteThread() {
        container.appScope.launch { threadId.value?.let { threads.deleteThread(it) } }
    }

    fun share(): String = shareText(ui.value.name, ui.value.rows)

    fun timeOf(row: TimelineRow): String =
        clockTime(Instant.ofEpochMilli(row.createdAt).atZone(container.zone()), container.is24h())

    /** Picks up an existing thread instead of this new one, taking along anything already typed. */
    fun continueIn(otherId: Long, then: () -> Unit) {
        val typed = composer.text.toString()
        composer.clearText()
        topic.clearText()
        container.appScope.launch {
            threads.appendDraft(otherId, typed)
            then()
        }
    }

    /** Saves right now. Runs in the app's scope, because this screen's scope may be closing. */
    fun saveNow(leaving: Boolean = false) {
        if (!seeded.isCompleted) return
        val name = topic.text.toString()
        val draft = if (editing.value != null) draftBeforeEditing else composer.text.toString()
        container.appScope.launch {
            if (threadId.value == null && name.isBlank() && draft.isBlank()) return@launch
            val id = ensureThread(draft)
            threads.saveDraft(id, draft)
            threads.rename(id, name)
            if (leaving) threads.deleteThreadIfEmpty(id)
        }
    }

    override fun onCleared() = saveNow(leaving = true)

    private companion object {
        // Not "threadId": Navigation keeps the route's own argument under that name, and it is 0 for a new thread.
        const val KEY_ID = "createdThreadId"
        const val KEY_TOPIC = "topic"
        const val KEY_COMPOSER = "composer"
        const val SAVE_DELAY = 400L
    }
}
