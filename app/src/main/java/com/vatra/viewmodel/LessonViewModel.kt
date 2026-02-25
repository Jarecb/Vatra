package com.vatra.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vatra.data.Lesson
import com.vatra.data.repository.LessonRepository
import kotlinx.coroutines.flow.Flow

class LessonViewModel(private val repository: LessonRepository, private val lessonId: Long) : ViewModel() {

    val lesson: Flow<Lesson> = repository.getLesson(lessonId)

    companion object {
        fun getFactory(repository: LessonRepository, lessonId: Long): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LessonViewModel(repository, lessonId) as T
                }
            }
        }
    }
}
