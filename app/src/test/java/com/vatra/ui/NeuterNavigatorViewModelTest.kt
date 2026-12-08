package com.vatra.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NeuterNavigatorViewModelTest {

    private lateinit var viewModel: NeuterNavigatorViewModel

    @Before
    fun setUp() {
        viewModel = NeuterNavigatorViewModel()
    }

    @Test
    fun `initial sentence has expected nouns and genders`() {
        val current = viewModel.currentSentence.value
        assertTrue(current.originalText.startsWith("Un băiat a văzut un tramvai"))
        assertEquals(6, current.nouns.size)

        val neuterNouns = current.nouns.filter { it.gender == Gender.NEUTER }
        assertEquals(3, neuterNouns.size)
        assertTrue(neuterNouns.map { it.word }.containsAll(listOf("tramvai", "scaun", "obiect")))
    }

    @Test
    fun `nextSentence cycles through sentences and wraps around`() {
        val initialText = viewModel.currentSentence.value.originalText

        viewModel.nextSentence()
        val secondSentence = viewModel.currentSentence.value
        assertEquals("Un prieten mi-a dat un sfat bun.", secondSentence.originalText)
        assertEquals(2, secondSentence.nouns.size)

        viewModel.nextSentence()
        assertEquals(initialText, viewModel.currentSentence.value.originalText)
    }
}
