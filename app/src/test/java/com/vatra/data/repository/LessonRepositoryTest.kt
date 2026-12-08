package com.vatra.data.repository

import com.vatra.data.Lesson
import com.vatra.data.LessonType
import com.vatra.data.fakes.FakeLessonDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LessonRepositoryTest {

    private lateinit var fakeDao: FakeLessonDao
    private lateinit var repository: LessonRepository

    private val lesson1 = Lesson(id = 1L, title = "Nouns 101", description = "Basic Nouns", lessonType = LessonType.NOUN, wordIds = listOf(1L, 2L))
    private val lesson2 = Lesson(id = 2L, title = "Verbs 101", description = "Basic Verbs", lessonType = LessonType.VERB, wordIds = listOf(10L))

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
    fun `getAllLessons returns all inserted lessons`() {
        runBlocking {
            val lessons = repository.getAllLessons().first()
            assertEquals(2, lessons.size)
        }
    }

    @Test
    fun `getLesson returns specific lesson by id`() {
        runBlocking {
            val lesson = repository.getLesson(1L).first()
            assertEquals("Nouns 101", lesson.title)
            assertEquals(LessonType.NOUN, lesson.lessonType)
        }
    }
}
