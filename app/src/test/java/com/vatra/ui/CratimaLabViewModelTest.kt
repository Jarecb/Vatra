package com.vatra.ui

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CratimaLabViewModelTest {

    private lateinit var viewModel: CratimaLabViewModel

    @Before
    fun setUp() {
        viewModel = CratimaLabViewModel()
    }

    @Test
    fun `initial challenge is first in list`() {
        val current = viewModel.currentChallenge.value
        assertEquals("Mamdus la piata.", current.squished)
        assertEquals("M-am dus la piață.", current.correct)
    }

    @Test
    fun `nextChallenge advances to next challenge and wraps around`() {
        viewModel.nextChallenge()
        assertEquals("Ceas vazut acolo?", viewModel.currentChallenge.value.squished)

        viewModel.nextChallenge()
        assertEquals("Nare niciun ban.", viewModel.currentChallenge.value.squished)

        viewModel.nextChallenge()
        assertEquals("Lam vazut ieri.", viewModel.currentChallenge.value.squished)

        viewModel.nextChallenge()
        assertEquals("Sal suni maine.", viewModel.currentChallenge.value.squished)

        // Wraps around
        viewModel.nextChallenge()
        assertEquals("Mamdus la piata.", viewModel.currentChallenge.value.squished)
    }
}
