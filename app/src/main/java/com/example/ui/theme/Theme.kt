package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SchoolNavyPrimaryDark,
    onPrimary = Color(0xFF003258),
    primaryContainer = SchoolNavyContainerDark,
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondary = SchoolGoldSecondaryDark,
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = SchoolGreenTertiaryDark,
    onTertiary = Color(0xFF064E3B),
    background = SchoolSurfaceDark,
    surface = Color(0xFF1E293B),
    onBackground = SchoolOnSurfaceDark,
    onSurface = SchoolOnSurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = SchoolNavyPrimary,
    onPrimary = SchoolNavyOnPrimary,
    primaryContainer = SchoolNavyContainer,
    onPrimaryContainer = SchoolNavyOnContainer,
    secondary = SchoolGoldSecondary,
    onSecondary = SchoolGoldOnSecondary,
    secondaryContainer = SchoolGoldContainer,
    onSecondaryContainer = SchoolGoldOnContainer,
    tertiary = SchoolGreenTertiary,
    onTertiary = SchoolGreenOnTertiary,
    tertiaryContainer = SchoolGreenContainer,
    onTertiaryContainer = SchoolGreenOnContainer,
    background = SchoolCreamBackground,
    surface = SchoolCreamCard,
    onBackground = SchoolOnSurfaceLight,
    onSurface = SchoolOnSurfaceLight,
    surfaceVariant = SchoolCreamVariant,
    surfaceContainer = Color(0xFFFAF1DF),
    surfaceContainerLow = SchoolCreamCanvas,
    surfaceContainerHigh = Color(0xFFF3E7CF),
    outline = SchoolCreamOutline,
    outlineVariant = Color(0xFFEADEC6)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false, // Keep consistent school Light Cream branding
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
