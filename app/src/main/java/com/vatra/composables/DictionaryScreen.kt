package com.vatra.composables

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vatra.data.AppDatabase
import com.vatra.data.Noun
import com.vatra.data.Verb
import com.vatra.data.repository.NounRepository
import com.vatra.data.repository.VerbRepository
import com.vatra.viewmodel.DictionaryViewModel

@Composable
fun DictionaryScreen(navController: NavController) {
    val application = LocalContext.current.applicationContext as Application
    val database = AppDatabase.getDatabase(application)
    val nounRepository = NounRepository(database.nounDao())
    val verbRepository = VerbRepository(database.verbDao())
    val viewModel: DictionaryViewModel = viewModel(
        factory = DictionaryViewModel.getFactory(nounRepository, verbRepository)
    )
    val searchResults by viewModel.searchResults.collectAsState(initial = emptyList())

    Scaffold(
        topBar = { VatraAppBar(navController = navController, title = "Dictionary") }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            OutlinedTextField(
                value = "",
                onValueChange = { viewModel.onSearchQueryChange(it) },
                label = { Text("Search") },
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                items(searchResults) { result ->
                    when (result) {
                        is Noun -> Text(text = result.forms.values.first().values.first())
                        is Verb -> Text(text = result.infinitive)
                    }
                }
            }
        }
    }
}
