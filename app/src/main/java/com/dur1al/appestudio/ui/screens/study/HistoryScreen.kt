/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.screens.study

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    val passRatio = state.program?.exam?.passRatio ?: ExamRules.DEFAULT_PASS_RATIO

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.history_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        state.program?.let {
                            Text(
                                text = it.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            PerformanceHeader(
                avgScore = state.averageScore,
                hasAttempts = state.recentAttempts.isNotEmpty(),
                badges = state.badges,
                passRatio = passRatio,
            )

            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary,
                divider = { HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant) },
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
                                text = tabText,
                                fontWeight = if (selectedTab == tab) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selectedTab == tab) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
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
                    HistoryTab.ERRORS -> TopErrorsList(
                        pendingCount = state.pendingReviewCount,
                        questions = state.mostFailedQuestions,
                        onStartReview = onStartReview,
                    )
                }
            }
        }
    }
}
