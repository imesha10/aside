package app.aside.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val LocalDarkTheme = staticCompositionLocalOf { false }

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B57D0), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E3FD), onPrimaryContainer = Color(0xFF0842A0),
    inversePrimary = Color(0xFFA8C7FA),
    secondary = Color(0xFF444746), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3E3E3), onSecondaryContainer = Color(0xFF1F1F1F),
    tertiary = Color(0xFF444746), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE3E3E3), onTertiaryContainer = Color(0xFF1F1F1F),
    background = Color(0xFFFFFFFF), onBackground = Color(0xFF1F1F1F),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF1F1F1F),
    surfaceVariant = Color(0xFFE3E3E3), onSurfaceVariant = Color(0xFF444746),
    surfaceTint = Color(0xFF0B57D0),
    inverseSurface = Color(0xFF303030), inverseOnSurface = Color(0xFFF2F2F2),
    error = Color(0xFFB3261E), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC), onErrorContainer = Color(0xFF8C1D18),
    outline = Color(0xFF747775), outlineVariant = Color(0xFFE0E0E0), scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFFFF), surfaceDim = Color(0xFFDADADA),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF8F8F8),
    surfaceContainer = Color(0xFFF3F3F3), surfaceContainerHigh = Color(0xFFEDEDED),
    surfaceContainerHighest = Color(0xFFE3E3E3),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8C7FA), onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0842A0), onPrimaryContainer = Color(0xFFD3E3FD),
    inversePrimary = Color(0xFF0B57D0),
    secondary = Color(0xFFC4C7C5), onSecondary = Color(0xFF1F1F1F),
    secondaryContainer = Color(0xFF333537), onSecondaryContainer = Color(0xFFE3E3E3),
    tertiary = Color(0xFFC4C7C5), onTertiary = Color(0xFF1F1F1F),
    tertiaryContainer = Color(0xFF333537), onTertiaryContainer = Color(0xFFE3E3E3),
    background = Color(0xFF131314), onBackground = Color(0xFFE3E3E3),
    surface = Color(0xFF131314), onSurface = Color(0xFFE3E3E3),
    surfaceVariant = Color(0xFF333537), onSurfaceVariant = Color(0xFFC4C7C5),
    surfaceTint = Color(0xFFA8C7FA),
    inverseSurface = Color(0xFFE3E3E3), inverseOnSurface = Color(0xFF303030),
    error = Color(0xFFF2B8B5), onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18), onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF8E918F), outlineVariant = Color(0xFF37393B), scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF37393B), surfaceDim = Color(0xFF131314),
    surfaceContainerLowest = Color(0xFF131314), surfaceContainerLow = Color(0xFF1B1C1D),
    surfaceContainer = Color(0xFF1E1F20), surfaceContainerHigh = Color(0xFF282A2C),
    surfaceContainerHighest = Color(0xFF333537),
)

@Composable
fun AsideTheme(usePhoneColors: Boolean, dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val context = LocalContext.current
    val colors = when {
        usePhoneColors && dark -> dynamicDarkColorScheme(context)
        usePhoneColors -> dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }
    CompositionLocalProvider(LocalDarkTheme provides dark) {
        MaterialTheme(colorScheme = colors, typography = AsideTypography, content = content)
    }
}

@Composable
@ReadOnlyComposable
fun bubbleColor(): Color =
    if (LocalDarkTheme.current) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary

@Composable
@ReadOnlyComposable
fun onBubbleColor(): Color =
    if (LocalDarkTheme.current) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary

@Composable
@ReadOnlyComposable
fun menuColor(): Color =
    if (LocalDarkTheme.current) MaterialTheme.colorScheme.surfaceContainerHigh
    else MaterialTheme.colorScheme.surfaceContainerLowest
