/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.screens.study

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dur1al.appestudio.R
import com.dur1al.appestudio.domain.model.Attempt
import com.dur1al.appestudio.domain.model.ExamRules
import com.dur1al.appestudio.domain.model.Question
import com.dur1al.appestudio.ui.theme.feedback
import com.dur1al.appestudio.ui.viewmodel.Badge
import com.dur1al.appestudio.ui.viewmodel.BadgeType
import com.dur1al.appestudio.ui.viewmodel.HistoryUiState
import com.dur1al.appestudio.ui.viewmodel.ModuleProgress
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun PerformanceHeader(
    avgScore: Float,
    hasAttempts: Boolean,
    badges: List<Badge>,
    passRatio: Float,
) {
    val feedback = MaterialTheme.feedback
    val scoreColor = when {
        !hasAttempts -> MaterialTheme.colorScheme.onSurfaceVariant
        avgScore >= passRatio * 100 -> feedback.successContent
        else -> feedback.dangerContent
    }
    Card(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (hasAttempts) "${avgScore.toInt()}%" else "—",
                    style = MaterialTheme.typography.displaySmall,
                    color = scoreColor,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = stringResource(R.string.history_avg_score),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = when {
                            !hasAttempts -> stringResource(R.string.history_avg_none)
                            avgScore >= passRatio * 100 -> stringResource(R.string.history_avg_good)
                            else -> stringResource(R.string.history_avg_bad)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            if (badges.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.history_badges_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(badges, key = { it.type }) { badge -> BadgeChip(badge = badge) }
                }
            }
        }
    }
}

@Composable
internal fun BadgeChip(badge: Badge) {
    val (titleRes, descRes) = when (badge.type) {
        BadgeType.FIRST_STEP -> R.string.badge_first_step to R.string.badge_first_step_desc
        BadgeType.PASSED -> R.string.badge_passed to R.string.badge_passed_desc
        BadgeType.STREAK -> R.string.badge_streak to R.string.badge_streak_desc
        BadgeType.PERFECTIONIST -> R.string.badge_perfectionist to R.string.badge_perfectionist_desc
    }
    val title = stringResource(titleRes)
    val description = stringResource(descRes)
    val stateLabel = stringResource(if (badge.isUnlocked) R.string.badge_unlocked else R.string.badge_locked)
    val containerColor = if (badge.isUnlocked) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (badge.isUnlocked) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        modifier = Modifier.clearAndSetSemantics { contentDescription = "$title, $stateLabel. $description" },
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (badge.isUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
            )
        }
    }
}

@Composable
internal fun ModuleProgressList(state: HistoryUiState, onPracticeModule: (String) -> Unit) {
    if (state.moduleProgress.isEmpty()) {
        EmptyState(stringResource(R.string.history_no_attempts), Icons.Default.Insights)
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val weakest = state.weakestModule
        if (weakest != null) {
            item(key = "weakest") {
                WeakestModuleCard(weakest, onPractice = { onPracticeModule(weakest.module.code) })
            }
        }
        item(key = "hint") {
            Text(
                text = stringResource(R.string.history_areas_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(state.moduleProgress, key = { it.module.code }) { progress ->
            ModuleProgressRow(
                progress = progress,
                passRatio = state.program?.exam?.passRatio ?: ExamRules.DEFAULT_PASS_RATIO,
                onClick = { onPracticeModule(progress.module.code) },
            )
        }
    }
}

@Composable
internal fun WeakestModuleCard(progress: ModuleProgress, onPractice: () -> Unit) {
    val feedback = MaterialTheme.feedback
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.history_weakest_title),
                style = MaterialTheme.typography.labelLarge,
                color = feedback.warningContent,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.history_weakest_msg,
                    progress.module.title,
                    ((progress.accuracy ?: 0f) * 100).toInt(),
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onPractice,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.history_practice_area), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
internal fun ModuleProgressRow(progress: ModuleProgress, passRatio: Float, onClick: () -> Unit) {
    val feedback = MaterialTheme.feedback
    val accuracy = progress.accuracy
    val color = when {
        accuracy == null -> MaterialTheme.colorScheme.onSurfaceVariant
        accuracy >= 0.8f -> feedback.successContent
        accuracy >= passRatio -> MaterialTheme.colorScheme.primary
        else -> feedback.dangerContent
    }
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(progress.module.title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(
                    if (accuracy == null) stringResource(R.string.history_area_not_started) else "${(accuracy * 100).toInt()}%",
                    fontWeight = FontWeight.Bold,
                    color = color,
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { accuracy ?: 0f },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = color,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                drawStopIndicator = {},
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.history_area_coverage, progress.seenQuestions, progress.totalQuestions),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun AttemptsList(attempts: List<Attempt>, passRatio: Float) {
    if (attempts.isEmpty()) {
        EmptyState(stringResource(R.string.history_no_attempts), Icons.Default.History)
        return
    }
    val feedback = MaterialTheme.feedback
    val dateFormat = remember { SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.forLanguageTag("es-CL")) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(attempts, key = { it.id }) { attempt ->
            val percentage = ExamRules.percentage(attempt.score, attempt.totalQuestions)
            val passed = ExamRules.isPassing(attempt.score, attempt.totalQuestions, passRatio)
            val color = if (passed) feedback.successContent else feedback.dangerContent
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (passed) Icons.Default.CheckCircle else Icons.Default.Cancel, contentDescription = null, tint = color)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(attempt.label, fontWeight = FontWeight.SemiBold)
                        Text(
                            dateFormat.format(Date(attempt.date)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${attempt.score}/${attempt.totalQuestions}", fontWeight = FontWeight.Bold, color = color)
                        Text("$percentage%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun TopErrorsList(pendingCount: Int, questions: List<Question>, onStartReview: () -> Unit) {
    val feedback = MaterialTheme.feedback
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(key = "review_card") {
            if (pendingCount > 0) {
                ReviewMistakesCard(pendingCount = pendingCount, onStartReview = onStartReview)
            } else {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = feedback.success,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = feedback.onSuccess)
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.review_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.review_empty_msg),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        if (questions.isNotEmpty()) {
            item(key = "failed_header") {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.history_most_failed_header),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            items(questions, key = { it.id }) { question ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = feedback.dangerContent,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                pluralStringResource(R.plurals.history_failed_times, question.timesFailed, question.timesFailed),
                                style = MaterialTheme.typography.labelMedium,
                                color = feedback.dangerContent,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(question.text, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            stringResource(
                                R.string.quiz_correct_answer_was,
                                stringResource(if (question.isTrue) R.string.answer_true_short else R.string.answer_false_short),
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else if (pendingCount == 0) {
            item(key = "empty_failed") {
                EmptyState(stringResource(R.string.history_no_errors), Icons.Default.CheckCircle)
            }
        }
    }
}

@Composable
internal fun ReviewMistakesCard(pendingCount: Int, onStartReview: () -> Unit) {
    Card(
        onClick = onStartReview,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.feedback.warning,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Replay, contentDescription = null, tint = MaterialTheme.feedback.onWarning)
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_review_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = pluralStringResource(R.plurals.home_review_subtitle, pendingCount, pendingCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun EmptyState(text: String, icon: ImageVector) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(16.dp))
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}
