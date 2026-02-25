package com.vatra.composables

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vatra.data.cratima.Token
import com.vatra.viewmodel.CratimaViewModel

@Composable
fun CratimaScreen(navController: NavController) {
    val application = LocalContext.current.applicationContext as Application
    val viewModel: CratimaViewModel = viewModel(factory = CratimaViewModel.getFactory(application))
    val sentence by viewModel.sentence.collectAsState()

    Scaffold(
        topBar = { VatraAppBar(navController = navController, title = "Cratimă Lab") }
    ) {
        sentence?.let { sen ->
            Row(
                modifier = Modifier.padding(it).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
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
}
