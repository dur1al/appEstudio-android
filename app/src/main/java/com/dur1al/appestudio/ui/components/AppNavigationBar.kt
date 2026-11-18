/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import com.dur1al.appestudio.R
import com.dur1al.appestudio.ui.navigation.Screen

/** Pestañas principales de la app (destinos de primer nivel). */
enum class NavigationTab(
    val route: Screen,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Home(Screen.Home, R.string.tab_home, Icons.Filled.Home, Icons.Outlined.Home),
    Study(Screen.StudyHub, R.string.tab_study, Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
    History(Screen.History, R.string.tab_history, Icons.Filled.BarChart, Icons.Outlined.BarChart),
    ;

    fun isSelectedIn(destination: NavDestination?): Boolean = destination?.hierarchy?.any { it.hasRoute(route::class) } == true

    companion object {
        /** True si el destino es una pestaña (la barra debe mostrarse). */
        fun isTopLevel(destination: NavDestination?): Boolean = destination == null || entries.any { it.isSelectedIn(destination) }
    }
}

private const val BAR_ANIM_MS = 250

/**
 * Barra de navegación inferior.
 *
 * Se oculta animando también su ALTURA (expand/shrink) para que el contenido del Scaffold
 * se reacomode de forma suave, en lugar de saltar ~80dp al terminar la animación.
 * Respeta automáticamente la barra del sistema (gestos o 3 botones) mediante sus insets.
 */
@Composable
fun AppNavigationBar(
    currentDestination: NavDestination?,
    accentColor: Color,
    onNavigateToTab: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    isVisible: Boolean = true,
    hapticsEnabled: Boolean = true,
) {
    val haptic = LocalHapticFeedback.current

    AnimatedVisibility(
        visible = isVisible,
        modifier = modifier,
        enter = slideInVertically(tween(BAR_ANIM_MS)) { it } +
            expandVertically(tween(BAR_ANIM_MS), expandFrom = Alignment.Top) +
            fadeIn(tween(BAR_ANIM_MS)),
        exit = slideOutVertically(tween(BAR_ANIM_MS)) { it } +
            shrinkVertically(tween(BAR_ANIM_MS), shrinkTowards = Alignment.Top) +
            fadeOut(tween(BAR_ANIM_MS)),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
            tonalElevation = 8.dp,
            shadowElevation = 12.dp,
        ) {
            NavigationBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
            ) {
                NavigationTab.entries.forEach { tab ->
                    val isSelected = tab.isSelectedIn(currentDestination)

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (!isSelected) {
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNavigateToTab(tab.route)
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                // La etiqueta ya describe el ítem para TalkBack
                                contentDescription = null,
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(tab.labelRes),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = accentColor,
                            selectedTextColor = accentColor,
                            indicatorColor = accentColor.copy(alpha = 0.22f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        ),
                    )
                }
            }
        }
    }
}
