/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dur1al.appestudio.R
import com.dur1al.appestudio.domain.model.ExamRules
import com.dur1al.appestudio.domain.model.ModuleScore
import com.dur1al.appestudio.ui.theme.feedback
import com.dur1al.appestudio.ui.viewmodel.AnswerResult
import kotlinx.coroutines.delay

/**
 * Pantalla de resultado común a práctica y examen: nota, aciertos, distancia a la nota de
 * aprobación, revisión con explicaciones, confeti y (una sola vez) la invitación a valorar.
 */
@Composable
fun ResultSummary(
    score: Int,
    total: Int,
    passed: Boolean,
    percentage: Int,
    results: List<AnswerResult>,
    passedTitle: String,
    failedTitle: String,
    celebrationEnabled: Boolean,
    askForReview: Boolean,
    onReviewPromptHandled: () -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier,
    unansweredCount: Int = 0,
    onRetry: (() -> Unit)? = null,
    retryLabel: String = stringResource(R.string.quiz_retry),
    moduleScores: List<ModuleScore> = emptyList(),
    /** false en el repaso de errores: no hay aprobado/reprobado, solo entrenamiento. */
    showPassInfo: Boolean = true,
    onPracticeModule: ((String) -> Unit)? = null,
    /** Proporción que exige el programa; define la meta mostrada y el color de cada área. */
    passRatio: Float = ExamRules.DEFAULT_PASS_RATIO,
    /** Código de área → nombre, tal como lo declara el programa. */
    moduleTitles: Map<String, String> = emptyMap(),
) {
    var showReview by rememberSaveable { mutableStateOf(false) }
    var showReviewPrompt by rememberSaveable { mutableStateOf(false) }
    val feedback = MaterialTheme.feedback
    val accent = when {
        !showPassInfo -> MaterialTheme.colorScheme.primary
        passed -> feedback.successContent
        else -> feedback.dangerContent
    }
    val percentDescription = stringResource(R.string.a11y_percent, percentage)
    val neededToPass = remember(total, passRatio) { kotlin.math.ceil(total * passRatio).toInt() }
    val passPercent = (passRatio * 100).toInt()

    LaunchedEffect(passed, askForReview) {
        if (passed && showPassInfo && askForReview) {
            delay(1200)
            showReviewPrompt = true
        }
    }

    if (showReviewPrompt) {
        ReviewPromptDialog(
            onDismiss = {
                showReviewPrompt = false
                onReviewPromptHandled()
            },
            onConfirmReview = {
                showReviewPrompt = false
                onReviewPromptHandled()
            },
        )
    }

    Box(modifier.fillMaxSize()) {
        if (passed && showPassInfo && celebrationEnabled) {
            ConfettiEffect(modifier = Modifier.fillMaxSize())
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                if (passed || !showPassInfo) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                modifier = Modifier.size(88.dp),
                tint = accent,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                if (passed) passedTitle else failedTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.displayMedium,
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.semantics {
                    contentDescription = percentDescription
                },
            )
            Text(
                text = stringResource(R.string.result_hits, score, total),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (showPassInfo) {
                Spacer(Modifier.height(16.dp))

                // Barra con la marca del 60 %: muestra cuánto faltó (o sobró) para aprobar
                LinearProgressIndicator(
                    progress = { if (total > 0) score.toFloat() / total else 0f },
                    modifier = Modifier.fillMaxWidth().height(10.dp),
                    color = accent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    drawStopIndicator = {},
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (passed) {
                        val margin = (score - neededToPass).coerceAtLeast(0)
                        if (margin == 0) {
                            stringResource(R.string.result_pass_exact, passPercent)
                        } else {
                            pluralStringResource(R.plurals.result_pass_margin, margin, margin, passPercent)
                        }
                    } else {
                        pluralStringResource(
                            R.plurals.result_fail_margin,
                            neededToPass - score,
                            neededToPass - score,
                            neededToPass,
                            passPercent,
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            if (unansweredCount > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    pluralStringResource(R.plurals.result_unanswered, unansweredCount, unansweredCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = feedback.warningContent,
                    textAlign = TextAlign.Center,
                )
            }

            if (moduleScores.size > 1) {
                Spacer(Modifier.height(24.dp))
                ModuleBreakdownCard(moduleScores, passRatio, moduleTitles, onPracticeModule)
            }

            Spacer(Modifier.height(28.dp))

            if (results.isNotEmpty()) {
                Button(
                    onClick = { showReview = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.quiz_review), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            }
            if (onRetry != null) {
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(retryLabel, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            }
            Row {
                TextButton(onClick = onBackToMenu, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.quiz_back_menu), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showReview) {
        AnswerReviewSheet(results = results, onDismiss = { showReview = false })
    }
}

/** Resultado por área, de peor a mejor, con acceso directo a practicar las áreas reprobadas. */
@Composable
private fun ModuleBreakdownCard(
    scores: List<ModuleScore>,
    passRatio: Float,
    moduleTitles: Map<String, String>,
    onPracticeModule: ((String) -> Unit)?,
) {
    val feedback = MaterialTheme.feedback
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                stringResource(R.string.result_by_area_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            scores.forEach { score ->
                val passing = score.isPassing(passRatio)
                val color = if (passing) feedback.successContent else feedback.dangerContent
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Icono además del color para distinguir aprobada / reprobada
                    Icon(
                        if (passing) Icons.Default.CheckCircle else Icons.Default.Cancel,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            moduleTitles[score.module] ?: score.module,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            stringResource(R.string.result_area_line, score.correct, score.total, (score.ratio * 100).toInt()),
                            style = MaterialTheme.typography.labelMedium,
                            color = color,
                        )
                    }
                    if (!passing && onPracticeModule != null) {
                        TextButton(onClick = { onPracticeModule(score.module) }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(stringResource(R.string.result_practice_area), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
