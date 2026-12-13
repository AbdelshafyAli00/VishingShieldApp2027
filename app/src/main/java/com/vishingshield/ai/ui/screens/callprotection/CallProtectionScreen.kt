package com.vishingshield.ai.ui.screens.callprotection

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.GppBad
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.model.DetectionSettings
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.InfoNote
import com.vishingshield.ai.ui.components.SettingsGroup
import com.vishingshield.ai.ui.components.SettingsItem
import com.vishingshield.ai.ui.components.StatusHero
import com.vishingshield.ai.ui.components.TurnOffProtectionDialog
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes
import androidx.compose.foundation.layout.fillMaxWidth

/*
 ============================================================
 صفحة Call protection: الدايرة في النص بحالة الحماية، وتحتها زرار تشغيل/قفل،
 وبعدها الفئات اللي التطبيق بيفحصها (4 مفاتيح).
 - قفل الحماية بيطلب تأكيد (نفس نافذة كارت Home).
 - لما الحماية تتقفل، مفاتيح الفئات بتبقى باهتة ومعطّلة.
 - لو الحماية شغالة وكل الفئات مقفولة، الجملة بتنبّه إن مفيش فحص.
 الصفحة stateless: بتاخد الحالة من بره وتبعت الأحداث لبره (MainActivity / ViewModel).
 ============================================================
 */

@Composable
fun CallProtectionScreen(
    isProtected: Boolean,
    detection: DetectionSettings,
    onBack: () -> Unit = {},
    onTurnOn: () -> Unit = {},
    onTurnOff: () -> Unit = {},   // بتتنادى بعد ما المستخدم يأكد القفل
    onDetectionChange: ((DetectionSettings) -> DetectionSettings) -> Unit = {}
) {
    // نافذة تأكيد القفل (بتفضل مفتوحة حتى لو الشاشة اتلفت)
    var showTurnOffDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
    ) {
        DetailHeader(title = stringResource(R.string.protection_title), onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {
            // لو الحماية شغالة بس مفيش أي فئة مختارة، ننبّه بدل ما نقول "بيتفحص" وهو مش بيفحص حاجة
            val noChecks = isProtected && !detection.anyEnabled
            StatusHero(
                icon = if (isProtected) Icons.Outlined.GppGood else Icons.Outlined.GppBad,
                accent = if (isProtected) AppColors.Teal else AppColors.DangerText,
                title = stringResource(if (isProtected) R.string.protection_on else R.string.protection_off),
                subtitle = stringResource(
                    when {
                        !isProtected -> R.string.protection_off_sub
                        noChecks -> R.string.protection_no_checks
                        else -> R.string.protection_on_sub
                    }
                ),
                subtitleColor = if (noChecks) AppColors.Warning else AppColors.TextSecondary,
                buttonText = stringResource(
                    if (isProtected) R.string.protection_turn_off else R.string.home_turn_on_protection
                ),
                filledButton = !isProtected,
                onButtonClick = if (isProtected) { { showTurnOffDialog = true } } else onTurnOn
            )

            SettingsGroup(
                title = stringResource(R.string.protection_what_we_check),
                items = listOf(
                    SettingsItem.Toggle(
                        icon = Icons.Outlined.Timeline,
                        title = stringResource(R.string.protection_patterns),
                        description = stringResource(R.string.protection_patterns_desc),
                        checked = detection.suspiciousPatterns,
                        enabled = isProtected,
                        onCheckedChange = { value ->
                            onDetectionChange { it.copy(suspiciousPatterns = value) }
                        }
                    ),
                    SettingsItem.Toggle(
                        icon = Icons.Outlined.Payments,
                        title = stringResource(R.string.protection_money),
                        description = stringResource(R.string.protection_money_desc),
                        checked = detection.urgentMoney,
                        enabled = isProtected,
                        onCheckedChange = { value ->
                            onDetectionChange { it.copy(urgentMoney = value) }
                        }
                    ),
                    SettingsItem.Toggle(
                        icon = Icons.Outlined.Key,
                        title = stringResource(R.string.protection_otp),
                        description = stringResource(R.string.protection_otp_desc),
                        checked = detection.otpRequests,
                        enabled = isProtected,
                        onCheckedChange = { value ->
                            onDetectionChange { it.copy(otpRequests = value) }
                        }
                    ),
                    SettingsItem.Toggle(
                        icon = Icons.Outlined.AccountBalance,
                        title = stringResource(R.string.protection_impersonation),
                        description = stringResource(R.string.protection_impersonation_desc),
                        checked = detection.impersonation,
                        enabled = isProtected,
                        onCheckedChange = { value ->
                            onDetectionChange { it.copy(impersonation = value) }
                        }
                    )
                )
            )

            InfoNote(text = stringResource(R.string.protection_note))
        }
    }

    if (showTurnOffDialog) {
        TurnOffProtectionDialog(
            onConfirm = {
                showTurnOffDialog = false
                onTurnOff()
            },
            onDismiss = { showTurnOffDialog = false }
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun CallProtectionOnPreview() {
    CallProtectionScreen(isProtected = true, detection = DetectionSettings())
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun CallProtectionOffPreview() {
    CallProtectionScreen(isProtected = false, detection = DetectionSettings())
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun CallProtectionNoChecksPreview() {
    CallProtectionScreen(
        isProtected = true,
        detection = DetectionSettings(
            suspiciousPatterns = false,
            urgentMoney = false,
            otpRequests = false,
            impersonation = false
        )
    )
}