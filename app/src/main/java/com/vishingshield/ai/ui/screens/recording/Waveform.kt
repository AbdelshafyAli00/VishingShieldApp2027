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

// الموجة المشتركة في Upload و Analyzing و Result: خطوط رفيعة متقاربة زي التصميم.
// الارتفاعات تجريبية لحد ما نربطها بموجة الملف الحقيقية.
// colorAt بتاخد مكان الخط (من 0 لـ 1) وترجّع لونه.
private const val WAVE_BARS = 64

private fun barHeight(i: Int): Float {
    val envelope = 0.55f + 0.45f * abs(sin(i * 0.11f + 1f))
    val detail = 0.35f + 0.65f * abs(sin(i * 0.9f) * sin(i * 0.37f + 2f))
    return (envelope * detail).coerceIn(0.14f, 1f)
}

@Composable
fun Waveform(modifier: Modifier = Modifier, colorAt: (Float) -> Color) {
    Canvas(modifier) {
        val bar = 2.dp.toPx()
        val step = (size.width - bar) / (WAVE_BARS - 1)
        repeat(WAVE_BARS) { i ->
            val h = size.height * barHeight(i)
            drawRoundRect(
                color = colorAt(i / WAVE_BARS.toFloat()),
                topLeft = Offset(i * step, (size.height - h) / 2),
                size = Size(bar, h),
                cornerRadius = CornerRadius(bar / 2)
            )
        }
    }
}