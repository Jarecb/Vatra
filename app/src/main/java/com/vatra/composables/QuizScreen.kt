package com.vatra.composables

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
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
fun QuizScreen(navController: NavController, lessonType: LessonType, wordIds: List<Long>) {
    val application = LocalContext.current.applicationContext as Application
    val database = AppDatabase.getDatabase(application)
    val nounRepository = NounRepository(database.nounDao())
    val verbRepository = VerbRepository(database.verbDao())
    val wordProgressRepository = WordProgressRepository(database.wordProgressDao())
    val srsAlgorithm = SrsAlgorithm()
    val viewModel: QuizViewModel = viewModel(
        factory = QuizViewModel.getFactory(
            nounRepository, verbRepository, wordProgressRepository, srsAlgorithm, lessonType, wordIds
        )
    )
    val questions by viewModel.questions.collectAsState()
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsState()
    val options by viewModel.options.collectAsState()
    val score by viewModel.score.collectAsState()
    val userAnswer by viewModel.userAnswer.collectAsState()
    var selectedOption by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { VatraAppBar(navController = navController, title = "Quiz") }
    ) {
        if (questions.isNotEmpty()) {
            val currentQuestion = questions[currentQuestionIndex]

            Column(
                modifier = Modifier.padding(it).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (currentQuestion is Noun) {
                            "What is the genitive of ${currentQuestion.forms.values.first().values.first()}?"
                        } else {
                            "What is the first person singular of ${(currentQuestion as Verb).infinitive}?"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                if (viewModel.lessonType == LessonType.NOUN) {
                    options.forEach { option ->
                        val correctForm = (currentQuestion as Noun).forms[CaseEnum.GENITIVE]?.get(NumberEnum.SINGULAR)

                        val buttonColors = when {
                            selectedOption == null -> ButtonDefaults.buttonColors()
                            option == correctForm -> ButtonDefaults.buttonColors(containerColor = Color.Green)
                            option == selectedOption && option != correctForm -> ButtonDefaults.buttonColors(containerColor = Color.Red)
                            else -> ButtonDefaults.buttonColors()
                        }
                        Button(
                            onClick = { if (selectedOption == null) selectedOption = option },
                            colors = buttonColors,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = option)
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = userAnswer,
                        onValueChange = { viewModel.onUserAnswerChange(it) },
                        label = { Text("Your answer") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { viewModel.answerQuestion() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Submit")
                    }
                }

                if (selectedOption != null) {
                    Button(
                        onClick = {
                            viewModel.answerQuestion(selectedOption!!)
                            selectedOption = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Next")
                    }
                }
                Text(text = "Score: $score", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
