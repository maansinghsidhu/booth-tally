package com.northfield.boothtally.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val KraftLightBackground = Color(0xFFFFFDF8)
val KraftLightSurface = Color(0xFFFAF5EB)
val KraftLightSurfaceVariant = Color(0xFFF0E8D8)
val EspressoInk = Color(0xFF1E1915)
val EspressoMuted = Color(0xFF594E45)
val KilnTerracotta = Color(0xFF9E331D)
val KilnTerracottaContainer = Color(0xFFFBE0D8)
val KilnTerracottaOnContainer = Color(0xFF4D160B)
val CopperTeal = Color(0xFF206765)
val CopperTealContainer = Color(0xFFD6EFEF)
val CopperTealOnContainer = Color(0xFF0C3837)
val HarvestOchre = Color(0xFF8F5B14)
val HarvestOchreContainer = Color(0xFFF9EBD2)
val HarvestOchreOnContainer = Color(0xFF331D00)
val BrickError = Color(0xFFB3261E)
val KraftOutlineLight = Color(0xFFD8CCB8)

val CanopyDarkBackground = Color(0xFF171412)
val CanopyDarkSurface = Color(0xFF211C19)
val CanopyDarkSurfaceVariant = Color(0xFF2E2723)
val WarmParchment = Color(0xFFF7F1E7)
val WarmParchmentMuted = Color(0xFFCBC0B4)
val TerracottaGlow = Color(0xFFF08A73)
val TerracottaGlowOn = Color(0xFF3B0F06)
val TerracottaGlowContainer = Color(0xFF6B2415)
val TealGlow = Color(0xFF5FC2BE)
val TealGlowOn = Color(0xFF072726)
val TealGlowContainer = Color(0xFF174A48)
val OchreGlow = Color(0xFFE7B769)
val OchreGlowOn = Color(0xFF341F00)
val ErrorGlow = Color(0xFFF2B8B5)
val KraftOutlineDark = Color(0xFF493F38)

val BoothLightColorScheme = lightColorScheme(
    primary = KilnTerracotta,
    onPrimary = Color.White,
    primaryContainer = KilnTerracottaContainer,
    onPrimaryContainer = KilnTerracottaOnContainer,
    secondary = CopperTeal,
    onSecondary = Color.White,
    secondaryContainer = CopperTealContainer,
    onSecondaryContainer = CopperTealOnContainer,
    tertiary = HarvestOchre,
    onTertiary = Color.White,
    tertiaryContainer = HarvestOchreContainer,
    onTertiaryContainer = HarvestOchreOnContainer,
    background = KraftLightBackground,
    onBackground = EspressoInk,
    surface = KraftLightSurface,
    onSurface = EspressoInk,
    surfaceVariant = KraftLightSurfaceVariant,
    onSurfaceVariant = EspressoMuted,
    outline = KraftOutlineLight,
    error = BrickError,
    onError = Color.White,
)

val BoothDarkColorScheme = darkColorScheme(
    primary = TerracottaGlow,
    onPrimary = TerracottaGlowOn,
    primaryContainer = TerracottaGlowContainer,
    onPrimaryContainer = WarmParchment,
    secondary = TealGlow,
    onSecondary = TealGlowOn,
    secondaryContainer = TealGlowContainer,
    onSecondaryContainer = WarmParchment,
    tertiary = OchreGlow,
    onTertiary = OchreGlowOn,
    background = CanopyDarkBackground,
    onBackground = WarmParchment,
    surface = CanopyDarkSurface,
    onSurface = WarmParchment,
    surfaceVariant = CanopyDarkSurfaceVariant,
    onSurfaceVariant = WarmParchmentMuted,
    outline = KraftOutlineDark,
    error = ErrorGlow,
    onError = Color(0xFF601410),
)

@Immutable
data class BoothExtendedColors(
    val profitAccent: Color,
    val warningAccent: Color,
    val cardBorder: Color,
)

val LocalBoothExtendedColors = staticCompositionLocalOf {
    BoothExtendedColors(
        profitAccent = CopperTeal,
        warningAccent = HarvestOchre,
        cardBorder = KraftOutlineLight,
    )
}
