package com.example.laporkampus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LaporKampusColorScheme = lightColorScheme(

    primary = Primary,
    onPrimary = White,

    primaryContainer = PrimaryTint,
    onPrimaryContainer = Ink,

    secondary = StatusProcessing,
    onSecondary = White,

    tertiary = StatusDone,
    onTertiary = White,

    background = White,
    onBackground = Ink,

    surface = White,
    onSurface = Ink,

    surfaceVariant = SurfaceLight,
    onSurfaceVariant = Gray,

    outline = Line,
    error = StatusRejected,
    onError = White
)

@Composable
fun LaporKampusTheme(
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme = LaporKampusColorScheme,
        typography = AppTypography,
        content = content
    )
}