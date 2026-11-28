/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.screens.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.booleanResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dur1al.appestudio.R
import com.dur1al.appestudio.domain.model.QuizSource
import com.dur1al.appestudio.ui.components.AnswerButtons
import com.dur1al.appestudio.ui.components.ExitConfirmDialog
import com.dur1al.appestudio.ui.components.MessageState
import com.dur1al.appestudio.ui.components.ResultSummary
import com.dur1al.appestudio.ui.components.formatClock
import com.dur1al.appestudio.ui.theme.feedback
import com.dur1al.appestudio.ui.viewmodel.AnswerResult
import com.dur1al.appestudio.ui.viewmodel.QuizUiState
import com.dur1al.appestudio.ui.viewmodel.QuizViewModel
import com.dur1al.appestudio.util.UserPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(onFinish: () -> Unit, viewModel: QuizViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    var showExitDialog by rememberSaveable { mutableStateOf(false) }
    val inProgress = state is QuizUiState.Active

    BackHandler {
        if (inProgress) {
            showExitDialog = true
        } else {
            onFinish()
        }
    }

    if (showExitDialog) {
        ExitConfirmDialog(
            onConfirmExit = {
                showExitDialog = false
                onFinish()
            },
            onDismiss = { showExitDialog = false },
        )
    }

    val activeState = state as? QuizUiState.Active
    val title = quizTitle(
        source = when (val s = state) {
            is QuizUiState.Active -> s.source
            is QuizUiState.GameOver -> s.source
            is QuizUiState.Empty -> s.source
            else -> QuizSource.RANDOM
        },
        // El resultado conserva el programa con que empezó, aunque se cambie después
        programTitle = when (val s = state) {
            is QuizUiState.Active -> s.programTitle
            is QuizUiState.GameOver -> s.programTitle
            else -> ""
        },
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text(title, maxLines = 1)
                        if (activeState != null) {
                            QuizTimer(activeState.timeLeftMillis)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { if (inProgress) showExitDialog = true else onFinish() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (val s = state) {
                is QuizUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                is QuizUiState.Active -> QuizContent(
                    state = s,
                    preferences = preferences,
                    onAnswer = viewModel::submitAnswer,
                    onNext = viewModel::nextQuestion,
                )
                is QuizUiState.GameOver -> ResultSummary(
                    score = s.score,
                    total = s.totalQuestions,
                    passed = s.passed,
                    percentage = s.percentage,
                    results = s.results,
                    passedTitle = stringResource(if (s.source == QuizSource.REVIEW) R.string.review_done_title else R.string.quiz_passed),
                    failedTitle = stringResource(if (s.source == QuizSource.REVIEW) R.string.review_done_title else R.string.quiz_failed),
                    showPassInfo = s.source != QuizSource.REVIEW,
                    celebrationEnabled = preferences.celebrationEffectsEnabled,
                    askForReview = !preferences.hasReviewed && booleanResource(R.bool.brand_play_store_listed),
                    onReviewPromptHandled = viewModel::markReviewPromptHandled,
                    onBackToMenu = onFinish,
                    unansweredCount = s.totalQuestions - s.results.size,
                    onRetry = viewModel::startQuiz,
                    retryLabel = stringResource(
                        if (s.source == QuizSource.REVIEW) R.string.quiz_retry_review else R.string.quiz_retry,
                    ),
                    passRatio = s.passRatio,
                )
                is QuizUiState.Empty -> MessageState(
                    title = stringResource(
                        if (s.source == QuizSource.REVIEW) R.string.review_empty_title else R.string.quiz_empty_title,
                    ),
                    message = stringResource(
                        if (s.source == QuizSource.REVIEW) R.string.review_empty_msg else R.string.quiz_empty_msg,
                    ),
                    icon = Icons.Default.CheckCircle,
                    actionLabel = stringResource(R.string.quiz_back_menu),
                    onAction = onFinish,
                )
                is QuizUiState.Error -> MessageState(
                    title = stringResource(R.string.error_load_title),
                    message = stringResource(R.string.error_load_msg),
                    icon = Icons.Default.Cancel,
                    actionLabel = stringResource(R.string.action_retry),
                    onAction = viewModel::startQuiz,
                )
            }
        }
    }
}

@Composable
private fun quizTitle(source: QuizSource, programTitle: String): String = when (source) {
    QuizSource.REVIEW -> stringResource(R.string.quiz_title_review)
    QuizSource.MODULE -> stringResource(R.string.quiz_title_module)
    QuizSource.RANDOM -> programTitle.ifBlank { stringResource(R.string.quiz_title) }
}

@Composable
private fun QuizTimer(timeLeftMillis: Long) {
    val feedback = MaterialTheme.feedback
    val seconds = timeLeftMillis / 1000
    val color = when {
        seconds <= 30 -> feedback.dangerContent
        seconds <= 120 -> feedback.warningContent
        else -> feedback.successContent
    }
    val clock = formatClock(timeLeftMillis)
    val description = stringResource(R.string.a11y_time_left, clock)
    Text(
        clock,
        style = MaterialTheme.typography.titleMedium,
        color = color,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.semantics { contentDescription = description },
    )
}

@Composable
private fun QuizContent(
    state: QuizUiState.Active,
    preferences: UserPreferences,
    onAnswer: (Boolean) -> Unit,
    onNext: () -> Unit,
) {
    val progress = (state.questionIndex + 1).toFloat() / state.totalQuestions.coerceAtLeast(1)
    val animations = preferences.animationsEnabled

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(
                stringResource(R.string.exam_question_progress, state.questionIndex + 1, state.totalQuestions),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                pluralStringResource(R.plurals.quiz_score_so_far, state.score, state.score),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))

        AnimatedContent(
            targetState = state.currentQuestion,
            transitionSpec = {
                if (animations) {
                    fadeIn(tween(150)) togetherWith fadeOut(tween(150))
                } else {
                    EnterTransition.None togetherWith ExitTransition.None
                }
            },
            modifier = Modifier.fillMaxWidth().weight(1f),
            label = "questionAnim",
        ) { currentQ ->
            Card(
                modifier = Modifier.fillMaxSize(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        currentQ.text,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        AnimatedContent(
            targetState = state.lastResult,
            transitionSpec = {
                if (animations) {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                } else {
                    EnterTransition.None togetherWith ExitTransition.None
                }
            },
            label = "resultAnim",
        ) { lastResult ->
            if (lastResult != null) {
                AnswerFeedbackCard(lastResult, isLast = state.questionIndex + 1 == state.totalQuestions, onNext = onNext)
            } else {
                AnswerButtons(onAnswer = onAnswer, hapticsEnabled = preferences.hapticsEnabled)
            }
        }
    }
}

@Composable
private fun AnswerFeedbackCard(result: AnswerResult, isLast: Boolean, onNext: () -> Unit) {
    val feedback = MaterialTheme.feedback
    val container = if (result.isCorrect) feedback.success else feedback.danger
    val onContainer = if (result.isCorrect) feedback.onSuccess else feedback.onDanger
    Card(
        colors = CardDefaults.cardColors(containerColor = container, contentColor = onContainer),
        modifier = Modifier
            .fillMaxWidth()
            // TalkBack anuncia el resultado apenas aparece
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (result.isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(if (result.isCorrect) R.string.quiz_correct else R.string.quiz_incorrect),
                    fontWeight = FontWeight.Bold,
                )
            }
            if (!result.isCorrect) {
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(
                        R.string.quiz_correct_answer_was,
                        stringResource(if (result.question.isTrue) R.string.answer_true_short else R.string.answer_false_short),
                    ),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(result.question.explanation, style = MaterialTheme.typography.bodyMedium)
            if (result.question.reference.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(result.question.reference, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = onContainer, contentColor = container),
            ) {
                Text(stringResource(if (isLast) R.string.quiz_see_result else R.string.quiz_continue), fontWeight = FontWeight.Bold)
            }
        }
    }
}
