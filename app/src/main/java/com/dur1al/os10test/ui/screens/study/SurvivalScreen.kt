package com.dur1al.os10test.ui.screens.study

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dur1al.os10test.domain.model.AppMode
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dur1al.os10test.R
import com.dur1al.os10test.ui.components.AnswerReviewSheet
import com.dur1al.os10test.ui.theme.feedback
import com.dur1al.os10test.ui.viewmodel.AnswerResult
import com.dur1al.os10test.ui.viewmodel.SurvivalViewModel
import com.dur1al.os10test.ui.viewmodel.SurvivalUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurvivalScreen(
    onBack: () -> Unit,
    viewModel: SurvivalViewModel = hiltViewModel()
) {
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
            onRetry = { viewModel.startSurvival() }
        )
        return
    }

    val currentQuestion = state.currentQuestion ?: return

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.appMode == AppMode.CCTV) R.string.study_survival_cctv_title else R.string.survival_title_os10), fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = activeAccentColor) } }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.padding(24.dp).fillMaxSize()) {
                // HUD
                Row(
                    Modifier.fillMaxWidth(), 
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatChip(label = stringResource(R.string.survival_streak), value = "${state.streak}", icon = Icons.Default.FlashOn, color = MaterialTheme.feedback.warningContent)
                    
                    // Vidas con animación; TalkBack las lee como un número
                    val livesDescription = pluralStringResource(R.plurals.a11y_lives, state.lives, state.lives)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = livesDescription }) {
                        repeat(3) { index ->
                            AnimatedHeart(
                                isVisible = index < state.lives,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                        }
                    }
                    
                    StatChip(
                        label = stringResource(R.string.survival_time),
                        value = "${state.remainingTime}s",
                        icon = Icons.Default.Timer,
                        color = if (state.remainingTime <= 5) MaterialTheme.feedback.dangerContent else MaterialTheme.colorScheme.primary
                    )
                }
                
                Spacer(Modifier.height(32.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(Modifier.padding(32.dp).fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = currentQuestion.text, 
                            style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 32.sp), 
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                Spacer(Modifier.height(32.dp))
                
                val lastRes = state.lastResult
                AnimatedContent(
                    targetState = lastRes,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "feedback"
                ) { result ->
                    if (result != null) {
                        FeedbackCard(
                            result = result,
                            onContinue = { viewModel.nextQuestion() }
                        )
                    } else {
                        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
                            SurvivalButton(
                                text = stringResource(R.string.quiz_true),
                                color = MaterialTheme.feedback.success,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.submitAnswer(true) }
                            )
                            SurvivalButton(
                                text = stringResource(R.string.quiz_false),
                                color = MaterialTheme.feedback.danger,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.submitAnswer(false) }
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

@Composable
fun AnimatedHeart(isVisible: Boolean, modifier: Modifier = Modifier) {
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.85f,
        animationSpec = if (isVisible) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        } else {
            tween(durationMillis = 500, easing = LinearOutSlowInEasing)
        },
        label = "heartScale"
    )

    val translationY by animateFloatAsState(
        targetValue = 0f,
        animationSpec = tween(durationMillis = 500),
        label = "heartFall"
    )

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.6f,
        animationSpec = tween(durationMillis = 500),
        label = "heartAlpha"
    )

    Icon(
        imageVector = if (isVisible) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
        contentDescription = null,
        tint = if (isVisible) MaterialTheme.feedback.dangerContent else MaterialTheme.colorScheme.outline,
        modifier = modifier
            .size(28.dp)
            .graphicsLayer {
                this.scaleX = scale
                this.scaleY = scale
                this.translationY = translationY
                this.alpha = alpha
            }
    )
}

@Composable
fun ResultOverlay(lastResult: AnswerResult?) {
    if (lastResult != null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            var startAnim by remember { mutableStateOf(false) }
            LaunchedEffect(lastResult) {
                startAnim = true
            }

            val scale by animateFloatAsState(
                targetValue = if (startAnim) 1.5f else 0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
                label = "overlayScale"
            )

            val alpha by animateFloatAsState(
                targetValue = if (startAnim) 0f else 0.8f,
                animationSpec = tween(durationMillis = 1000, delayMillis = 200),
                label = "overlayAlpha"
            )

            if (lastResult.isCorrect) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.feedback.successContent.copy(alpha = alpha),
                    modifier = Modifier
                        .size(120.dp)
                        .scale(scale)
                )
            }
        }
    }
}

@Composable
fun StatChip(label: String, value: String, icon: ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        }
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
    }
}

@Composable
fun SurvivalButton(text: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Text(text, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White)
    }
}

@Composable
fun FeedbackCard(result: AnswerResult, onContinue: () -> Unit) {
    val isCorrect = result.isCorrect
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isCorrect) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                null,
                tint = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(
                    when {
                        isCorrect -> R.string.survival_well_done
                        !result.isAnswered -> R.string.survival_timeout
                        else -> R.string.quiz_incorrect
                    }
                ),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            if (!isCorrect) {
                Text(
                    stringResource(
                        R.string.quiz_correct_answer_was,
                        stringResource(if (result.question.isTrue) R.string.answer_true_short else R.string.answer_false_short)
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                result.question.explanation,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            ) {
                Text(stringResource(R.string.quiz_continue), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun GameOverScreen(state: SurvivalUiState, onBack: () -> Unit, onRetry: () -> Unit) {
    var showDetails by remember { mutableStateOf(false) }
    
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.padding(24.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(120.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.SentimentVeryDissatisfied, null, Modifier.size(60.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
            
            Spacer(Modifier.height(24.dp))
            
            Text(stringResource(R.string.survival_game_over), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
            
            Spacer(Modifier.height(32.dp))
            
            ResultStatCard(
                label = stringResource(R.string.survival_current_streak),
                value = "${state.streak}",
                icon = Icons.Default.FlashOn,
                color = MaterialTheme.feedback.warningContent
            )
            
            Spacer(Modifier.height(16.dp))
            
            ResultStatCard(
                label = stringResource(R.string.survival_best_streak),
                value = "${state.bestStreak}",
                icon = Icons.Default.EmojiEvents,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(Modifier.height(48.dp))
            
            Button(
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Replay, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.quiz_retry), fontWeight = FontWeight.Bold)
            }
            
            Spacer(Modifier.height(12.dp))
            
            OutlinedButton(
                onClick = { showDetails = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.List, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.survival_review_errors), fontWeight = FontWeight.Bold)
            }
            
            Spacer(Modifier.height(12.dp))
            
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.quiz_back_menu), fontWeight = FontWeight.Medium)
            }
        }
    }
    
    if (showDetails) {
        AnswerReviewSheet(
            results = state.results,
            onDismiss = { showDetails = false },
            title = stringResource(R.string.survival_review_title)
        )
    }
}

@Composable
fun ResultStatCard(label: String, value: String, icon: ImageVector, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            Modifier.padding(20.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = color)
                Spacer(Modifier.width(12.dp))
                Text(label, fontWeight = FontWeight.Bold)
            }
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = color)
        }
    }
}
