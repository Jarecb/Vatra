package com.vatra.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vatra.data.Lesson
import com.vatra.data.repository.LessonRepository
import kotlinx.coroutines.flow.Flow

class CourseViewModel(private val repository: LessonRepository) : ViewModel() {

    val lessons: Flow<List<Lesson>> = repository.getAllLessons()

    companion object {
        fun getFactory(repository: LessonRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CourseViewModel(repository) as T
                }
            }
        }
    }
}
