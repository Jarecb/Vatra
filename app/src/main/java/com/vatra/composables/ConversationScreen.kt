package com.vatra.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vatra.di.GenerativeModelProvider
import com.vatra.net.GrammarSentinelService
import com.vatra.viewmodel.ConversationViewModel

@Composable
fun ConversationScreen(navController: NavController) {
    val generativeModel = GenerativeModelProvider.getGenerativeModel()
    val grammarService = GrammarSentinelService(generativeModel)
    val viewModel: ConversationViewModel = viewModel(factory = ConversationViewModel.getFactory(grammarService))
    val messages by viewModel.messages.collectAsState()
    var text by remember { mutableStateOf("") }

    Scaffold(
        topBar = { VatraAppBar(navController = navController, title = "Conversation") }
    ) {
        Column(modifier = Modifier.padding(it).padding(16.dp)) {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(messages) { message ->
                    Text(text = message.text)
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { viewModel.sendMessage(text) }) {
                    Text("Send")
                }
            }
        }
    }
}
