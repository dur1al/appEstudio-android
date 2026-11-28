/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.navigation

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

/**
 * Extensiones de navegación seguras.
 *
 * - Ignoran toques repetidos mientras una transición está en curso (la entrada actual
 *   aún no está RESUMED), evitando pantallas duplicadas en el back stack.
 * - Nunca vacían el back stack por un doble "atrás", que dejaba la app en blanco.
 */
private val NavController.isCurrentEntryResumed: Boolean
    get() = currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED

/** Navega a una pantalla de detalle (Quiz, Examen, Glosario, Ajustes...). */
fun NavController.navigateSafely(route: Screen) {
    if (!isCurrentEntryResumed) return
    navigate(route) { launchSingleTop = true }
}

/**
 * Navega a una pestaña de la barra inferior conservando el estado de cada pestaña
 * (scroll, sub-pantallas) y sin apilar pestañas repetidas.
 */
fun NavController.navigateToTab(route: Screen) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Vuelve atrás solo si hay una pantalla previa y la entrada actual está al menos STARTED. */
fun NavController.popBackStackSafely(): Boolean {
    val entry = currentBackStackEntry ?: return false
    if (previousBackStackEntry != null && entry.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
        return popBackStack()
    }
    return false
}
