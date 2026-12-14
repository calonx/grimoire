package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GrimoireLightColorScheme = lightColorScheme(
    primary = CrimsonSeal,
    onPrimary = Color(0xFFFFF8F2),
    primaryContainer = CrimsonSealLight,
    onPrimaryContainer = CrimsonOnContainer,
    secondary = ArcaneSapphire,
    onSecondary = Color(0xFFF5FAFF),
    secondaryContainer = ArcaneSapphireContainer,
    onSecondaryContainer = ArcaneOnContainer,
    tertiary = AntiqueGold,
    onTertiary = Color(0xFFFFFBF2),
    tertiaryContainer = AntiqueGoldContainer,
    onTertiaryContainer = AntiqueGoldOnContainer,
    background = ParchmentBackground,
    onBackground = IronGallInk,
    surface = ParchmentSurface,
    onSurface = IronGallInk,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = FadedInk,
    surfaceContainerLowest = Color(0xFFFFFCF5),
    surfaceContainerLow = ParchmentSurface,
    surfaceContainer = ParchmentSurfaceVariant,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    outline = BronzeOutline,
    outlineVariant = BronzeOutlineSubtle,
    error = Color(0xFFA61D24),
    onError = Color(0xFFFFF7F7),
)

private val GrimoireDarkColorScheme = darkColorScheme(
    primary = EmberCrimson,
    onPrimary = Color(0xFF2E0709),
    primaryContainer = EmberCrimsonContainer,
    onPrimaryContainer = EmberOnContainer,
    secondary = StarlightAzure,
    onSecondary = Color(0xFF072136),
    secondaryContainer = StarlightContainer,
    onSecondaryContainer = StarlightOnContainer,
    tertiary = GildedGold,
    onTertiary = Color(0xFF2D1E02),
    tertiaryContainer = GildedGoldContainer,
    onTertiaryContainer = GildedGoldOnContainer,
    background = ObsidianBackground,
    onBackground = VellumText,
    surface = HearthstoneSurface,
    onSurface = VellumText,
    surfaceVariant = HearthstoneSurfaceVariant,
    onSurfaceVariant = MutedVellumText,
    surfaceContainerLowest = Color(0xFF100C0A),
    surfaceContainerLow = HearthstoneSurface,
    surfaceContainer = HearthstoneSurfaceVariant,
    surfaceContainerHigh = HearthstoneSurfaceHigh,
    outline = DarkBronzeOutline,
    outlineVariant = DarkBronzeSubtle,
    error = Color(0xFFFF8987),
    onError = Color(0xFF42060A),
)

val GrimoireShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun GrimoireTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) GrimoireDarkColorScheme else GrimoireLightColorScheme
    val extendedColors = if (darkTheme) DarkGrimoireExtendedColors else LightGrimoireExtendedColors

    CompositionLocalProvider(LocalGrimoireColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GrimoireTypography,
            shapes = GrimoireShapes,
            content = content,
        )
    }
}

object GrimoireThemeTokens {
    val colors: GrimoireExtendedColors
        @Composable get() = LocalGrimoireColors.current
}
