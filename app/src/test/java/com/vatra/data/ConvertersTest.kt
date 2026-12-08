package com.vatra.data

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ConvertersTest {

    private lateinit var converters: Converters

    @Before
    fun setUp() {
        converters = Converters()
    }

    @Test
    fun `test gender conversion`() {
        Gender.entries.forEach { gender ->
            val serialized = converters.fromGender(gender)
            assertEquals(gender.name, serialized)
            val deserialized = converters.toGender(serialized)
            assertEquals(gender, deserialized)
        }
    }

    @Test
    fun `test forms map conversion`() {
        val originalForms: Map<CaseEnum, Map<NumberEnum, String>> = mapOf(
            CaseEnum.NOMINATIVE to mapOf(
                NumberEnum.SINGULAR to "fată",
                NumberEnum.PLURAL to "fete"
            ),
            CaseEnum.GENITIVE to mapOf(
                NumberEnum.SINGULAR to "fetei",
                NumberEnum.PLURAL to "fetelor"
            )
        )

        val json = converters.fromForms(originalForms)
        val deserialized = converters.toForms(json)

        assertEquals(originalForms, deserialized)
    }

    @Test
    fun `test long list conversion`() {
        val originalList = listOf(10L, 20L, 30L, 100L)
        val json = converters.fromLongList(originalList)
        val deserialized = converters.toLongList(json)

        assertEquals(originalList, deserialized)
    }

    @Test
    fun `test empty long list conversion`() {
        val originalList = emptyList<Long>()
        val json = converters.fromLongList(originalList)
        val deserialized = converters.toLongList(json)

        assertEquals(originalList, deserialized)
    }

    @Test
    fun `test string list conversion`() {
        val originalList = listOf("Aceasta este o propoziție.", "Exemplu 2")
        val json = converters.fromStringList(originalList)
        val deserialized = converters.toStringList(json)

        assertEquals(originalList, deserialized)
    }

    @Test
    fun `test conjugations conversion`() {
        val originalConjugations: Map<Person, Map<NumberEnum, String>> = mapOf(
            Person.FIRST to mapOf(
                NumberEnum.SINGULAR to "merg",
                NumberEnum.PLURAL to "mergem"
            ),
            Person.SECOND to mapOf(
                NumberEnum.SINGULAR to "mergi",
                NumberEnum.PLURAL to "mergeți"
            ),
            Person.THIRD to mapOf(
                NumberEnum.SINGULAR to "merge",
                NumberEnum.PLURAL to "merg"
            )
        )

        val json = converters.fromConjugations(originalConjugations)
        val deserialized = converters.toConjugations(json)

        assertEquals(originalConjugations, deserialized)
    }
}
