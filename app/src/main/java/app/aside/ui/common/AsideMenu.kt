package app.aside.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import app.aside.domain.count
import app.aside.ui.theme.AsideType
import app.aside.ui.theme.menuColor

@Composable
fun AsideMenu(
    open: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = open,
        onDismissRequest = onDismiss,
        modifier = modifier.widthIn(min = 192.dp),
        offset = offset,
        shape = RoundedCornerShape(16.dp),
        containerColor = menuColor(),
        tonalElevation = 0.dp,
        shadowElevation = 3.dp,
        content = content,
    )
}

@Composable
fun AsideMenuItem(
    label: String,
    onClick: () -> Unit,
    @DrawableRes icon: Int? = null,
    destructive: Boolean = false,
) {
    val color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    DropdownMenuItem(
        text = { Text(label, color = color, style = AsideType.rowName) },
        onClick = onClick,
        modifier = Modifier.height(48.dp),
        leadingIcon = icon?.let { { Icon(painterResource(it), null, Modifier.size(24.dp), tint = color) } },
    )
}

@Composable
fun DeleteThreadDialog(textCount: Int, onDismiss: () -> Unit, onDelete: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 0.dp,
        title = { Text("Delete this thread?", style = AsideType.screenTitle) },
        text = {
            Text(
                if (textCount == 0) "This can't be undone."
                else "${count(textCount, "text", "texts")} will be gone for good.",
                style = AsideType.rowPreview,
            )
        },
        confirmButton = {
            TextButton(onDelete) {
                Text("Delete", color = MaterialTheme.colorScheme.error, style = AsideType.button)
            }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel", style = AsideType.button) } },
    )
}

@Composable
fun RenameDialog(current: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var value by remember { mutableStateOf(TextFieldValue(current, TextRange(current.length))) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 0.dp,
        title = { Text("Topic", style = AsideType.screenTitle) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                modifier = Modifier.padding(top = 4.dp).focusRequester(focus),
                textStyle = AsideType.field,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onSave(value.text) }),
            )
        },
        confirmButton = { TextButton({ onSave(value.text) }) { Text("Save", style = AsideType.button) } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel", style = AsideType.button) } },
    )
}
