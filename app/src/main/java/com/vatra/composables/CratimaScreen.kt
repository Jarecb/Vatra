package com.vatra.composables

import android.app.Application
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vatra.data.cratima.Token
import com.vatra.viewmodel.CratimaViewModel

@Composable
fun CratimaScreen() {
    val application = LocalContext.current.applicationContext as Application
    val viewModel: CratimaViewModel = viewModel(factory = CratimaViewModel.getFactory(application))
    val sentence by viewModel.sentence.collectAsState()

    sentence?.let { sen ->
        Row {
            sen.tokens.forEachIndexed { index, token ->
                when (token) {
                    is Token.Word -> Text(text = token.text)
                    is Token.Hyphen -> {
                        val buttonColors = when (token.isCorrect) {
                            true -> ButtonDefaults.buttonColors(containerColor = Color.Green)
                            false -> ButtonDefaults.buttonColors(containerColor = Color.Red)
                            null -> ButtonDefaults.buttonColors()
                        }
                        Button(
                            onClick = { viewModel.onHyphenClicked(index) },
                            colors = buttonColors
                        ) {
                            Text("-")
                        }
                    }
                }
            }
        }
    }
}
