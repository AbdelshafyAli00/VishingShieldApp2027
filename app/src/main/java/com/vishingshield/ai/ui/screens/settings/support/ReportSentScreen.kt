
package com.vishingshield.ai.ui.screens.settings.support

import com.vishingshield.ai.ui.theme.themed
import com.vishingshield.ai.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SuccessBackground: Color
    @Composable get() = themed(Color(0xFF141F3B)) { background }
private val SuccessTurquoise: Color
    @Composable get() = themed(Color(0xFF4EE1C2)) { primary }
private val SuccessWhite: Color
    @Composable get() = themed(Color(0xFFFFFFFF)) { textPrimary }
private val SuccessMuted: Color
    @Composable get() = themed(Color(0xFFA9B9D0)) { textSecondary }
private val SuccessCircle: Color
    @Composable get() = themed(Color(0xFF193D4A)) { protectedCard }

@Composable
fun ReportSentScreen(
    onDoneClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SuccessBackground)
            .padding(horizontal = 20.dp)
    ) {

        // Success content in the center
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .offset(y = (-5).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Circle with check mark
            Box(
                modifier = Modifier
                    .size(106.dp)
                    .background(
                        color = SuccessCircle,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                val successTurquoiseColor = SuccessTurquoise
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(34.dp)
                ) {
                    drawLine(
                        color = successTurquoiseColor,
                        start = Offset(
                            x = size.width * 0.08f,
                            y = size.height * 0.52f
                        ),
                        end = Offset(
                            x = size.width * 0.38f,
                            y = size.height * 0.82f
                        ),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    drawLine(
                        color = successTurquoiseColor,
                        start = Offset(
                            x = size.width * 0.38f,
                            y = size.height * 0.82f
                        ),
                        end = Offset(
                            x = size.width * 0.95f,
                            y = size.height * 0.15f
                        ),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Circle border
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = successTurquoiseColor.copy(alpha = 0.45f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 1.dp.toPx()
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.sent_title),
                color = SuccessWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.sent_body),
                color = SuccessMuted,
                fontSize = 15.sp,
                lineHeight = 23.sp,
                textAlign = TextAlign.Center
            )
        }

        // Done button with bottom spacing
        Button(
            onClick = onDoneClick,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .height(58.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SuccessTurquoise,
                contentColor = SuccessBackground
            )
        ) {
            Text(
                text = stringResource(R.string.sent_done),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReportSentScreenPreview() {
    ReportSentScreen()
}
