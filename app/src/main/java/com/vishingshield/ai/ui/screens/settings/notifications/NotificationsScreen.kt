
package com.vishingshield.ai.ui.screens.settings.notifications

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes
import com.vishingshield.ai.ui.theme.VishingShieldTheme

private const val NOTIFICATIONS_PREFS = "notifications_preferences"

private const val KEY_PROTECTION_ALERTS = "protection_alerts"
private const val KEY_SUSPICIOUS_CALL = "suspicious_call"
private const val KEY_PROTECTION_STATUS = "protection_status"
private const val KEY_WEEKLY_SUMMARY = "weekly_summary"
private const val KEY_ALERT_PRIORITY = "alert_priority"

private const val PRIORITY_HIGH = "HIGH"
private const val PRIORITY_STANDARD = "STANDARD"

@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit = {}
) {
    val appColors = LocalAppColors.current
    val context = LocalContext.current

    val preferences = remember(context) {
        context.getSharedPreferences(
            NOTIFICATIONS_PREFS,
            Context.MODE_PRIVATE
        )
    }

    var protectionAlerts by remember {
        mutableStateOf(
            preferences.getBoolean(KEY_PROTECTION_ALERTS, true)
        )
    }

    var suspiciousCall by remember {
        mutableStateOf(
            preferences.getBoolean(KEY_SUSPICIOUS_CALL, true)
        )
    }

    var protectionStatus by remember {
        mutableStateOf(
            preferences.getBoolean(KEY_PROTECTION_STATUS, true)
        )
    }

    var weeklySummary by remember {
        mutableStateOf(
            preferences.getBoolean(KEY_WEEKLY_SUMMARY, false)
        )
    }

    var selectedPriority by remember {
        mutableStateOf(
            when (
                preferences.getString(
                    KEY_ALERT_PRIORITY,
                    PRIORITY_STANDARD
                )
            ) {
                PRIORITY_HIGH, "High priority" -> PRIORITY_HIGH
                else -> PRIORITY_STANDARD
            }
        )
    }

    var showTestAlertDialog by remember {
        mutableStateOf(false)
    }

    fun saveBoolean(key: String, value: Boolean) {
        preferences.edit()
            .putBoolean(key, value)
            .apply()
    }

    fun savePriority(value: String) {
        preferences.edit()
            .putString(KEY_ALERT_PRIORITY, value)
            .apply()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        DetailHeader(
            title = stringResource(R.string.notifications_screen_title),
            onBack = onBackClick
        )

        // Scrollable Content
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {

            // Security Alerts Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimens.CardRadius),
                colors = CardDefaults.cardColors(
                    containerColor = appColors.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = Dimens.CardPaddingHorizontal,
                        vertical = Dimens.CardPaddingVertical
                    )
                ) {
                    Text(
                        text = stringResource(
                            R.string.notifications_security_alerts
                        ),
                        color = appColors.primary,
                        fontSize = TextSizes.SectionTitle,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    NotificationSettingRow(
                        title = stringResource(
                            R.string.notifications_protection_alerts
                        ),
                        description = stringResource(
                            R.string.notifications_protection_alerts_description
                        ),
                        checked = protectionAlerts,
                        onCheckedChange = {
                            protectionAlerts = it
                            saveBoolean(KEY_PROTECTION_ALERTS, it)
                        }
                    )

                    HorizontalDivider(
                        color = appColors.textSecondary.copy(alpha = 0.2f)
                    )

                    NotificationSettingRow(
                        title = stringResource(
                            R.string.notifications_suspicious_call
                        ),
                        description = stringResource(
                            R.string.notifications_suspicious_call_description
                        ),
                        checked = suspiciousCall,
                        onCheckedChange = {
                            suspiciousCall = it
                            saveBoolean(KEY_SUSPICIOUS_CALL, it)
                        }
                    )

                    HorizontalDivider(
                        color = appColors.textSecondary.copy(alpha = 0.2f)
                    )

                    NotificationSettingRow(
                        title = stringResource(
                            R.string.notifications_protection_status
                        ),
                        description = stringResource(
                            R.string.notifications_protection_status_description
                        ),
                        checked = protectionStatus,
                        onCheckedChange = {
                            protectionStatus = it
                            saveBoolean(KEY_PROTECTION_STATUS, it)
                        }
                    )

                    HorizontalDivider(
                        color = appColors.textSecondary.copy(alpha = 0.2f)
                    )

                    NotificationSettingRow(
                        title = stringResource(
                            R.string.notifications_weekly_summary
                        ),
                        description = stringResource(
                            R.string.notifications_weekly_summary_description
                        ),
                        checked = weeklySummary,
                        onCheckedChange = {
                            weeklySummary = it
                            saveBoolean(KEY_WEEKLY_SUMMARY, it)
                        }
                    )
                }
            }

            // Alert Priority Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimens.CardRadius),
                colors = CardDefaults.cardColors(
                    containerColor = appColors.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = Dimens.CardPaddingHorizontal,
                        vertical = Dimens.CardPaddingVertical
                    )
                ) {
                    Text(
                        text = stringResource(
                            R.string.notifications_alert_priority
                        ),
                        color = appColors.primary,
                        fontSize = TextSizes.SectionTitle,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            Dimens.CardInnerGap
                        )
                    ) {
                        PriorityCard(
                            title = stringResource(
                                R.string.notifications_high_priority
                            ),
                            description = stringResource(
                                R.string.notifications_high_priority_description
                            ),
                            isSelected = selectedPriority == PRIORITY_HIGH,
                            isHighPriority = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedPriority = PRIORITY_HIGH
                                savePriority(PRIORITY_HIGH)
                            }
                        )

                        PriorityCard(
                            title = stringResource(
                                R.string.notifications_standard_priority
                            ),
                            description = stringResource(
                                R.string.notifications_standard_priority_description
                            ),
                            isSelected = selectedPriority == PRIORITY_STANDARD,
                            isHighPriority = false,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedPriority = PRIORITY_STANDARD
                                savePriority(PRIORITY_STANDARD)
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
                .fillMaxWidth()
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(top = 8.dp, bottom = 12.dp)
                .height(52.dp),
            shape = RoundedCornerShape(Dimens.CardRadius),
            border = BorderStroke(
                1.dp,
                appColors.primary
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = appColors.primary
            )
        ) {
            Icon(
                imageVector = Icons.Outlined.Send,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.size(9.dp))

            Text(
                text = stringResource(
                    R.string.notifications_send_test_alert
                ),
                fontSize = TextSizes.SectionTitle,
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
            containerColor = appColors.surface,
            title = {
                Text(
                    text = stringResource(
                        R.string.notifications_test_alert_title
                    ),
                    color = appColors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.notifications_test_alert_message
                    ),
                    color = appColors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTestAlertDialog = false
                    }
                ) {
                    Text(
                        text = stringResource(
                            R.string.notifications_ok
                        ),
                        color = appColors.primary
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
    val appColors = LocalAppColors.current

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
                color = appColors.textPrimary,
                fontSize = TextSizes.Body,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = description,
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption
            )
        }

        Spacer(modifier = Modifier.size(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = appColors.background,
                checkedTrackColor = appColors.primary,
                uncheckedThumbColor = appColors.textSecondary,
                uncheckedTrackColor = appColors.surface,
                uncheckedBorderColor = appColors.textSecondary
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
    val appColors = LocalAppColors.current

    val accentColor = if (isSelected) {
        appColors.primary
    } else {
        appColors.textSecondary.copy(alpha = 0.5f)
    }

    Card(
        modifier = modifier
            .heightIn(min = 145.dp)
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(Dimens.TileRadius),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                appColors.primary.copy(alpha = 0.12f)
            } else {
                appColors.surface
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
                .padding(Dimens.CardPaddingHorizontal)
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
                    tint = accentColor,
                    modifier = Modifier.size(25.dp)
                )

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = stringResource(
                            R.string.notifications_selected
                        ),
                        tint = appColors.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                color = appColors.textPrimary,
                fontSize = TextSizes.Body,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = description,
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationsScreenPreview() {
    VishingShieldTheme(darkTheme = true) {
        NotificationsScreen()
    }
}
