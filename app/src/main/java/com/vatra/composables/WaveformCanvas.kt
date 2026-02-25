package com.vatra.composables

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp

@Composable
fun WaveformCanvas(waveform: List<Float>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        val width = size.width
        val height = size.height
        val middle = height / 2f
        val maxAmplitude = 10f // Assuming max rmsdB is around 10
        val barWidth = width / 100f // We have 100 samples max

        waveform.forEachIndexed { index, rmsdB ->
            val x = index * barWidth
            val normalizedRms = (rmsdB / maxAmplitude).coerceIn(0f, 1f)
            val amplitude = normalizedRms * middle

            drawLine(
                color = Color.Red,
                start = Offset(x, middle - amplitude),
                end = Offset(x, middle + amplitude),
                strokeWidth = barWidth * 0.8f, // 80% of the bar width
                cap = StrokeCap.Round
            )
        }
    }
}
