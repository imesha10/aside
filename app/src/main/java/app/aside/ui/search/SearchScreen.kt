package app.aside.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aside.R
import app.aside.ui.common.BandRow
import app.aside.ui.common.BarButton
import app.aside.ui.common.EmptyState
import app.aside.ui.common.TopBand
import app.aside.ui.home.CompactThreadRow
import app.aside.ui.home.RowFrame
import app.aside.ui.theme.AsideType
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(viewModel: SearchViewModel, onBack: () -> Unit, onOpen: (threadId: Long, textId: Long) -> Unit) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        if (viewModel.query.text.isEmpty()) {
            delay(200)
            focus.requestFocus()
        }
    }
    Column(Modifier.fillMaxSize().background(colors.surfaceContainerLowest)) {
        TopBand {
            BandRow {
                BarButton(R.drawable.ic_arrow_back, "Back", onBack, Modifier.padding(start = 4.dp))
                BasicTextField(
                    state = viewModel.query,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 72.dp, end = 60.dp)
                        .focusRequester(focus)
                        .testTag("search"),
                    textStyle = AsideType.field.copy(color = colors.onSurface),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    onKeyboardAction = { keyboard?.hide() },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    cursorBrush = SolidColor(colors.primary),
                    decorator = { field ->
                        Box(Modifier.height(64.dp), contentAlignment = Alignment.CenterStart) {
                            if (viewModel.query.text.isEmpty()) {
                                Text(
                                    "Search topics and texts",
                                    color = colors.onSurfaceVariant,
                                    style = AsideType.field,
                                    maxLines = 1,
                                )
                            }
                            field()
                        }
                    },
                )
                if (viewModel.query.text.isNotEmpty()) {
                    BarButton(
                        R.drawable.ic_close,
                        "Clear",
                        { viewModel.query.clearText(); focus.requestFocus() },
                        Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
                    )
                }
            }
        }
        if (ui.nothingFound) {
            EmptyState("", "Nothing matches \"${ui.query}\"")
        } else {
            val bottom = WindowInsets.ime.union(WindowInsets.navigationBars).asPaddingValues().calculateBottomPadding()
            LazyColumn(
                Modifier.fillMaxSize().testTag("results"),
                contentPadding = PaddingValues(bottom = bottom + 16.dp),
            ) {
                if (ui.threads.isNotEmpty()) {
                    item(key = "h1") { Heading("Threads") }
                    items(ui.threads, key = { "t${it.id}" }) { CompactThreadRow(it, { onOpen(it.id, 0) }) }
                }
                if (ui.texts.isNotEmpty()) {
                    item(key = "h2") { Heading("Texts") }
                    items(ui.texts, key = { "x${it.textId}" }) { hit ->
                        val preview = remember(hit.preview, colors.onSurface) {
                            buildAnnotatedString {
                                append(hit.preview.text)
                                addStyle(
                                    SpanStyle(color = colors.onSurface, fontWeight = FontWeight(500)),
                                    hit.preview.start,
                                    hit.preview.end,
                                )
                            }
                        }
                        RowFrame(
                            glyph = hit.glyph,
                            color = hit.color,
                            name = hit.name,
                            time = hit.time,
                            preview = preview,
                            onClick = { onOpen(hit.threadId, hit.textId) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text,
        Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = AsideType.sectionLabel,
    )
}
