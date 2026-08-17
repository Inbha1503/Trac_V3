package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = DeepForestGreen,
    onPrimary = Color.White,
    primaryContainer = SoftForestGreen,
    onPrimaryContainer = DeepForestGreen,
    secondary = WarmAmber,
    onSecondary = Color.White,
    secondaryContainer = WarmAmberBg,
    onSecondaryContainer = DeepForestGreen,
    tertiary = WarmAmber,
    onTertiary = Color.White,
    tertiaryContainer = WarmAmberBg,
    onTertiaryContainer = EarthGoldText,
    background = SoftCreamBackground,
    onBackground = TextPrimaryDark,
    surface = WhiteCardSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondaryDark,
    outline = SoftCardBorder,
    error = AlertDueRed,
    errorContainer = AlertDueRedBg,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8CD8A0),
    onPrimary = Color(0xFF043916),
    primaryContainer = DeepSageGreen,
    onPrimaryContainer = Color(0xFFC7ECCB),
    secondary = Color(0xFFA5D1B2),
    onSecondary = Color(0xFF133821),
    secondaryContainer = Color(0xFF264731),
    onSecondaryContainer = Color(0xFFE2F0E5),
    tertiary = Color(0xFFF1C77D),
    onTertiary = Color(0xFF452B00),
    background = Color(0xFF121714),
    onBackground = Color(0xFFE2E7E3),
    surface = Color(0xFF1A221E),
    onSurface = Color(0xFFE2E7E3),
    surfaceVariant = Color(0xFF25312A),
    onSurfaceVariant = Color(0xFFC2CBC4),
    outline = Color(0xFF435349),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
