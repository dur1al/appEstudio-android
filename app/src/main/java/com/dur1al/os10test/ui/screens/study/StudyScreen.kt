package com.dur1al.os10test.ui.screens.study

import androidx.core.net.toUri
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dur1al.os10test.R
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.model.ExamRules
import com.dur1al.os10test.ui.theme.AccentTeal
import com.dur1al.os10test.ui.theme.CctvCyanPrimary
import com.dur1al.os10test.ui.theme.CctvCyanSecondary
import com.dur1al.os10test.ui.theme.DarkTeal
import com.dur1al.os10test.ui.theme.SoftPurplePrimary
import com.dur1al.os10test.ui.theme.SoftPurpleSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    appMode: AppMode,
    onNavigateToGlossary: () -> Unit,
    onNavigateToFlashcards: () -> Unit,
    onNavigateToSurvival: () -> Unit,
    onNavigateToSPD: () -> Unit,
    onNavigateToCctv: () -> Unit = {},
    onNavigateToExam: () -> Unit = {},
    // Estudio es una pestaña principal: solo muestra flecha "atrás" si se pasa onBack
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val activeAccentColor = MaterialTheme.colorScheme.primary
    val animatedBgColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.background,
        animationSpec = tween(400),
        label = "StudyBgAnim"
    )

    Scaffold(
        containerColor = animatedBgColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            stringResource(if (appMode == AppMode.CCTV) R.string.study_header_cctv else R.string.study_header_os10),
                            style = MaterialTheme.typography.labelLarge,
                            color = activeAccentColor,
                            letterSpacing = 2.sp
                        )
                        Text(
                            stringResource(if (appMode == AppMode.CCTV) R.string.study_subheader_cctv else R.string.study_subheader_os10),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                    }
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = activeAccentColor)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header con bienvenida
            WelcomeHeader(appMode = appMode, accentColor = activeAccentColor)

            Spacer(modifier = Modifier.height(32.dp))

            SectionHeader(
                text = stringResource(if (appMode == AppMode.CCTV) R.string.study_section_training_cctv else R.string.study_section_training_os10),
                accentColor = activeAccentColor
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            if (appMode == AppMode.CCTV) {
                ModernStudyCard(
                    title = stringResource(R.string.cctv_card_title),
                    description = stringResource(R.string.cctv_card_subtitle),
                    icon = Icons.Default.Videocam,
                    gradient = Brush.horizontalGradient(listOf(DarkTeal, AccentTeal)),
                    onClick = onNavigateToCctv
                )

                Spacer(modifier = Modifier.height(16.dp))

                ModernStudyCard(
                    title = stringResource(R.string.cctv_exam_official_title),
                    description = stringResource(R.string.exam_card_subtitle, ExamRules.examQuestionCount(AppMode.CCTV), ExamRules.examDurationMinutes(AppMode.CCTV)),
                    icon = Icons.AutoMirrored.Filled.ListAlt,
                    gradient = Brush.horizontalGradient(listOf(CctvCyanPrimary, CctvCyanSecondary)),
                    onClick = onNavigateToExam
                )

                Spacer(modifier = Modifier.height(16.dp))

                ModernStudyCard(
                    title = stringResource(R.string.study_survival_cctv_title),
                    description = stringResource(R.string.study_survival_cctv_desc),
                    icon = Icons.Default.FlashOn,
                    gradient = Brush.horizontalGradient(listOf(AccentTeal, DarkTeal)),
                    onClick = onNavigateToSurvival
                )

                Spacer(modifier = Modifier.height(16.dp))

                ModernStudyCard(
                    title = stringResource(R.string.study_flashcards_cctv_title),
                    description = stringResource(R.string.study_flashcards_cctv_desc),
                    icon = Icons.Default.Style,
                    gradient = Brush.horizontalGradient(listOf(CctvCyanSecondary, CctvCyanPrimary)),
                    onClick = onNavigateToFlashcards
                )
            } else {
                ModernStudyCard(
                    title = stringResource(R.string.exam_official_title),
                    description = stringResource(R.string.exam_card_subtitle_areas, ExamRules.examQuestionCount(AppMode.OS10), ExamRules.examDurationMinutes(AppMode.OS10)),
                    icon = Icons.AutoMirrored.Filled.ListAlt,
                    gradient = Brush.horizontalGradient(listOf(SoftPurplePrimary, SoftPurpleSecondary)),
                    onClick = onNavigateToExam
                )

                Spacer(modifier = Modifier.height(16.dp))

                ModernStudyCard(
                    title = stringResource(R.string.cctv_card_title),
                    description = stringResource(R.string.cctv_card_subtitle),
                    icon = Icons.Default.Videocam,
                    gradient = Brush.horizontalGradient(listOf(DarkTeal, AccentTeal)),
                    onClick = onNavigateToCctv
                )

                Spacer(modifier = Modifier.height(16.dp))

                ModernStudyCard(
                    title = stringResource(R.string.study_survival_os10_title),
                    description = stringResource(R.string.study_survival_os10_desc),
                    icon = Icons.Default.FlashOn,
                    gradient = Brush.horizontalGradient(listOf(SoftPurpleSecondary, SoftPurplePrimary)),
                    onClick = onNavigateToSurvival
                )

                Spacer(modifier = Modifier.height(16.dp))

                ModernStudyCard(
                    title = stringResource(R.string.study_flashcards_os10_title),
                    description = stringResource(R.string.study_flashcards_os10_desc),
                    icon = Icons.Default.Style,
                    gradient = Brush.horizontalGradient(listOf(AccentTeal, DarkTeal)),
                    onClick = onNavigateToFlashcards
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            SectionHeader(stringResource(R.string.study_section_resources), accentColor = activeAccentColor)
            
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SmallActionCard(
                    title = stringResource(if (appMode == AppMode.CCTV) R.string.glossary_title_cctv else R.string.study_glossary_os10),
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    accentColor = activeAccentColor,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = onNavigateToGlossary
                )
                SmallActionCard(
                    title = stringResource(R.string.study_spd_portal),
                    icon = Icons.Default.Language,
                    accentColor = activeAccentColor,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = onNavigateToSPD
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedCard(
                onClick = {
                    runCatching {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = ("mailto:" + context.getString(R.string.feedback_email)).toUri()
                            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.feedback_subject))
                        }
                        context.startActivity(intent)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Email, null, tint = activeAccentColor)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.study_report_issue), style = MaterialTheme.typography.bodyMedium)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun WelcomeHeader(appMode: AppMode, accentColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f))
    ) {
        Row(Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(56.dp).background(accentColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (appMode == AppMode.CCTV) Icons.Default.Videocam else Icons.Default.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Text(
                    stringResource(if (appMode == AppMode.CCTV) R.string.study_welcome_cctv else R.string.study_welcome_os10),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    stringResource(if (appMode == AppMode.CCTV) R.string.study_welcome_cctv_sub else R.string.study_welcome_os10_sub),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
            letterSpacing = 1.5.sp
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
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 100.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().background(gradient)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(120.dp)
                    .offset(x = 20.dp, y = 20.dp)
                    .graphicsLayer {
                        alpha = 0.15f
                        rotationZ = -15f
                    }
            )
            
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
                
                Spacer(Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        title, 
                        color = Color.White, 
                        fontWeight = FontWeight.ExtraBold, 
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        description, 
                        color = Color.White.copy(alpha = 0.85f), 
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun SmallActionCard(title: String, icon: ImageVector, accentColor: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.heightIn(min = 96.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f))
    ) {
        Column(
            Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, null, tint = accentColor, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(8.dp))
            Text(
                title, 
                fontWeight = FontWeight.Bold, 
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
