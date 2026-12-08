package com.vatra.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ListenEchoScreen(listenEchoViewModel: ListenEchoViewModel = viewModel()) {
    val challenge by listenEchoViewModel.currentChallenge.collectAsState()
    var spokenText by remember { mutableStateOf("") }
    val context = LocalContext.current

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data: Intent? = result.data
                val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                spokenText = results?.get(0) ?: ""
            }
        }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ro-RO")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now...")
                }
                speechRecognizerLauncher.launch(intent)
            } else {
                spokenText = "Permission denied"
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Listen & Echo", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = "Pronounce the phrase:", fontSize = 18.sp)
        Text(text = challenge.phrase, fontSize = 22.sp, modifier = Modifier.padding(vertical = 16.dp))

        // Placeholder for Waveform Matcher
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "[Waveform Matcher Placeholder]", fontSize = 16.sp)
        }

        Row {
            Button(onClick = {
                if (SpeechRecognizer.isRecognitionAvailable(context)) {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                } else {
                    spokenText = "Speech recognition not available"
                }
            }) {
                Text("Start Listening")
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(onClick = { listenEchoViewModel.nextChallenge() }) {
                Text("Next")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (spokenText.isNotEmpty()) {
            Text(text = "You said: $spokenText", fontSize = 20.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListenEchoScreenPreview() {
    ListenEchoScreen()
}
