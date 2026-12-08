package com.gondroid.evaluation.presentation.summary

import com.gondroid.core.domain.model.Evaluation
import com.gondroid.core.domain.model.EvaluationState
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewPrompterTest {

    private class InMemoryStore : ReviewPromptStore {
        override var approvedCount: Int = 0
        override var lastPromptMillis: Long? = null
        override var lastCountedEvaluationId: String? = null
    }

    private val store = InMemoryStore()
    private var clock = 1_800_000_000_000L
    private val prompter = ReviewPrompter(store, now = { clock })

    private fun approved(id: String) = Evaluation(id = id, state = EvaluationState.APPROVED)

    @Test
    fun `never asks after a rejected evaluation`() {
        repeat(5) {
            val rejected = Evaluation(id = "r$it", state = EvaluationState.REJECTED)
            assertFalse(prompter.shouldRequestReview(rejected))
        }
    }

    @Test
    fun `asks on the second approval, not the first`() {
        assertFalse(prompter.shouldRequestReview(approved("a")))
        assertTrue(prompter.shouldRequestReview(approved("b")))
    }

    @Test
    fun `the same evaluation counts once`() {
        assertFalse(prompter.shouldRequestReview(approved("a")))
        assertFalse(prompter.shouldRequestReview(approved("a")))
    }

    @Test
    fun `waits for the cooldown before asking again`() {
        prompter.shouldRequestReview(approved("a"))
        assertTrue(prompter.shouldRequestReview(approved("b")))

        clock += TimeUnit.DAYS.toMillis(119)
        assertFalse(prompter.shouldRequestReview(approved("c")))

        clock += TimeUnit.DAYS.toMillis(2)
        assertTrue(prompter.shouldRequestReview(approved("d")))
    }

    @Test
    fun `state survives a new instance over the same store`() {
        ReviewPrompter(store, now = { clock }).shouldRequestReview(approved("a"))
        assertTrue(ReviewPrompter(store, now = { clock }).shouldRequestReview(approved("b")))
    }
}
