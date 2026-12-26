package app.aside.ui.home

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Finger moves left, the row follows, color floods in behind it. Let go past 38% of the width, or
 * flick left, and the row leaves; otherwise it springs back.
 *
 * State is plain `remember`, never rememberSaveable: a row that returns through Undo
 * must come back at rest.
 */
@Composable
fun SwipeRow(
    restColor: Color,        // behind the row before the threshold: surfaceContainerHighest
    onRestColor: Color,      // icon before the threshold: onSurfaceVariant
    armedColor: Color,       // behind the row past the threshold: primary
    onArmedColor: Color,     // icon past the threshold: onPrimary
    icon: Painter,
    actionLabel: String,     // "Archive" or "Move back to threads", read by TalkBack
    onSwiped: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val currentOnSwiped by rememberUpdatedState(onSwiped)

    var offset by remember { mutableFloatStateOf(0f) }   // px, 0 at rest, negative while open
    var width by remember { mutableIntStateOf(0) }
    var armed by remember { mutableStateOf(false) }
    val open by remember { derivedStateOf { offset != 0f } }   // so a drag never recomposes the row
    var settling by remember { mutableStateOf<Job?>(null) }

    val flick = with(density) { 900.dp.toPx() }          // px per second
    val flickMinimum = with(density) { 48.dp.toPx() }

    val dragState = rememberDraggableState { delta ->
        offset = (offset + delta).coerceIn(-width.toFloat(), 0f)
        val nowArmed = width > 0 && -offset > width * 0.38f
        if (nowArmed != armed) {
            armed = nowArmed
            haptics.performHapticFeedback(
                if (nowArmed) HapticFeedbackType.GestureThresholdActivate
                else HapticFeedbackType.SegmentTick
            )
        }
    }

    val flood by animateFloatAsState(if (armed) 1f else 0f, tween(140), label = "flood")
    val iconScale by animateFloatAsState(
        if (armed) 1f else 0.8f, spring(dampingRatio = 0.5f, stiffness = 600f), label = "icon",
    )

    Box(
        modifier
            .clipToBounds()
            .onSizeChanged { width = it.width }
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(actionLabel) { currentOnSwiped(); true }
                )
            }
            // The gesture lives on this box, which never moves. Put it on the moving child
            // and the drag fights its own translation.
            .draggable(
                state = dragState,
                orientation = Orientation.Horizontal,
                onDragStarted = { settling?.cancel() },
                onDragStopped = { velocity ->
                    val flickedAway = velocity < -flick && -offset > flickMinimum
                    val flickedBack = velocity > flick
                    val leave = !flickedBack && (armed || flickedAway)
                    settling = scope.launch {
                        if (leave) {
                            armed = true
                            animate(offset, -width.toFloat(), 0f, tween(170, easing = FastOutLinearInEasing)) { v, _ -> offset = v }
                            currentOnSwiped()
                        } else {
                            armed = false
                            animate(offset, 0f, velocity, spring(dampingRatio = 0.86f, stiffness = 500f)) { v, _ -> offset = v.coerceAtMost(0f) }
                        }
                    }
                },
            )
    ) {
        if (open) {
            Box(Modifier.matchParentSize().background(lerp(restColor, armedColor, flood))) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = lerp(onRestColor, onArmedColor, flood),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 24.dp)
                        .size(24.dp)
                        .graphicsLayer { scaleX = iconScale; scaleY = iconScale },
                )
            }
        }
        Box(
            Modifier.graphicsLayer {
                translationX = offset
                val r = (-offset).coerceIn(0f, 20.dp.toPx())
                shape = RoundedCornerShape(topEnd = r, bottomEnd = r)
                clip = r > 0f
            }
        ) { content() }
    }
}
