package com.vatra.composables

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun MorphingTextView(
    text: AnnotatedString,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            if (targetState.text.length > initialState.text.length) {
                (slideInHorizontally { width -> width } + fadeIn()).togetherWith(slideOutHorizontally { width -> -width } + fadeOut())
            } else {
                (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(slideOutHorizontally { width -> width } + fadeOut())
            }
        },
        label = "MorphingText"
    ) { targetText ->
        Text(
            text = targetText,
            modifier = modifier
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MorphingTextViewPreview() {
    MorphingTextView(
        text = buildAnnotatedString {
            append("fată")
            withStyle(style = SpanStyle(color = Color(0xFFFFD700))) {
                append(" → fetei")
            }
        }
    )
}
