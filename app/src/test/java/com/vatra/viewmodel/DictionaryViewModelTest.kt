package com.vatra.viewmodel

import com.vatra.data.CaseEnum
import com.vatra.data.Gender
import com.vatra.data.Noun
import com.vatra.data.NumberEnum
import com.vatra.data.Person
import com.vatra.data.Verb
import com.vatra.data.fakes.FakeNounDao
import com.vatra.data.fakes.FakeVerbDao
import com.vatra.data.repository.NounRepository
import com.vatra.data.repository.VerbRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DictionaryViewModelTest {

    private lateinit var fakeNounDao: FakeNounDao
    private lateinit var fakeVerbDao: FakeVerbDao
    private lateinit var nounRepository: NounRepository
    private lateinit var verbRepository: VerbRepository
    private lateinit var viewModel: DictionaryViewModel

    private val nounSample = Noun(
        id = 1L,
        gender = Gender.FEMININE,
        forms = mapOf(CaseEnum.NOMINATIVE to mapOf(NumberEnum.SINGULAR to "casa")),
        exampleSentences = emptyList()
    )

    private val verbSample = Verb(
        id = 2L,
        infinitive = "a cânta",
        presentIndicative = mapOf(Person.FIRST to mapOf(NumberEnum.SINGULAR to "cânt")),
        exampleSentences = emptyList()
    )

    @Before
    fun setUp() {
        runBlocking {
            fakeNounDao = FakeNounDao()
            fakeVerbDao = FakeVerbDao()
            nounRepository = NounRepository(fakeNounDao)
            verbRepository = VerbRepository(fakeVerbDao)

            fakeNounDao.insert(nounSample)
            fakeVerbDao.insert(verbSample)

            viewModel = DictionaryViewModel(nounRepository, verbRepository)
        }
    }

    @Test
    fun `initial search results are empty`() {
        runBlocking {
            val results = viewModel.searchResults.first()
            assertTrue(results.isEmpty())
        }
    }

    @Test
    fun `onSearchQueryChange updates query and returns matching items`() {
        runBlocking {
            viewModel.onSearchQueryChange("casa")
            val resultsNoun = viewModel.searchResults.first()
            assertEquals(1, resultsNoun.size)
            assertTrue(resultsNoun.first() is Noun)

            viewModel.onSearchQueryChange("cânt")
            val resultsVerb = viewModel.searchResults.first()
            assertEquals(1, resultsVerb.size)
            assertTrue(resultsVerb.first() is Verb)
        }
    }

    @Test
    fun `blank search query returns empty list`() {
        runBlocking {
            viewModel.onSearchQueryChange("casa")
            viewModel.onSearchQueryChange("   ")
            val results = viewModel.searchResults.first()
            assertTrue(results.isEmpty())
        }
    }
}
