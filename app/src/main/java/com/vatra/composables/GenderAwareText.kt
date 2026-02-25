package com.vatra.composables

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.vatra.data.Gender
import com.vatra.data.Noun
import com.vatra.ui.theme.Blue700
import com.vatra.ui.theme.Red700

@Composable
fun GenderAwareText(
    noun: Noun,
    modifier: Modifier = Modifier
) {
    val style = when (noun.gender) {
        Gender.MASCULINE -> TextStyle(color = Blue700)
        Gender.FEMININE -> TextStyle(color = Red700)
        Gender.NEUTER -> TextStyle(
            brush = Brush.linearGradient(
                colors = listOf(Blue700, Red700)
            )
        )
    }

    Text(
        text = noun.forms.values.first().values.first(),
        style = style,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}
