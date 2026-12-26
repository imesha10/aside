package app.aside.ui.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aside.AppContainer
import app.aside.domain.MatchPreview
import app.aside.domain.listTime
import app.aside.domain.matchPreview
import app.aside.ui.common.ThreadRowUi
import app.aside.ui.common.toRow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

@Immutable
data class TextResult(
    val textId: Long,
    val threadId: Long,
    val name: String,
    val glyph: String,
    val color: Int,
    val time: String,
    val preview: MatchPreview,
)

@Immutable
data class SearchUi(
    val query: String = "",
    val threads: List<ThreadRowUi> = emptyList(),
    val texts: List<TextResult> = emptyList(),
) {
    val nothingFound: Boolean get() = query.isNotEmpty() && threads.isEmpty() && texts.isEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(container: AppContainer) : ViewModel() {
    val query = TextFieldState()

    // Watching both lists means results refresh by themselves after a text is changed or deleted.
    private val everything = combine(container.threads.active(), container.threads.archived()) { a, b -> a + b }

    val ui: StateFlow<SearchUi> =
        combine(snapshotFlow { query.text.toString().trim() }, everything) { q, all -> q to all }
            .mapLatest { (q, all) ->
                if (q.isEmpty()) return@mapLatest SearchUi()
                delay(150)
                val now = container.clock()
                val zone = container.zone()
                val is24h = container.is24h()
                val rows = all.associate { it.thread.id to it.toRow(now, zone, is24h) }
                SearchUi(
                    query = q,
                    threads = container.threads.searchTopics(q).map { it.toRow(now, zone, is24h) },
                    texts = container.threads.searchTexts(q).mapNotNull { hit ->
                        val row = rows[hit.threadId] ?: return@mapNotNull null
                        TextResult(
                            textId = hit.textId,
                            threadId = hit.threadId,
                            name = row.name,
                            glyph = row.glyph,
                            color = row.color,
                            time = listTime(hit.createdAt, now, zone, is24h),
                            preview = matchPreview(hit.body, q),
                        )
                    },
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUi())
}
