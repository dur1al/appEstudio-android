/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.screens.study

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dur1al.appestudio.R
import com.dur1al.appestudio.ui.components.ContentMissingState
import com.dur1al.appestudio.ui.theme.BrandGreen
import com.dur1al.appestudio.ui.theme.BrandInk
import com.dur1al.appestudio.ui.viewmodel.ModuleEntry
import com.dur1al.appestudio.ui.viewmodel.StudyViewModel

// Degradados fijos (no dependen del tema): el texto blanco mantiene contraste AA en claro y oscuro
private val ExamGradient = Brush.horizontalGradient(listOf(BrandGreen, Color(0xFF00522C)))
private val SurvivalGradient = Brush.horizontalGradient(listOf(BrandInk, Color(0xFF1F4D33)))
private val FlashcardsGradient = Brush.horizontalGradient(listOf(Color(0xFF00596A), Color(0xFF00434F)))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    onNavigateToGlossary: () -> Unit,
    onNavigateToFlashcards: () -> Unit,
    onNavigateToSurvival: () -> Unit,
    onNavigateToLinks: () -> Unit,
    onNavigateToLessons: () -> Unit,
    onNavigateToExam: () -> Unit,
    onPracticeModule: (moduleCode: String) -> Unit,
    viewModel: StudyViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    val program = state.program

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            stringResource(R.string.study_header),
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            letterSpacing = 2.sp,
                        )
                        if (program != null) {
                            Text(
                                program.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { paddingValues ->
        if (!state.isLoading && program == null) {
            ContentMissingState(Modifier.padding(paddingValues))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            SectionHeader(stringResource(R.string.study_section_modes), accentColor = accent)
            Spacer(Modifier.height(16.dp))

            if (program != null) {
                ModernStudyCard(
                    title = stringResource(R.string.study_exam_title),
                    description = stringResource(
                        R.string.exam_card_subtitle,
                        program.exam.questionCount,
                        program.exam.durationMinutes,
                        program.exam.passPercent,
                    ),
                    icon = Icons.AutoMirrored.Filled.ListAlt,
                    gradient = ExamGradient,
                    onClick = onNavigateToExam,
                )
                Spacer(Modifier.height(16.dp))
            }
            ModernStudyCard(
                title = stringResource(R.string.study_survival_title),
                description = stringResource(R.string.study_survival_desc),
                icon = Icons.Default.FlashOn,
                gradient = SurvivalGradient,
                onClick = onNavigateToSurvival,
            )
            Spacer(Modifier.height(16.dp))
            ModernStudyCard(
                title = stringResource(R.string.study_flashcards_title),
                description = stringResource(R.string.study_flashcards_desc),
                icon = Icons.Default.Style,
                gradient = FlashcardsGradient,
                onClick = onNavigateToFlashcards,
            )

            if (state.modules.isNotEmpty()) {
                Spacer(Modifier.height(36.dp))
                SectionHeader(stringResource(R.string.study_section_areas), accentColor = accent)
                Spacer(Modifier.height(8.dp))
                state.modules.forEach { entry ->
                    ModuleRow(entry = entry, onClick = { onPracticeModule(entry.module.code) })
                }
            }

            Spacer(Modifier.height(36.dp))
            SectionHeader(stringResource(R.string.study_section_materials), accentColor = accent)
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SmallActionCard(
                    title = stringResource(R.string.glossary_title),
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    accentColor = accent,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = onNavigateToGlossary,
                )
                if (state.hasLessons) {
                    SmallActionCard(
                        title = stringResource(R.string.lessons_title),
                        icon = Icons.Default.AutoStories,
                        accentColor = accent,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = onNavigateToLessons,
                    )
                }
                if (state.hasLinks) {
                    SmallActionCard(
                        title = stringResource(R.string.links_title),
                        icon = Icons.Default.Link,
                        accentColor = accent,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = onNavigateToLinks,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedCard(
                onClick = {
                    runCatching {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = ("mailto:" + context.getString(R.string.brand_support_email)).toUri()
                            putExtra(
                                Intent.EXTRA_SUBJECT,
                                context.getString(R.string.feedback_subject, context.getString(R.string.app_name)),
                            )
                        }
                        context.startActivity(intent)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Email, null, tint = accent)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.study_report_issue), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

/** Un área del programa: toda la fila abre una práctica de esa área. */
@Composable
private fun ModuleRow(entry: ModuleEntry, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        enabled = entry.questionCount > 0,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 56.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(entry.module.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    pluralStringResource(R.plurals.exam_question_count, entry.questionCount, entry.questionCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = stringResource(R.string.study_practice_area, entry.module.title),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun SectionHeader(text: String, accentColor: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = accentColor,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.5.sp,
        )
        Spacer(Modifier.width(8.dp))
        HorizontalDivider(Modifier.weight(1f), thickness = 0.5.dp, color = accentColor.copy(alpha = 0.3f))
    }
}

@Composable
fun ModernStudyCard(
    title: String,
    description: String,
    icon: ImageVector,
    gradient: Brush,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().background(gradient)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(120.dp)
                    .offset(x = 20.dp, y = 20.dp)
                    .graphicsLayer {
                        alpha = 0.12f
                        rotationZ = -15f
                    },
            )
            Row(Modifier.padding(20.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(50.dp), shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.18f)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(2.dp))
                    Text(description, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun SmallActionCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = modifier.heightIn(min = 96.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f)),
    ) {
        Column(
            Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(icon, null, tint = accentColor, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(8.dp))
            Text(
                title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
