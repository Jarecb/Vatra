package com.vatra.domain.usecase

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonUseCasesTest {

    @Test
    fun `lesson detail replaces missing and blank inflections with N A`() {
        val detail = GetLessonDetailUseCase()(
            LessonDetailInput(
                title = "Nouns",
                description = "Noun forms",
                items = listOf(
                    LessonItemInput(
                        label = "carte",
                        inflectionKeys = listOf("nominative", "genitive", "plural", "vocative"),
                        inflections = mapOf(
                            "nominative" to "carte",
                            "genitive" to "",
                            "plural" to "   "
                        ),
                        exampleSentences = listOf("Am o carte.")
                    )
                )
            )
        )

        assertEquals(
            listOf(
                InflectionDetail("nominative", "carte"),
                InflectionDetail("genitive", "N/A"),
                InflectionDetail("plural", "N/A"),
                InflectionDetail("vocative", "N/A")
            ),
            detail.items.single().inflections
        )
        assertEquals("Am o carte.", detail.items.single().exampleSentences.single())
    }

    @Test
    fun `bookmark use case toggles both states and returns the new state`() = runBlocking {
        val repository = FakeBookmarkRepository()
        val useCase = ToggleBookmarkUseCase(repository)

        assertTrue(useCase(wordId = 42L))
        assertTrue(repository.isBookmarked(42L))
        assertFalse(useCase(wordId = 42L))
        assertFalse(repository.isBookmarked(42L))
    }

    @Test
    fun `micro check reports correctness and explanation for a valid selection`() {
        val prompt = MicroCheckPrompt(
            question = "Which form means books?",
            options = listOf("carte", "cărți"),
            correctOptionIndex = 1,
            explanation = "Cărți is the plural form."
        )

        val result = EvaluateMicroCheckUseCase()(prompt, selectedOptionIndex = 1)

        assertTrue(result.isSelectionValid)
        assertTrue(result.isCorrect)
        assertEquals("Cărți is the plural form.", result.explanation)
    }

    @Test
    fun `micro check evaluates an incorrect option and still returns its explanation`() {
        val prompt = MicroCheckPrompt(
            question = "Which form means books?",
            options = listOf("carte", "cărți"),
            correctOptionIndex = 1,
            explanation = "Cărți is the plural form."
        )

        val result = EvaluateMicroCheckUseCase()(prompt, selectedOptionIndex = 0)

        assertTrue(result.isSelectionValid)
        assertFalse(result.isCorrect)
        assertEquals("Cărți is the plural form.", result.explanation)
    }

    @Test
    fun `micro check rejects missing and out of range selections`() {
        val prompt = MicroCheckPrompt(
            question = "Choose",
            options = listOf("one", "two"),
            correctOptionIndex = 0,
            explanation = "One is correct."
        )
        val useCase = EvaluateMicroCheckUseCase()

        listOf(null, -1, 2).forEach { selection ->
            val result = useCase(prompt, selection)

            assertFalse(result.isSelectionValid)
            assertFalse(result.isCorrect)
            assertEquals(null, result.explanation)
        }
    }

    @Test
    fun `lesson progress is bounded and safely handles empty lessons`() {
        val useCase = CalculateLessonProgressUseCase()

        assertEquals(0f, useCase(totalWords = 0, completedWords = 0), 0f)
        assertEquals(0.5f, useCase(totalWords = 4, completedWords = 2), 0f)
        assertEquals(1f, useCase(totalWords = 4, completedWords = 8), 0f)
        assertEquals(0f, useCase(totalWords = 4, completedWords = -2), 0f)
    }

    private class FakeBookmarkRepository : BookmarkRepository {
        private val bookmarks = mutableSetOf<Long>()

        override suspend fun isBookmarked(wordId: Long): Boolean = wordId in bookmarks

        override suspend fun setBookmarked(wordId: Long, bookmarked: Boolean) {
            if (bookmarked) bookmarks.add(wordId) else bookmarks.remove(wordId)
        }
    }
}
