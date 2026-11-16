package com.manishsputnikcorporation.movies.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val lightColors =
    lightColorScheme(
        primary = Red700,
        onPrimary = Color.White,
        secondary = Red700,
        onSecondary = Color.White,
        error = Red800,
    )

private val darkColors =
    darkColorScheme(
        primary = Red300,
        onPrimary = Color.Black,
        secondary = Red300,
        onSecondary = Color.Black,
        error = Red200,
    )

/** A [MaterialTheme] for MoviesTheme */
@Composable
fun MediaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) darkColors else lightColors, typography = MoviesTypography, content = content)
}
