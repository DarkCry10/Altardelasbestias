package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorOutlineSoft = HairlineBorder.copy(alpha = 0.55f)

private val AltarDarkColorScheme = darkColorScheme(
    primary = BloodCherry,
    onPrimary = Porcelain,
    primaryContainer = CrimsonWash,
    onPrimaryContainer = EmberRose,
    secondary = FireIceBlue,
    onSecondary = Porcelain,
    secondaryContainer = DeepBlueWash,
    onSecondaryContainer = GlacialCyan,
    tertiary = AltarGold,
    onTertiary = ObsidianVoid,
    tertiaryContainer = BronzeWash,
    onTertiaryContainer = NemeanGold,
    background = ObsidianVoid,
    onBackground = Porcelain,
    surface = MirrorSlate,
    onSurface = Porcelain,
    surfaceVariant = CardSurface,
    onSurfaceVariant = IvoryMuted,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = MirrorSlate,
    surfaceContainer = VelvetPlum,
    surfaceContainerHigh = CardSurface,
    surfaceContainerHighest = CardSurfaceHigh,
    outline = HairlineBorder,
    outlineVariant = ColorOutlineSoft,
    error = EmberRose,
    onError = ObsidianVoid,
)

val AltarShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun AltarDeLasBestiasTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AltarDarkColorScheme,
        typography = AltarTypography,
        shapes = AltarShapes,
        content = content,
    )
}
