
package com.vishingshield.ai.ui.screens.settings.notifications

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

private val NavyBackground = Color(0xFF141F3B)
private val CardColor = Color(0xFF24365F)
private val Turquoise = Color(0xFF4EE1C2)
private val White = Color(0xFFFFFFFF)
private val MutedText = Color(0xFFA9B9D0)
private val BorderColor = Color(0xFF405477)

@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit = {}
) {
    var protectionAlerts by remember { mutableStateOf(true) }
    var suspiciousCall by remember { mutableStateOf(true) }
    var protectionStatus by remember { mutableStateOf(true) }
    var weeklySummary by remember { mutableStateOf(false) }

    var selectedPriority by remember {
        mutableStateOf("Standard")
    }

    var showTestAlertDialog by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
    ) {

        // Scrollable Screen Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 28.dp,
                    bottom = 90.dp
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
                        tint = White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Notifications",
                        color = White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Manage your security alerts",
                        color = MutedText,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Security Alerts Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(17.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 16.dp
                    )
                ) {
                    Text(
                        text = "Security Alerts",
                        color = Turquoise,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    NotificationSettingRow(
                        title = "Protection alerts",
                        description = "Important security notifications",
                        checked = protectionAlerts,
                        onCheckedChange = {
                            protectionAlerts = it
                        }
                    )

                    HorizontalDivider(
                        color = BorderColor.copy(alpha = 0.45f)
                    )

                    NotificationSettingRow(
                        title = "Suspicious call detected",
                        description = "Get alerted about risky calls",
                        checked = suspiciousCall,
                        onCheckedChange = {
                            suspiciousCall = it
                        }
                    )

                    HorizontalDivider(
                        color = BorderColor.copy(alpha = 0.45f)
                    )

                    NotificationSettingRow(
                        title = "Protection status",
                        description = "Know when protection is inactive",
                        checked = protectionStatus,
                        onCheckedChange = {
                            protectionStatus = it
                        }
                    )

                    HorizontalDivider(
                        color = BorderColor.copy(alpha = 0.45f)
                    )

                    NotificationSettingRow(
                        title = "Weekly security summary",
                        description = "A weekly overview of your protection",
                        checked = weeklySummary,
                        onCheckedChange = {
                            weeklySummary = it
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Alert Priority Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(17.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Alert Priority",
                        color = Turquoise,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PriorityCard(
                            title = "High priority",
                            description = "Sound alert, even in Do Not Disturb",
                            isSelected = selectedPriority == "High priority",
                            isHighPriority = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedPriority = "High priority"
                            }
                        )

                        PriorityCard(
                            title = "Standard",
                            description = "Regular notification, follows your phone settings",
                            isSelected = selectedPriority == "Standard",
                            isHighPriority = false,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedPriority = "Standard"
                            }
                        )
                    }
                }
            }
        }

        // Fixed Bottom Button
        OutlinedButton(
            onClick = {
                showTestAlertDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    horizontal = 20.dp,
                    vertical = 28.dp
                )
                .height(54.dp),
            shape = RoundedCornerShape(15.dp),
            border = BorderStroke(1.dp, Turquoise),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Turquoise
            )
        ) {
            Icon(
                imageVector = Icons.Outlined.Send,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(9.dp))

            Text(
                text = "Send test alert",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    // Test Alert Dialog
    if (showTestAlertDialog) {
        AlertDialog(
            onDismissRequest = {
                showTestAlertDialog = false
            },
            containerColor = CardColor,
            title = {
                Text(
                    text = "Test Alert",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Your test alert button is working. Actual system notifications will be connected later.",
                    color = MutedText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTestAlertDialog = false
                    }
                ) {
                    Text(
                        text = "OK",
                        color = Turquoise
                    )
                }
            }
        )
    }
}

@Composable
private fun NotificationSettingRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 65.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = description,
                color = MutedText,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = White,
                checkedTrackColor = Turquoise,
                uncheckedThumbColor = White,
                uncheckedTrackColor = Color(0xFF657493),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun PriorityCard(
    title: String,
    description: String,
    isSelected: Boolean,
    isHighPriority: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accentColor = if (isSelected) {
        Turquoise
    } else {
        BorderColor
    }

    Card(
        modifier = modifier
            .height(145.dp)
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                Color(0xFF294966)
            } else {
                CardColor
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = accentColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isHighPriority) {
                        Icons.Outlined.NotificationsActive
                    } else {
                        Icons.Outlined.NotificationsNone
                    },
                    contentDescription = null,
                    tint = if (isSelected) Turquoise else MutedText,
                    modifier = Modifier.size(25.dp)
                )

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Selected",
                        tint = Turquoise,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                color = White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = description,
                color = MutedText,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationsScreenPreview() {
    NotificationsScreen()
}
