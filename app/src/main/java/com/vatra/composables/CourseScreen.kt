package com.vatra.composables

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.gson.Gson
import com.vatra.data.AppDatabase
import com.vatra.data.LessonType
import com.vatra.data.repository.LessonRepository
import com.vatra.data.repository.WordProgressRepository
import com.vatra.viewmodel.CourseViewModel
import com.vatra.viewmodel.ReviewViewModel

@Composable
fun CourseScreen(navController: NavController) {
    val application = LocalContext.current.applicationContext as Application
    val database = AppDatabase.getDatabase(application)
    val lessonRepository = LessonRepository(database.lessonDao())
    val wordProgressRepository = WordProgressRepository(database.wordProgressDao())
    val courseViewModel: CourseViewModel = viewModel(factory = CourseViewModel.getFactory(lessonRepository))
    val reviewViewModel: ReviewViewModel = viewModel(factory = ReviewViewModel.getFactory(wordProgressRepository))
    val lessons by courseViewModel.lessons.collectAsState(initial = emptyList())
    val dueForReview by reviewViewModel.dueForReview.collectAsState(initial = emptyList())

    Column(modifier = Modifier.padding(8.dp)) {
        Button(onClick = {
            val nounIds = dueForReview.map { it.nounId }
            if (nounIds.isNotEmpty()) {
                val nounIdsJson = Gson().toJson(nounIds)
                navController.navigate("quiz/${LessonType.NOUN}/$nounIdsJson")
            }
        }) {
            Text("Review (${dueForReview.size})")
        }
        LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
            items(lessons) { lesson ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { navController.navigate("lesson/${lesson.id}") }
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (lesson.lessonType == LessonType.NOUN) Icons.Default.MenuBook else Icons.Default.RecordVoiceOver,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                        Column {
                            Text(text = lesson.title, style = MaterialTheme.typography.titleMedium)
                            Text(text = lesson.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                            LinearProgressIndicator(
                                progress = { 0.5f }, // In a real app, you would calculate the progress
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
