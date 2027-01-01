package com.vishingshield.ai.ui.screens.recording

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sin

// Shared waveform used in Upload, Analyzing, and Result screens.
// Bar heights are simulated until connected to the actual audio waveform.
// colorAt receives each bar position (from 0 to 1) and returns its color.

private const val WAVE_BARS = 64

private fun barHeight(i: Int): Float {
    val envelope = 0.55f + 0.45f * abs(sin(i * 0.11f + 1f))
    val detail = 0.35f + 0.65f * abs(
        sin(i * 0.9f) * sin(i * 0.37f + 2f)
    )

    return (envelope * detail).coerceIn(0.14f, 1f)
}

@Composable
fun Waveform(
    modifier: Modifier = Modifier,
    colorAt: (Float) -> Color
) {
    Canvas(modifier) {
        val bar = 2.dp.toPx()
        val step = (size.width - bar) / (WAVE_BARS - 1)

        repeat(WAVE_BARS) { i ->
            val height = size.height * barHeight(i)

            drawRoundRect(
                color = colorAt(i.toFloat() / (WAVE_BARS - 1)),
                topLeft = Offset(
                    i * step,
                    (size.height - height) / 2
                ),
                size = Size(bar, height),
                cornerRadius = CornerRadius(bar / 2)
            )
        }
    }
}