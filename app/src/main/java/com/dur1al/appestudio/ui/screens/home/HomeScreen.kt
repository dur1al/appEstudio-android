/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.screens.home

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dur1al.appestudio.R
import com.dur1al.appestudio.domain.model.ContentStatus
import com.dur1al.appestudio.ui.components.BrandSignature
import com.dur1al.appestudio.ui.components.ContentMissingCard
import com.dur1al.appestudio.ui.viewmodel.HomeUiState
import com.dur1al.appestudio.ui.viewmodel.HomeViewModel

/** Prácticas rápidas de la portada. */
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
    onOpenStudy: () -> Unit = {},
    onOpenHistory: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val accentColor = MaterialTheme.colorScheme.primary
    val backgroundColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.background,
        animationSpec = tween(400),
        label = "BgColorAnim",
    )

    Scaffold(
        containerColor = backgroundColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { HomeTopBar(accentColor, onOpenSettings) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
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
                Spacer(Modifier.height(16.dp))
                HeroHeaderSection(
                    program = program,
                    bestStreak = state.bestStreak,
                    animationsEnabled = state.animationsEnabled,
                    accentColor = accentColor,
                )
            }

            Spacer(Modifier.height(20.dp))

            PracticeSection(state, accentColor, onStartQuiz, onStartExam)

            Spacer(Modifier.height(32.dp))
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Spacer(Modifier.height(32.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HomeActionCard(
                    title = stringResource(R.string.section_study),
                    subtitle = stringResource(R.string.home_study_subtitle),
                    icon = Icons.Default.AutoStories,
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = onOpenStudy,
                )
                HomeActionCard(
                    title = stringResource(R.string.section_history),
                    subtitle = stringResource(R.string.home_history_subtitle),
                    icon = Icons.Default.History,
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = onOpenHistory,
                )
            }

            Spacer(Modifier.height(40.dp))
            DisclaimerFooter()
            Spacer(Modifier.height(8.dp))
            BrandSignature()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(accentColor: Color, onOpenSettings: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(R.string.developer_tag, stringResource(R.string.brand_author)),
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    letterSpacing = 2.sp,
                )
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                )
            }
        },
        actions = {
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings_title), tint = accentColor)
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
        ),
    )
}

/**
 * Reto diario, examen y prácticas. Sin banco instalado se reemplaza por un aviso: abrir un
 * examen vacío solo llevaría a otra pantalla vacía.
 */
@Composable
private fun PracticeSection(
    state: HomeUiState,
    accentColor: Color,
    onStartQuiz: (Int) -> Unit,
    onStartExam: () -> Unit,
) {
    val status = state.contentStatus
    val program = state.program
    // null = todavía se instala o se consulta el contenido: no anunciar "sin preguntas" antes de saberlo
    if (status == null) {
        Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = accentColor)
        }
        return
    }
    if (status == ContentStatus.Missing || program == null) {
        ContentMissingCard()
        return
    }

    DailyChallengeCard(
        accentColor = accentColor,
        lastAttempt = state.lastAttempt,
        onStartDailyQuiz = { onStartQuiz(PracticeLength.SHORT.questionCount) },
    )

    Spacer(Modifier.height(32.dp))
    SectionTitle(title = stringResource(R.string.section_practice), accentColor = accentColor)

    if (status is ContentStatus.Partial) {
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.content_partial_hint, status.available, status.required),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    Spacer(Modifier.height(16.dp))

    // Con banco parcial el examen usa las preguntas que hay: mostrar el número real, no la meta
    val examQuestionCount = if (status is ContentStatus.Partial) status.available else program.exam.questionCount
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OfficialExamCard(
            program = program,
            questionCount = examQuestionCount,
            onStartExam = onStartExam,
            accentColor = accentColor,
        )
        PracticeLength.entries.forEach { mode ->
            QuizModeCard(mode, onStartQuiz, accentColor = accentColor)
        }
    }
}
