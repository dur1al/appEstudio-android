/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dur1al.appestudio.R
import com.dur1al.appestudio.ui.theme.feedback
import com.dur1al.appestudio.ui.viewmodel.AnswerResult

/**
 * Revisión de respuestas común a práctica, examen y supervivencia: pregunta, tu respuesta,
 * la correcta, la explicación y la base legal. Permite ver solo los errores.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnswerReviewSheet(results: List<AnswerResult>, onDismiss: () -> Unit, title: String = stringResource(R.string.review_title)) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val mistakes = remember(results) { results.count { !it.isCorrect } }
    var onlyMistakes by rememberSaveable { mutableStateOf(mistakes > 0) }
    val visible = remember(results, onlyMistakes) {
        results.withIndex().filter { !onlyMistakes || !it.value.isCorrect }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !onlyMistakes,
                    onClick = { onlyMistakes = false },
                    label = { Text(stringResource(R.string.review_filter_all, results.size)) },
                )
                FilterChip(
                    selected = onlyMistakes,
                    onClick = { onlyMistakes = true },
                    label = { Text(stringResource(R.string.review_filter_mistakes, mistakes)) },
                )
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (visible.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.review_no_mistakes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
            }
            itemsIndexed(visible, key = { _, item -> item.index }) { _, (index, result) ->
                ReviewCard(number = index + 1, result = result)
            }
        }
    }
}

@Composable
private fun ReviewCard(number: Int, result: AnswerResult) {
    val feedback = MaterialTheme.feedback
    val (statusIcon, statusColor, statusText) = when {
        !result.isAnswered -> Triple(Icons.Default.RemoveCircle, feedback.warningContent, stringResource(R.string.review_unanswered))
        result.isCorrect -> Triple(Icons.Default.CheckCircle, feedback.successContent, stringResource(R.string.quiz_correct))
        else -> Triple(Icons.Default.Cancel, feedback.dangerContent, stringResource(R.string.quiz_incorrect))
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.padding(16.dp).fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(R.string.review_item_header, number, statusText),
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(result.question.text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            val yours = when (result.userAnswer) {
                null -> stringResource(R.string.review_unanswered)
                true -> stringResource(R.string.answer_true_short)
                false -> stringResource(R.string.answer_false_short)
            }
            val correct = stringResource(if (result.question.isTrue) R.string.answer_true_short else R.string.answer_false_short)
            Text(
                stringResource(R.string.review_answers_line, yours, correct),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (result.question.explanation.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    result.question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (result.question.reference.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        result.question.reference,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
