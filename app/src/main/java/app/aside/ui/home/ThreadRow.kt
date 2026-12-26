package app.aside.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.aside.R
import app.aside.ui.common.AsideMenu
import app.aside.ui.common.AsideMenuItem
import app.aside.ui.common.Avatar
import app.aside.ui.common.ThreadRowUi
import app.aside.ui.theme.AsideType

/** 72 tall: 16 above, name 24, gap 2, preview 20, 10 below. Built from padding so it grows with large fonts. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RowFrame(
    glyph: String,
    color: Int,
    name: String,
    time: String,
    preview: AnnotatedString,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .background(colors.surfaceContainerLowest)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Avatar(glyph, color, Modifier.padding(start = 16.dp, top = 16.dp))
        Column(Modifier.weight(1f).padding(start = 16.dp, top = 16.dp, bottom = 10.dp)) {
            Row(Modifier.padding(end = 24.dp), verticalAlignment = Alignment.Top) {
                Text(
                    name,
                    Modifier.weight(1f),
                    color = colors.onSurface,
                    style = AsideType.rowName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    time,
                    Modifier.padding(start = 8.dp, top = 1.dp),
                    color = colors.onSurfaceVariant,
                    style = AsideType.rowTime,
                    maxLines = 1,
                )
            }
            Text(
                preview,
                Modifier.padding(top = 2.dp, end = 40.dp),
                color = colors.onSurfaceVariant,
                style = AsideType.rowPreview,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ThreadRow(
    row: ThreadRowUi,
    onOpen: () -> Unit,
    onArchiveToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val strong = MaterialTheme.colorScheme.onSurface
    var menu by remember { mutableStateOf(false) }
    val preview = remember(row.preview, row.isDraft, strong) {
        buildAnnotatedString {
            if (row.isDraft) {
                withStyle(SpanStyle(color = strong, fontWeight = FontWeight(500))) { append("Draft:") }
                append(' ')
            }
            append(row.preview)
        }
    }
    Box {
        RowFrame(
            glyph = row.glyph,
            color = row.color,
            name = row.name,
            time = row.time,
            preview = preview,
            onClick = onOpen,
            onLongClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                menu = true
            },
        )
        Box(Modifier.align(Alignment.BottomEnd).padding(end = 16.dp)) {
            AsideMenu(menu, { menu = false }) {
                AsideMenuItem(
                    if (row.archivedAt == null) "Archive" else "Move back to threads",
                    { menu = false; onArchiveToggle() },
                    icon = if (row.archivedAt == null) R.drawable.ic_archive else R.drawable.ic_unarchive,
                )
                AsideMenuItem(
                    "Delete",
                    { menu = false; onDelete() },
                    icon = R.drawable.ic_delete,
                    destructive = true,
                )
            }
        }
    }
}

/** 56 tall: avatar and name only. Used in New thread and Search. */
@Composable
fun CompactThreadRow(row: ThreadRowUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .combinedClickable(onClick = onClick)
            .padding(start = 16.dp, end = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(row.glyph, row.color)
        Text(
            row.name,
            Modifier.weight(1f).padding(start = 16.dp),
            color = MaterialTheme.colorScheme.onSurface,
            style = AsideType.rowName,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (row.archivedAt != null) {
            Text(
                "Archived",
                Modifier.padding(start = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = AsideType.rowTime,
            )
        }
    }
}
