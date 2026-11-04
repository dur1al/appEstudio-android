package com.dur1al.os10test.ui.theme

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
import com.dur1al.os10test.domain.model.AppMode

private val Os10DarkColorScheme = darkColorScheme(
    primary = SoftPurplePrimary,
    onPrimary = DarkText,
    primaryContainer = SoftPurpleSecondary,
    onPrimaryContainer = Color.White,
    secondary = SoftPurplePrimary,
    onSecondary = DarkText,
    secondaryContainer = Color(0xFF3A3352),
    onSecondaryContainer = SoftPurpleTertiary,
    tertiary = AccentTeal,
    onTertiary = DarkText,
    background = DarkPurpleBackground,
    onBackground = LightText,
    surface = DarkPurpleSurface,
    onSurface = OnSurfaceText,
    surfaceVariant = DarkPurpleSurfaceVariant,
    onSurfaceVariant = LightText,
    surfaceContainerLowest = Color(0xFF0B0A10),
    surfaceContainerLow = Color(0xFF14121B),
    surfaceContainer = Color(0xFF1C1A25),
    surfaceContainerHigh = DarkPurpleSurfaceVariant,
    surfaceContainerHighest = Color(0xFF2E2A3A),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F)
)

private val Os10LightColorScheme = lightColorScheme(
    primary = LightPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = LightPurpleContainer,
    onPrimaryContainer = LightPurpleOnContainer,
    secondary = LightPurplePrimary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2DAF6),
    onSecondaryContainer = LightPurpleOnContainer,
    tertiary = DarkTeal,
    onTertiary = Color.White,
    background = LightPurpleBackground,
    onBackground = DarkText,
    surface = Color.White,
    onSurface = DarkText,
    surfaceVariant = LightPurpleSurfaceVariant,
    onSurfaceVariant = DarkTextVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F3FC),
    surfaceContainer = Color(0xFFF1ECF8),
    surfaceContainerHigh = LightPurpleSurfaceVariant,
    surfaceContainerHighest = Color(0xFFE6E0F0),
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0)
)

/** Misma estructura que el tema OS-10, con la paleta técnica CCTV. */
private val CctvDarkColorScheme = darkColorScheme(
    primary = CctvCyanPrimary,
    onPrimary = DarkText,
    primaryContainer = CctvCyanSecondary,
    onPrimaryContainer = Color.White,
    secondary = CctvCyanPrimary,
    onSecondary = DarkText,
    secondaryContainer = Color(0xFF1E3A4C),
    onSecondaryContainer = LightCctvContainer,
    tertiary = AccentTeal,
    onTertiary = DarkText,
    background = DarkCctvBackground,
    onBackground = LightText,
    surface = DarkCctvSurface,
    onSurface = OnSurfaceText,
    surfaceVariant = DarkCctvSurfaceVariant,
    onSurfaceVariant = LightText,
    surfaceContainerLowest = Color(0xFF071019),
    surfaceContainerLow = Color(0xFF0F1A24),
    surfaceContainer = Color(0xFF152330),
    surfaceContainerHigh = DarkCctvSurfaceVariant,
    surfaceContainerHighest = Color(0xFF243747),
    outline = Color(0xFF8A9AA6),
    outlineVariant = Color(0xFF3A4A57)
)

private val CctvLightColorScheme = lightColorScheme(
    primary = LightCctvPrimary,
    onPrimary = Color.White,
    primaryContainer = LightCctvContainer,
    onPrimaryContainer = LightCctvOnContainer,
    secondary = LightCctvPrimary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3E4EE),
    onSecondaryContainer = LightCctvOnContainer,
    tertiary = DarkTeal,
    onTertiary = Color.White,
    background = LightCctvBackground,
    onBackground = DarkText,
    surface = Color.White,
    onSurface = DarkText,
    surfaceVariant = LightCctvSurfaceVariant,
    onSurfaceVariant = DarkTextVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF0F5F8),
    surfaceContainer = Color(0xFFEAF0F4),
    surfaceContainerHigh = Color(0xFFE3EBF0),
    surfaceContainerHighest = LightCctvSurfaceVariant,
    outline = Color(0xFF71787E),
    outlineVariant = Color(0xFFC0C8CD)
)

/**
 * Colores semánticos de acierto / error / advertencia.
 * - `success`, `danger`, `warning`: rellenos (botones, chips) con su color "on".
 * - `*Content`: texto e iconos sobre superficies; cambian según el tema para mantener
 *   contraste AA (un verde oscuro se lee mal sobre fondo negro y viceversa).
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
    val warningContent: Color
)

private val DarkFeedbackColors = FeedbackColors(
    success = SuccessGreen,
    onSuccess = Color.White,
    successContent = Color(0xFF81C784),
    danger = ErrorRed,
    onDanger = Color.White,
    dangerContent = Color(0xFFEF9A9A),
    warning = WarningYellow,
    onWarning = Color.Black,
    warningContent = WarningYellow
)

private val LightFeedbackColors = FeedbackColors(
    success = SuccessGreen,
    onSuccess = Color.White,
    successContent = SuccessGreen,
    danger = ErrorRed,
    onDanger = Color.White,
    dangerContent = ErrorRed,
    warning = WarningYellow,
    onWarning = Color.Black,
    warningContent = Color(0xFF8D5C00)
)

private val LocalFeedbackColors = staticCompositionLocalOf { DarkFeedbackColors }

/** Acceso a los colores de feedback del tema actual: `MaterialTheme.feedback.success`. */
val MaterialTheme.feedback: FeedbackColors
    @Composable
    @ReadOnlyComposable
    get() = LocalFeedbackColors.current

fun colorSchemeFor(appMode: AppMode, darkTheme: Boolean): ColorScheme = when (appMode) {
    AppMode.CCTV -> if (darkTheme) CctvDarkColorScheme else CctvLightColorScheme
    AppMode.OS10 -> if (darkTheme) Os10DarkColorScheme else Os10LightColorScheme
}

/**
 * Tema de la app. Las barras del sistema se configuran en MainActivity con
 * enableEdgeToEdge según el tema efectivo, así no hay dos sitios peleando por sus colores.
 */
@Composable
fun Os10testTheme(
    appMode: AppMode = AppMode.OS10,
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalFeedbackColors provides if (darkTheme) DarkFeedbackColors else LightFeedbackColors
    ) {
        MaterialTheme(
            colorScheme = colorSchemeFor(appMode, darkTheme),
            typography = Typography,
            content = content
        )
    }
}
