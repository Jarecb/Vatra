package com.vatra.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vatra.net.GrammarSentinelService
import com.vatra.viewmodel.GrammarSentinelViewModel

@Composable
fun GrammarSentinelScreen() {
    val grammarService = GrammarSentinelService()
    val viewModel: GrammarSentinelViewModel = viewModel(factory = GrammarSentinelViewModel.getFactory(grammarService))
    val correction by viewModel.correction.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var text by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Enter a sentence") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.checkGrammar(text) },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Check Grammar")
        }

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(top = 8.dp))
        } else {
            Text(
                text = correction,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
