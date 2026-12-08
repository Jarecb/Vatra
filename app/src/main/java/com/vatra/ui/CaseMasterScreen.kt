package com.vatra.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CaseMasterScreen(caseMasterViewModel: CaseMasterViewModel = viewModel()) {
    val uiState by caseMasterViewModel.uiState.collectAsState()

    val sentence = buildAnnotatedString {
        append(uiState.sentenceStart)
        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
            append(uiState.noun.variations[uiState.currentCase] ?: "")
        }
        append(uiState.sentenceEnd)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Case Master", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(32.dp))

        Text(text = sentence, fontSize = 22.sp, modifier = Modifier.padding(bottom = 32.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Case:", fontSize = 18.sp)
            Slider(
                value = caseMasterViewModel.getSliderPositionForCase(uiState.currentCase),
                onValueChange = { caseMasterViewModel.onCaseSliderChanged(it) },
                valueRange = 0f..2f, // Corresponds to the 3 cases
                steps = 1, // 2 steps for 3 values
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
            )
        }

        Text(
            text = uiState.currentCase.name,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CaseMasterScreenPreview() {
    CaseMasterScreen()
}
