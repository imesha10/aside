package app.aside.ui.thread

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import kotlin.math.ceil
import kotlin.math.floor

private class LayoutHolder { var value: TextLayoutResult? = null }

/** Text that is only as wide as its longest wrapped line, so bubbles hug their words. */
@Composable
fun BubbleText(text: AnnotatedString, color: Color, style: TextStyle, modifier: Modifier = Modifier) {
    val holder = remember { LayoutHolder() }   // a plain holder, not State: it is written during measure
    Text(
        text = text,
        color = color,
        style = style,
        onTextLayout = { holder.value = it },
        modifier = modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            val lines = holder.value
            if (lines == null || lines.lineCount <= 1) {
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            } else {
                val left = floor((0 until lines.lineCount).minOf { lines.getLineLeft(it) }).toInt().coerceAtLeast(0)
                val right = ceil((0 until lines.lineCount).maxOf { lines.getLineRight(it) }).toInt().coerceAtMost(placeable.width)
                layout((right - left).coerceAtLeast(0), placeable.height) { placeable.place(-left, 0) }
            }
        },
    )
}
