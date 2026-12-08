package com.vatra.viewmodel

import com.vatra.data.CaseEnum
import com.vatra.data.Gender
import com.vatra.data.Noun
import com.vatra.data.NumberEnum
import com.vatra.data.fakes.FakeNounDao
import com.vatra.data.repository.NounRepository
import com.vatra.util.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class WordMorpherViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeNounDao: FakeNounDao
    private lateinit var repository: NounRepository
    private lateinit var viewModel: WordMorpherViewModel

    private val sampleNoun = Noun(
        id = 1L,
        gender = Gender.FEMININE,
        forms = mapOf(
            CaseEnum.NOMINATIVE to mapOf(
                NumberEnum.SINGULAR to "fată",
                NumberEnum.PLURAL to "fete"
            ),
            CaseEnum.GENITIVE to mapOf(
                NumberEnum.SINGULAR to "fetei",
                NumberEnum.PLURAL to "fetelor"
            )
        ),
        exampleSentences = listOf("O fată citește.")
    )

    @Before
    fun setUp() {
        runBlocking {
            fakeNounDao = FakeNounDao()
            repository = NounRepository(fakeNounDao)
            fakeNounDao.insert(sampleNoun)

            viewModel = WordMorpherViewModel(repository)
        }
    }

    @Test
    fun `initial state loads noun with id 1`() {
        runBlocking {
            val noun = viewModel.noun.first { it != null }
            assertNotNull(noun)
            assertEquals("fată", noun?.forms?.get(CaseEnum.NOMINATIVE)?.get(NumberEnum.SINGULAR))
            assertEquals(CaseEnum.NOMINATIVE, viewModel.case.value)
            assertEquals(NumberEnum.SINGULAR, viewModel.number.value)
        }
    }

    @Test
    fun `setCase updates case state`() {
        viewModel.setCase(CaseEnum.GENITIVE)
        assertEquals(CaseEnum.GENITIVE, viewModel.case.value)
    }

    @Test
    fun `setNumber updates number state`() {
        viewModel.setNumber(NumberEnum.PLURAL)
        assertEquals(NumberEnum.PLURAL, viewModel.number.value)
    }
}
