package com.vatra.content

import com.vatra.data.CaseEnum
import com.vatra.data.Gender
import com.vatra.data.NumberEnum
import com.vatra.data.Person
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentMapperTest {
    private val mapper = ContentMapper()

    @Test
    fun mapsLessonMetadataGoalsSpotlightsAndMicroChecks() {
        val lessons = mapper.mapLessons(
            """
            [{
              "id": 1,
              "title": "Greetings",
              "description": "A first lesson",
              "lessonType": "NOUN",
              "wordIds": [1],
              "cefrLevel": "A1",
              "estimatedMinutes": 8,
              "learningGoals": ["Recognize greetings"],
              "grammarSpotlights": ["Definite articles"],
              "microChecks": [{
                "id": "article-check",
                "prompt": "Choose the article",
                "options": [
                  {"id": "a", "text": "fata"},
                  {"id": "b", "text": "fată"}
                ],
                "correctOptionId": "b",
                "explanation": "The nominative form is fată."
              }]
            }]
            """.trimIndent()
        )

        assertEquals("A1", lessons.single().cefrLevel)
        assertEquals(8, lessons.single().estimatedMinutes)
        assertEquals(listOf("Recognize greetings"), lessons.single().learningGoals)
        assertEquals(listOf("Definite articles"), lessons.single().grammarSpotlights)
        assertEquals("b", lessons.single().microChecks.single().correctOptionId)
        assertEquals("The nominative form is fată.", lessons.single().microChecks.single().explanation)
    }

    @Test
    fun missingOptionalLessonFieldsDefaultToEmptyOrNull() {
        val lesson = mapper.mapLessons(
            """[{"id":1,"title":"Legacy","description":"Old lesson","lessonType":"NOUN","wordIds":[]}]"""
        ).single()

        assertEquals(null, lesson.cefrLevel)
        assertEquals(null, lesson.estimatedMinutes)
        assertTrue(lesson.learningGoals.isEmpty())
        assertTrue(lesson.grammarSpotlights.isEmpty())
        assertTrue(lesson.microChecks.isEmpty())
    }

    @Test
    fun mapsGlossesAndProvidesLemmaWhenNounInflectionsAreMissing() {
        val noun = mapper.mapNouns(
            """
            [{
              "id": 1,
              "lemma": "fată",
              "englishGloss": "girl",
              "gender": "FEMININE",
              "exampleSentences": ["Fata citește."],
              "forms": {
                "GENITIVE": {"SINGULAR": "fetei"},
                "VOCATIVE": {"SINGULAR": " "}
              }
            }]
            """.trimIndent()
        ).single()

        assertEquals("girl", noun.englishGloss)
        assertEquals(Gender.FEMININE, noun.gender)
        assertEquals("fată", noun.forms[CaseEnum.NOMINATIVE]?.get(NumberEnum.SINGULAR))
        assertEquals("fetei", noun.forms[CaseEnum.GENITIVE]?.get(NumberEnum.SINGULAR))
        assertTrue(noun.forms[CaseEnum.VOCATIVE].isNullOrEmpty())
        assertEquals("fată", noun.toEntity().forms[CaseEnum.NOMINATIVE]?.get(NumberEnum.SINGULAR))
    }

    @Test
    fun emptyNounInflectionMapStillProvidesAUsableLemma() {
        val noun = mapper.mapNouns(
            """[{"id":1,"lemma":"fată","gender":"FEMININE","forms":{}}]"""
        ).single()

        assertEquals(
            mapOf(CaseEnum.NOMINATIVE to mapOf(NumberEnum.SINGULAR to "fată")),
            noun.forms
        )
    }

    @Test
    fun missingVerbInflectionsAreSafeAndBlankFormsAreDiscarded() {
        val verbs = mapper.mapVerbs(
            """
            [
              {"id":1,"infinitive":"a fi","englishGloss":"to be"},
              {
                "id":2,
                "infinitive":"a avea",
                "englishGloss":"to have",
                "presentIndicative":{
                  "FIRST":{"SINGULAR":"am","PLURAL":" "},
                  "SECOND":{"SINGULAR":""}
                }
              }
            ]
            """.trimIndent()
        )

        assertEquals("to be", verbs[0].englishGloss)
        assertTrue(verbs[0].presentIndicative.isEmpty())
        assertEquals("am", verbs[1].presentIndicative[Person.FIRST]?.get(NumberEnum.SINGULAR))
        assertTrue(verbs[1].presentIndicative[Person.FIRST]?.containsKey(NumberEnum.PLURAL) == false)
        assertTrue(verbs[1].presentIndicative[Person.SECOND].isNullOrEmpty())
    }

    @Test
    fun rejectsMicroCheckWithUnknownCorrectOption() {
        val invalidLesson = """
            [{
              "id":1,"title":"Check","description":"Invalid check","lessonType":"NOUN","wordIds":[],
              "microChecks":[{
                "id":"check","prompt":"Pick","options":[
                  {"id":"a","text":"one"},{"id":"b","text":"two"}
                ],
                "correctOptionId":"missing","explanation":"Explanation"
              }]
            }]
        """.trimIndent()

        val error = runCatching { mapper.mapLessons(invalidLesson) }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }
}
