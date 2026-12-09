package com.gondroid.evaluation.presentation.summary

import com.gondroid.core.domain.model.Category
import com.gondroid.core.domain.model.Evaluation

data class SummaryState(
    val date: String = "",
    val category: Category = Category(),
    val evaluation: Evaluation = Evaluation(),
    /** Set once when [ReviewPrompter] says this result is the moment to ask for a rating. */
    val shouldRequestReview: Boolean = false,
    val isPremium: Boolean = false
)
