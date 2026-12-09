package com.gondroid.home.presentation

import android.Manifest
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gondroid.core.domain.model.Category
import com.gondroid.core.domain.model.Evaluation
import com.gondroid.core.domain.model.EvaluationState
import com.gondroid.core.presentation.designsystem.MTCQuizTheme
import com.gondroid.core.presentation.designsystem.PremiumGold
import com.gondroid.core.presentation.ui.BannerAdSlot

@RequiresPermission(Manifest.permission.INTERNET)
@Composable
fun HomeScreenRoot(
    viewModel: HomeScreenViewModel,
    navigateToDetail: (String) -> Unit,
    navigateToPremium: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    HomeScreen(
        state = state,
        bannerAdId = viewModel.bannerAdId,
        onAction = { action ->
            when (action) {
                is HomeAction.OnClickCategory -> navigateToDetail(action.categoryId)
                is HomeAction.GoToPremium -> navigateToPremium()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(state: HomeState, bannerAdId: String, onAction: (HomeAction) -> Unit) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics {
                contentDescription = "home_screen"
            },
        bottomBar = {
            BannerAdSlot(bannerAdId = bannerAdId, isPremium = state.isPremium)
        }
    ) { paddingValues ->
        Column(
            modifier =
            Modifier
                .padding(paddingValues)
                .padding(vertical = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Same large heading as the Progreso and Ajustes tabs.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (!state.isPremium && state.isPremiumOfferEnabled) {
                    IconButton(onClick = { onAction(HomeAction.GoToPremium) }) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = "premium",
                            tint = PremiumGold
                        )
                    }
                }
            }

            if (state.streak > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                StreakChip(
                    streak = state.streak,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            val lastEvaluation = state.lastEvaluation
            val lastCategory = state.categories.firstOrNull { it.id == lastEvaluation?.categoryId }
            if (lastEvaluation != null && lastCategory != null) {
                Spacer(modifier = Modifier.height(16.dp))
                ContinueCard(
                    category = lastCategory,
                    evaluation = lastEvaluation,
                    onClick = { onAction(HomeAction.OnClickCategory(lastCategory.id)) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            state.categories.groupBy { it.classType }.forEach { (classType, categories) ->
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = classType,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .semantics { heading() }
                )
                Spacer(modifier = Modifier.height(8.dp))
                categories.forEach { category ->
                    CardCategoryItem(
                        item = category,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        onItemSelected = {
                            onAction(HomeAction.OnClickCategory(category.id))
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun StreakChip(streak: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = pluralStringResource(R.plurals.streak_days, streak, streak),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/** Takes the user back to the category of their last simulacro, with how it went. */
@Composable
private fun ContinueCard(
    category: Category,
    evaluation: Evaluation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val approved = evaluation.state == EvaluationState.APPROVED
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.continue_title),
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = "${category.classType} · ${category.category}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(
                        R.string.last_result,
                        evaluation.totalCorrect,
                        evaluation.totalQuestions,
                        stringResource(
                            if (approved) R.string.result_approved else R.string.result_rejected
                        )
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null
            )
        }
    }
}

@Composable
fun CardCategoryItem(
    item: Category,
    modifier: Modifier = Modifier,
    onItemSelected: () -> Unit = {}
) {
    val colors = categoryColors(
        category = item.category,
        fallback = CategoryColorScheme(
            container = MaterialTheme.colorScheme.primary,
            content = MaterialTheme.colorScheme.onPrimary
        )
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = colors.container,
            contentColor = colors.content
        ),
        modifier = modifier.height(160.dp),
        onClick = onItemSelected
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                    .align(Alignment.TopStart)
            ) {
                Text(
                    text = item.classType,
                    color = colors.content,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.category,
                    color = colors.content,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            AsyncImage(
                model = "file:///android_asset/anim/${item.examId}_card.png",
                contentDescription = "image_category",
                modifier = Modifier.align(Alignment.BottomEnd),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Preview(
    showBackground = true
)
@Composable
fun PreviewHomeScreenRoot() {
    MTCQuizTheme {
        HomeScreen(
            state = HomeState(
                categories = listOf(
                    Category(
                        id = "1",
                        title = "CLASE A - CATEGORIA 2",
                        category = "A-I",
                        classType = "CLASS A",
                        description =
                        "Es el más común y te permite manejar carros como sedanes, coupé , " +
                            "hatchback, convertibles, station wagon, SUV, Areneros, Pickup y " +
                            "furgones. Es necesaria para obtener las demás licencias de Clase A.",
                        pdf = "CLASE_A_I.pdf"
                    ),
                    Category(
                        id = "2",
                        title = "CLASE A - CATEGORIA II-A",
                        category = "A-IIa",
                        classType = "CLASS A",
                        description =
                        "Los mismos que A-1 y también carros oficiales de transporte de " +
                            "pasajeros como Taxis, Buses, Ambulancias y Transporte " +
                            "Interprovincial. Primero debes obtener la Licencia A-I",
                        pdf = "CLASE_A_I.pdf"
                    )
                )
            ),
            bannerAdId = "test-banner-id",
            onAction = {}
        )
    }
}
