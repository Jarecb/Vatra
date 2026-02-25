package com.vatra.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vatra.viewmodel.NeuterNavigatorViewModel

@Composable
fun NeuterNavigatorScreen(viewModel: NeuterNavigatorViewModel = viewModel()) {
    val noun by viewModel.noun.collectAsState()

    Column {
        GenderAwareText(noun = noun)
        Button(onClick = { viewModel.changeGender() }) {
            Text("Change Gender")
        }
    }
}
