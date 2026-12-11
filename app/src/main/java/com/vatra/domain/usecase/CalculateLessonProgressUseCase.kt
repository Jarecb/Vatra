package com.vatra.domain.usecase

class CalculateLessonProgressUseCase {
    operator fun invoke(totalWords: Int, completedWords: Int): Float {
        if (totalWords <= 0) return 0f
        return completedWords.coerceIn(0, totalWords).toFloat() / totalWords
    }
}
