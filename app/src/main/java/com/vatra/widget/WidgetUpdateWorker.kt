package com.vatra.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vatra.data.AppDatabase
import com.vatra.data.repository.WordProgressRepository
import kotlinx.coroutines.flow.first

class WidgetUpdateWorker(appContext: Context, workerParams: WorkerParameters) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = WordProgressRepository(database.wordProgressDao())
        val dueForReview = repository.getDueForReview(0, System.currentTimeMillis()).first()

        // In a real app, you would update the widget here

        return Result.success()
    }
}
