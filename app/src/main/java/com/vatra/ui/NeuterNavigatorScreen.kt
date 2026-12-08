package com.vatra.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun NeuterNavigatorScreen(neuterNavigatorViewModel: NeuterNavigatorViewModel = viewModel()) {
    val sentence by neuterNavigatorViewModel.currentSentence.collectAsState()

    val annotatedText = buildAnnotatedString {
        append(sentence.originalText)
        sentence.nouns.forEach { nounInfo ->
            val startIndex = sentence.originalText.indexOf(nounInfo.word)
            if (startIndex != -1) {
                addStyle(
                    style = SpanStyle(color = nounInfo.gender.color),
                    start = startIndex,
                    end = startIndex + nounInfo.word.length
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Neuter Navigator", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = "Nouns are color-coded by gender:", fontSize = 18.sp)
        Text(text = annotatedText, fontSize = 20.sp, modifier = Modifier.padding(top = 16.dp))

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = { neuterNavigatorViewModel.nextSentence() }) {
            Text("Next Sentence")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NeuterNavigatorScreenPreview() {
    NeuterNavigatorScreen()
}
