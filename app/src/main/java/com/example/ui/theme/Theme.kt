package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class EsportsExtendedColors(
    val navyVoid: Color = NavyVoid,
    val navyDeep: Color = NavyDeep,
    val navySurface: Color = NavySurface,
    val navyElevated: Color = NavyElevated,
    val navyBorder: Color = NavyBorder,
    val electricBlue: Color = ElectricBlue,
    val cyberCyan: Color = CyberCyan,
    val neonPurple: Color = NeonPurple,
    val vividViolet: Color = VividViolet,
    val victoryGold: Color = VictoryGold,
    val liveEmerald: Color = LiveEmerald,
    val hotRose: Color = HotRose
)

val LocalEsportsColors = staticCompositionLocalOf { EsportsExtendedColors() }

private val EsportsDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = TextPrimary,
    primaryContainer = DeepIndigo,
    onPrimaryContainer = CyberCyan,
    secondary = NeonPurple,
    onSecondary = TextPrimary,
    secondaryContainer = Color(0xFF2E1065),
    onSecondaryContainer = VividViolet,
    tertiary = CyberCyan,
    onTertiary = NavyVoid,
    background = NavyVoid,
    onBackground = TextPrimary,
    surface = NavyDeep,
    onSurface = TextPrimary,
    surfaceVariant = NavySurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavyElevated,
    outline = NavyBorder,
    outlineVariant = Color(0xFF1C2B52),
    error = HotRose,
    onError = TextPrimary
)

val EsportsShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SanjayEsportsTheme(
    content: @Composable () -> Unit
) {
    val extendedColors = EsportsExtendedColors()
    CompositionLocalProvider(LocalEsportsColors provides extendedColors) {
        MaterialTheme(
            colorScheme = EsportsDarkColorScheme,
            typography = EsportsTypography,
            shapes = EsportsShapes,
            content = content
        )
    }
}

object EsportsTheme {
    val colors: EsportsExtendedColors
        @Composable
        get() = LocalEsportsColors.current
}
