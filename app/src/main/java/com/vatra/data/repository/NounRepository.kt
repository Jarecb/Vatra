package com.vatra.data.repository

import com.vatra.data.Noun
import com.vatra.data.NounDao
import kotlinx.coroutines.flow.Flow

class NounRepository(private val nounDao: NounDao) {

    fun getNoun(id: Long): Flow<Noun> {
        return nounDao.getNoun(id)
    }

    fun getNouns(ids: List<Long>): Flow<List<Noun>> {
        return nounDao.getNouns(ids)
    }

    fun searchNouns(query: String): Flow<List<Noun>> {
        return nounDao.searchNouns(query)
    }
}
