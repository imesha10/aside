package app.aside.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.aside.ui.theme.AsideType
import app.aside.ui.theme.avatarColor

@Composable
fun Avatar(glyph: String, color: Int, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    // Sized in dp, so a large font setting cannot push the letter out of the circle.
    val glyphSize = with(LocalDensity.current) { (if (size >= 40.dp) 24.dp else 18.dp).toSp() }
    Box(
        modifier
            .size(size)
            .background(avatarColor(color), CircleShape)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            glyph,
            color = Color.White,
            style = AsideType.rowName.copy(fontSize = glyphSize, lineHeight = glyphSize),
            maxLines = 1,
        )
    }
}
