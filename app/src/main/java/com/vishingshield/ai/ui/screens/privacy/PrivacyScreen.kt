package com.vishingshield.ai.ui.screens.privacy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DangerConfirmDialog
import com.vishingshield.ai.ui.components.DangerOutlinedButton
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.SettingsGroup
import com.vishingshield.ai.ui.components.SettingsItem
import com.vishingshield.ai.ui.components.SummaryCard
import com.vishingshield.ai.ui.screens.settings.SettingsPage
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 صفحة Privacy and security:
   - كارت ملخص بيعكس الحالة الحقيقية (Offline mode شغال = البيانات على الموبايل).
   - "Your data": صف بيفتح Offline mode، وصف بيفتح Permissions، وصف معلومة (Stored on this device).
   - "Legal": Privacy policy بتفتح رابط في المتصفح (بتظهر بس لو الرابط اتحط في strings_privacy.xml).
   - زرار Delete my data (أحمر) بنافذة تأكيد، بيمسح بيانات المستخدم من الموبايل.
 الصفحة stateless: الحالة جاية من بره والأحداث بتروح لبره.
 ============================================================
 */
@Composable
fun PrivacyScreen(
    isOfflineMode: Boolean,
    onBack: () -> Unit = {},
    onOpenPage: (SettingsPage) -> Unit = {},   // Offline mode و Permissions بيفتحوا صفحاتهم
    onDeleteData: () -> Unit = {}
) {
    val uriHandler = LocalUriHandler.current
    val policyUrl = stringResource(R.string.privacy_policy_url)
    // الرابط فاضي = مفيش سياسة منشورة لسه، فمنعرضش الصف (مفيش حاجة وهمية يدوس عليها المستخدم)
    val hasPolicy = policyUrl.isNotBlank()

    // النافذة بتفضل مفتوحة حتى لو الشاشة اتلفت
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
    ) {
        DetailHeader(title = stringResource(R.string.settings_privacy_security), onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {
            // القفل مش خطر، فالكارت رمادي مش أحمر (زي صفحة Offline mode)
            if (isOfflineMode) {
                SummaryCard(
                    icon = Icons.Outlined.GppGood,
                    accent = AppColors.Teal,
                    background = AppColors.ProtectedCard,
                    title = stringResource(R.string.privacy_hero_on),
                    subtitle = stringResource(R.string.privacy_hero_on_sub)
                )
            } else {
                SummaryCard(
                    icon = Icons.Outlined.CloudQueue,
                    accent = AppColors.TextSecondary,
                    background = Color.White.copy(alpha = 0.06f),
                    title = stringResource(R.string.privacy_hero_off),
                    subtitle = stringResource(R.string.privacy_hero_off_sub)
                )
            }

            SettingsGroup(
                title = stringResource(R.string.privacy_group_data),
                items = listOf(
                    SettingsItem.Link(
                        icon = Icons.Outlined.PhoneAndroid,
                        title = stringResource(R.string.privacy_analysis),
                        description = stringResource(R.string.privacy_analysis_desc),
                        value = stringResource(
                            if (isOfflineMode) R.string.settings_value_on else R.string.settings_value_off
                        ),
                        onClick = { onOpenPage(SettingsPage.OfflineMode) }
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.AdminPanelSettings,
                        title = stringResource(R.string.settings_permissions),
                        description = stringResource(R.string.privacy_permissions_desc),
                        onClick = { onOpenPage(SettingsPage.Permissions) }
                    ),
                    SettingsItem.Info(
                        icon = Icons.Outlined.Storage,
                        title = stringResource(R.string.privacy_stored),
                        description = stringResource(R.string.privacy_stored_desc)
                    )
                )
            )

            if (hasPolicy) {
                SettingsGroup(
                    title = stringResource(R.string.privacy_group_legal),
                    items = listOf(
                        SettingsItem.Link(
                            icon = Icons.Outlined.Description,
                            title = stringResource(R.string.privacy_policy),
                            description = stringResource(R.string.privacy_policy_desc),
                            external = true,
                            // لو مفيش متصفح أو الرابط مش صالح نتجاهل بدل ما التطبيق يقفل
                            onClick = { runCatching { uriHandler.openUri(policyUrl) } }
                        )
                    )
                )
            }

            DangerOutlinedButton(
                text = stringResource(R.string.privacy_delete),
                icon = Icons.Outlined.DeleteOutline,
                onClick = { showDeleteDialog = true }
            )

            Text(
                text = stringResource(R.string.privacy_delete_hint),
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Caption,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )
        }
    }

    if (showDeleteDialog) {
        DangerConfirmDialog(
            title = stringResource(R.string.privacy_delete_title),
            message = stringResource(R.string.privacy_delete_message),
            confirmText = stringResource(R.string.privacy_delete_confirm),
            onConfirm = {
                showDeleteDialog = false
                onDeleteData()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun PrivacyOnPreview() {
    PrivacyScreen(isOfflineMode = true)
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun PrivacyOffPreview() {
    PrivacyScreen(isOfflineMode = false)
}