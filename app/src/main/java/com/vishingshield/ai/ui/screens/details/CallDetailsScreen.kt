package com.vishingshield.ai.ui.screens.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.Reputation
import com.vishingshield.ai.model.sampleCalls
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.callDateText
import com.vishingshield.ai.ui.components.displayName
import com.vishingshield.ai.ui.components.style
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes

// تفاصيل الرقم: سمعته وبلاغاته وبيانات المكالمة. مفيش هنا أي نتيجة تحليل صوتي
@Composable
fun CallDetailsScreen(
    call: CallRecord,
    onBack: () -> Unit = {},
    onBlockToggle: () -> Unit = {},
    isReported: Boolean = false,
    onReport: () -> Unit = {}
) {
    var confirmReport by rememberSaveable { mutableStateOf(false) }
    val style = call.reputation.style()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
    ) {
        DetailHeader(title = stringResource(R.string.details_title), onBack = onBack)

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
                    Icon(style.icon, contentDescription = null, tint = style.color, modifier = Modifier.size(48.dp))
                    Text(call.number, color = AppColors.TextPrimary, fontSize = TextSizes.CardTitle, fontWeight = FontWeight.Bold)
                    Text(call.reputation.displayName(), color = style.color, fontSize = TextSizes.Body, fontWeight = FontWeight.SemiBold)
                    // سطر بيشرح التصنيف، خصوصاً Unknown: مش في الداتا بيز، ومش معناه آمن
                    Text(
                        stringResource(
                            when (call.reputation) {
                                Reputation.Safe -> R.string.reputation_safe_desc
                                Reputation.Suspicious -> R.string.reputation_suspicious_desc
                                Reputation.Unknown -> R.string.reputation_unknown_desc
                            }
                        ),
                        color = AppColors.TextSecondary,
                        fontSize = TextSizes.Body,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            DetailsCard {
                DetailRow(R.string.details_reports, call.reportCount.toString())
                DetailRow(R.string.details_call_type, call.type.displayName())
                DetailRow(R.string.details_call_time, callDateText(call.timestamp))
                DetailRow(
                    R.string.details_block_status,
                    stringResource(if (call.isBlocked) R.string.status_blocked else R.string.details_not_blocked)
                )
            }

            if (call.isBlocked) {
                Text(stringResource(R.string.details_added_blocked), color = AppColors.Warning, fontSize = TextSizes.Body)
            }

            // الرقم الخطر: الحظر هو الإجراء الأساسي. غير كده الزرارين هاديين
            val risky = call.reputation == Reputation.Suspicious
            val buttonModifier = Modifier.fillMaxWidth().height(48.dp)
            val blockText = stringResource(if (call.isBlocked) R.string.details_unblock else R.string.details_block)

            if (risky && !call.isBlocked) {
                Button(
                    onClick = onBlockToggle,
                    modifier = buttonModifier,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Danger, contentColor = Color.White)
                ) { Text(blockText) }
            } else {
                OutlinedButton(onClick = onBlockToggle, modifier = buttonModifier) {
                    Text(blockText, color = AppColors.TextPrimary)
                }
            }

            OutlinedButton(onClick = { confirmReport = true }, enabled = !isReported, modifier = buttonModifier) {
                Text(
                    stringResource(if (isReported) R.string.report_done else R.string.report_number),
                    color = if (isReported) AppColors.TextSecondary else AppColors.Teal
                )
            }
        }
    }

    if (confirmReport) {
        AlertDialog(
            onDismissRequest = { confirmReport = false },
            title = { Text(stringResource(R.string.report_title)) },
            text = { Text(stringResource(R.string.report_message)) },
            confirmButton = {
                TextButton(onClick = { confirmReport = false; onReport() }) {
                    Text(stringResource(R.string.report_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReport = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun DetailsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .padding(Dimens.CardPaddingHorizontal),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun DetailRow(labelRes: Int, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(stringResource(labelRes), color = AppColors.TextSecondary, fontSize = TextSizes.Body)
        Text(value, color = AppColors.TextPrimary, fontSize = TextSizes.Body, fontWeight = FontWeight.SemiBold)
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun CallDetailsSuspiciousPreview() {
    CallDetailsScreen(call = sampleCalls[4])
}