package com.gondroid.mtcquiz

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import com.gondroid.auth.presentation.LoginScreenRoot
import com.gondroid.auth.presentation.LoginScreenViewModel
import com.gondroid.configuration.presentation.ConfigurationScreenRoot
import com.gondroid.configuration.presentation.ConfigurationScreenViewModel
import com.gondroid.configuration.presentation.customize.CustomizeScreenRoot
import com.gondroid.configuration.presentation.customize.CustomizeScreenViewModel
import com.gondroid.configuration.presentation.premium.PremiumScreenRoot
import com.gondroid.configuration.presentation.privacy.PrivacyScreenRoot
import com.gondroid.configuration.presentation.tarifas.TarifasScreenRoot
import com.gondroid.configuration.presentation.term.TermScreenRoot
import com.gondroid.core.presentation.ui.ConfigurationScreenRoute
import com.gondroid.core.presentation.ui.CustomizeScreenRoute
import com.gondroid.core.presentation.ui.DetailScreenRoute
import com.gondroid.core.presentation.ui.EvaluationScreenRoute
import com.gondroid.core.presentation.ui.HomeScreenRoute
import com.gondroid.core.presentation.ui.LoginScreenRoute
import com.gondroid.core.presentation.ui.OnboardingRoute
import com.gondroid.core.presentation.ui.PdfScreenRoute
import com.gondroid.core.presentation.ui.PremiumScreenRoute
import com.gondroid.core.presentation.ui.PrivacyScreenRoute
import com.gondroid.core.presentation.ui.ProgressScreenRoute
import com.gondroid.core.presentation.ui.QuestionsScreenRoute
import com.gondroid.core.presentation.ui.SummaryScreenRoute
import com.gondroid.core.presentation.ui.TarifasScreenRoute
import com.gondroid.core.presentation.ui.TermScreenRoute
import com.gondroid.detail.presentation.DetailScreenRoot
import com.gondroid.detail.presentation.DetailScreenViewModel
import com.gondroid.evaluation.presentation.EvaluationScreenRoot
import com.gondroid.evaluation.presentation.EvaluationScreenViewModel
import com.gondroid.evaluation.presentation.progress.ProgressScreenRoot
import com.gondroid.evaluation.presentation.summary.SummaryScreenRoot
import com.gondroid.evaluation.presentation.summary.SummaryScreenViewModel
import com.gondroid.home.presentation.HomeScreenRoot
import com.gondroid.home.presentation.HomeScreenViewModel
import com.gondroid.mtcquiz.onboarding.OnboardingScreen
import com.gondroid.pdf.presentation.PdfScreenRoot
import com.gondroid.pdf.presentation.PdfScreenViewModel
import com.gondroid.questionreview.presentation.QuestionsScreenRoot
import com.gondroid.questionreview.presentation.QuestionsScreenViewModel
import kotlin.reflect.KClass

private data class Tab(val route: Any, val label: Int, val icon: ImageVector)

private val tabs = listOf(
    Tab(HomeScreenRoute, R.string.tab_home, Icons.Default.Home),
    Tab(ProgressScreenRoute, R.string.tab_progress, Icons.Default.BarChart),
    Tab(ConfigurationScreenRoute, R.string.tab_settings, Icons.Default.Settings)
)

/** Set by the result screen on Detail's entry: "Otro simulacro". */
private const val START_SIMULACRO = "start_simulacro"

@Suppress("UNCHECKED_CAST")
private fun NavDestination?.isTab(tab: Tab): Boolean =
    this?.hasRoute(tab.route::class as KClass<Any>) == true

@Composable
fun NavigationRoot(
    navController: NavHostController,
    isLoggedIn: Boolean,
    isOnboardingShown: Boolean
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    // The bar shows only on the three tabs: a simulacro, the study list and the PDF are
    // full screen so nothing distracts.
    val showTabs = tabs.any { destination.isTab(it) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        // Each screen keeps handling its own insets; this padding is just the bar's height.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showTabs) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = destination.isTab(tab),
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.label)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            navController = navController,
            startDestination = if (!isOnboardingShown) OnboardingRoute else HomeScreenRoute
            // if (isLoggedIn) HomeScreenRoute else LoginScreenRoute,
        ) {
            composable<OnboardingRoute> {
                val mainViewModel: MainViewModel = hiltViewModel()
                OnboardingScreen(
                    onFinish = {
                        mainViewModel.onOnboardingComplete()
                        navController.navigate(HomeScreenRoute) {
                            popUpTo(OnboardingRoute) { inclusive = true }
                        }
                    }
                )
            }

            composable<HomeScreenRoute> {
                val viewmodel = hiltViewModel<HomeScreenViewModel>()
                HomeScreenRoot(
                    viewModel = viewmodel,
                    navigateToDetail = { categoryId ->
                        navController.navigate(
                            DetailScreenRoute(
                                categoryId = categoryId
                            )
                        )
                    },
                    navigateToPremium = {
                        navController.navigate(PremiumScreenRoute)
                    }
                )
            }

            composable<ProgressScreenRoute> {
                ProgressScreenRoot()
            }

            composable<DetailScreenRoute> { entry ->
                val viewModel = hiltViewModel<DetailScreenViewModel>()
                val startSimulacro by entry.savedStateHandle
                    .getStateFlow(START_SIMULACRO, false)
                    .collectAsState()
                LaunchedEffect(startSimulacro) {
                    if (startSimulacro) {
                        entry.savedStateHandle[START_SIMULACRO] = false
                        viewModel.onStartEvaluation(entry.toRoute<DetailScreenRoute>().categoryId)
                    }
                }
                DetailScreenRoot(
                    viewModel = viewModel,
                    navigateBack = {
                        navController.navigateUp()
                    },
                    navigateToEvaluation = { categoryId ->
                        navController.navigate(
                            EvaluationScreenRoute(
                                categoryId = categoryId
                            )
                        )
                    },
                    navigateToQuestions = { categoryId ->
                        navController.navigate(
                            QuestionsScreenRoute(
                                categoryId = categoryId
                            )
                        )
                    },
                    navigateToCustomize = {
                        navController.navigate(CustomizeScreenRoute)
                    },
                    navigateToShowPDF = { categoryId ->
                        navController.navigate(
                            PdfScreenRoute(
                                categoryId = categoryId
                            )
                        )
                    },
                    navigateToPremium = {
                        navController.navigate(PremiumScreenRoute)
                    }
                )
            }

            composable<EvaluationScreenRoute> {
                val viewModel = hiltViewModel<EvaluationScreenViewModel>()
                EvaluationScreenRoot(
                    viewModel = viewModel,
                    navigateBack = {
                        navController.navigateUp()
                    },
                    navigateToSummary = { categoryId, evaluationId ->
                        navController.navigate(
                            SummaryScreenRoute(categoryId = categoryId, evaluationId = evaluationId)
                        ) {
                            popUpTo(EvaluationScreenRoute(categoryId)) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable<ConfigurationScreenRoute> {
                val viewModel = hiltViewModel<ConfigurationScreenViewModel>()
                ConfigurationScreenRoot(
                    viewModel = viewModel,
                    navigateToTerm = {
                        navController.navigate(
                            TermScreenRoute
                        )
                    },
                    navigateToPrivacy = {
                        navController.navigate(
                            PrivacyScreenRoute
                        )
                    },
                    navigateToCustomize = {
                        navController.navigate(
                            CustomizeScreenRoute
                        )
                    },
                    navigateToTarifas = {
                        navController.navigate(TarifasScreenRoute)
                    },
                    navigateToPremium = {
                        navController.navigate(PremiumScreenRoute)
                    },
                    navigateToLogout = {
                        navController.navigate(LoginScreenRoute) {
                            popUpTo(ConfigurationScreenRoute) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable<TermScreenRoute> {
                TermScreenRoot(
                    navigateBack = {
                        navController.navigateUp()
                    }
                )
            }

            composable<PrivacyScreenRoute> {
                PrivacyScreenRoot(
                    navigateBack = {
                        navController.navigateUp()
                    }
                )
            }

            composable<TarifasScreenRoute> {
                TarifasScreenRoot(
                    navigateBack = {
                        navController.navigateUp()
                    }
                )
            }

            composable<CustomizeScreenRoute> {
                val viewmodel = hiltViewModel<CustomizeScreenViewModel>()
                CustomizeScreenRoot(
                    viewModel = viewmodel,
                    navigateBack = {
                        navController.navigateUp()
                    }
                )
            }

            composable<PremiumScreenRoute> {
                PremiumScreenRoot(
                    navigateBack = { navController.navigateUp() },
                    navigateToTerm = { navController.navigate(TermScreenRoute) },
                    navigateToPrivacy = { navController.navigate(PrivacyScreenRoute) }
                )
            }

            composable<QuestionsScreenRoute> {
                val viewModel = hiltViewModel<QuestionsScreenViewModel>()
                QuestionsScreenRoot(
                    viewModel = viewModel,
                    navigateBack = {
                        navController.navigateUp()
                    }
                )
            }

            composable<PdfScreenRoute> {
                val viewModel = hiltViewModel<PdfScreenViewModel>()
                PdfScreenRoot(
                    viewModel = viewModel,
                    navigateBack = {
                        navController.navigateUp()
                    },
                    navigateToPremium = {
                        navController.navigate(PremiumScreenRoute)
                    }
                )
            }

            composable<SummaryScreenRoute> {
                val viewModel = hiltViewModel<SummaryScreenViewModel>()
                SummaryScreenRoot(
                    viewModel = viewModel,
                    onAnotherSimulacro = {
                        // Back to Detail, which starts the run itself so its interstitial gate
                        // still counts this simulacro.
                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            START_SIMULACRO,
                            true
                        )
                        navController.navigateUp()
                    },
                    onBackToHome = {
                        if (!navController.popBackStack(HomeScreenRoute, inclusive = false)) {
                            navController.navigateUp()
                        }
                    }
                )
            }

            composable<LoginScreenRoute> {
                val viewModel = hiltViewModel<LoginScreenViewModel>()
                LoginScreenRoot(
                    viewModel = viewModel,
                    navigateToHome = {
                        navController.navigate(HomeScreenRoute) {
                            popUpTo(LoginScreenRoute) {
                                inclusive = true
                            }
                        }
                    }
                )
            }
        }
    }
}
