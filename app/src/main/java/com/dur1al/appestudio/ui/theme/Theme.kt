/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val DarkColors: ColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = LightPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = LightSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF0A0D0B),
    surfaceContainerLow = Color(0xFF151917),
    surfaceContainer = Color(0xFF1A1F1C),
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = Color(0xFF2B322E),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)

internal val LightColors: ColorScheme = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = BrandInk,
    surface = Color.White,
    onSurface = BrandInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF0F6F1),
    surfaceContainer = Color(0xFFEAF1EC),
    surfaceContainerHigh = Color(0xFFE4ECE6),
    surfaceContainerHighest = LightSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
)

/**
 * Colores semánticos de acierto, error y advertencia.
 * `success`, `danger`, `warning` se usan como rellenos con su color `on*`;
 * `*Content` se usa para texto e íconos sobre superficies del tema.
 */
@Immutable
data class FeedbackColors(
    val success: Color,
    val onSuccess: Color,
    val successContent: Color,
    val danger: Color,
    val onDanger: Color,
    val dangerContent: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContent: Color,
)

internal val DarkFeedbackColors = FeedbackColors(
    success = SuccessGreen,
    onSuccess = Color.White,
    successContent = Color(0xFF81C784),
    danger = ErrorRed,
    onDanger = Color.White,
    dangerContent = Color(0xFFEF9A9A),
    warning = WarningYellow,
    onWarning = Color.Black,
    warningContent = WarningYellow,
)

internal val LightFeedbackColors = FeedbackColors(
    success = SuccessGreen,
    onSuccess = Color.White,
    successContent = SuccessGreen,
    danger = ErrorRed,
    onDanger = Color.White,
    dangerContent = ErrorRed,
    warning = WarningYellow,
    onWarning = Color.Black,
    warningContent = Color(0xFF8D5C00),
)

private val LocalFeedbackColors = staticCompositionLocalOf { DarkFeedbackColors }

val MaterialTheme.feedback: FeedbackColors
    @Composable
    @ReadOnlyComposable
    get() = LocalFeedbackColors.current

@Composable
fun AppEstudioTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalFeedbackColors provides if (darkTheme) DarkFeedbackColors else LightFeedbackColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = Typography,
            content = content,
        )
    }
}
