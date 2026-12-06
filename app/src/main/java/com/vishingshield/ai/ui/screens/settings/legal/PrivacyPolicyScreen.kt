
package com.vishingshield.ai.ui.screens.settings.legal
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

private val PrivacyBackground = Color(0xFF141F3B)
private val PrivacyCard = Color(0xFF24365F)
private val PrivacyTurquoise = Color(0xFF4EE1C2)
private val PrivacyWhite = Color(0xFFFFFFFF)
private val PrivacyMuted = Color(0xFFA9B9D0)
private val PrivacyBorder = Color(0xFF405477)

private data class PrivacySection(
    val number: String,
    val title: String,
    val description: String
)

private val privacySections = listOf(
    PrivacySection(
        "01",
        "Information We Process",
        "The data we use depends on the features and permissions you enable."
    ),
    PrivacySection(
        "02",
        "Call Analysis",
        "What call signals the app checks and how detection works."
    ),
    PrivacySection(
        "03",
        "Data Storage",
        "What is stored, where it is kept, and for how long."
    ),
    PrivacySection(
        "04",
        "Data Sharing",
        "Whether any information is shared with outside services, and why."
    ),
    PrivacySection(
        "05",
        "Your Choices",
        "Review permissions and privacy controls on your device."
    )
)

@Composable
fun PrivacyPolicyScreen(
    onBackClick: () -> Unit = {},
    onContactSupportClick: () -> Unit = {}
) {
    var selectedSection by remember {
        mutableStateOf<PrivacySection?>(null)
    }

    var showSupportDialog by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrivacyBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    androidx.compose.foundation.rememberScrollState()
                )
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
                        tint = PrivacyWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Privacy Policy",
                        color = PrivacyWhite,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "How we handle your information",
                        color = PrivacyMuted,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Privacy Introduction Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(19.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PrivacyCard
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
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your privacy matters",
                                color = PrivacyWhite,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        PrivacyTurquoise.copy(alpha = 0.16f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Security,
                                    contentDescription = "Privacy shield",
                                    tint = PrivacyTurquoise,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Learn how Vishing Shield handles information while helping protect you from suspicious calls.",
                            color = PrivacyMuted,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Last updated: December 1, 2026",
                            color = PrivacyMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Privacy Sections Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PrivacyCard
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 6.dp
                    )
                ) {
                    privacySections.forEachIndexed { index, section ->

                        PrivacySectionRow(
                            section = section,
                            onClick = {
                                selectedSection = section
                            }
                        )

                        if (index != privacySections.lastIndex) {
                            HorizontalDivider(
                                color = PrivacyBorder.copy(alpha = 0.45f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Contact Support Button
            OutlinedButton(
                onClick = {
                    showSupportDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(15.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    PrivacyTurquoise
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = PrivacyTurquoise
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(9.dp))

                Text(
                    text = "Contact support about privacy",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Section Information Dialog
    selectedSection?.let { section ->
        AlertDialog(
            onDismissRequest = {
                selectedSection = null
            },
            containerColor = PrivacyCard,
            title = {
                Text(
                    text = section.title,
                    color = PrivacyWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = section.description,
                    color = PrivacyMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedSection = null
                    }
                ) {
                    Text(
                        text = "Close",
                        color = PrivacyTurquoise
                    )
                }
            }
        )
    }

    // Contact Support Dialog
    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = {
                showSupportDialog = false
            },
            containerColor = PrivacyCard,
            title = {
                Text(
                    text = "Privacy Support",
                    color = PrivacyWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Privacy support contact details will be connected when the support feature is implemented.",
                    color = PrivacyMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSupportDialog = false
                        onContactSupportClick()
                    }
                ) {
                    Text(
                        text = "OK",
                        color = PrivacyTurquoise
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSupportDialog = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = PrivacyMuted
                    )
                }
            }
        )
    }
}

@Composable
private fun PrivacySectionRow(
    section: PrivacySection,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            }
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Number Badge
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    Color(0xFF28536A),
                    RoundedCornerShape(11.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = section.number,
                color = PrivacyTurquoise,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Section Text
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = section.title,
                color = PrivacyWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = section.description,
                color = PrivacyMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
            contentDescription = "Open section",
            tint = PrivacyMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PrivacyPolicyScreenPreview() {
    PrivacyPolicyScreen()
}
