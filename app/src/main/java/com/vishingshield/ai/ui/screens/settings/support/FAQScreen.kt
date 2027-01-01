
package com.vishingshield.ai.ui.screens.settings.support

import androidx.compose.runtime.Composable
import com.vishingshield.ai.ui.theme.themed
import com.vishingshield.ai.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FaqBackground: Color
    @Composable get() = themed(Color(0xFF141F3B)) { background }
private val FaqCard: Color
    @Composable get() = themed(Color(0xFF24365F)) { surface }
private val FaqTurquoise: Color
    @Composable get() = themed(Color(0xFF4EE1C2)) { primary }
private val FaqWhite: Color
    @Composable get() = themed(Color(0xFFFFFFFF)) { textPrimary }
private val FaqMuted: Color
    @Composable get() = themed(Color(0xFFA9B9D0)) { textSecondary }

private data class FAQItem(
    val question: Int,
    val answer: Int
)

private val faqItems = listOf(
    FAQItem(
        R.string.faq_q1,
        R.string.faq_a1
    ),
    FAQItem(
        R.string.faq_q2,
        R.string.faq_a2
    ),
    FAQItem(
        R.string.faq_q3,
        R.string.faq_a3
    ),
    FAQItem(
        R.string.faq_q4,
        R.string.faq_a4
    ),
    FAQItem(
        R.string.faq_q5,
        R.string.faq_a5
    ),
    FAQItem(
        R.string.faq_q6,
        R.string.faq_a6
    )
)

@Composable
fun FAQScreen(
    onBackClick: () -> Unit = {},
    onContactUsClick: () -> Unit = {}
) {
    var expandedIndex by remember {
        mutableIntStateOf(0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FaqBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                        tint = FaqWhite,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = stringResource(R.string.faq_title),
                        color = FaqWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(R.string.faq_subtitle),
                        color = FaqMuted,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // FAQ Questions
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                faqItems.forEachIndexed { index, item ->

                    val isExpanded = expandedIndex == index

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedIndex =
                                    if (isExpanded) -1 else index
                            },
                        shape = RoundedCornerShape(16.dp),
                        border = if (isExpanded) {
                            BorderStroke(
                                1.dp,
                                FaqTurquoise.copy(alpha = 0.55f)
                            )
                        } else {
                            null
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = FaqCard
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 16.dp
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(item.question),
                                    color = FaqWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Icon(
                                    imageVector = if (isExpanded) {
                                        Icons.Outlined.KeyboardArrowUp
                                    } else {
                                        Icons.Outlined.KeyboardArrowDown
                                    },
                                    contentDescription = if (isExpanded) {
                                        stringResource(R.string.faq_collapse)
                                    } else {
                                        stringResource(R.string.faq_expand)
                                    },
                                    tint = if (isExpanded) {
                                        FaqTurquoise
                                    } else {
                                        FaqMuted
                                    },
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            if (isExpanded) {
                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = stringResource(item.answer),
                                    color = FaqMuted,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Contact Support Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
                    .background(
                        FaqCard,
                        RoundedCornerShape(19.dp)
                    )
                    .padding(
                        horizontal = 17.dp,
                        vertical = 18.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            themed(Color(0xFF28536A)) { protectedCard },
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = stringResource(R.string.contact_support_cd),
                        tint = FaqTurquoise,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.faq_still_help),
                        color = FaqWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.faq_team),
                        color = FaqMuted,
                        fontSize = 13.sp,
                        lineHeight = 17.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onContactUsClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FaqTurquoise,
                        contentColor = FaqBackground
                    ),
                    contentPadding = PaddingValues(
                        horizontal = 15.dp,
                        vertical = 13.dp
                    )
                ) {
                    Text(
                        text = stringResource(R.string.faq_contact),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FAQScreenPreview() {
    FAQScreen()
}
