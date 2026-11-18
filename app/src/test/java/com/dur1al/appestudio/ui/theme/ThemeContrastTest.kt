/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/** WCAG 2.1 AA: todo par texto/fondo del tema debe superar 4,5:1 en claro y en oscuro. */
class ThemeContrastTest {

    private fun channel(c: Float): Double = if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

    private fun luminance(color: Color): Double = 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)

    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private fun ColorScheme.pairs() = mapOf(
        "onPrimary/primary" to (onPrimary to primary),
        "onPrimaryContainer/primaryContainer" to (onPrimaryContainer to primaryContainer),
        "onSecondary/secondary" to (onSecondary to secondary),
        "onSecondaryContainer/secondaryContainer" to (onSecondaryContainer to secondaryContainer),
        "onTertiary/tertiary" to (onTertiary to tertiary),
        "onBackground/background" to (onBackground to background),
        "onSurface/surface" to (onSurface to surface),
        "onSurfaceVariant/surface" to (onSurfaceVariant to surface),
        "onSurfaceVariant/surfaceVariant" to (onSurfaceVariant to surfaceVariant),
        "primary/background" to (primary to background),
    )

    private fun assertAa(name: String, scheme: ColorScheme) {
        val failing = scheme.pairs().mapValues { (_, p) -> contrast(p.first, p.second) }.filterValues { it < 4.5 }
        assertTrue("$name bajo 4,5:1: ${failing.mapValues { "%.2f".format(it.value) }}", failing.isEmpty())
    }

    @Test
    fun `el tema claro cumple contraste AA`() = assertAa("Claro", LightColors)

    @Test
    fun `el tema oscuro cumple contraste AA`() = assertAa("Oscuro", DarkColors)
}
