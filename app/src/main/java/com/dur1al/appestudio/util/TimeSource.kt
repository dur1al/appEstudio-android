/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.util

import android.os.SystemClock

/**
 * Fuente de tiempo inyectable: los temporizadores usan [elapsedRealtimeMillis] (monótono,
 * sigue corriendo con la app en segundo plano y no cambia si el usuario ajusta la hora)
 * y los tests pueden reemplazarla por un reloj virtual.
 */
interface TimeSource {
    fun elapsedRealtimeMillis(): Long
    fun wallClockMillis(): Long
}

object SystemTimeSource : TimeSource {
    override fun elapsedRealtimeMillis(): Long = SystemClock.elapsedRealtime()
    override fun wallClockMillis(): Long = System.currentTimeMillis()
}
