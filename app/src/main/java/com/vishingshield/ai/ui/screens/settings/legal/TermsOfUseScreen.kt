
package com.vishingshield.ai.ui.screens.settings.legal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

private val TermsBackground = Color(0xFF141F3B)
private val TermsCard = Color(0xFF24365F)
private val TermsTurquoise = Color(0xFF4EE1C2)
private val TermsWhite = Color(0xFFFFFFFF)
private val TermsMuted = Color(0xFFA9B9D0)
private val TermsDivider = Color(0xFF35476A)

private data class TermItem(
    val number: String,
    val title: String,
    val description: String,
    val badgeColor: Color
)

private val termsItems = listOf(
    TermItem(
        number = "1",
        title = "Purpose of the app",
        description = "Vishing Shield helps identify possible warning signs of voice phishing and suspicious calls.",
        badgeColor = Color(0xFF28576A)
    ),
    TermItem(
        number = "2",
        title = "Detection Limitations",
        description = "The app cannot guarantee that every fraudulent call will be detected. Always verify sensitive requests independently.",
        badgeColor = Color(0xFF51465C)
    ),
    TermItem(
        number = "3",
        title = "User Responsibilities",
        description = "Never share your passwords, PINs, or one-time verification codes with untrusted callers.",
        badgeColor = Color(0xFF28576A)
    ),
    TermItem(
        number = "4",
        title = "Permissions & Features",
        description = "Some features depend on your Android version, granted permissions, and device capabilities.",
        badgeColor = Color(0xFF28576A)
    ),
    TermItem(
        number = "5",
        title = "Updates to These Terms",
        description = "Terms may be updated as the application develops. The latest version will be available to users.",
        badgeColor = Color(0xFF28576A)
    )
)

@Composable
fun TermsOfUseScreen(
    onBackClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TermsBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 20.dp,
                    vertical = 28.dp
                )
        ) {

            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = TermsWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Terms of Use",
                        color = TermsWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Please review before using the app",
                        color = TermsMuted,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Introduction Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(19.dp),
                colors = CardDefaults.cardColors(
                    containerColor = TermsCard
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF20545D),
                                    Color(0xFF24365F)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Using Vishing Shield",
                                color = TermsWhite,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(7.dp))

                            Text(
                                text = "Please review these terms before using the application.",
                                color = TermsMuted,
                                fontSize = 14.sp,
                                lineHeight = 21.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    TermsTurquoise.copy(alpha = 0.16f),
                                    RoundedCornerShape(50)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = "Terms document",
                                tint = TermsTurquoise,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Terms Sections Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = TermsCard
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 18.dp,
                        vertical = 7.dp
                    )
                ) {
                    termsItems.forEachIndexed { index, item ->

                        TermRow(item = item)

                        if (index != termsItems.lastIndex) {
                            HorizontalDivider(
                                color = TermsDivider,
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Effective Date
            Text(
                text = "Effective date: December 1, 2026",
                color = TermsMuted,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TermRow(
    item: TermItem
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 17.dp),
        verticalAlignment = Alignment.Top
    ) {

        // Number Badge
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(
                    color = item.badgeColor,
                    shape = RoundedCornerShape(9.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.number,
                color = TermsTurquoise,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(13.dp))

        // Title and Description
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.title,
                color = TermsWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = item.description,
                color = TermsMuted,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TermsOfUseScreenPreview() {
    TermsOfUseScreen()
}
