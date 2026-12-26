package app.aside.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aside.R
import app.aside.ui.LocalUndoBar
import app.aside.ui.common.AsideMenu
import app.aside.ui.common.AsideMenuItem
import app.aside.ui.common.BandRow
import app.aside.ui.common.BarButton
import app.aside.ui.common.EmptyState
import app.aside.ui.common.TopBand
import app.aside.ui.theme.AsideType

@Composable
fun HomeScreen(
    viewModel: ThreadListViewModel,
    onOpen: (Long) -> Unit,
    onNew: () -> Unit,
    onSearch: () -> Unit,
    onArchived: () -> Unit,
    onSettings: () -> Unit,
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val bar = LocalUndoBar.current
    val listState = rememberLazyListState()
    val expanded by rememberExpanded(listState)
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val colors = MaterialTheme.colorScheme

    Column(Modifier.fillMaxSize().background(colors.surfaceContainerLowest)) {
        TopBand {
            BandRow {
                Mark(Modifier.padding(start = 24.dp))
                Text(
                    "Aside",
                    Modifier.padding(start = 72.dp).semantics { heading() },
                    color = colors.onSurface,
                    style = AsideType.screenTitle,
                )
                Row(Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)) {
                    BarButton(R.drawable.ic_search, "Search", onSearch)
                    Box {
                        var menu by remember { mutableStateOf(false) }
                        BarButton(R.drawable.ic_more_vert, "More options", { menu = true })
                        AsideMenu(menu, { menu = false }) {
                            AsideMenuItem("Archived", { menu = false; onArchived() })
                            AsideMenuItem("Settings", { menu = false; onSettings() })
                        }
                    }
                }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (!ui.loading && ui.rows.isEmpty()) {
                EmptyState("No threads yet", "Start one with a topic, then text whatever comes to mind.")
            } else {
                ThreadList(
                    rows = ui.rows,
                    archived = false,
                    state = listState,
                    bottomPadding = 104.dp + navigationBar,
                    onOpen = onOpen,
                    onToggleArchive = { viewModel.toggleArchive(it, bar) },
                    onDelete = viewModel::delete,
                )
            }
            ExtendedFloatingActionButton(
                text = { Text("Start thread", style = AsideType.button) },
                // Material hides the label from TalkBack, so the icon always carries the name.
                icon = { Icon(painterResource(R.drawable.ic_start_thread), "Start thread", Modifier.size(24.dp)) },
                onClick = onNew,
                expanded = expanded,
                shape = RoundedCornerShape(16.dp),
                containerColor = colors.surfaceContainerHighest,
                contentColor = colors.onSurface,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 20.dp)
                    .height(56.dp),
            )
        }
    }
}

/** The Aside mark: two bubbles, both on the same side. */
@Composable
private fun Mark(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Box(modifier.size(24.dp)) {
        Icon(painterResource(R.drawable.ic_mark_top), null, tint = color.copy(alpha = 0.5f))
        Icon(painterResource(R.drawable.ic_mark_bottom), null, tint = color)
    }
}

/** True at the top and while scrolling up; false once the list scrolls down. */
@Composable
private fun rememberExpanded(state: LazyListState): State<Boolean> {
    val expanded = remember { mutableStateOf(true) }
    LaunchedEffect(state) {
        var lastIndex = state.firstVisibleItemIndex
        var lastOffset = state.firstVisibleItemScrollOffset
        snapshotFlow { state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset }.collect { (index, offset) ->
            val atTop = index == 0 && offset == 0
            val up = index < lastIndex || (index == lastIndex && offset < lastOffset)
            val down = index > lastIndex || (index == lastIndex && offset > lastOffset)
            if (atTop || up) expanded.value = true else if (down) expanded.value = false
            lastIndex = index
            lastOffset = offset
        }
    }
    return expanded
}
