package com.boleta.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = BluePrimary,
    onPrimary = Neutral99,
    primaryContainer = BlueContainer,
    onPrimaryContainer = BluePrimaryDark,
    error = RedError,
    errorContainer = RedContainer,
    background = Neutral99,
    surface = Neutral99,
    surfaceVariant = Neutral95,
    onSurface = Neutral10
)

private val DarkColors = darkColorScheme(
    primary = BlueContainer,
    onPrimary = Neutral10,
    primaryContainer = BluePrimaryDark,
    onPrimaryContainer = BlueContainer,
    error = RedError,
    errorContainer = RedContainer
)

@Composable
fun BoletaEscolarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // desactivado para mantener la identidad visual propia
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
