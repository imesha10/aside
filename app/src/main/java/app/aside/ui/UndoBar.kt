package app.aside.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.aside.ui.theme.AsideType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** One bar for the whole app. It lives above the navigation graph, so it survives changing screens. */
@Stable
class UndoBarState(private val scope: CoroutineScope) {
    class Message(val text: String, val action: String?, val onAction: suspend () -> Unit)

    var message by mutableStateOf<Message?>(null)
        private set
    private var timer: Job? = null

    fun show(text: String, action: String? = null, onAction: suspend () -> Unit = {}) {
        timer?.cancel()
        message = Message(text, action, onAction)
        timer = scope.launch {
            delay(5_000)
            message = null
        }
    }

    fun act() {
        val current = message ?: return
        timer?.cancel()
        message = null
        scope.launch { current.onAction() }
    }
}

val LocalUndoBar = staticCompositionLocalOf<UndoBarState> { error("No UndoBarState") }

@Composable
fun UndoBar(state: UndoBarState, modifier: Modifier = Modifier) {
    val current = state.message
    // Keeps the words on screen while the bar fades away.
    var shown by remember { mutableStateOf<UndoBarState.Message?>(null) }
    if (current != null && shown !== current) shown = current

    AnimatedVisibility(
        visible = current != null,
        modifier = modifier,
        enter = fadeIn(tween(150)) + slideInVertically(tween(200)) { it / 2 },
        exit = fadeOut(tween(120)) + slideOutVertically(tween(150)) { it / 2 },
    ) {
        val message = shown ?: return@AnimatedVisibility
        val shape = RoundedCornerShape(8.dp)
        Row(
            Modifier
                .padding(horizontal = 12.dp)
                .fillMaxWidth()
                .shadow(3.dp, shape)
                .background(MaterialTheme.colorScheme.inverseSurface, shape)
                .heightIn(min = 48.dp)
                .padding(start = 16.dp, end = 4.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                message.text,
                Modifier.weight(1f).padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.inverseOnSurface,
                style = AsideType.rowPreview,
            )
            if (message.action != null) {
                TextButton(state::act, Modifier.heightIn(min = 48.dp)) {
                    Text(message.action, color = MaterialTheme.colorScheme.inversePrimary, style = AsideType.button)
                }
            }
        }
    }
}
