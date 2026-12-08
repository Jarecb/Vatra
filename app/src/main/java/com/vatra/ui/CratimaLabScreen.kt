package com.vatra.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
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
fun CratimaLabScreen(cratimaLabViewModel: CratimaLabViewModel = viewModel()) {
    val challenge by cratimaLabViewModel.currentChallenge.collectAsState()
    var userAnswer by remember { mutableStateOf("") }
    var isCorrect by remember { mutableStateOf<Boolean?>(null) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "The Cratimă Lab", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = "Repair the sentence:", fontSize = 18.sp)
        Text(text = challenge.squished, fontSize = 22.sp, modifier = Modifier.padding(vertical = 16.dp))

        OutlinedTextField(
            value = userAnswer,
            onValueChange = { userAnswer = it },
            label = { Text("Your answer") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row {
            Button(onClick = {
                isCorrect = userAnswer.trim() == challenge.correct
                if (isCorrect == true) {
                    vibrate(context)
                }
            }) {
                Text("Check Answer")
            }
            if (isCorrect == true) {
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = {
                    cratimaLabViewModel.nextChallenge()
                    userAnswer = ""
                    isCorrect = null
                }) {
                    Text("Next")
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (isCorrect != null) {
            if (isCorrect == false) {
                Text(
                    text = "Try again. The correct answer is: ${challenge.correct}",
                    fontSize = 16.sp,
                    color = androidx.compose.ui.graphics.Color.Red
                )
            } else {
                Text(
                    text = "Correct!",
                    fontSize = 20.sp,
                    color = androidx.compose.ui.graphics.Color.Green
                )
            }
        }
    }
}

private fun vibrate(context: Context) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(200)
    }
}

@Preview(showBackground = true)
@Composable
fun CratimaLabScreenPreview() {
    CratimaLabScreen()
}
