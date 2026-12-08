package com.vatra.srs

import com.vatra.data.WordProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SrsAlgorithmTest {

    private lateinit var srsAlgorithm: SrsAlgorithm

    @Before
    fun setUp() {
        srsAlgorithm = SrsAlgorithm()
    }

    @Test
    fun `updateWordProgress when answer is correct increases ease factor and counts`() {
        val initialProgress = WordProgress(
            userId = 1L,
            nounId = 100L,
            correctAnswers = 2,
            totalAnswers = 2,
            easeFactor = 2.5f
        )

        val updatedProgress = srsAlgorithm.updateWordProgress(initialProgress, isCorrect = true)

        assertEquals(2.6f, updatedProgress.easeFactor, 0.001f)
        assertEquals(3, updatedProgress.correctAnswers)
        assertEquals(3, updatedProgress.totalAnswers)
        assertTrue(updatedProgress.lastReviewed > 0)
        assertTrue(updatedProgress.nextReview >= updatedProgress.lastReviewed)
    }

    @Test
    fun `updateWordProgress when answer is incorrect decreases ease factor and resets interval`() {
        val initialProgress = WordProgress(
            userId = 1L,
            nounId = 100L,
            correctAnswers = 2,
            totalAnswers = 2,
            easeFactor = 2.5f
        )

        val updatedProgress = srsAlgorithm.updateWordProgress(initialProgress, isCorrect = false)

        assertEquals(2.3f, updatedProgress.easeFactor, 0.001f)
        assertEquals(2, updatedProgress.correctAnswers) // Unchanged on failure
        assertEquals(3, updatedProgress.totalAnswers)
        assertTrue(updatedProgress.lastReviewed > 0)
    }

    @Test
    fun `updateWordProgress clamps ease factor at minimum 1_3`() {
        val initialProgress = WordProgress(
            userId = 1L,
            nounId = 100L,
            correctAnswers = 0,
            totalAnswers = 5,
            easeFactor = 1.4f
        )

        val updatedProgress = srsAlgorithm.updateWordProgress(initialProgress, isCorrect = false)

        // 1.4 - 0.2 = 1.2, but should be clamped to 1.3
        assertEquals(1.3f, updatedProgress.easeFactor, 0.001f)
    }
}
