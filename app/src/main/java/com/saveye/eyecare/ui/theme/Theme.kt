package com.saveye.eyecare.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = SaveyeGreen,
    secondary = SaveyeTeal,
    background = SaveyeBackground
)

private val DarkColors = darkColorScheme(
    primary = SaveyeGreenDark,
    secondary = SaveyeTeal,
    background = SaveyeBackgroundDark,
    surface = SaveyeSurfaceDark
)

@Composable
fun SaveyeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = SaveyeTypography,
        content = content
    )
}
