package com.gondroid.home.presentation

import com.gondroid.core.domain.model.Category
import com.gondroid.core.domain.model.Evaluation

data class HomeState(
    val categories: List<Category> = emptyList(),
    val userName: String = "",
    val streak: Int = 0,
    /** The most recent simulacro, for the "Continuar" card; null before the first one. */
    val lastEvaluation: Evaluation? = null,
    val isPremium: Boolean = false,
    // true por defecto, igual que el default local de Remote Config
    val isPremiumOfferEnabled: Boolean = true
)
