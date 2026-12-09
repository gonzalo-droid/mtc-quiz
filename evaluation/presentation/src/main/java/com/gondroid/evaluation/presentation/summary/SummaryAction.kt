package com.gondroid.evaluation.presentation.summary

sealed interface SummaryAction {
    data object AnotherSimulacro : SummaryAction
    data object BackToHome : SummaryAction
}
