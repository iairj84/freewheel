package app.freewheel.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Paper = Color(0xFFF2ECE1)
val Paper2 = Color(0xFFFBF7F0)
val Paper3 = Color(0xFFE9E0D1)
val Ink = Color(0xFF17201B)
val InkSoft = Color(0xFF46514A)
val Muted = Color(0xFF7D837A)
val Line = Color(0xFFD8CDBB)
val LineDark = Color(0xFFB8AB96)
val Moss = Color(0xFF2E5843)
val MossDeep = Color(0xFF1D3A2C)
val Orange = Color(0xFFD9542B)
val OrangeSoft = Color(0xFFF6DED3)
// Deep enough that cream text on it stays readable on a phone in daylight.
val OrangeDeep = Color(0xFFAD3F1C)
val Amber = Color(0xFFA96A17)
val Danger = Color(0xFFA93424)

private val FreewheelTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 44.sp,
        lineHeight = 45.sp,
        letterSpacing = (-1.1).sp,
        color = Ink
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp,
        color = Ink
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 21.sp,
        lineHeight = 25.sp,
        color = Ink
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp,
        color = InkSoft
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        color = InkSoft
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 16.sp,
        color = Muted
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 9.sp,
        lineHeight = 13.sp,
        letterSpacing = 1.2.sp,
        color = Muted
    )
)

private val FreewheelColors = lightColorScheme(
    primary = Ink,
    onPrimary = Paper2,
    secondary = Orange,
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Paper2,
    onSurface = Ink,
    outline = Line,
    error = Danger
)

@Composable
fun FreewheelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FreewheelColors,
        typography = FreewheelTypography,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(2.dp),
            small = RoundedCornerShape(2.dp),
            medium = RoundedCornerShape(2.dp),
            large = RoundedCornerShape(2.dp)
        ),
        content = content
    )
}
