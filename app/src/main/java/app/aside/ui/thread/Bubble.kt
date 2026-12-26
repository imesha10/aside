package app.aside.ui.thread

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import app.aside.R
import app.aside.domain.TimelineRow
import app.aside.domain.findLinks
import app.aside.ui.common.AsideMenu
import app.aside.ui.common.AsideMenuItem
import app.aside.ui.theme.AsideType
import app.aside.ui.theme.bubbleColor
import app.aside.ui.theme.onBubbleColor

private fun linked(body: String): AnnotatedString = buildAnnotatedString {
    append(body)
    for (link in findLinks(body)) {
        addLink(
            LinkAnnotation.Url(link.url, TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))),
            link.start,
            link.end,
        )
    }
}

/** One text with everything that belongs to it: timestamp, spacing, bubble, and the time shown on tap. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TextItem(
    row: TimelineRow,
    time: String,
    showTime: Boolean,
    arriving: Boolean,
    flash: Boolean,
    onTap: () -> Unit,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val body = remember(row.body) { linked(row.body) }
    var menu by remember { mutableStateOf(false) }

    val arrival = remember { Animatable(if (arriving) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (arriving) arrival.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = 450f))
    }
    val blink = remember { Animatable(1f) }
    LaunchedEffect(flash) {
        if (flash) repeat(2) {
            blink.animateTo(0.55f, tween(175))
            blink.animateTo(1f, tween(175))
        }
    }

    val topRight by animateDpAsState(if (row.opensGroup) 20.dp else 4.dp, tween(150), label = "top corner")
    val bottomRight by animateDpAsState(if (row.closesGroup) 20.dp else 4.dp, tween(150), label = "bottom corner")
    val shape = RoundedCornerShape(topStart = 20.dp, topEnd = topRight, bottomEnd = bottomRight, bottomStart = 20.dp)

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
        if (row.stamp != null) {
            Text(
                row.stamp,
                Modifier.align(Alignment.CenterHorizontally).padding(top = 24.dp, bottom = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = AsideType.rowTime,
            )
        }
        Box(
            Modifier
                .padding(top = if (row.stamp != null) 0.dp else if (row.opensGroup) 10.dp else 2.dp)
                .graphicsLayer {
                    val v = arrival.value
                    val scale = 0.85f + 0.15f * v
                    scaleX = scale
                    scaleY = scale
                    alpha = v.coerceIn(0f, 1f) * blink.value
                    translationY = (1f - v) * 16.dp.toPx()
                    transformOrigin = TransformOrigin(1f, 1f)
                }
        ) {
            BubbleText(
                text = body,
                color = onBubbleColor(),
                style = AsideType.bubble,
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(shape)
                    .background(bubbleColor())
                    .combinedClickable(
                        onClick = onTap,
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            menu = true
                        },
                    )
                    .semantics {
                        contentDescription = "${row.body}, $time"
                        customActions = listOf(
                            CustomAccessibilityAction("Copy") { onCopy(); true },
                            CustomAccessibilityAction("Edit") { onEdit(); true },
                            CustomAccessibilityAction("Delete") { onDelete(); true },
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
            AsideMenu(menu, { menu = false }, offset = DpOffset(0.dp, 4.dp)) {
                AsideMenuItem("Copy", { menu = false; onCopy() }, R.drawable.ic_content_copy)
                AsideMenuItem("Edit", { menu = false; onEdit() }, R.drawable.ic_edit)
                AsideMenuItem("Delete", { menu = false; onDelete() }, R.drawable.ic_delete, destructive = true)
            }
        }
        AnimatedVisibility(
            showTime,
            enter = expandVertically(tween(150)) + fadeIn(tween(150)),
            exit = shrinkVertically(tween(150)) + fadeOut(tween(100)),
        ) {
            Text(
                time,
                Modifier.padding(top = 4.dp, end = 4.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = AsideType.rowTime,
            )
        }
    }
}
