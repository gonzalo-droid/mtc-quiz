package com.gondroid.evaluation.presentation.summary

import android.content.SharedPreferences
import com.gondroid.core.domain.model.Evaluation
import com.gondroid.core.domain.model.EvaluationState
import java.util.concurrent.TimeUnit

/**
 * Decides when to ask for a Google Play rating: only after an **approved** simulacro — the
 * user's best moment in the app — never after a rejected one. Starting from the second
 * approval (one lucky pass is not yet an opinion of the app) and at most once every
 * [cooldownDays]. Play applies its own quota on top and may show nothing at all: the request
 * is a hint, not a guarantee.
 *
 * Same rules as iOS's `ReviewPrompter` (mtc-quiz-ios PR #47).
 */
class ReviewPrompter(
    private val store: ReviewPromptStore,
    private val now: () -> Long = System::currentTimeMillis,
    private val minimumApprovals: Int = 2,
    private val cooldownDays: Long = 120
) {

    /**
     * Records a finished evaluation and answers whether to ask for a rating now. Returning
     * `true` also stamps the prompt time, so the caller must actually launch the flow.
     * Calling it twice for the same evaluation (the summary is recreated) counts it once.
     */
    fun shouldRequestReview(evaluation: Evaluation): Boolean {
        if (evaluation.state != EvaluationState.APPROVED) return false
        if (store.lastCountedEvaluationId == evaluation.id) return false
        store.lastCountedEvaluationId = evaluation.id

        val approvals = store.approvedCount + 1
        store.approvedCount = approvals
        if (approvals < minimumApprovals) return false

        val last = store.lastPromptMillis
        if (last != null && now() - last < TimeUnit.DAYS.toMillis(cooldownDays)) return false
        store.lastPromptMillis = now()
        return true
    }
}

interface ReviewPromptStore {
    var approvedCount: Int
    var lastPromptMillis: Long?
    var lastCountedEvaluationId: String?
}

/**
 * Keys of its own, outside the DataStore preferences: they are no user setting, so they are
 * not in the parity profile's table of preference keys.
 */
class SharedPreferencesReviewPromptStore(private val prefs: SharedPreferences) : ReviewPromptStore {

    override var approvedCount: Int
        get() = prefs.getInt(KEY_APPROVED_COUNT, 0)
        set(value) = prefs.edit().putInt(KEY_APPROVED_COUNT, value).apply()

    override var lastPromptMillis: Long?
        get() = if (prefs.contains(KEY_LAST_PROMPT)) prefs.getLong(KEY_LAST_PROMPT, 0L) else null
        set(value) {
            prefs.edit().apply {
                if (value == null) remove(KEY_LAST_PROMPT) else putLong(KEY_LAST_PROMPT, value)
            }.apply()
        }

    override var lastCountedEvaluationId: String?
        get() = prefs.getString(KEY_LAST_EVALUATION, null)
        set(value) = prefs.edit().putString(KEY_LAST_EVALUATION, value).apply()

    companion object {
        const val PREFS_NAME = "review_prompt"
        private const val KEY_APPROVED_COUNT = "review_prompt_approved_count"
        private const val KEY_LAST_PROMPT = "review_prompt_last_millis"
        private const val KEY_LAST_EVALUATION = "review_prompt_last_evaluation_id"
    }
}
