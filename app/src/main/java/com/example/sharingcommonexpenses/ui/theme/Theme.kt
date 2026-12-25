package com.example.sharingcommonexpenses.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF176B5B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCFEDE3),
    onPrimaryContainer = Color(0xFF103D33),
    secondary = Color(0xFF58665E),
    secondaryContainer = Color(0xFFE4EBE5),
    background = Color(0xFFF5F7F3),
    surface = Color(0xFFF5F7F3),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCFDFA),
    surfaceVariant = Color(0xFFE5EBE4),
    onSurface = Color(0xFF1D2923),
    onSurfaceVariant = Color(0xFF5B6860),
    outlineVariant = Color(0xFFD5DED5)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF84D7BB),
    onPrimary = Color(0xFF102F27),
    primaryContainer = Color(0xFF21483D),
    onPrimaryContainer = Color(0xFFBAEFDB),
    secondary = Color(0xFFB4C4C1),
    onSecondary = Color(0xFF25332F),
    secondaryContainer = Color(0xFF2D3937),
    onSecondaryContainer = Color(0xFFDAE7E3),
    error = Color(0xFFF5A49B),
    onError = Color(0xFF421C19),
    errorContainer = Color(0xFF542E2B),
    onErrorContainer = Color(0xFFFFDAD4),
    background = Color(0xFF121516),
    onBackground = Color(0xFFEBEFEE),
    surface = Color(0xFF121516),
    onSurface = Color(0xFFEBEFEE),
    surfaceDim = Color(0xFF121516),
    surfaceBright = Color(0xFF383E40),
    surfaceContainerLowest = Color(0xFF0D1011),
    surfaceContainerLow = Color(0xFF191D1E),
    surfaceContainer = Color(0xFF202526),
    surfaceContainerHigh = Color(0xFF292F30),
    surfaceContainerHighest = Color(0xFF32393A),
    surfaceVariant = Color(0xFF32393A),
    onSurfaceVariant = Color(0xFFB3BFBD),
    outline = Color(0xFF879492),
    outlineVariant = Color(0xFF414B4A),
    surfaceTint = Color(0xFF84D7BB)
)

@Composable
fun SharingCommonExpensesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(10.dp),
            large = RoundedCornerShape(12.dp)
        ),
        content = content
    )
}
