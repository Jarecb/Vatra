package com.vatra.data.repository

import com.vatra.data.WordProgress
import com.vatra.data.WordProgressDao
import kotlinx.coroutines.flow.Flow

class WordProgressRepository(private val wordProgressDao: WordProgressDao) {

    fun getProgressForUser(userId: Long): Flow<List<WordProgress>> {
        return wordProgressDao.getProgressForUser(userId)
    }

    fun getDueForReview(userId: Long, currentTime: Long): Flow<List<WordProgress>> {
        return wordProgressDao.getDueForReview(userId, currentTime)
    }

    suspend fun upsert(wordProgress: WordProgress) {
        wordProgressDao.upsert(wordProgress)
    }
}
