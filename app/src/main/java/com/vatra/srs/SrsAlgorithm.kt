package com.vatra.srs

import com.vatra.data.WordProgress
import kotlin.math.roundToLong

class SrsAlgorithm {

    fun updateWordProgress(progress: WordProgress, isCorrect: Boolean): WordProgress {
        val newEaseFactor = if (isCorrect) {
            progress.easeFactor + 0.1f
        } else {
            (progress.easeFactor - 0.2f).coerceAtLeast(1.3f)
        }

        val interval = if (isCorrect) {
            (progress.correctAnswers * newEaseFactor).roundToLong()
        } else {
            1
        }

        val nextReview = System.currentTimeMillis() + interval * 24 * 60 * 60 * 1000 // in days

        return progress.copy(
            correctAnswers = if (isCorrect) progress.correctAnswers + 1 else progress.correctAnswers,
            totalAnswers = progress.totalAnswers + 1,
            lastReviewed = System.currentTimeMillis(),
            nextReview = nextReview,
            easeFactor = newEaseFactor
        )
    }
}
