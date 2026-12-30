// file pengatur tema Material 3 (Light & Dark ColorScheme) untuk seluruh layar Compose Fleurista
package com.example.a0042_fleurista.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// skema warna ketika HP dalam mode gelap (Dark Theme)
private val DarkColorScheme = darkColorScheme(
    primary = RosePrimaryDark,
    onPrimary = Color(0xFF422128),
    primaryContainer = Color(0xFF57353C),
    onPrimaryContainer = Color(0xFFF6E0E4),
    secondary = SageSecondaryDark,
    onSecondary = Color(0xFF1A3725),
    secondaryContainer = Color(0xFF2B4234),
    onSecondaryContainer = Color(0xFFD6EBD9),
    tertiary = WarmGoldTertiary,
    background = DarkFloralBackground,
    surface = DarkFloralSurface,
    surfaceVariant = Color(0xFF352A2D),
    onBackground = Color(0xFFF2EAEC),
    onSurface = Color(0xFFF2EAEC),
    onSurfaceVariant = Color(0xFFC9B7BC),
    outline = DarkFloralBorder,
    outlineVariant = Color(0xFF3A2D31)
)

// skema warna utama mode terang (Light Theme) bernuansa floral hangat
private val LightColorScheme = lightColorScheme(
    primary = RosePrimary,
    onPrimary = Color.White,
    primaryContainer = RoseContainer,
    onPrimaryContainer = OnRoseContainer,
    secondary = SageSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = Color(0xFF22382A),
    tertiary = WarmGoldTertiary,
    background = WarmCreamBackground,
    surface = WarmSurface,
    surfaceVariant = WarmBlushSurface,
    onBackground = EditorialInk,
    onSurface = EditorialInk,
    onSurfaceVariant = EditorialMuted,
    outline = WarmBorder,
    outlineVariant = WarmBorder
)

// pembungkus tema utama aplikasi yang mematikan dynamicColor agar palet floral SRS tetap terjaga
@Composable
fun _0042_FLEURISTATheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
