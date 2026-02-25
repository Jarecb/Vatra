package com.vatra.composables

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vatra.data.AppDatabase
import com.vatra.data.CaseEnum
import com.vatra.data.LessonType
import com.vatra.data.Noun
import com.vatra.data.NumberEnum
import com.vatra.data.Verb
import com.vatra.data.repository.NounRepository
import com.vatra.data.repository.VerbRepository
import com.vatra.data.repository.WordProgressRepository
import com.vatra.srs.SrsAlgorithm
import com.vatra.viewmodel.QuizViewModel

@Composable
fun QuizScreen(lessonType: LessonType, wordIds: List<Long>) {
    val application = LocalContext.current.applicationContext as Application
    val database = AppDatabase.getDatabase(application)
    val nounRepository = NounRepository(database.nounDao())
    val verbRepository = VerbRepository(database.verbDao())
    val wordProgressRepository = WordProgressRepository(database.wordProgressDao())
    val srsAlgorithm = SrsAlgorithm()
    val viewModel: QuizViewModel = viewModel(
        factory = QuizViewModel.getFactory(
            nounRepository = nounRepository,
            verbRepository = verbRepository,
            wordProgressRepository = wordProgressRepository,
            srsAlgorithm = srsAlgorithm,
            lessonType = lessonType,
            wordIds = wordIds
        )
    )
    val questions by viewModel.questions.collectAsState()
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsState()
    val options by viewModel.options.collectAsState()
    val score by viewModel.score.collectAsState()
    var selectedOption by remember { mutableStateOf<String?>(null) }

    if (questions.isNotEmpty()) {
        val currentQuestion = questions[currentQuestionIndex]

        Column {
            if (currentQuestion is Noun) {
                val correctForm = currentQuestion.forms[CaseEnum.GENITIVE]?.get(NumberEnum.SINGULAR)
                Text(text = "What is the genitive of ${currentQuestion.forms.values.first().values.first()}?", style = MaterialTheme.typography.titleLarge)
                options.forEach { option ->
                    val buttonColors = when {
                        selectedOption == null -> ButtonDefaults.buttonColors()
                        option == correctForm -> ButtonDefaults.buttonColors(containerColor = Color.Green)
                        option == selectedOption && option != correctForm -> ButtonDefaults.buttonColors(containerColor = Color.Red)
                        else -> ButtonDefaults.buttonColors()
                    }
                    Button(
                        onClick = { if (selectedOption == null) selectedOption = option },
                        colors = buttonColors
                    ) {
                        Text(text = option)
                    }
                }
            } else if (currentQuestion is Verb) {
                val correctForm = currentQuestion.presentIndicative.values.first().values.first()
                Text(text = "What is the first person singular of ${currentQuestion.infinitive}?", style = MaterialTheme.typography.titleLarge)
                options.forEach { option ->
                    val buttonColors = when {
                        selectedOption == null -> ButtonDefaults.buttonColors()
                        option == correctForm -> ButtonDefaults.buttonColors(containerColor = Color.Green)
                        option == selectedOption && option != correctForm -> ButtonDefaults.buttonColors(containerColor = Color.Red)
                        else -> ButtonDefaults.buttonColors()
                    }
                    Button(
                        onClick = { if (selectedOption == null) selectedOption = option },
                        colors = buttonColors
                    ) {
                        Text(text = option)
                    }
                }
            }

            if (selectedOption != null) {
                Button(onClick = {
                    viewModel.answerQuestion(selectedOption!!)
                    selectedOption = null // Reset for next question
                }) {
                    Text("Next")
                }
            }
            Text(text = "Score: $score", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
