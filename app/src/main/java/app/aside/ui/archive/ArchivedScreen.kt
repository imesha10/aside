package app.aside.ui.archive

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aside.ui.LocalUndoBar
import app.aside.ui.common.EmptyState
import app.aside.ui.common.SubScreenBar
import app.aside.ui.common.TopBand
import app.aside.ui.home.ThreadList
import app.aside.ui.home.ThreadListViewModel

@Composable
fun ArchivedScreen(viewModel: ThreadListViewModel, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val bar = LocalUndoBar.current
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLowest)) {
        TopBand { SubScreenBar("Archived", onBack) }
        if (!ui.loading && ui.rows.isEmpty()) {
            EmptyState("Nothing archived", "Swipe a thread left when you're done with it.")
        } else {
            ThreadList(
                rows = ui.rows,
                archived = true,
                state = rememberLazyListState(),
                bottomPadding = 72.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                onOpen = onOpen,
                onToggleArchive = { viewModel.toggleArchive(it, bar) },
                onDelete = viewModel::delete,
            )
        }
    }
}
