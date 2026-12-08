package com.vatra.viewmodel

import com.vatra.data.CaseEnum
import com.vatra.data.Gender
import com.vatra.data.LessonType
import com.vatra.data.Noun
import com.vatra.data.NumberEnum
import com.vatra.data.Person
import com.vatra.data.Verb
import com.vatra.data.fakes.FakeNounDao
import com.vatra.data.fakes.FakeVerbDao
import com.vatra.data.fakes.FakeWordProgressDao
import com.vatra.data.repository.NounRepository
import com.vatra.data.repository.VerbRepository
import com.vatra.data.repository.WordProgressRepository
import com.vatra.srs.SrsAlgorithm
import com.vatra.util.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class QuizViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeNounDao: FakeNounDao
    private lateinit var fakeVerbDao: FakeVerbDao
    private lateinit var fakeProgressDao: FakeWordProgressDao
    private lateinit var nounRepository: NounRepository
    private lateinit var verbRepository: VerbRepository
    private lateinit var progressRepository: WordProgressRepository
    private lateinit var srsAlgorithm: SrsAlgorithm

    private val noun1 = Noun(
        id = 1L,
        gender = Gender.FEMININE,
        forms = mapOf(
            CaseEnum.NOMINATIVE to mapOf(NumberEnum.SINGULAR to "fată", NumberEnum.PLURAL to "fete"),
            CaseEnum.GENITIVE to mapOf(NumberEnum.SINGULAR to "fetei", NumberEnum.PLURAL to "fetelor")
        ),
        exampleSentences = emptyList()
    )

    private val verb1 = Verb(
        id = 10L,
        infinitive = "a merge",
        presentIndicative = mapOf(Person.FIRST to mapOf(NumberEnum.SINGULAR to "merg")),
        exampleSentences = emptyList()
    )

    @Before
    fun setUp() {
        runBlocking {
            fakeNounDao = FakeNounDao()
            fakeVerbDao = FakeVerbDao()
            fakeProgressDao = FakeWordProgressDao()

            nounRepository = NounRepository(fakeNounDao)
            verbRepository = VerbRepository(fakeVerbDao)
            progressRepository = WordProgressRepository(fakeProgressDao)
            srsAlgorithm = SrsAlgorithm()

            fakeNounDao.insert(noun1)
            fakeVerbDao.insert(verb1)
        }
    }

    @Test
    fun `quiz loads noun questions and generates options`() {
        runBlocking {
            val viewModel = QuizViewModel(
                nounRepository = nounRepository,
                verbRepository = verbRepository,
                wordProgressRepository = progressRepository,
                srsAlgorithm = srsAlgorithm,
                lessonType = LessonType.NOUN,
                wordIds = listOf(1L)
            )

            val questions = viewModel.questions.first { it.isNotEmpty() }
            assertEquals(1, questions.size)

            val options = viewModel.options.first { it.isNotEmpty() }
            assertTrue(options.contains("fetei"))
        }
    }

    @Test
    fun `answering noun question correctly increases score and saves progress`() {
        runBlocking {
            val viewModel = QuizViewModel(
                nounRepository = nounRepository,
                verbRepository = verbRepository,
                wordProgressRepository = progressRepository,
                srsAlgorithm = srsAlgorithm,
                lessonType = LessonType.NOUN,
                wordIds = listOf(1L)
            )

            viewModel.questions.first { it.isNotEmpty() }
            viewModel.answerQuestion(selectedOption = "fetei")

            assertEquals(1, viewModel.score.value)

            val savedProgress = progressRepository.getProgressForUser(0L).first()
            assertEquals(1, savedProgress.size)
            assertEquals(1, savedProgress.first().correctAnswers)
        }
    }

    @Test
    fun `answering verb question updates user answer and score`() {
        runBlocking {
            val viewModel = QuizViewModel(
                nounRepository = nounRepository,
                verbRepository = verbRepository,
                wordProgressRepository = progressRepository,
                srsAlgorithm = srsAlgorithm,
                lessonType = LessonType.VERB,
                wordIds = listOf(10L)
            )

            viewModel.questions.first { it.isNotEmpty() }

            viewModel.onUserAnswerChange("merg")
            assertEquals("merg", viewModel.userAnswer.value)

            viewModel.answerQuestion()
            assertEquals(1, viewModel.score.value)
        }
    }
}
