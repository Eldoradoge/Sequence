package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ParlorColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = WalnutDark,
    primaryContainer = WalnutMid,
    onPrimaryContainer = GoldBright,
    secondary = SapphireMain,
    onSecondary = TextPrimary,
    secondaryContainer = SapphireSurface,
    onSecondaryContainer = SapphireGlow,
    tertiary = CrimsonMain,
    onTertiary = TextPrimary,
    tertiaryContainer = CrimsonSurface,
    onTertiaryContainer = CrimsonGlow,
    background = FeltDeep,
    onBackground = TextPrimary,
    surface = FeltBase,
    onSurface = TextPrimary,
    surfaceVariant = FeltElevated,
    onSurfaceVariant = TextSecondary,
    outline = FeltBorder,
    outlineVariant = ColorOverlaySubtle,
    error = StrikeFlame,
    onError = TextPrimary,
)

private val ColorOverlaySubtle get() = FeltBorder.copy(alpha = 0.5f)

private val ParlorShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SequenceRoyaleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ParlorColorScheme,
        typography = Typography,
        shapes = ParlorShapes,
        content = content,
    )
}
