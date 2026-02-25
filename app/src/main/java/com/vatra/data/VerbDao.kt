package com.vatra.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VerbDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(verb: Verb)

    @Query("SELECT * FROM verbs WHERE id = :id")
    fun getVerb(id: Long): Flow<Verb>

    @Query("SELECT * FROM verbs WHERE id IN (:ids)")
    fun getVerbs(ids: List<Long>): Flow<List<Verb>>

    @Query("SELECT * FROM verbs WHERE infinitive LIKE '%' || :query || '%'")
    fun searchVerbs(query: String): Flow<List<Verb>>
}
