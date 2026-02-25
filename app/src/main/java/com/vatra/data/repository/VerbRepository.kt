package com.vatra.data.repository

import com.vatra.data.Verb
import com.vatra.data.VerbDao
import kotlinx.coroutines.flow.Flow

class VerbRepository(private val verbDao: VerbDao) {

    fun getVerb(id: Long): Flow<Verb> {
        return verbDao.getVerb(id)
    }

    fun getVerbs(ids: List<Long>): Flow<List<Verb>> {
        return verbDao.getVerbs(ids)
    }

    fun searchVerbs(query: String): Flow<List<Verb>> {
        return verbDao.searchVerbs(query)
    }
}
