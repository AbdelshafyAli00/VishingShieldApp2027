
package com.vishingshield.ai.ui.screens.settings.support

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

private val FaqBackground = Color(0xFF141F3B)
private val FaqCard = Color(0xFF24365F)
private val FaqTurquoise = Color(0xFF4EE1C2)
private val FaqWhite = Color(0xFFFFFFFF)
private val FaqMuted = Color(0xFFA9B9D0)

private data class FAQItem(
    val question: String,
    val answer: String
)

private val faqItems = listOf(
    FAQItem(
        "What is Vishing Shield?",
        "Vishing Shield is an app that helps you spot the warning signs of voice phishing (vishing) and suspicious calls, so you can stay protected."
    ),
    FAQItem(
        "How does call protection work?",
        "Vishing Shield analyzes audio recordings provided by the user. It checks for suspicious signs and provides a risk score with an explanation of the detected warning signs."
    ),
    FAQItem(
        "Does Vishing Shield work offline?",
        "The current prototype may require an internet connection to perform AI-powered audio analysis. Offline availability is not guaranteed."
    ),
    FAQItem(
        "Does the app record my calls?",
        "No. The current prototype analyzes audio recordings that you provide. It does not automatically record your phone calls or monitor live conversations."
    ),
    FAQItem(
        "What should I do if a call is flagged?",
        "Be cautious with the caller's requests. Never share your passwords, PINs, or OTP codes. Contact the organization through its official channels if you need to verify a request."
    ),
    FAQItem(
        "Can it detect every scam call?",
        "No. Vishing Shield helps identify possible warning signs, but no detection system can guarantee that every fraudulent call will be detected."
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
                        contentDescription = "Back",
                        tint = FaqWhite,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "FAQs",
                        color = FaqWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Find answers to common questions",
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
                                    text = item.question,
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
                                        "Collapse answer"
                                    } else {
                                        "Expand answer"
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
                                    text = item.answer,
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
                            Color(0xFF28536A),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Support",
                        tint = FaqTurquoise,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Still need help?",
                        color = FaqWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Our team is happy to answer.",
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
                        text = "Contact us",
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
