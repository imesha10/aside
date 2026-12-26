package app.aside.ui.thread

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import app.aside.R
import app.aside.ui.common.BarButton
import app.aside.ui.theme.AsideType

@Composable
fun Composer(
    state: TextFieldState,
    editing: Boolean,
    enterSends: Boolean,
    focus: FocusRequester,
    onSubmit: () -> Unit,
    onCancelEditing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val canSend by remember(state) { derivedStateOf { state.text.isNotBlank() } }
    Column(modifier.fillMaxWidth()) {
        AnimatedVisibility(
            editing,
            enter = expandVertically(tween(150)) + fadeIn(tween(150)),
            exit = shrinkVertically(tween(150)) + fadeOut(tween(100)),
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 40.dp).padding(start = 20.dp, end = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Editing", color = colors.primary, style = AsideType.sectionLabel)
                BarButton(R.drawable.ic_close, "Cancel editing", onCancelEditing, tint = colors.onSurfaceVariant)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            BasicTextField(
                state = state,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focus)
                    .testTag("composer"),
                textStyle = AsideType.bubble.copy(color = colors.onSurface),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    autoCorrectEnabled = true,
                    imeAction = if (enterSends) ImeAction.Send else ImeAction.Default,
                ),
                onKeyboardAction = { performDefault -> if (enterSends) onSubmit() else performDefault() },
                lineLimits = TextFieldLineLimits.MultiLine(1, 6),
                cursorBrush = SolidColor(colors.primary),
                decorator = { field ->
                    Box(
                        Modifier
                            .heightIn(min = 48.dp)
                            .background(colors.surfaceContainerHigh, RoundedCornerShape(24.dp))
                            .padding(horizontal = 20.dp, vertical = 13.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (state.text.isEmpty()) {
                            Text("Text message", color = colors.onSurfaceVariant, style = AsideType.bubble)
                        }
                        field()
                    }
                },
            )
            SendButton(canSend, editing, onSubmit)
        }
    }
}

@Composable
private fun SendButton(enabled: Boolean, editing: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val container by animateColorAsState(
        if (enabled) colors.primary else colors.surfaceContainerHigh, tween(150), label = "send container",
    )
    val content by animateColorAsState(
        if (enabled) colors.onPrimary else colors.onSurfaceVariant.copy(alpha = 0.6f), tween(150), label = "send icon",
    )
    val scale by animateFloatAsState(if (pressed) 0.92f else 1f, label = "send press")
    Box(
        Modifier
            .size(48.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(container)
            .clickable(source, ripple(), enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(if (editing) R.drawable.ic_check else R.drawable.ic_send),
            contentDescription = if (editing) "Save" else "Send",
            modifier = Modifier.size(24.dp),
            tint = content,
        )
    }
}
