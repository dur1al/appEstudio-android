/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.components

import java.util.Locale

/** "mm:ss" con dígitos latinos sin importar el idioma del teléfono. */
fun formatClock(millis: Long): String {
    val totalSeconds = (millis.coerceAtLeast(0) / 1000)
    return String.format(Locale.ROOT, "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
}
