package com.example.pumpkinpiremote.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HalloweenColorScheme = darkColorScheme(
    primary = PumpkinOrange,
    onPrimary = NightBlack,
    secondary = StemGreen,
    onSecondary = Cream,
    tertiary = LedRed,
    onTertiary = Cream,
    background = NightBlack,
    onBackground = Cream,
    surface = PumpkinSurface,
    onSurface = Cream,
    surfaceVariant = PumpkinSurfaceVariant,
    onSurfaceVariant = PumpkinOnSurfaceVariant,
    error = LedRed,
    onError = Cream,
    outline = PumpkinOrange.copy(alpha = 0.6f),
    outlineVariant = Color(0xFF5A3020),
)

@Composable
fun PumpkinPiRemoteTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = HalloweenColorScheme,
        typography = Typography,
        content = content,
    )
}
