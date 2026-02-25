package com.vatra.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WordProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(wordProgress: WordProgress)

    @Query("SELECT * FROM word_progress WHERE userId = :userId")
    fun getProgressForUser(userId: Long): Flow<List<WordProgress>>

    @Query("SELECT * FROM word_progress WHERE userId = :userId AND nextReview <= :currentTime")
    fun getDueForReview(userId: Long, currentTime: Long): Flow<List<WordProgress>>
}
