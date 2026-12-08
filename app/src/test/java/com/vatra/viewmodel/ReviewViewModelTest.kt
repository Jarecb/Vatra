package com.vatra.viewmodel

import com.vatra.data.WordProgress
import com.vatra.data.fakes.FakeWordProgressDao
import com.vatra.data.repository.WordProgressRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ReviewViewModelTest {

    private lateinit var fakeDao: FakeWordProgressDao
    private lateinit var repository: WordProgressRepository

    @Before
    fun setUp() {
        fakeDao = FakeWordProgressDao()
        repository = WordProgressRepository(fakeDao)
    }

    @Test
    fun `dueForReview emits items due for current user`() {
        runBlocking {
            val dueItem = WordProgress(userId = 0L, nounId = 100L, nextReview = 0L) // Past timestamp
            fakeDao.upsert(dueItem)
        }

        val viewModel = ReviewViewModel(repository, userId = 0L)

        runBlocking {
            val items = viewModel.dueForReview.first()
            assertEquals(1, items.size)
            assertEquals(100L, items.first().nounId)
        }
    }
}
