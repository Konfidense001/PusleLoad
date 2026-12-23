package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LiquidGlassColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnAccentDark,
    primaryContainer = DeepSlate,
    onPrimaryContainer = PrismAqua,
    secondary = CrystalIndigo,
    onSecondary = IceWhite,
    secondaryContainer = MidnightIndigo,
    onSecondaryContainer = IceWhite,
    tertiary = BioMint,
    onTertiary = OnAccentDark,
    background = AbyssNavy,
    onBackground = IceWhite,
    surface = SurfaceGlassDark,
    onSurface = IceWhite,
    surfaceVariant = SurfaceVariantGlass,
    onSurfaceVariant = MistText,
    outline = OutlineGlass,
    outlineVariant = GlassBorderMid,
    error = CoralRose,
    onError = OnAccentDark,
)

private val LiquidGlassShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun PulseGlassTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LiquidGlassColorScheme,
        typography = PulseGlassTypography,
        shapes = LiquidGlassShapes,
        content = content,
    )
}
