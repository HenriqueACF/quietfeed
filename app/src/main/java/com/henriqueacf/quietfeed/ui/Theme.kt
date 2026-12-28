package com.henriqueacf.quietfeed.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF3E6B5C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCDE1D6),
    onPrimaryContainer = Color(0xFF0B2018),
    secondary = Color(0xFFA85B3A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4D9CB),
    onSecondaryContainer = Color(0xFF3A1708),
    background = Color(0xFFEEF3EF),
    onBackground = Color(0xFF14201C),
    surface = Color(0xFFF7FAF7),
    onSurface = Color(0xFF14201C),
    surfaceVariant = Color(0xFFDCE5DF),
    onSurfaceVariant = Color(0xFF3E4C46),
    outline = Color(0xFF6F7E77),
    outlineVariant = Color(0xFFBFC9C2),
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9FD3BE),
    onPrimary = Color(0xFF0B3528),
    primaryContainer = Color(0xFF274E42),
    onPrimaryContainer = Color(0xFFCDE1D6),
    secondary = Color(0xFFE5B19A),
    onSecondary = Color(0xFF4A200F),
    secondaryContainer = Color(0xFF6B3520),
    onSecondaryContainer = Color(0xFFF4D9CB),
    background = Color(0xFF0E1512),
    onBackground = Color(0xFFDDE5E0),
    surface = Color(0xFF141D19),
    onSurface = Color(0xFFDDE5E0),
    surfaceVariant = Color(0xFF2A3530),
    onSurfaceVariant = Color(0xFFBAC7C0),
    outline = Color(0xFF84928B),
    outlineVariant = Color(0xFF3E4C46),
    error = Color(0xFFF2B8B5),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 30.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 24.sp, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 1.2.sp),
)

@Composable
fun QuietFeedTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AppTypography,
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}
