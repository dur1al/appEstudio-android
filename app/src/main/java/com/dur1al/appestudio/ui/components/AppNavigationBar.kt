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
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
 * Barra de navegación inferior Material 3. Anima altura y desplazamiento para evitar saltos del
 * contenido al entrar o salir de pantallas secundarias.
 */
@Composable
fun AppNavigationBar(
    currentDestination: NavDestination?,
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
        Column {
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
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
                                contentDescription = null,
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        }
    }
}
