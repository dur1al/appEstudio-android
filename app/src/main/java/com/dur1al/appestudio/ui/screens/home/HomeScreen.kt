/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.screens.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dur1al.appestudio.R
import com.dur1al.appestudio.domain.model.ContentStatus
import com.dur1al.appestudio.ui.components.ContentMissingCard
import com.dur1al.appestudio.ui.viewmodel.HomeUiState
import com.dur1al.appestudio.ui.viewmodel.HomeViewModel

/** Prácticas rápidas disponibles en la portada. */
enum class PracticeLength(
    @StringRes val titleRes: Int,
    val questionCount: Int,
    @StringRes val durationRes: Int,
    val icon: ImageVector,
) {
    SHORT(R.string.mode_short, 15, R.string.mode_short_duration, Icons.Default.Bolt),
    MEDIUM(R.string.mode_medium, 50, R.string.mode_medium_duration, Icons.AutoMirrored.Filled.ListAlt),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onStartQuiz: (Int) -> Unit,
    onStartExam: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { HomeTopBar(onOpenSettings) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ProgramSelector(
                programs = state.programs,
                activeId = state.program?.id,
                onSelect = { id ->
                    if (state.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.selectProgram(id)
                },
            )

            state.program?.let { program ->
                ProgramHeader(program = program, bestStreak = state.bestStreak)
            }

            PracticeSection(state = state, onStartQuiz = onStartQuiz, onStartExam = onStartExam)

            Spacer(Modifier.height(8.dp))
            DisclaimerFooter()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(onOpenSettings: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        },
        actions = {
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings_title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
        ),
    )
}

@Composable
private fun PracticeSection(state: HomeUiState, onStartQuiz: (Int) -> Unit, onStartExam: () -> Unit) {
    val status = state.contentStatus
    val program = state.program
    // null mientras termina de instalarse o consultarse el paquete
    if (status == null) {
        Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    if (status == ContentStatus.Missing || program == null) {
        ContentMissingCard()
        return
    }

    if (status is ContentStatus.Partial) {
        Text(
            text = stringResource(R.string.content_partial_hint, status.available, status.required),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    val examQuestionCount = if (status is ContentStatus.Partial) status.available else program.exam.questionCount
    ExamHighlightCard(
        program = program,
        questionCount = examQuestionCount,
        lastAttempt = state.lastAttempt,
        onStartExam = onStartExam,
    )

    QuickPracticeCard(onStartQuiz = onStartQuiz)
}
