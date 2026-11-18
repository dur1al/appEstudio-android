/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.screens.study

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dur1al.appestudio.R
import com.dur1al.appestudio.ui.theme.feedback
import com.dur1al.appestudio.ui.viewmodel.SurvivalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurvivalScreen(onBack: () -> Unit, viewModel: SurvivalViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeAccentColor = MaterialTheme.colorScheme.primary

    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = activeAccentColor) }
        return
    }

    if (state.isGameOver) {
        GameOverScreen(
            state = state,
            onBack = onBack,
            onRetry = { viewModel.startSurvival() },
        )
        return
    }

    val currentQuestion = state.currentQuestion ?: return

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.study_survival_title),
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = activeAccentColor,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.padding(24.dp).fillMaxSize()) {
                // HUD
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatChip(
                        label = stringResource(R.string.survival_streak),
                        value = "${state.streak}",
                        icon = Icons.Default.FlashOn,
                        color = MaterialTheme.feedback.warningContent,
                    )

                    // Vidas con animación; TalkBack las lee como un número
                    val livesDescription = pluralStringResource(R.plurals.a11y_lives, state.lives, state.lives)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            contentDescription =
                                livesDescription
                        },
                    ) {
                        repeat(3) { index ->
                            AnimatedHeart(
                                isVisible = index < state.lives,
                                modifier = Modifier.padding(horizontal = 2.dp),
                            )
                        }
                    }

                    StatChip(
                        label = stringResource(R.string.survival_time),
                        value = "${state.remainingTime}s",
                        icon = Icons.Default.Timer,
                        color = if (state.remainingTime <= 5) MaterialTheme.feedback.dangerContent else MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(Modifier.height(32.dp))

                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                ) {
                    Box(Modifier.padding(32.dp).fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = currentQuestion.text,
                            style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 32.sp),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                Spacer(Modifier.height(32.dp))

                val lastRes = state.lastResult
                AnimatedContent(
                    targetState = lastRes,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "feedback",
                ) { result ->
                    if (result != null) {
                        FeedbackCard(
                            result = result,
                            onContinue = { viewModel.nextQuestion() },
                        )
                    } else {
                        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
                            SurvivalButton(
                                text = stringResource(R.string.quiz_true),
                                color = MaterialTheme.feedback.success,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.submitAnswer(true) },
                            )
                            SurvivalButton(
                                text = stringResource(R.string.quiz_false),
                                color = MaterialTheme.feedback.danger,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.submitAnswer(false) },
                            )
                        }
                    }
                }
            }

            // Overlay de Ticket/Check cuando es correcto
            ResultOverlay(lastResult = state.lastResult)
        }
    }
}
