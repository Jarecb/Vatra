package com.vatra.data.repository

import com.vatra.data.NumberEnum
import com.vatra.data.Person
import com.vatra.data.Verb
import com.vatra.data.fakes.FakeVerbDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class VerbRepositoryTest {

    private lateinit var fakeDao: FakeVerbDao
    private lateinit var repository: VerbRepository

    private val sampleVerb = Verb(
        id = 10L,
        infinitive = "a merge",
        presentIndicative = mapOf(
            Person.FIRST to mapOf(
                NumberEnum.SINGULAR to "merg",
                NumberEnum.PLURAL to "mergem"
            )
        ),
        exampleSentences = listOf("Eu merg la școală.")
    )

    @Before
    fun setUp() {
        runBlocking {
            fakeDao = FakeVerbDao()
            repository = VerbRepository(fakeDao)
            fakeDao.insert(sampleVerb)
        }
    }

    @Test
    fun `getVerb returns verb by id`() {
        runBlocking {
            val verb = repository.getVerb(10L).first()
            assertEquals("a merge", verb.infinitive)
            assertEquals("merg", verb.presentIndicative[Person.FIRST]?.get(NumberEnum.SINGULAR))
        }
    }

    @Test
    fun `getVerbs returns list of verbs by ids`() {
        runBlocking {
            val verbs = repository.getVerbs(listOf(10L)).first()
            assertEquals(1, verbs.size)
            assertEquals(10L, verbs.first().id)
        }
    }

    @Test
    fun `searchVerbs returns matching verbs`() {
        runBlocking {
            val searchResults = repository.searchVerbs("merge").first()
            assertEquals(1, searchResults.size)
            assertEquals("a merge", searchResults.first().infinitive)
        }
    }
}
