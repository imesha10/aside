package app.aside.ui.home

import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.aside.R
import app.aside.ui.common.DeleteThreadDialog
import app.aside.ui.common.ThreadRowUi

private class FirstRow(var id: Long?)

@Composable
fun ThreadList(
    rows: List<ThreadRowUi>,
    archived: Boolean,
    state: LazyListState,
    bottomPadding: Dp,
    onOpen: (Long) -> Unit,
    onToggleArchive: (ThreadRowUi) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var deleting by remember { mutableStateOf<ThreadRowUi?>(null) }

    // Lazy lists hold their place by key, so a thread that moves to the top would land out of sight.
    val first = remember { FirstRow(rows.firstOrNull()?.id) }
    val newFirst = rows.firstOrNull()?.id
    SideEffect {
        if (first.id != newFirst) {
            if (first.id != null && state.firstVisibleItemIndex <= 1) state.requestScrollToItem(0)
            first.id = newFirst
        }
    }

    val colors = MaterialTheme.colorScheme
    val icon = painterResource(if (archived) R.drawable.ic_unarchive else R.drawable.ic_archive)
    LazyColumn(
        modifier.fillMaxSize().testTag("threads"),
        state = state,
        contentPadding = PaddingValues(top = 2.dp, bottom = bottomPadding),
    ) {
        items(rows, key = { it.id }) { row ->
            SwipeRow(
                restColor = colors.surfaceContainerHighest,
                onRestColor = colors.onSurfaceVariant,
                armedColor = colors.primary,
                onArmedColor = colors.onPrimary,
                icon = icon,
                actionLabel = if (archived) "Move back to threads" else "Archive",
                onSwiped = { onToggleArchive(row) },
                modifier = Modifier.animateItem(
                    fadeInSpec = tween(150),
                    placementSpec = spring(1f, 500f, IntOffset.VisibilityThreshold),
                    fadeOutSpec = tween(120),
                ),
            ) {
                ThreadRow(
                    row = row,
                    onOpen = { onOpen(row.id) },
                    onArchiveToggle = { onToggleArchive(row) },
                    onDelete = { deleting = row },
                )
            }
        }
    }

    deleting?.let { row ->
        DeleteThreadDialog(
            textCount = row.textCount,
            onDismiss = { deleting = null },
            onDelete = { deleting = null; onDelete(row.id) },
        )
    }
}
