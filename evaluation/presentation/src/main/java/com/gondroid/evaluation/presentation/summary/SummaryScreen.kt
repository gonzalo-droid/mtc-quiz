package com.gondroid.evaluation.presentation.summary

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gondroid.core.domain.model.EvaluationState
import com.gondroid.core.domain.model.QuestionResult
import com.gondroid.core.presentation.designsystem.MTCQuizTheme
import com.gondroid.core.presentation.designsystem.extendedColors
import com.gondroid.core.presentation.ui.BannerAdSlot
import com.gondroid.core.presentation.ui.findActivity
import com.gondroid.core.presentation.ui.shareApp
import com.gondroid.evaluation.presentation.R
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import com.google.android.play.core.review.ReviewManagerFactory
import kotlinx.coroutines.delay
import timber.log.Timber

@Composable
fun SummaryScreenRoot(
    viewModel: SummaryScreenViewModel,
    onAnotherSimulacro: () -> Unit,
    onBackToHome: () -> Unit
) {
    val state = viewModel.state
    val context = LocalContext.current
    LaunchedEffect(state.shouldRequestReview) {
        if (!state.shouldRequestReview) return@LaunchedEffect
        // Let the score animation finish first, so the user sees "Aprobado" before the
        // rating sheet covers it. Leaving the screen cancels the effect and the request.
        delay(2_000)
        val activity = context.findActivity() ?: return@LaunchedEffect
        runCatching {
            val manager = ReviewManagerFactory.create(activity)
            manager.launchReview(activity, manager.requestReview())
        }.onFailure { Timber.w(it, "In-app review flow failed") }
        // Consumed only after the flow: clearing the flag changes this effect's key, which
        // would cancel it mid-request. Cleared, a rotation (the ViewModel keeps its state)
        // doesn't ask twice.
        viewModel.onReviewRequested()
    }
    SummaryScreen(
        state = state,
        bannerAdId = viewModel.bannerAdId,
        onAction = { action ->
            when (action) {
                SummaryAction.AnotherSimulacro -> onAnotherSimulacro()
                SummaryAction.ShareResult -> context.shareApp(
                    context.getString(
                        R.string.share_result_message,
                        state.category.category,
                        state.evaluation.totalCorrect,
                        state.evaluation.totalQuestions
                    )
                )
                SummaryAction.BackToHome -> onBackToHome()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(state: SummaryState, bannerAdId: String, onAction: (SummaryAction) -> Unit) {
    val isApproved = state.evaluation.state == EvaluationState.APPROVED
    val approvedColor = MaterialTheme.extendedColors.success
    val rejectedColor = MaterialTheme.colorScheme.error
    val accentColor = if (isApproved) approvedColor else rejectedColor

    val completedTasks = state.evaluation.totalCorrect
    val totalTask = state.evaluation.totalQuestions
    val percentage = if (totalTask >
        0
    ) {
        (completedTasks / totalTask.toFloat()).times(100).toInt()
    } else {
        0
    }

    val angleRatio = remember { Animatable(0f) }
    var startCounterAnim by remember { mutableStateOf(false) }
    val animatedPercentage by animateIntAsState(
        targetValue = if (startCounterAnim) percentage else 0,
        animationSpec = tween(durationMillis = 1200, easing = LinearEasing),
        label = "percentage"
    )
    val animatedCorrect by animateIntAsState(
        targetValue = if (startCounterAnim) completedTasks else 0,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "correct"
    )
    val animatedIncorrect by animateIntAsState(
        targetValue = if (startCounterAnim) state.evaluation.totalIncorrect else 0,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "incorrect"
    )

    var showContent by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var showButton by remember { mutableStateOf(false) }
    var showAnswers by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(completedTasks, totalTask) {
        if (totalTask > 0) {
            angleRatio.animateTo(
                targetValue = completedTasks.toFloat() / totalTask.toFloat(),
                animationSpec = tween(durationMillis = 1200)
            )
        }
        startCounterAnim = true
        delay(200)
        showContent = true
        delay(400)
        showStats = true
        delay(300)
        showButton = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.category.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        bottomBar = {
            BannerAdSlot(bannerAdId = bannerAdId, isPremium = state.isPremium)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))

            // Circular progress
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(200.dp)
                    .semantics {
                        contentDescription =
                            "$percentage por ciento de respuestas correctas"
                    }
            ) {
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                Canvas(modifier = Modifier.size(180.dp)) {
                    val strokeWidth = 14.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = 360f * angleRatio.value,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$animatedPercentage%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Status badge
            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn() + slideInVertically { it / 2 }
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(accentColor.copy(alpha = 0.1f))
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isApproved) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.Cancel
                        },
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isApproved) {
                            stringResource(
                                R.string.approved
                            )
                        } else {
                            stringResource(R.string.rejected)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn(animationSpec = tween(500))
            ) {
                Text(
                    text = state.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(20.dp))

            // Stats cards
            AnimatedVisibility(
                visible = showStats,
                enter = fadeIn() + slideInVertically { it / 3 }
            ) {
                Row(
                    // IntrinsicSize.Min sizes the row to the tallest card, and fillMaxHeight
                    // below stretches the others to match. Without it a label that wraps to
                    // two lines makes its card taller than its siblings.
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatResultCard(
                        label = stringResource(R.string.total_correct),
                        value = animatedCorrect.toString(),
                        color = approvedColor,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    StatResultCard(
                        label = stringResource(R.string.total_incorrect),
                        value = animatedIncorrect.toString(),
                        color = rejectedColor,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    StatResultCard(
                        label = stringResource(R.string.total_question),
                        value = totalTask.toString(),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Message
            AnimatedVisibility(
                visible = showStats,
                enter = fadeIn(animationSpec = tween(600))
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (isApproved) {
                            "¡Felicidades! Estás listo para rendir el examen del MTC."
                        } else {
                            "Sigue practicando. Repasa tus errores frecuentes para mejorar."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp),
                        lineHeight = 22.sp
                    )
                }
            }

            // The weight is 0 when the content fills the screen: the fixed gap keeps them apart.
            Spacer(Modifier.height(16.dp))
            Spacer(Modifier.weight(1f))

            // Button
            AnimatedVisibility(
                visible = showButton,
                enter = fadeIn() + slideInVertically { it }
            ) {
                // A failed attempt leads with reviewing the mistakes; a pass, with another try.
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val another: @Composable (Boolean) -> Unit = { primary ->
                        ResultButton(
                            text = stringResource(R.string.another_simulacro),
                            primary = primary,
                            onClick = { onAction(SummaryAction.AnotherSimulacro) }
                        )
                    }
                    val review: @Composable (Boolean) -> Unit = { primary ->
                        ResultButton(
                            text = stringResource(R.string.review_answers),
                            primary = primary,
                            onClick = { showAnswers = true }
                        )
                    }
                    if (isApproved) {
                        another(true)
                        ResultButton(
                            text = stringResource(R.string.share_result),
                            primary = false,
                            onClick = { onAction(SummaryAction.ShareResult) }
                        )
                        review(false)
                    } else {
                        review(true)
                        another(false)
                    }
                    TextButton(
                        onClick = { onAction(SummaryAction.BackToHome) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.back_to_home))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showAnswers) {
        AnswersSheet(results = state.evaluation.questionResults, onDismiss = {
            showAnswers = false
        })
    }
}

@Composable
private fun ResultButton(text: String, primary: Boolean, onClick: () -> Unit) {
    val modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
    if (primary) {
        Button(onClick = onClick, modifier = modifier) {
            Text(text, fontWeight = FontWeight.SemiBold)
        }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier) { Text(text) }
    }
}

/** Each question of this attempt with the user's answer and, when it was wrong, the right one. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnswersSheet(results: List<QuestionResult>, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.review_answers),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            itemsIndexed(results) { index, result ->
                val accent = if (result.isCorrect) {
                    MaterialTheme.extendedColors.success
                } else {
                    MaterialTheme.colorScheme.error
                }
                Row(Modifier.semantics(mergeDescendants = true) {}) {
                    Icon(
                        imageVector = if (result.isCorrect) {
                            Icons.Filled.Check
                        } else {
                            Icons.Filled.Close
                        },
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                    )
                    Column(
                        modifier = Modifier.padding(start = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${index + 1}. ${result.question}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = stringResource(
                                R.string.your_answer,
                                result.option?.takeIf { it.isNotBlank() }
                                    ?: stringResource(R.string.no_answer)
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = accent
                        )
                        if (!result.isCorrect && result.correctAnswer.isNotBlank()) {
                            Text(
                                text = stringResource(
                                    R.string.correct_answer,
                                    result.correctAnswer
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.extendedColors.success
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatResultCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.08f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSummaryScreenRoot() {
    MTCQuizTheme {
        SummaryScreen(
            bannerAdId = "",
            state = SummaryState(),
            onAction = {}
        )
    }
}
