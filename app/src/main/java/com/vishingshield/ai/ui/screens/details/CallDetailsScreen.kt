
package com.vishingshield.ai.ui.screens.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import com.vishingshield.ai.R
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.Reputation
import com.vishingshield.ai.model.sampleCalls
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.callDateText
import com.vishingshield.ai.ui.components.displayName
import com.vishingshield.ai.ui.components.style
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

// Displays the number's reputation, reports, and call information.
@Composable
fun CallDetailsScreen(
    call: CallRecord,
    onBack: () -> Unit = {},
    onBlockToggle: () -> Unit = {},
    isReported: Boolean = false,
    onReport: () -> Unit = {}
) {
    val appColors = LocalAppColors.current

    var confirmReport by rememberSaveable {
        mutableStateOf(false)
    }

    val style = call.reputation.style()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(R.string.details_title),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {
            DetailsCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = style.icon,
                        contentDescription = null,
                        tint = style.color,
                        modifier = Modifier.height(48.dp)
                    )

                    Text(
                        text = call.number,
                        color = appColors.textPrimary,
                        fontSize = TextSizes.CardTitle,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = call.reputation.displayName(),
                        color = style.color,
                        fontSize = TextSizes.Body,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Explain the reputation classification, especially Unknown.
                    Text(
                        text = stringResource(
                            when (call.reputation) {
                                Reputation.Safe ->
                                    R.string.reputation_safe_desc

                                Reputation.Suspicious ->
                                    R.string.reputation_suspicious_desc

                                Reputation.Unknown ->
                                    R.string.reputation_unknown_desc
                            }
                        ),
                        color = appColors.textSecondary,
                        fontSize = TextSizes.Body,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            DetailsCard {
                DetailRow(
                    R.string.details_reports,
                    call.reportCount.toString()
                )

                DetailRow(
                    R.string.details_call_type,
                    call.type.displayName()
                )

                DetailRow(
                    R.string.details_call_time,
                    callDateText(call.timestamp)
                )

                DetailRow(
                    R.string.details_block_status,
                    stringResource(
                        if (call.isBlocked) {
                            R.string.status_blocked
                        } else {
                            R.string.details_not_blocked
                        }
                    )
                )
            }

            if (call.isBlocked) {
                Text(
                    text = stringResource(R.string.details_added_blocked),
                    color = appColors.warning,
                    fontSize = TextSizes.Body
                )
            }

            // Blocking is emphasized for suspicious numbers.
            val risky = call.reputation == Reputation.Suspicious

            val buttonModifier = Modifier
                .fillMaxWidth()
                .height(48.dp)

            val blockText = stringResource(
                if (call.isBlocked) {
                    R.string.details_unblock
                } else {
                    R.string.details_block
                }
            )

            if (risky && !call.isBlocked) {
                Button(
                    onClick = onBlockToggle,
                    modifier = buttonModifier,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = appColors.dangerText,
                        contentColor = appColors.background
                    )
                ) {
                    Text(blockText)
                }
            } else {
                OutlinedButton(
                    onClick = onBlockToggle,
                    modifier = buttonModifier
                ) {
                    Text(
                        text = blockText,
                        color = appColors.textPrimary
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    confirmReport = true
                },
                enabled = !isReported,
                modifier = buttonModifier
            ) {
                Text(
                    text = stringResource(
                        if (isReported) {
                            R.string.report_done
                        } else {
                            R.string.report_number
                        }
                    ),
                    color = if (isReported) {
                        appColors.textSecondary
                    } else {
                        appColors.primary
                    }
                )
            }
        }
    }

    if (confirmReport) {
        AlertDialog(
            onDismissRequest = {
                confirmReport = false
            },
            title = {
                Text(stringResource(R.string.report_title))
            },
            text = {
                Text(stringResource(R.string.report_message))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReport = false
                        onReport()
                    }
                ) {
                    Text(stringResource(R.string.report_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmReport = false
                    }
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun DetailsCard(
    content: @Composable ColumnScope.() -> Unit
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.surface)
            .padding(Dimens.CardPaddingHorizontal),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun DetailRow(
    labelRes: Int,
    value: String
) {
    val appColors = LocalAppColors.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(labelRes),
            color = appColors.textSecondary,
            fontSize = TextSizes.Body
        )

        Text(
            text = value,
            color = appColors.textPrimary,
            fontSize = TextSizes.Body,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun CallDetailsSuspiciousPreview() {
    CallDetailsScreen(
        call = sampleCalls[4]
    )
}
