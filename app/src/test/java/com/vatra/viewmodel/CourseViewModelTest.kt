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

class CourseViewModelTest {

    private lateinit var fakeDao: FakeLessonDao
    private lateinit var repository: LessonRepository

    private val lesson1 = Lesson(id = 1L, title = "Lesson 1", description = "Desc 1", lessonType = LessonType.NOUN, wordIds = listOf(1L))
    private val lesson2 = Lesson(id = 2L, title = "Lesson 2", description = "Desc 2", lessonType = LessonType.VERB, wordIds = listOf(2L))

    @Before
    fun setUp() {
        runBlocking {
            fakeDao = FakeLessonDao()
            repository = LessonRepository(fakeDao)
            fakeDao.insert(lesson1)
            fakeDao.insert(lesson2)
        }
    }

    @Test
    fun `lessons flow emits all lessons`() {
        val viewModel = CourseViewModel(repository)

        runBlocking {
            val lessons = viewModel.lessons.first()
            assertEquals(2, lessons.size)
        }
    }
}
