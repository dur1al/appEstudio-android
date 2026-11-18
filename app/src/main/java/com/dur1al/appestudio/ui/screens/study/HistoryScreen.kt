/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.screens.study

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dur1al.appestudio.R
import com.dur1al.appestudio.domain.model.ExamRules
import com.dur1al.appestudio.ui.viewmodel.HistoryViewModel

private enum class HistoryTab(val labelRes: Int) {
    AREAS(R.string.history_tab_areas),
    ATTEMPTS(R.string.history_tab_attempts),
    ERRORS(R.string.history_tab_errors),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(onPracticeModule: (String) -> Unit, onStartReview: () -> Unit, viewModel: HistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(HistoryTab.AREAS) }
    val accent = MaterialTheme.colorScheme.primary
    val animatedBgColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.background,
        animationSpec = tween(400),
        label = "HistoryBgAnim",
    )

    val passRatio = state.program?.exam?.passRatio ?: ExamRules.DEFAULT_PASS_RATIO

    Scaffold(
        containerColor = animatedBgColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            stringResource(R.string.history_title),
                            fontWeight = FontWeight.Black,
                        )
                        state.program?.let {
                            Text(it.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            PerformanceHeader(
                avgScore = state.averageScore,
                hasAttempts = state.recentAttempts.isNotEmpty(),
                badges = state.badges,
                accentColor = accent,
                passRatio = passRatio,
            )

            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = Color.Transparent,
                contentColor = accent,
                divider = {},
            ) {
                HistoryTab.entries.forEach { tab ->
                    val tabText = if (tab == HistoryTab.ERRORS && state.pendingReviewCount > 0) {
                        "${stringResource(tab.labelRes)} (${state.pendingReviewCount})"
                    } else {
                        stringResource(tab.labelRes)
                    }
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = {
                            Text(
                                tabText,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == tab) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                    )
                }
            }

            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                when (selectedTab) {
                    HistoryTab.AREAS -> ModuleProgressList(state, onPracticeModule)
                    HistoryTab.ATTEMPTS -> AttemptsList(state.recentAttempts, passRatio)
                    HistoryTab.ERRORS -> TopErrorsList(state.pendingReviewCount, state.mostFailedQuestions, accent, onStartReview)
                }
            }
        }
    }
}
