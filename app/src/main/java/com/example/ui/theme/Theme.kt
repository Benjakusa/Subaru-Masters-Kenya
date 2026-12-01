package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val SmkLightColorScheme = lightColorScheme(
    primary = SmkRed,
    onPrimary = SmkWhite,
    primaryContainer = SmkRed12,
    onPrimaryContainer = SmkRed,
    secondary = SmkBlack,
    onSecondary = SmkWhite,
    secondaryContainer = SmkBlack08,
    onSecondaryContainer = SmkBlack,
    tertiary = SmkRed,
    onTertiary = SmkWhite,
    background = SmkWhite,
    onBackground = SmkBlack,
    surface = SmkWhite,
    onSurface = SmkBlack,
    surfaceVariant = SmkWhite,
    onSurfaceVariant = SmkBlack70,
    error = SmkRed,
    onError = SmkWhite
)

private val SmkShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(6.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

@Composable
fun SmkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SmkLightColorScheme,
        typography = SmkTypography,
        shapes = SmkShapes,
        content = content
    )
}
