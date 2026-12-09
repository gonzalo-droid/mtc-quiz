package com.gondroid.detail.presentation

import com.gondroid.core.domain.model.Category

data class DetailState(
    val category: Category = Category(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isPremium: Boolean = false,
    // The simulacro the user will get, from their Personalización settings.
    val numberQuestions: String = "",
    val minutes: String = "",
    val passPercentage: String = "",
    val isPremiumOfferEnabled: Boolean = true
)
