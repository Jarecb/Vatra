package com.vatra.viewmodel

import com.vatra.net.GrammarSentinelService
import com.vatra.util.MainDispatcherRule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class GrammarSentinelViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeGrammarSentinelService(
        private val sentenceResponse: String = "Correct",
        private val cratimaResponse: String = "Correct",
        private val shouldThrow: Boolean = false
    ) : GrammarSentinelService() {

        override suspend fun checkSentence(sentence: String): String {
            if (shouldThrow) throw RuntimeException("Network Error")
            return sentenceResponse
        }

        override suspend fun checkCratima(text: String): String {
            if (shouldThrow) throw RuntimeException("Network Error")
            return cratimaResponse
        }
    }

    private lateinit var viewModel: GrammarSentinelViewModel

    @Test
    fun `checkGrammar updates correction state with service response`() {
        val fakeService = FakeGrammarSentinelService(sentenceResponse = "Correct")
        viewModel = GrammarSentinelViewModel(fakeService)

        viewModel.checkGrammar("Un băiat este aici.")

        runBlocking {
            assertEquals("Correct", viewModel.correction.value)
            assertFalse(viewModel.isLoading.value)
        }
    }

    @Test
    fun `checkCratima updates correction state with service response`() {
        val fakeService = FakeGrammarSentinelService(cratimaResponse = "Incorrect: m-am dus\nExplanation: missing cratima")
        viewModel = GrammarSentinelViewModel(fakeService)

        viewModel.checkCratima("mam dus")

        runBlocking {
            assertEquals("Incorrect: m-am dus\nExplanation: missing cratima", viewModel.correction.value)
            assertFalse(viewModel.isLoading.value)
        }
    }

    @Test
    fun `checkGrammar handles exception cleanly`() {
        val fakeService = FakeGrammarSentinelService(shouldThrow = true)
        viewModel = GrammarSentinelViewModel(fakeService)

        viewModel.checkGrammar("Test error")

        runBlocking {
            assertEquals("Error: Network Error", viewModel.correction.value)
            assertFalse(viewModel.isLoading.value)
        }
    }
}
