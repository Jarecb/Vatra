package com.vatra.composables

import android.app.Application
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vatra.data.AppDatabase
import com.vatra.data.repository.LessonRepository
import com.vatra.viewmodel.CourseViewModel

@Composable
fun CourseScreen() {
    val application = LocalContext.current.applicationContext as Application
    val database = AppDatabase.getDatabase(application)
    val repository = LessonRepository(database.lessonDao())
    val viewModel: CourseViewModel = viewModel(factory = CourseViewModel.getFactory(repository))
    val lessons by viewModel.lessons.collectAsState(initial = emptyList())

    LazyColumn {
        items(lessons) { lesson ->
            Text(text = lesson.title)
        }
    }
}
