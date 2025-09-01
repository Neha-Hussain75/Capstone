package com.example.sociallearningapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.sociallearningapp.R

val Lato = FontFamily(
    Font(R.font.lato_regular, FontWeight.Normal),
    Font(R.font.lato_bold, FontWeight.Bold),
    Font(R.font.lato_black, FontWeight.Black)
)

// ✅ Custom Typography with Lato as default
private val AppTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = Lato,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = Lato,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    bodySmall = TextStyle(
        fontFamily = Lato,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp
    ),
    titleLarge = TextStyle(
        fontFamily = Lato,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp
    )
)

// ✅ Light theme colors
val StudySphereLightColors = lightColorScheme(
    primary = ButtonGreen,
    secondary = DotIndicatorGreen,
    background = DeepGreen,
    surface = Color(0xFF263238),
    onPrimary = Color.White,
    onBackground = SoftGreen
)

// ✅ Dark theme colors
val StudySphereDarkColors = darkColorScheme(
    primary = ButtonGreen,
    secondary = DotIndicatorGreen,
    background = DeepGreen,
    surface = Color(0xFF263238),
    onPrimary = Color.White,
    onBackground = SoftGreen
)

@Composable
fun SocialLearningAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StudySphereDarkColors else StudySphereLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography, // ✅ Ab poore app me Lato use hoga
        shapes = Shapes,
        content = content
    )
}
