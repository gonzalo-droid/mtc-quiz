package com.gondroid.detail.presentation

import android.Manifest
import android.app.Activity
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gondroid.core.domain.model.Category
import com.gondroid.core.presentation.designsystem.MTCQuizTheme
import com.gondroid.core.presentation.ui.BannerAdSlot
import com.gondroid.core.presentation.ui.ObserveAsEvents

@RequiresPermission(Manifest.permission.INTERNET)
@Composable
fun DetailScreenRoot(
    viewModel: DetailScreenViewModel,
    navigateBack: () -> Boolean,
    navigateToQuestions: (String) -> Unit,
    navigateToShowPDF: (String) -> Unit,
    navigateToEvaluation: (String) -> Unit,
    navigateToCustomize: () -> Unit,
    navigateToPremium: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity
    // rememberSaveable, not remember: the flag is raised right before navigating to the
    // evaluation, and Navigation Compose disposes this destination while the evaluation is on
    // top — a plain remember came back false, so the dialog never appeared.
    var showUpsellDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.adsManager.preloadEvaluationInterstitial(context)
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is DetailEvent.NavigateToEvaluation -> navigateToEvaluation(event.categoryId)
            DetailEvent.ShowEvaluationInterstitial -> {
                val act = activity
                if (act != null) {
                    viewModel.adsManager.showEvaluationInterstitial(act) { adWasShown ->
                        if (adWasShown && state.isPremiumOfferEnabled) showUpsellDialog = true
                        viewModel.onInterstitialClosed(state.category.id)
                    }
                } else {
                    viewModel.onInterstitialClosed(state.category.id)
                }
            }
        }
    }

    if (showUpsellDialog && state.isPremiumOfferEnabled) {
        com.gondroid.core.presentation.designsystem.components.PremiumUpsellDialog(
            onGoToPremium = {
                showUpsellDialog = false
                navigateToPremium()
            },
            onDismiss = { showUpsellDialog = false }
        )
    }

    DetailScreen(
        state = state,
        bannerAdId = viewModel.bannerAdId,
        onAction = { action ->
            when (action) {
                is DetailAction.Back -> navigateBack()
                is DetailAction.GoToEvaluation -> viewModel.onStartEvaluation(action.categoryId)
                is DetailAction.GoToQuestions -> navigateToQuestions(action.categoryId)
                is DetailAction.ShowPDF -> navigateToShowPDF(action.categoryId)
                DetailAction.OpenCustomize -> navigateToCustomize()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(state: DetailState, bannerAdId: String, onAction: (DetailAction) -> Unit) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics {
                contentDescription = "detail_screen"
            },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { onAction(DetailAction.Back) },
                        modifier = Modifier.semantics {
                            contentDescription = "back_button"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    // The exam facts below come from Personalización, so change them from here.
                    IconButton(onClick = { onAction(DetailAction.OpenCustomize) }) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = stringResource(R.string.customize_exam)
                        )
                    }
                }
            )
        },
        bottomBar = {
            BannerAdSlot(bannerAdId = bannerAdId, isPremium = state.isPremium)
        }
    ) { paddingValues ->
        Column(
            modifier =
            Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                modifier = Modifier,
                                text = state.category.classType,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = state.category.category,
                                modifier = Modifier,
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        AsyncImage(
                            model = "file:///android_asset/anim/${state.category.examId}_card.png",
                            contentDescription = "card_background",
                            modifier = Modifier.weight(1f),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        modifier = Modifier,
                        text = state.category.description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        modifier = Modifier,
                        text = "* Licencia de conducir para conductores no profesionales",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // What the simulacro will be like, so the screen says more than its buttons.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExamFact(state.numberQuestions, stringResource(R.string.exam_questions))
                ExamFact(state.minutes, stringResource(R.string.exam_minutes))
                ExamFact("${state.passPercentage} %", stringResource(R.string.exam_pass))
            }

            Spacer(modifier = Modifier.height(16.dp))

            ButtonsAction(
                onGoToEvaluation = { onAction(DetailAction.GoToEvaluation(state.category.id)) },
                onGoToQuestions = { onAction(DetailAction.GoToQuestions(state.category.id)) },
                onShowPdf = { onAction(DetailAction.ShowPDF(state.category.id)) }
            )
        }
    }
}

@Composable
private fun RowScope.ExamFact(value: String, label: String) {
    Card(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp)
                .semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ButtonsAction(
    onGoToEvaluation: () -> Unit = {},
    onGoToQuestions: () -> Unit = {},
    onShowPdf: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onGoToEvaluation,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "start_evaluation"
                }
        ) {
            Text(text = stringResource(R.string.start_evaluation))
        }

        OutlinedButton(
            onClick = onGoToQuestions,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "study"
                },
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsCar,
                contentDescription = "PlayCircle"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.study))
        }

        TextButton(
            onClick = onShowPdf,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "download_pdf"
                }
        ) {
            Text(text = stringResource(R.string.download_pdf))
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Book,
                contentDescription = null
            )
        }
    }
}

@Preview(
    showBackground = true
)
@Composable
fun PreviewDetailScreenRoot() {
    MTCQuizTheme {
        DetailScreen(
            state = DetailState(
                category = Category(
                    id = "1",
                    title = "CLASE A - CATEGORIA I",
                    category = "A-I",
                    classType = "CLASE A",
                    description =
                    "Es el más común y te permite manejar carros como sedanes, coupé , " +
                        "hatchback, convertibles, station wagon, SUV, Areneros, Pickup y " +
                        "furgones. Es necesaria para obtener las demás licencias de Clase A.",
                    pdf = "CLASE_A_I.pdf"
                )
            ),
            bannerAdId = "test-banner-id",
            onAction = {}
        )
    }
}
