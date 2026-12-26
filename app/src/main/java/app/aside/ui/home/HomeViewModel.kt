package app.aside.ui.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aside.AppContainer
import app.aside.ui.UndoBarState
import app.aside.ui.common.ThreadRowUi
import app.aside.ui.common.ticker
import app.aside.ui.common.toRow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class ThreadListUi(val loading: Boolean = true, val rows: List<ThreadRowUi> = emptyList())

/** Serves both the main list and the Archived screen: the only differences are the query and the direction. */
class ThreadListViewModel(private val container: AppContainer, private val showArchived: Boolean) : ViewModel() {
    private val threads = container.threads

    val ui: StateFlow<ThreadListUi> =
        combine(if (showArchived) threads.archived() else threads.active(), ticker()) { list, _ ->
            val now = container.clock()
            val zone = container.zone()
            val is24h = container.is24h()
            ThreadListUi(loading = false, rows = list.map { it.toRow(now, zone, is24h) })
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThreadListUi())

    fun toggleArchive(row: ThreadRowUi, bar: UndoBarState) {
        container.appScope.launch {
            if (showArchived) {
                threads.setArchivedAt(row.id, null)
                bar.show("Moved back to your threads", "Undo") { threads.setArchivedAt(row.id, row.archivedAt) }
            } else {
                threads.archive(row.id)
                bar.show("Archived", "Undo") { threads.setArchivedAt(row.id, null) }
            }
        }
    }

    fun delete(id: Long) {
        container.appScope.launch { threads.deleteThread(id) }
    }
}
