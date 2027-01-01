
package com.vishingshield.ai.ui.screens.settings.support

import com.vishingshield.ai.ui.theme.themed
import com.vishingshield.ai.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HowBackground: Color
    @Composable get() = themed(Color(0xFF141F3B)) { background }
private val HowCard: Color
    @Composable get() = themed(Color(0xFF24365F)) { surface }
private val HowTurquoise: Color
    @Composable get() = themed(Color(0xFF4EE1C2)) { primary }
private val HowWhite: Color
    @Composable get() = themed(Color(0xFFFFFFFF)) { textPrimary }
private val HowMuted: Color
    @Composable get() = themed(Color(0xFFA9B9D0)) { textSecondary }
private val HowOrange: Color
    @Composable get() = themed(Color(0xFFFFB66D)) { warning }

private data class HowStep(
    val number: Int,
    val title: Int,
    val description: Int,
    val icon: ImageVector,
    val color: Color
)

private val howSteps = listOf(
    HowStep(
        R.string.how_n1,
        R.string.how_t1,
        R.string.how_d1,
        Icons.Outlined.PersonOutline,
        Color(0xFF4EE1C2)
    ),
    HowStep(
        R.string.how_n2,
        R.string.how_t2,
        R.string.how_d2,
        Icons.Outlined.VerifiedUser,
        Color(0xFF4EE1C2)
    ),
    HowStep(
        R.string.how_n3,
        R.string.how_t3,
        R.string.how_d3,
        Icons.Outlined.Call,
        Color(0xFF4EE1C2)
    ),
    HowStep(
        R.string.how_n4,
        R.string.how_t4,
        R.string.how_d4,
        Icons.Outlined.ErrorOutline,
        Color(0xFFFFB66D)
    )
)

@Composable
fun HowToUseScreen(
    onBackClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HowBackground)
            .padding(horizontal = 20.dp)
    ) {

        // Header
        Row(
            modifier = Modifier.padding(top = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.common_back),
                    tint = HowWhite,
                    modifier = Modifier.size(23.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = stringResource(R.string.how_title),
                    color = HowWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(R.string.how_subtitle),
                    color = HowMuted,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Steps
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            howSteps.forEachIndexed { index, step ->

                val stepColor = themed(step.color) {
                    if (step.color == Color(0xFFFFB66D)) warning else primary
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.Top
                ) {

                    // Timeline icon and connecting line
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        if (index != howSteps.lastIndex) {
                            val howTurquoiseColor = HowTurquoise
                            Canvas(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                drawLine(
                                    color = howTurquoiseColor.copy(alpha = 0.75f),
                                    start = Offset(
                                        x = size.width / 2,
                                        y = 21.dp.toPx()
                                    ),
                                    end = Offset(
                                        x = size.width / 2,
                                        y = size.height
                                    ),
                                    strokeWidth = 1.8.dp.toPx()
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    color = stepColor.copy(alpha = 0.12f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                shape = CircleShape,
                                color = Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    stepColor.copy(alpha = 0.85f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = step.icon,
                                        contentDescription = null,
                                        tint = stepColor,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Step card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = HowCard,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(
                                horizontal = 18.dp,
                                vertical = 16.dp
                            )
                    ) {
                        Text(
                            text = stringResource(step.number),
                            color = stepColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = stringResource(step.title),
                            color = HowWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = stringResource(step.description),
                            color = HowMuted,
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        )
                    }
                }

                // Connector between cards
                if (index != howSteps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(1.8.dp)
                                .fillMaxHeight()
                                .background(
                                    HowTurquoise.copy(alpha = 0.75f)
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Information card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            shape = RoundedCornerShape(17.dp),
            color = themed(Color(0xFF19334A)) { protectedCard },
            border = BorderStroke(
                1.dp,
                HowTurquoise.copy(alpha = 0.35f)
            )
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 15.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = stringResource(R.string.how_info_cd),
                    tint = HowTurquoise,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(13.dp))

                Text(
                    text = stringResource(R.string.how_info),
                    color = HowMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HowToUseScreenPreview() {
    HowToUseScreen()
}
