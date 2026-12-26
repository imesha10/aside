package app.aside.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import app.aside.R

@OptIn(ExperimentalTextApi::class)
private fun googleSans(weight: Int) = Font(
    R.font.google_sans,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val GoogleSans = FontFamily(googleSans(400), googleSans(500), googleSans(700))

private fun style(size: Int, line: Int, weight: Int = 400, features: String? = null) = TextStyle(
    fontFamily = GoogleSans,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = 0.sp,
    fontFeatureSettings = features,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

object AsideType {
    val screenTitle = style(20, 28)
    val threadTitle = style(18, 24)
    val rowName = style(16, 24)
    val rowPreview = style(14, 20)
    val rowTime = style(12, 16, features = "tnum")
    val bubble = style(16, 22)
    val field = style(16, 24)
    val button = style(14, 20, weight = 500)
    val sectionLabel = style(14, 20, weight = 500)
}

/** Every Material slot is mapped, so no default font or letter spacing can leak in. */
val AsideTypography = Typography(
    displayLarge = AsideType.screenTitle,
    displayMedium = AsideType.screenTitle,
    displaySmall = AsideType.screenTitle,
    headlineLarge = AsideType.screenTitle,
    headlineMedium = AsideType.screenTitle,
    headlineSmall = AsideType.screenTitle,
    titleLarge = AsideType.screenTitle,
    titleMedium = AsideType.threadTitle,
    titleSmall = AsideType.sectionLabel,
    bodyLarge = AsideType.rowName,
    bodyMedium = AsideType.rowPreview,
    bodySmall = AsideType.rowTime,
    labelLarge = AsideType.button,
    labelMedium = AsideType.rowTime,
    labelSmall = AsideType.rowTime,
)
