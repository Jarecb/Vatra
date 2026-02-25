package com.vatra.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NounDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(noun: Noun)

    @Query("SELECT * FROM nouns WHERE id = :id")
    fun getNoun(id: Long): Flow<Noun>

    @Query("SELECT * FROM nouns WHERE id IN (:ids)")
    fun getNouns(ids: List<Long>): Flow<List<Noun>>

    @Query("SELECT * FROM nouns WHERE forms LIKE '%' || :query || '%'")
    fun searchNouns(query: String): Flow<List<Noun>>
}
