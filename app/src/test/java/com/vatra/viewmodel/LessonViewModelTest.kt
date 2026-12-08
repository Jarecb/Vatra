package com.vatra.viewmodel

import com.vatra.data.Lesson
import com.vatra.data.LessonType
import com.vatra.data.fakes.FakeLessonDao
import com.vatra.data.repository.LessonRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LessonViewModelTest {

    private lateinit var fakeDao: FakeLessonDao
    private lateinit var repository: LessonRepository

    private val lessonSample = Lesson(
        id = 5L,
        title = "Romanian Nouns",
        description = "Learn basic nouns",
        lessonType = LessonType.NOUN,
        wordIds = listOf(1L, 2L, 3L)
    )

    @Before
    fun setUp() {
        runBlocking {
            fakeDao = FakeLessonDao()
            repository = LessonRepository(fakeDao)
            fakeDao.insert(lessonSample)
        }
    }

    @Test
    fun `lesson flow emits correct lesson`() {
        val viewModel = LessonViewModel(repository, lessonId = 5L)

        runBlocking {
            val lesson = viewModel.lesson.first()
            assertEquals(5L, lesson.id)
            assertEquals("Romanian Nouns", lesson.title)
            assertEquals(LessonType.NOUN, lesson.lessonType)
        }
    }
}
