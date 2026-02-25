package com.vatra.composables

import android.Manifest
import android.app.Application
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vatra.viewmodel.SpeechRecognitionViewModel

@Composable
fun SpeechRecognitionScreen() {
    val application = LocalContext.current.applicationContext as Application
    val viewModel: SpeechRecognitionViewModel = viewModel(factory = SpeechRecognitionViewModel.getFactory(application))
    val recognizedText by viewModel.recognizedText.collectAsState()
    val isListening by viewModel.isListening.collectAsState()
    val waveform by viewModel.waveform.collectAsState()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                viewModel.startListening()
            }
        }
    )

    Column {
        WaveformCanvas(waveform = waveform)
        Button(onClick = { launcher.launch(Manifest.permission.RECORD_AUDIO) }) {
            Text(text = if (isListening) "Listening..." else "Start Listening")
        }
        Text(text = recognizedText)
    }
}
