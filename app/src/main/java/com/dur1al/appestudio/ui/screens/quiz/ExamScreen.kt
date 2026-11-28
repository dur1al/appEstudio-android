/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.screens.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.booleanResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dur1al.appestudio.R
import com.dur1al.appestudio.ui.components.AnswerButtons
import com.dur1al.appestudio.ui.components.ExitConfirmDialog
import com.dur1al.appestudio.ui.components.MessageState
import com.dur1al.appestudio.ui.components.ResultSummary
import com.dur1al.appestudio.ui.components.formatClock
import com.dur1al.appestudio.ui.theme.feedback
import com.dur1al.appestudio.ui.viewmodel.ExamUiState
import com.dur1al.appestudio.ui.viewmodel.ExamViewModel

private const val LOW_TIME_WARNING_MILLIS = 5 * 60_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamScreen(onBack: () -> Unit, onPracticeModule: (String) -> Unit, viewModel: ExamViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    var showFinishConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var showExitConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var showQuestionGridSheet by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = !state.isFinished && !state.isLoading) {
        showExitConfirmDialog = true
    }

    // Aviso único cuando quedan 5 minutos, como el anuncio del examinador en una sala real
    var lowTimeWarned by rememberSaveable { mutableStateOf(false) }
    val lowTimeMessage = stringResource(R.string.exam_low_time_warning)
    LaunchedEffect(state.timeLeftMillis <= LOW_TIME_WARNING_MILLIS && state.timeLeftMillis > 0 && !state.isFinished) {
        if (!lowTimeWarned && !state.isLoading && state.timeLeftMillis in 1..LOW_TIME_WARNING_MILLIS) {
            lowTimeWarned = true
            snackbarHostState.showSnackbar(lowTimeMessage, withDismissAction = true)
        }
    }

    val result = state.result
    when {
        state.isLoading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return
        }
        state.loadFailed -> {
            MessageState(
                title = stringResource(R.string.error_load_title),
                message = stringResource(R.string.error_load_msg),
                icon = Icons.Default.Cancel,
                actionLabel = stringResource(R.string.action_retry),
                onAction = viewModel::startExam,
            )
            return
        }
        result != null -> {
            ResultSummary(
                score = result.score,
                total = result.total,
                passed = result.passed,
                percentage = result.percentage,
                results = result.results,
                passedTitle = stringResource(R.string.exam_passed),
                failedTitle = stringResource(R.string.exam_failed),
                celebrationEnabled = preferences.celebrationEffectsEnabled,
                askForReview = !preferences.hasReviewed && booleanResource(R.bool.brand_play_store_listed),
                onReviewPromptHandled = viewModel::markReviewPromptHandled,
                onBackToMenu = onBack,
                unansweredCount = result.unansweredCount,
                onRetry = viewModel::startExam,
                retryLabel = stringResource(R.string.exam_new_attempt),
                moduleScores = result.byModule,
                onPracticeModule = onPracticeModule,
                passRatio = result.passRatio,
                moduleTitles = state.program?.modules?.associate { it.code to it.title }.orEmpty(),
            )
            return
        }
    }

    val currentQuestion = state.currentQuestion
    if (currentQuestion == null) {
        MessageState(
            title = stringResource(R.string.quiz_empty_title),
            message = stringResource(R.string.exam_no_questions),
            icon = Icons.Default.Cancel,
            actionLabel = stringResource(R.string.quiz_back_menu),
            onAction = onBack,
        )
        return
    }

    if (showExitConfirmDialog) {
        ExitConfirmDialog(
            onConfirmExit = onBack,
            onDismiss = { showExitConfirmDialog = false },
            title = stringResource(R.string.exam_abandon_title),
            message = stringResource(R.string.exam_abandon_msg),
        )
    }

    if (showFinishConfirmDialog) {
        val unanswered = state.questions.size - state.userAnswers.size
        val firstPending = state.questions.indexOfFirst { it.id !in state.userAnswers }
        AlertDialog(
            onDismissRequest = { showFinishConfirmDialog = false },
            title = { Text(stringResource(R.string.exam_submit_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.exam_submit_msg, state.userAnswers.size, state.questions.size))
                    if (unanswered > 0) {
                        Text(
                            pluralStringResource(R.plurals.exam_submit_unanswered, unanswered, unanswered),
                            color = MaterialTheme.feedback.warningContent,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (state.flaggedQuestionIds.isNotEmpty()) {
                        Text(
                            pluralStringResource(
                                R.plurals.exam_submit_flagged,
                                state.flaggedQuestionIds.size,
                                state.flaggedQuestionIds.size,
                            ),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showFinishConfirmDialog = false
                    viewModel.finishExam()
                }) {
                    Text(stringResource(R.string.exam_submit_confirm), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFinishConfirmDialog = false
                    if (firstPending >= 0) viewModel.jumpToQuestion(firstPending)
                }) {
                    Text(stringResource(if (firstPending >= 0) R.string.exam_go_to_pending else R.string.exam_submit_continue))
                }
            },
        )
    }

    if (showQuestionGridSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuestionGridSheet = false },
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            QuestionGridSheetContent(
                state = state,
                onSelectQuestion = { index ->
                    viewModel.jumpToQuestion(index)
                    showQuestionGridSheet = false
                },
            )
        }
    }

    val isCurrentFlagged = currentQuestion.id in state.flaggedQuestionIds
    val progress = (state.currentIndex + 1).toFloat() / state.questions.size.coerceAtLeast(1)
    val examTitle = state.program?.title ?: stringResource(R.string.study_exam_title)
    val accent = MaterialTheme.colorScheme.primary

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(examTitle, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        ExamTimer(state.timeLeftMillis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { showExitConfirmDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = accent)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFlagQuestion(currentQuestion.id) }) {
                        Icon(
                            imageVector = if (isCurrentFlagged) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = stringResource(if (isCurrentFlagged) R.string.exam_unflag else R.string.exam_flag),
                            tint = if (isCurrentFlagged) MaterialTheme.feedback.warningContent else accent,
                        )
                    }
                    IconButton(onClick = { showQuestionGridSheet = true }) {
                        Icon(Icons.Default.GridView, contentDescription = stringResource(R.string.exam_open_map), tint = accent)
                    }
                    TextButton(onClick = { showFinishConfirmDialog = true }) {
                        Text(stringResource(R.string.exam_finish_button), fontWeight = FontWeight.Bold, color = accent)
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.exam_question_progress, state.currentIndex + 1, state.questions.size),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCurrentFlagged) {
                        Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.feedback.warning) {
                            Row(Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Bookmark,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = MaterialTheme.feedback.onWarning,
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    stringResource(R.string.exam_flagged_badge),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.feedback.onWarning,
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        pluralStringResource(R.plurals.exam_answered_count, state.userAnswers.size, state.userAnswers.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    Modifier.padding(24.dp).fillMaxSize().verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        currentQuestion.text,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            AnswerButtons(
                onAnswer = { answer -> viewModel.answerQuestion(currentQuestion.id, answer) },
                selectedAnswer = state.userAnswers[currentQuestion.id],
                neutralUntilSelected = true,
                hapticsEnabled = preferences.hapticsEnabled,
            )

            Spacer(Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
                OutlinedButton(
                    onClick = viewModel::prevQuestion,
                    enabled = state.currentIndex > 0,
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                    shape = RoundedCornerShape(16.dp),
                ) { Text(stringResource(R.string.exam_prev_button)) }

                val isLast = state.currentIndex == state.questions.size - 1
                Button(
                    onClick = { if (isLast) showFinishConfirmDialog = true else viewModel.nextQuestion() },
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                    shape = RoundedCornerShape(16.dp),
                ) { Text(stringResource(if (isLast) R.string.exam_review_and_submit else R.string.exam_next_button)) }
            }
        }
    }
}

@Composable
private fun ExamTimer(timeLeftMillis: Long) {
    val minutes = timeLeftMillis / 60_000
    val color = when {
        minutes < 2 -> MaterialTheme.feedback.dangerContent
        minutes < 10 -> MaterialTheme.feedback.warningContent
        else -> MaterialTheme.colorScheme.onSurface
    }
    val clock = formatClock(timeLeftMillis)
    val description = stringResource(R.string.a11y_time_left, clock)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription =
                description
        },
    ) {
        Icon(Icons.Default.Timer, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(clock, fontWeight = FontWeight.Bold, color = color, fontSize = 16.sp)
    }
}

@Composable
private fun QuestionGridSheetContent(state: ExamUiState, onSelectQuestion: (Int) -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    val feedback = MaterialTheme.feedback
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Text(stringResource(R.string.exam_map_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendItem(accent, stringResource(R.string.exam_legend_answered))
            LegendItem(feedback.warning, stringResource(R.string.exam_legend_flagged))
            LegendItem(MaterialTheme.colorScheme.surfaceVariant, stringResource(R.string.exam_legend_pending))
        }
        Spacer(Modifier.height(16.dp))

        val answeredLabel = stringResource(R.string.exam_legend_answered)
        val flaggedLabel = stringResource(R.string.exam_legend_flagged)
        val pendingLabel = stringResource(R.string.exam_legend_pending)
        val currentLabel = stringResource(R.string.exam_state_current)

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
        ) {
            itemsIndexed(state.questions, key = { _, q -> q.id }) { index, question ->
                val isAnswered = question.id in state.userAnswers
                val isFlagged = question.id in state.flaggedQuestionIds
                val isCurrent = state.currentIndex == index
                val (container, content) = when {
                    isFlagged -> feedback.warning to feedback.onWarning
                    isAnswered -> accent to MaterialTheme.colorScheme.onPrimary
                    else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
                }
                val stateText = buildList {
                    add(if (isAnswered) answeredLabel else pendingLabel)
                    if (isFlagged) add(flaggedLabel)
                    if (isCurrent) add(currentLabel)
                }.joinToString(", ")

                Surface(
                    onClick = { onSelectQuestion(index) },
                    shape = RoundedCornerShape(10.dp),
                    color = container,
                    border = if (isCurrent) BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface) else null,
                    modifier = Modifier
                        .aspectRatio(1f)
                        .semantics { stateDescription = stateText },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("${index + 1}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = content)
                        if (isFlagged) {
                            Icon(
                                Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = content,
                                modifier = Modifier.align(Alignment.TopEnd).padding(2.dp).size(10.dp),
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(modifier = Modifier.size(12.dp), shape = RoundedCornerShape(3.dp), color = color) {}
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
