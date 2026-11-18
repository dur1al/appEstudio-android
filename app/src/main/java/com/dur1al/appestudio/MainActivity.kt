/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dur1al.appestudio.domain.model.QuizSource
import com.dur1al.appestudio.domain.model.ThemeMode
import com.dur1al.appestudio.ui.components.AppNavigationBar
import com.dur1al.appestudio.ui.components.NavigationTab
import com.dur1al.appestudio.ui.navigation.Screen
import com.dur1al.appestudio.ui.navigation.navigateSafely
import com.dur1al.appestudio.ui.navigation.navigateToTab
import com.dur1al.appestudio.ui.navigation.popBackStackSafely
import com.dur1al.appestudio.ui.screens.home.HomeScreen
import com.dur1al.appestudio.ui.screens.quiz.ExamScreen
import com.dur1al.appestudio.ui.screens.quiz.QuizScreen
import com.dur1al.appestudio.ui.screens.settings.SettingsScreen
import com.dur1al.appestudio.ui.screens.study.FlashcardScreen
import com.dur1al.appestudio.ui.screens.study.GlossaryScreen
import com.dur1al.appestudio.ui.screens.study.HistoryScreen
import com.dur1al.appestudio.ui.screens.study.LessonsScreen
import com.dur1al.appestudio.ui.screens.study.LinksScreen
import com.dur1al.appestudio.ui.screens.study.StudyScreen
import com.dur1al.appestudio.ui.screens.study.SurvivalScreen
import com.dur1al.appestudio.ui.theme.AppEstudioTheme
import com.dur1al.appestudio.util.DataStoreManager
import com.dur1al.appestudio.util.UserPreferences
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import android.graphics.Color as AndroidColor

private const val NAV_ANIM_MS = 250

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        setContent {
            val preferences by dataStoreManager.userPreferencesFlow.collectAsStateWithLifecycle(initialValue = UserPreferences())
            val darkTheme = when (preferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Iconos de las barras del sistema legibles sobre el tema elegido
            DisposableEffect(darkTheme) {
                val style = if (darkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }

            AppEstudioTheme(darkTheme = darkTheme) {
                AppEstudioNavHost(hapticsEnabled = preferences.hapticsEnabled)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppEstudioNavHost(hapticsEnabled: Boolean) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.systemBars,
        bottomBar = {
            AppNavigationBar(
                currentDestination = currentDestination,
                accentColor = MaterialTheme.colorScheme.primary,
                onNavigateToTab = { route -> navController.navigateToTab(route) },
                isVisible = NavigationTab.isTopLevel(currentDestination),
                hapticsEnabled = hapticsEnabled,
            )
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home,
            enterTransition = { fadeIn(tween(NAV_ANIM_MS)) + slideInHorizontally(tween(NAV_ANIM_MS)) { it / 4 } },
            exitTransition = { fadeOut(tween(NAV_ANIM_MS)) + slideOutHorizontally(tween(NAV_ANIM_MS)) { -it / 4 } },
            popEnterTransition = { fadeIn(tween(NAV_ANIM_MS)) + slideInHorizontally(tween(NAV_ANIM_MS)) { -it / 4 } },
            popExitTransition = { fadeOut(tween(NAV_ANIM_MS)) + slideOutHorizontally(tween(NAV_ANIM_MS)) { it / 4 } },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // Evita que los TopAppBar internos vuelvan a sumar la altura de la barra de estado
                .consumeWindowInsets(innerPadding),
        ) {
            composable<Screen.Home> {
                HomeScreen(
                    onStartQuiz = { count -> navController.navigateSafely(Screen.Quiz(count)) },
                    onStartExam = { navController.navigateSafely(Screen.Exam) },
                    onOpenStudy = { navController.navigateToTab(Screen.StudyHub) },
                    onOpenHistory = { navController.navigateToTab(Screen.History) },
                    onOpenSettings = { navController.navigateSafely(Screen.Settings) },
                )
            }
            composable<Screen.Quiz> {
                QuizScreen(onFinish = { navController.popBackStackSafely() })
            }
            composable<Screen.Exam> {
                ExamScreen(
                    onBack = { navController.popBackStackSafely() },
                    onPracticeModule = { moduleCode ->
                        // El examen ya terminó: se reemplaza por la práctica del área
                        navController.navigate(Screen.Quiz(MODULE_PRACTICE_SIZE, QuizSource.MODULE.name, moduleCode)) {
                            popUpTo<Screen.Exam> { inclusive = true }
                        }
                    },
                )
            }
            composable<Screen.StudyHub> {
                StudyScreen(
                    onNavigateToGlossary = { navController.navigateSafely(Screen.Glossary) },
                    onNavigateToFlashcards = { navController.navigateSafely(Screen.Flashcards) },
                    onNavigateToSurvival = { navController.navigateSafely(Screen.Survival) },
                    onNavigateToLinks = { navController.navigateSafely(Screen.Links) },
                    onNavigateToLessons = { navController.navigateSafely(Screen.Lessons) },
                    onPracticeModule = { moduleCode ->
                        navController.navigateSafely(Screen.Quiz(MODULE_PRACTICE_SIZE, QuizSource.MODULE.name, moduleCode))
                    },
                    onNavigateToExam = { navController.navigateSafely(Screen.Exam) },
                )
            }
            composable<Screen.History> {
                HistoryScreen(
                    onPracticeModule = { moduleCode ->
                        navController.navigateSafely(Screen.Quiz(MODULE_PRACTICE_SIZE, QuizSource.MODULE.name, moduleCode))
                    },
                    onStartReview = { navController.navigateSafely(Screen.Quiz(REVIEW_SIZE, QuizSource.REVIEW.name)) },
                )
            }
            composable<Screen.Glossary> { GlossaryScreen(onBack = { navController.popBackStackSafely() }) }
            composable<Screen.Flashcards> { FlashcardScreen(onBack = { navController.popBackStackSafely() }) }
            composable<Screen.Survival> { SurvivalScreen(onBack = { navController.popBackStackSafely() }) }
            composable<Screen.Links> { LinksScreen(onBack = { navController.popBackStackSafely() }) }
            composable<Screen.Lessons> { LessonsScreen(onBack = { navController.popBackStackSafely() }) }
            composable<Screen.Settings> {
                SettingsScreen(onBack = { navController.popBackStackSafely() })
            }
        }
    }
}

/** Tamaño del repaso de errores y de la práctica por área. */
private const val REVIEW_SIZE = 20
private const val MODULE_PRACTICE_SIZE = 15
