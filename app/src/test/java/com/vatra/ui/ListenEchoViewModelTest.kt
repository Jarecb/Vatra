package com.vatra.ui

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ListenEchoViewModelTest {

    private lateinit var viewModel: ListenEchoViewModel

    @Before
    fun setUp() {
        viewModel = ListenEchoViewModel()
    }

    @Test
    fun `initial challenge is Buna ziua`() {
        val current = viewModel.currentChallenge.value
        assertEquals("Buna ziua", current.phrase)
    }

    @Test
    fun `nextChallenge cycles through challenges and wraps around`() {
        viewModel.nextChallenge()
        assertEquals("Ce mai faci?", viewModel.currentChallenge.value.phrase)

        viewModel.nextChallenge()
        assertEquals("Mulțumesc", viewModel.currentChallenge.value.phrase)

        viewModel.nextChallenge()
        assertEquals("La revedere", viewModel.currentChallenge.value.phrase)

        viewModel.nextChallenge()
        assertEquals("Noroc", viewModel.currentChallenge.value.phrase)

        // Wraps around
        viewModel.nextChallenge()
        assertEquals("Buna ziua", viewModel.currentChallenge.value.phrase)
    }
}
