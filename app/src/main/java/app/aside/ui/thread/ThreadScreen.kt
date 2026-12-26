package app.aside.ui.thread

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aside.R
import app.aside.ui.LocalUndoBar
import app.aside.ui.common.AsideMenu
import app.aside.ui.common.AsideMenuItem
import app.aside.ui.common.Avatar
import app.aside.ui.common.BandRow
import app.aside.ui.common.BarButton
import app.aside.ui.common.DeleteThreadDialog
import app.aside.ui.common.RenameDialog
import app.aside.ui.common.ThreadRowUi
import app.aside.ui.common.TopBand
import app.aside.ui.home.CompactThreadRow
import app.aside.ui.theme.AsideType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Plain memory for the list: written after each composition, never observed. */
private class ListMemory(var newestId: Long = 0, var loaded: Boolean = false) {
    var openedWith: Long = 0
    val arrived = HashSet<Long>()
}

/**
 * A thread, and also "New thread": the same screen with a different header. Keeping it one screen is what
 * lets the keyboard stay up through the first send.
 */
@Composable
fun ThreadScreen(
    viewModel: ThreadViewModel,
    startFresh: Boolean,
    focusTextId: Long,
    enterSends: Boolean,
    onBack: () -> Unit,
    onOpenInstead: (Long) -> Unit,
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val bar = LocalUndoBar.current
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val topicFocus = remember { FocusRequester() }
    val composerFocus = remember { FocusRequester() }
    var renaming by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.saveNow() }
    LaunchedEffect(ui.gone) { if (ui.gone) onBack() }
    LaunchedEffect(Unit) {
        if (startFresh && viewModel.topic.text.isEmpty() && viewModel.composer.text.isEmpty()) {
            delay(200)   // let the screen slide in before the keyboard starts moving
            topicFocus.requestFocus()
        }
    }

    Column(Modifier.fillMaxSize().background(colors.surfaceContainerLowest)) {
        TopBand {
            ThreadBar(
                ui = ui,
                onBack = onBack,
                onRename = { renaming = true },
                onArchive = {
                    viewModel.toggleArchive(bar)
                    if (!ui.archived) onBack()
                },
                onShare = { context.sharePlainText(viewModel.share()) },
                onDelete = { deleting = true },
            )
            AnimatedVisibility(
                visible = ui.isNew && !ui.gone,
                enter = expandVertically(tween(180)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120)),
            ) {
                ToRow(viewModel.topic, topicFocus) { composerFocus.requestFocus() }
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            Texts(ui, viewModel, focusTextId, onCopied = { context.copyPlainText(it) }, onEdit = { composerFocus.requestFocus() })
            androidx.compose.animation.AnimatedVisibility(
                visible = ui.isNew && !ui.gone,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(120)),
            ) {
                val matches by viewModel.matches.collectAsStateWithLifecycle()
                ContinueList(matches) { id -> viewModel.continueIn(id) { onOpenInstead(id) } }
            }
        }

        Composer(
            state = viewModel.composer,
            editing = ui.editingId != null,
            enterSends = enterSends,
            focus = composerFocus,
            onSubmit = {
                if (viewModel.submit(bar)) haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
            },
            onCancelEditing = viewModel::stopEditing,
            modifier = Modifier.windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
        )
    }

    if (renaming) {
        RenameDialog(
            current = viewModel.topicForRenaming(),
            onDismiss = { renaming = false },
            onSave = { renaming = false; viewModel.rename(it) },
        )
    }
    if (deleting) {
        DeleteThreadDialog(
            textCount = ui.rows.size,
            onDismiss = { deleting = false },
            onDelete = { deleting = false; viewModel.deleteThread() },
        )
    }
}

@Composable
private fun ThreadBar(
    ui: ThreadUi,
    onBack: () -> Unit,
    onRename: () -> Unit,
    onArchive: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    BandRow {
        AnimatedContent(
            targetState = ui.isNew,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
            label = "title",
        ) { isNew ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                if (isNew) {
                    Text(
                        "New thread",
                        Modifier.padding(start = 72.dp),
                        color = colors.onSurface,
                        style = AsideType.screenTitle,
                    )
                } else if (ui.name.isNotEmpty()) {
                    Row(
                        Modifier
                            .fillMaxHeight()
                            .padding(start = 52.dp, end = 52.dp)
                            .clickable(onClickLabel = "Rename", onClick = onRename)
                            .padding(start = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Avatar(ui.glyph, ui.color, size = 32.dp)
                        Text(
                            ui.name,
                            Modifier.padding(start = 12.dp),
                            color = colors.onSurface,
                            style = AsideType.threadTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        BarButton(R.drawable.ic_arrow_back, "Back", onBack, Modifier.padding(start = 4.dp))
        if (!ui.isNew && ui.name.isNotEmpty()) {
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)) {
                var menu by remember { mutableStateOf(false) }
                BarButton(R.drawable.ic_more_vert, "More options", { menu = true })
                AsideMenu(menu, { menu = false }) {
                    AsideMenuItem("Rename", { menu = false; onRename() })
                    AsideMenuItem(if (ui.archived) "Move back to threads" else "Archive", { menu = false; onArchive() })
                    AsideMenuItem("Share", { menu = false; onShare() })
                    AsideMenuItem("Delete", { menu = false; onDelete() }, destructive = true)
                }
            }
        }
    }
}

@Composable
private fun ToRow(topic: TextFieldState, focus: FocusRequester, onNext: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().height(56.dp), contentAlignment = Alignment.CenterStart) {
        Text("To", Modifier.padding(start = 24.dp), color = colors.onSurfaceVariant, style = AsideType.field)
        BasicTextField(
            state = topic,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 72.dp, end = 24.dp)
                .focusRequester(focus)
                .testTag("topic"),
            textStyle = AsideType.field.copy(color = colors.onSurface),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
            onKeyboardAction = { onNext() },
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(colors.primary),
            decorator = { field ->
                Box(Modifier.height(56.dp), contentAlignment = Alignment.CenterStart) {
                    if (topic.text.isEmpty()) {
                        Text("Type a topic", color = colors.onSurfaceVariant, style = AsideType.field)
                    }
                    field()
                }
            },
        )
    }
}

@Composable
private fun ContinueList(matches: List<ThreadRowUi>, onPick: (Long) -> Unit) {
    if (matches.isEmpty()) return
    LazyColumn(Modifier.fillMaxSize().testTag("matches")) {
        item(key = "heading") {
            Text(
                "Continue a thread",
                Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = AsideType.sectionLabel,
            )
        }
        items(matches, key = { it.id }) { CompactThreadRow(it, { onPick(it.id) }) }
    }
}

@Composable
private fun Texts(
    ui: ThreadUi,
    viewModel: ThreadViewModel,
    focusTextId: Long,
    onCopied: (String) -> Unit,
    onEdit: () -> Unit,
) {
    val bar = LocalUndoBar.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val newestFirst = remember(ui.rows) { ui.rows.asReversed() }
    val newestId = newestFirst.firstOrNull()?.id ?: 0L
    val memory = remember { ListMemory() }
    var timeShownFor by remember { mutableStateOf<Long?>(null) }
    var flashId by remember { mutableStateOf<Long?>(null) }

    if (!ui.loading && !memory.loaded) {
        memory.loaded = true
        memory.openedWith = newestId
        memory.newestId = newestId
    }
    // With keys, a new item at index 0 lands below the visible area. Ask for index 0 in the same frame.
    SideEffect {
        if (newestId > memory.newestId && memory.loaded) listState.requestScrollToItem(0)
        memory.newestId = newestId
    }

    LaunchedEffect(focusTextId, ui.loading) {
        if (focusTextId == 0L || ui.loading || flashId != null) return@LaunchedEffect
        val index = newestFirst.indexOfFirst { it.id == focusTextId }
        if (index < 0) return@LaunchedEffect
        val height = snapshotFlow { listState.layoutInfo.viewportSize.height }.first { it > 0 }
        listState.scrollToItem(index, -height / 2)
        flashId = focusTextId
    }

    val awayFromNewest by remember { derivedStateOf { listState.firstVisibleItemIndex > 3 } }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().testTag("texts"),
            state = listState,
            reverseLayout = true,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 8.dp),
        ) {
            items(newestFirst, key = { it.id }) { row ->
                val arriving = remember {
                    row.id > memory.openedWith && row.id == newestId && memory.arrived.add(row.id)
                }
                val time = remember(row.createdAt, row.id in ui.editedIds) {
                    viewModel.timeOf(row) + if (row.id in ui.editedIds) ", edited" else ""
                }
                TextItem(
                    row = row,
                    time = time,
                    showTime = timeShownFor == row.id,
                    arriving = arriving,
                    flash = flashId == row.id,
                    onTap = { timeShownFor = if (timeShownFor == row.id) null else row.id },
                    onCopy = { onCopied(row.body) },
                    onEdit = { viewModel.startEditing(row); onEdit() },
                    onDelete = { viewModel.deleteText(row.id, bar) },
                    modifier = Modifier.animateItem(
                        fadeInSpec = null,
                        placementSpec = spring(0.9f, 500f, IntOffset.VisibilityThreshold),
                        fadeOutSpec = tween(120),
                    ),
                )
            }
        }

        val shown by animateFloatAsState(if (awayFromNewest) 1f else 0f, tween(150), label = "go to newest")
        if (shown > 0f) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 8.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClickLabel = "Go to newest") { scope.launch { listState.animateScrollToItem(0) } },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = shown), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_keyboard_arrow_down),
                        "Go to newest",
                        Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = shown),
                    )
                }
            }
        }
    }
}

private fun Context.copyPlainText(text: String) {
    // Android 13 and later show their own "copied" confirmation.
    getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("text", text))
}

private fun Context.sharePlainText(text: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    try {
        startActivity(Intent.createChooser(send, null))
    } catch (_: ActivityNotFoundException) {
        copyPlainText(text)
    }
}
