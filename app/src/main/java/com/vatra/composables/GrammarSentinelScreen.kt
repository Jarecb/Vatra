package com.vatra.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vatra.di.GenerativeModelProvider
import com.vatra.net.GrammarSentinelService
import com.vatra.viewmodel.GrammarSentinelViewModel

@Composable
fun GrammarSentinelScreen(navController: NavController, sentence: String?) {
    val generativeModel = GenerativeModelProvider.getGenerativeModel()
    val grammarService = GrammarSentinelService(generativeModel)
    val viewModel: GrammarSentinelViewModel = viewModel(factory = GrammarSentinelViewModel.getFactory(grammarService))
    val correction by viewModel.correction.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var text by remember { mutableStateOf(sentence ?: "") }

    if (sentence != null) {
        LaunchedEffect(sentence) {
            viewModel.checkGrammar(sentence)
        }
    }

    Scaffold(
        topBar = { VatraAppBar(navController = navController, title = "Grammar Sentinel") }
    ) {
        Column(
            modifier = Modifier.padding(it).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Enter a sentence") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { viewModel.checkGrammar(text) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Check Grammar (Dative/Accusative)")
            }

            Button(
                onClick = { viewModel.checkCratima(text) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Check Cratima (Hyphenation/Elision)")
            }

            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Text(text = correction)
            }
        }
    }
}
