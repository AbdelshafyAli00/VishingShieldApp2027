package com.vishingshield.ai.ui.screens.offlinemode

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.InfoNote
import com.vishingshield.ai.ui.components.SettingsGroup
import com.vishingshield.ai.ui.components.SettingsItem
import com.vishingshield.ai.ui.components.StatusHero
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens

/*
 ============================================================
 صفحة Offline mode: نفس شكل Call protection (الدايرة + الحالة + الزرار)،
 وتحتها قسم "On this device" بحالة الفحص المحلي والموديل، وملاحظة بسيطة عن الحدود.
 - التشغيل والقفل من غير نافذة تأكيد (مش قرار حساس زي قفل الحماية).
 - القيم اللي في القسم (Ready / Version 1.0 / When online) تجريبية لحد ما نوصل الموديل الحقيقي.
 الصفحة stateless: بتاخد الحالة من بره وتبعت الأحداث لبره (MainActivity / ViewModel).
 ============================================================
 */
@Composable
fun OfflineModeScreen(
    isOfflineMode: Boolean,
    onBack: () -> Unit = {},
    onOfflineModeChange: (Boolean) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
    ) {
        DetailHeader(title = stringResource(R.string.settings_offline_mode), onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {
            StatusHero(
                icon = Icons.Outlined.WifiOff,
                // القفل مش خطر زي قفل الحماية، فلونه رمادي مش أحمر
                accent = if (isOfflineMode) AppColors.Teal else AppColors.TextSecondary,
                titleColor = if (isOfflineMode) AppColors.Teal else AppColors.TextPrimary,
                title = stringResource(if (isOfflineMode) R.string.offline_on else R.string.offline_off),
                subtitle = stringResource(
                    if (isOfflineMode) R.string.offline_on_sub else R.string.offline_off_sub
                ),
                buttonText = stringResource(
                    if (isOfflineMode) R.string.offline_turn_off else R.string.offline_turn_on
                ),
                filledButton = !isOfflineMode,
                onButtonClick = { onOfflineModeChange(!isOfflineMode) }
            )

            SettingsGroup(
                title = stringResource(R.string.offline_section),
                items = listOf(
                    SettingsItem.Info(
                        icon = Icons.Outlined.CheckCircle,
                        title = stringResource(R.string.offline_local_checks),
                        description = stringResource(R.string.offline_local_checks_desc),
                        value = stringResource(R.string.offline_ready),
                        highlight = true
                    ),
                    SettingsItem.Info(
                        icon = Icons.Outlined.Psychology,
                        title = stringResource(R.string.offline_model),
                        description = stringResource(R.string.offline_model_desc),
                        value = stringResource(R.string.offline_model_value)
                    ),
                    SettingsItem.Info(
                        icon = Icons.Outlined.Refresh,
                        title = stringResource(R.string.offline_updates),
                        description = stringResource(R.string.offline_updates_desc),
                        value = stringResource(R.string.offline_updates_value)
                    )
                )
            )

            InfoNote(text = stringResource(R.string.offline_note), isWarning = true)
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun OfflineModeOnPreview() {
    OfflineModeScreen(isOfflineMode = true)
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun OfflineModeOffPreview() {
    OfflineModeScreen(isOfflineMode = false)
}