package com.vatra.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vatra.data.WordProgress
import com.vatra.data.repository.WordProgressRepository
import kotlinx.coroutines.flow.Flow

class ReviewViewModel(private val repository: WordProgressRepository, private val userId: Long = 0) : ViewModel() {

    val dueForReview: Flow<List<WordProgress>> = repository.getDueForReview(userId, System.currentTimeMillis())

    companion object {
        fun getFactory(repository: WordProgressRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ReviewViewModel(repository) as T
                }
            }
        }
    }
}
