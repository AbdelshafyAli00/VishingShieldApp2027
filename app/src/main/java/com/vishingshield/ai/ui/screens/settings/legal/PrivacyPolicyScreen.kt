
package com.vishingshield.ai.ui.screens.settings.legal

import androidx.compose.runtime.Composable
import com.vishingshield.ai.ui.theme.themed
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.vishingshield.ai.R

private val PrivacyBackground: Color
    @Composable get() = themed(Color(0xFF141F3B)) { background }
private val PrivacyCard: Color
    @Composable get() = themed(Color(0xFF24365F)) { surface }
private val PrivacyTurquoise: Color
    @Composable get() = themed(Color(0xFF4EE1C2)) { primary }
private val PrivacyWhite: Color
    @Composable get() = themed(Color(0xFFFFFFFF)) { textPrimary }
private val PrivacyMuted: Color
    @Composable get() = themed(Color(0xFFA9B9D0)) { textSecondary }
private val PrivacyBorder: Color
    @Composable get() = themed(Color(0xFF405477)) { inputBackground }

private data class PrivacySection(
    val number: String,
    val titleRes: Int,
    val descriptionRes: Int
)

private val privacySections = listOf(
    PrivacySection(
        "01",
        R.string.privacy_policy_screen_section_1_title,
        R.string.privacy_policy_screen_section_1_description
    ),
    PrivacySection(
        "02",
        R.string.privacy_policy_screen_section_2_title,
        R.string.privacy_policy_screen_section_2_description
    ),
    PrivacySection(
        "03",
        R.string.privacy_policy_screen_section_3_title,
        R.string.privacy_policy_screen_section_3_description
    ),
    PrivacySection(
        "04",
        R.string.privacy_policy_screen_section_4_title,
        R.string.privacy_policy_screen_section_4_description
    ),
    PrivacySection(
        "05",
        R.string.privacy_policy_screen_section_5_title,
        R.string.privacy_policy_screen_section_5_description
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrivacyBackground)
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
                        contentDescription = stringResource(
                            R.string.privacy_policy_screen_back
                        ),
                        tint = PrivacyWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = stringResource(
                            R.string.privacy_policy_screen_title
                        ),
                        color = PrivacyWhite,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(
                            R.string.privacy_policy_screen_subtitle
                        ),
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
                                    themed(Color(0xFF20545D)) { protectedCard },
                                    themed(Color(0xFF24365F)) { surface }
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
                                text = stringResource(
                                    R.string.privacy_policy_screen_intro_title
                                ),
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
                                    contentDescription = stringResource(
                                        R.string.privacy_policy_screen_shield_description
                                    ),
                                    tint = PrivacyTurquoise,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stringResource(
                                R.string.privacy_policy_screen_intro_description
                            ),
                            color = PrivacyMuted,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = stringResource(
                                R.string.privacy_policy_screen_last_updated
                            ),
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
                onClick = onContactSupportClick,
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
                    text = stringResource(
                        R.string.privacy_policy_screen_contact_support
                    ),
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
                    text = stringResource(section.titleRes),
                    color = PrivacyWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(section.descriptionRes),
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
                        text = stringResource(
                            R.string.privacy_policy_screen_close
                        ),
                        color = PrivacyTurquoise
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
                    themed(Color(0xFF28536A)) { protectedCard },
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
                text = stringResource(section.titleRes),
                color = PrivacyWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(section.descriptionRes),
                color = PrivacyMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
            contentDescription = stringResource(
                R.string.privacy_policy_screen_open_section
            ),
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
