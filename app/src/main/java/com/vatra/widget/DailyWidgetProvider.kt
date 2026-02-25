package com.vatra.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.vatra.MainActivity
import com.vatra.R
import com.vatra.data.AppDatabase
import com.vatra.data.repository.WordProgressRepository
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DailyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            val workRequest = OneTimeWorkRequestBuilder<WidgetUpdateWorker>().build()
            WorkManager.getInstance(context).enqueue(workRequest)

            // Also update the widget immediately
            CoroutineScope(Dispatchers.IO).launch {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }
}

suspend fun updateAppWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int
) {
    val database = AppDatabase.getDatabase(context)
    val repository = WordProgressRepository(database.wordProgressDao())
    val dueForReview = repository.getDueForReview(0, System.currentTimeMillis()).first()
    val reviewCount = dueForReview.size

    val views = RemoteViews(context.packageName, R.layout.daily_widget)
    views.setTextViewText(R.id.widget_review_count, "$reviewCount words to review")

    val nounIds = dueForReview.map { it.nounId }
    val nounIdsJson = Gson().toJson(nounIds)

    val intent = Intent(context, MainActivity::class.java).apply {
        putExtra("destination", "quiz/$nounIdsJson")
    }
    val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    views.setOnClickPendingIntent(R.id.widget_review_button, pendingIntent)

    appWidgetManager.updateAppWidget(appWidgetId, views)
}
