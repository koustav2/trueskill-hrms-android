package com.trueskill.hrms.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = BluePrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = BlueLight,
    onPrimaryContainer = BlueDark,
    secondary = TilePurple,
    background = ScreenBg,
    onBackground = NavyText,
    surface = SurfaceWhite,
    onSurface = NavyText,
    surfaceVariant = BlueAccentBg,
    onSurfaceVariant = GreyText,
    error = StatusRejected,
    outline = GreyBorder,
)

@Composable
fun TrueSkillTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // Single light scheme matching the product design.
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content,
    )
}
