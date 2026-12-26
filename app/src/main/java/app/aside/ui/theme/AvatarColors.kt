package app.aside.ui.theme

import androidx.compose.ui.graphics.Color

/** White glyphs sit on all of these, in light and dark. */
private val AvatarColors = listOf(
    Color(0xFFD9660A),
    Color(0xFFD6438F),
    Color(0xFF0F87A8),
    Color(0xFFDB4A40),
    Color(0xFF7E57D6),
    Color(0xFF2B8A4B),
    Color(0xFF3574E0),
    Color(0xFF8A7100),
)

fun avatarColor(index: Int): Color = AvatarColors[index.mod(AvatarColors.size)]
