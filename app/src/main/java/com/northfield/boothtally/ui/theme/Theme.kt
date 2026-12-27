package com.northfield.boothtally.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext

@Composable
fun BoothTallyTheme(
    useDynamicColor: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> BoothDarkColorScheme
        else -> BoothLightColorScheme
    }

    val extended = if (darkTheme) {
        BoothExtendedColors(
            profitAccent = TealGlow,
            warningAccent = OchreGlow,
            cardBorder = KraftOutlineDark,
        )
    } else {
        BoothExtendedColors(
            profitAccent = CopperTeal,
            warningAccent = HarvestOchre,
            cardBorder = KraftOutlineLight,
        )
    }

    CompositionLocalProvider(LocalBoothExtendedColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BoothTypography,
            content = content,
        )
    }
}
