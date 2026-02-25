package com.vatra.data.repository

import com.vatra.data.Lesson
import com.vatra.data.LessonDao
import kotlinx.coroutines.flow.Flow

class LessonRepository(private val lessonDao: LessonDao) {

    fun getAllLessons(): Flow<List<Lesson>> {
        return lessonDao.getAllLessons()
    }

    fun getLesson(lessonId: Long): Flow<Lesson> {
        return lessonDao.getLesson(lessonId)
    }
}
