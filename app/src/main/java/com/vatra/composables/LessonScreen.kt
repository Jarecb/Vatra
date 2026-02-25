package com.vatra.composables

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.vatra.data.repository.NounRepository
import com.vatra.data.repository.VerbRepository
import com.vatra.navigation.NavGraph
import com.vatra.viewmodel.LessonViewModel

@Composable
fun LessonScreen(navController: NavController, lessonId: Long) {
    val application = LocalContext.current.applicationContext as Application
    val database = AppDatabase.getDatabase(application)
    val lessonRepository = LessonRepository(database.lessonDao())
    val nounRepository = NounRepository(database.nounDao())
    val verbRepository = VerbRepository(database.verbDao())
    val viewModel: LessonViewModel = viewModel(factory = LessonViewModel.getFactory(lessonRepository, lessonId))
    val lesson by viewModel.lesson.collectAsState(initial = null)
    val nouns by nounRepository.getNouns(lesson?.wordIds ?: emptyList()).collectAsState(initial = emptyList())
    val verbs by verbRepository.getVerbs(lesson?.wordIds ?: emptyList()).collectAsState(initial = emptyList())

    Scaffold(
        topBar = { VatraAppBar(navController = navController, title = lesson?.title ?: "Lesson") }
    ) { paddingValues ->
        lesson?.let { lessonData ->
            Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
                Text(text = lessonData.description, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 8.dp))
                Button(onClick = {
                    val wordIdsJson = Gson().toJson(lessonData.wordIds)
                    navController.navigate("${NavGraph.QUIZ_SCREEN}/${lessonData.lessonType}/$wordIdsJson")
                }) {
                    Text("Start Quiz")
                }
                if (lessonData.lessonType == LessonType.NOUN) {
                    LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                        items(nouns) { noun ->
                            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                Text(text = "${noun.forms.values.first().values.first()}:", style = MaterialTheme.typography.titleMedium)
                                noun.exampleSentences.forEach { sentence ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = sentence, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 8.dp).weight(1f))
                                        TextButton(onClick = { navController.navigate("${NavGraph.GRAMMAR_SENTINEL_SCREEN}?sentence=$sentence") }) {
                                            Text("Tell me more")
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                        items(verbs) { verb ->
                            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                Text(text = "${verb.infinitive}:", style = MaterialTheme.typography.titleMedium)
                                verb.exampleSentences.forEach { sentence ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = sentence, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 8.dp).weight(1f))
                                        TextButton(onClick = { navController.navigate("${NavGraph.GRAMMAR_SENTINEL_SCREEN}?sentence=$sentence") }) {
                                            Text("Tell me more")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
