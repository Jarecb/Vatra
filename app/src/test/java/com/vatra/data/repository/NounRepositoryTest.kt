package com.vatra.data.repository

import com.vatra.data.CaseEnum
import com.vatra.data.Gender
import com.vatra.data.Noun
import com.vatra.data.NumberEnum
import com.vatra.data.fakes.FakeNounDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class NounRepositoryTest {

    private lateinit var fakeDao: FakeNounDao
    private lateinit var repository: NounRepository

    private val sampleNoun1 = Noun(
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

    private val sampleNoun2 = Noun(
        id = 2L,
        gender = Gender.MASCULINE,
        forms = mapOf(
            CaseEnum.NOMINATIVE to mapOf(
                NumberEnum.SINGULAR to "băiat",
                NumberEnum.PLURAL to "băieți"
            )
        ),
        exampleSentences = listOf("Un băiat aleargă.")
    )

    @Before
    fun setUp() {
        runBlocking {
            fakeDao = FakeNounDao()
            repository = NounRepository(fakeDao)

            fakeDao.insert(sampleNoun1)
            fakeDao.insert(sampleNoun2)
        }
    }

    @Test
    fun `getNoun returns single noun by id`() {
        runBlocking {
            val noun = repository.getNoun(1L).first()
            assertEquals("fată", noun.forms[CaseEnum.NOMINATIVE]?.get(NumberEnum.SINGULAR))
            assertEquals(Gender.FEMININE, noun.gender)
        }
    }

    @Test
    fun `getNouns returns list of nouns by ids`() {
        runBlocking {
            val nouns = repository.getNouns(listOf(1L, 2L)).first()
            assertEquals(2, nouns.size)
            assertEquals(listOf(1L, 2L), nouns.map { it.id })
        }
    }

    @Test
    fun `searchNouns returns matching nouns`() {
        runBlocking {
            val searchResults = repository.searchNouns("băiat").first()
            assertEquals(1, searchResults.size)
            assertEquals(2L, searchResults.first().id)
        }
    }
}
