/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dur1al.appestudio.R
import com.dur1al.appestudio.ui.theme.feedback

/**
 * Botones Verdadero / Falso compartidos por práctica y examen.
 *
 * @param selectedAnswer respuesta marcada (examen) o null.
 * @param neutralUntilSelected si es true (examen) los botones se ven neutros hasta elegir,
 *   para no sugerir la respuesta; si es false (práctica) siempre muestran verde/rojo.
 */
@Composable
fun AnswerButtons(
    onAnswer: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    selectedAnswer: Boolean? = null,
    neutralUntilSelected: Boolean = false,
    hapticsEnabled: Boolean = true,
) {
    val haptic = LocalHapticFeedback.current
    val answer: (Boolean) -> Unit = { value ->
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onAnswer(value)
    }
    Row(modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
        AnswerButton(
            text = stringResource(R.string.quiz_true),
            icon = Icons.Default.Check,
            isSelected = selectedAnswer == true,
            activeColor = MaterialTheme.feedback.success,
            onActiveColor = MaterialTheme.feedback.onSuccess,
            neutral = neutralUntilSelected && selectedAnswer != true,
            onClick = { answer(true) },
            modifier = Modifier.weight(1f),
        )
        AnswerButton(
            text = stringResource(R.string.quiz_false),
            icon = Icons.Default.Close,
            isSelected = selectedAnswer == false,
            activeColor = MaterialTheme.feedback.danger,
            onActiveColor = MaterialTheme.feedback.onDanger,
            neutral = neutralUntilSelected && selectedAnswer != false,
            onClick = { answer(false) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AnswerButton(
    text: String,
    icon: ImageVector,
    isSelected: Boolean,
    activeColor: Color,
    onActiveColor: Color,
    neutral: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 56.dp)
            .semantics {
                role = Role.RadioButton
                selected = isSelected
            },
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (neutral) MaterialTheme.colorScheme.surfaceVariant else activeColor,
            contentColor = if (neutral) MaterialTheme.colorScheme.onSurfaceVariant else onActiveColor,
        ),
    ) {
        // El icono acompaña al color: la opción se distingue también sin percibir color
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp).align(Alignment.CenterVertically))
        Spacer(Modifier.width(6.dp))
        Text(text, fontWeight = FontWeight.Bold)
    }
}
