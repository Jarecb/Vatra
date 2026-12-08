package com.vatra.data.repository

import com.vatra.data.WordProgress
import com.vatra.data.fakes.FakeWordProgressDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class WordProgressRepositoryTest {

    private lateinit var fakeDao: FakeWordProgressDao
    private lateinit var repository: WordProgressRepository

    @Before
    fun setUp() {
        fakeDao = FakeWordProgressDao()
        repository = WordProgressRepository(fakeDao)
    }

    @Test
    fun `upsert and getProgressForUser`() {
        runBlocking {
            val progress1 = WordProgress(userId = 1L, nounId = 100L, correctAnswers = 1, totalAnswers = 1)
            val progress2 = WordProgress(userId = 1L, nounId = 200L, correctAnswers = 2, totalAnswers = 2)
            val progressUser2 = WordProgress(userId = 2L, nounId = 100L, correctAnswers = 0, totalAnswers = 1)

            repository.upsert(progress1)
            repository.upsert(progress2)
            repository.upsert(progressUser2)

            val user1Progress = repository.getProgressForUser(1L).first()
            assertEquals(2, user1Progress.size)

            val user2Progress = repository.getProgressForUser(2L).first()
            assertEquals(1, user2Progress.size)
        }
    }

    @Test
    fun `getDueForReview returns items reviewable at current time`() {
        runBlocking {
            val pastTime = 1000L
            val futureTime = 5000L

            val dueProgress = WordProgress(userId = 1L, nounId = 1L, nextReview = pastTime)
            val futureProgress = WordProgress(userId = 1L, nounId = 2L, nextReview = futureTime)

            repository.upsert(dueProgress)
            repository.upsert(futureProgress)

            val dueItems = repository.getDueForReview(1L, currentTime = 2000L).first()
            assertEquals(1, dueItems.size)
            assertEquals(1L, dueItems.first().nounId)
        }
    }
}
