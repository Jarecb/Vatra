package com.vatra.composables

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vatra.data.AppDatabase
import com.vatra.data.CaseEnum
import com.vatra.data.NumberEnum
import com.vatra.data.repository.NounRepository
import com.vatra.viewmodel.WordMorpherViewModel

@Composable
fun WordMorpherScreen() {
    val application = LocalContext.current.applicationContext as Application
    val database = AppDatabase.getDatabase(application)
    val repository = NounRepository(database.nounDao())
    val viewModel: WordMorpherViewModel = viewModel(factory = WordMorpherViewModel.getFactory(repository))
    val transformedText by viewModel.transformedText.collectAsState()

    Column {
        MorphingTextView(text = transformedText)

        Row {
            Button(onClick = { viewModel.setCase(CaseEnum.NOMINATIVE) }) {
                Text("Nominative")
            }
            Button(onClick = { viewModel.setCase(CaseEnum.GENITIVE) }) {
                Text("Genitive")
            }
            Button(onClick = { viewModel.setCase(CaseEnum.VOCATIVE) }) {
                Text("Vocative")
            }
        }

        Row {
            Button(onClick = { viewModel.setNumber(NumberEnum.SINGULAR) }) {
                Text("Singular")
            }
            Button(onClick = { viewModel.setNumber(NumberEnum.PLURAL) }) {
                Text("Plural")
            }
        }
    }
}
