package com.dur1al.os10test

import android.graphics.Color as AndroidColor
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
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.model.QuizSource
import com.dur1al.os10test.domain.model.ThemeMode
import com.dur1al.os10test.ui.components.AppNavigationBar
import com.dur1al.os10test.ui.components.NavigationTab
import com.dur1al.os10test.ui.navigation.Screen
import com.dur1al.os10test.ui.navigation.navigateSafely
import com.dur1al.os10test.ui.navigation.navigateToTab
import com.dur1al.os10test.ui.navigation.popBackStackSafely
import com.dur1al.os10test.ui.screens.home.HomeScreen
import com.dur1al.os10test.ui.screens.quiz.ExamScreen
import com.dur1al.os10test.ui.screens.quiz.QuizScreen
import com.dur1al.os10test.ui.screens.settings.SettingsScreen
import com.dur1al.os10test.ui.screens.study.CctvStudyScreen
import com.dur1al.os10test.ui.screens.study.FlashcardScreen
import com.dur1al.os10test.ui.screens.study.GlossaryScreen
import com.dur1al.os10test.ui.screens.study.HistoryScreen
import com.dur1al.os10test.ui.screens.study.SPDPortalScreen
import com.dur1al.os10test.ui.screens.study.StudyScreen
import com.dur1al.os10test.ui.screens.study.SurvivalScreen
import com.dur1al.os10test.ui.theme.Os10testTheme
import com.dur1al.os10test.util.DataStoreManager
import com.dur1al.os10test.util.UserPreferences
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

private const val NAV_ANIM_MS = 250

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            val appMode by dataStoreManager.appModeFlow.collectAsStateWithLifecycle(initialValue = AppMode.OS10)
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

            Os10testTheme(appMode = appMode, darkTheme = darkTheme) {
                Os10App(appMode = appMode, hapticsEnabled = preferences.hapticsEnabled)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Os10App(
    appMode: AppMode,
    hapticsEnabled: Boolean
) {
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
                hapticsEnabled = hapticsEnabled
            )
        }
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
                .consumeWindowInsets(innerPadding)
        ) {
            composable<Screen.Home> {
                HomeScreen(
                    onStartQuiz = { count -> navController.navigateSafely(Screen.Quiz(count)) },
                    onStartExam = { navController.navigateSafely(Screen.Exam) },
                    onOpenStudy = { navController.navigateToTab(Screen.StudyHub) },
                    onOpenHistory = { navController.navigateToTab(Screen.History) },
                    onOpenSettings = { navController.navigateSafely(Screen.Settings) }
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
                    }
                )
            }
            composable<Screen.StudyHub> {
                StudyScreen(
                    appMode = appMode,
                    onNavigateToGlossary = { navController.navigateSafely(Screen.Glossary) },
                    onNavigateToFlashcards = { navController.navigateSafely(Screen.Flashcards) },
                    onNavigateToSurvival = { navController.navigateSafely(Screen.Survival) },
                    onNavigateToSPD = { navController.navigateSafely(Screen.SPDPortal) },
                    onNavigateToCctv = { navController.navigateSafely(Screen.CctvStudy) },
                    onNavigateToExam = { navController.navigateSafely(Screen.Exam) }
                )
            }
            composable<Screen.History> {
                HistoryScreen(
                    onPracticeModule = { moduleCode ->
                        navController.navigateSafely(Screen.Quiz(MODULE_PRACTICE_SIZE, QuizSource.MODULE.name, moduleCode))
                    },
                    onStartReview = { navController.navigateSafely(Screen.Quiz(REVIEW_SIZE, QuizSource.REVIEW.name)) }
                )
            }
            composable<Screen.Glossary> { GlossaryScreen(onBack = { navController.popBackStackSafely() }) }
            composable<Screen.Flashcards> { FlashcardScreen(onBack = { navController.popBackStackSafely() }) }
            composable<Screen.Survival> { SurvivalScreen(onBack = { navController.popBackStackSafely() }) }
            composable<Screen.SPDPortal> { SPDPortalScreen(onBack = { navController.popBackStackSafely() }) }
            composable<Screen.CctvStudy> { CctvStudyScreen(onBack = { navController.popBackStackSafely() }) }
            composable<Screen.Settings> {
                SettingsScreen(onBack = { navController.popBackStackSafely() })
            }
        }
    }
}

/** Tamaño del repaso de errores y de la práctica por área. */
private const val REVIEW_SIZE = 20
private const val MODULE_PRACTICE_SIZE = 15
