package com.vishingshield.ai.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ContactPhone
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.ScreenContainer
import com.vishingshield.ai.ui.components.SettingsGroup
import com.vishingshield.ai.ui.components.SettingsItem
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/*
 ============================================================
 صفحة Settings. بتتبني من المكونات المشتركة (ScreenContainer + SettingsGroup)،
 فالمسافات والهيدر زي باقي الصفحات بالظبط.
 الصفحة stateless: بتاخد الحالة من بره (MainActivity / ViewModel) وتبعت الأحداث لبره.
 ============================================================
 */
@Composable
fun SettingsScreen(
    isCallProtectionOn: Boolean = true,        // نفس حالة كارت Protected في Home
    isOfflineMode: Boolean = true,
    onOfflineModeChange: (Boolean) -> Unit = {},
    onLogOut: () -> Unit = {}
) {
    // النافذة بتفضل مفتوحة حتى لو الشاشة اتلفت
    var showLogOutDialog by rememberSaveable { mutableStateOf(false) }

    ScreenContainer(title = stringResource(R.string.nav_settings)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {
            ProfileCard(onClick = { /* TODO: صفحة الحساب */ })

            SettingsGroup(
                title = stringResource(R.string.settings_group_protection),
                items = listOf(
                    SettingsItem.Link(
                        icon = Icons.Outlined.GppGood,
                        title = stringResource(R.string.settings_call_protection),
                        value = stringResource(
                            if (isCallProtectionOn) R.string.settings_value_on else R.string.settings_value_off
                        )
                    ),
                    SettingsItem.Toggle(
                        icon = Icons.Outlined.PersonOff,
                        title = stringResource(R.string.settings_offline_mode),
                        checked = isOfflineMode,
                        onCheckedChange = onOfflineModeChange
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.AdminPanelSettings,
                        title = stringResource(R.string.settings_permissions)
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.Security,
                        title = stringResource(R.string.settings_privacy_security)
                    )
                )
            )

            SettingsGroup(
                title = stringResource(R.string.settings_group_preferences),
                items = listOf(
                    SettingsItem.Link(
                        icon = Icons.Outlined.ContactPhone,
                        title = stringResource(R.string.settings_my_numbers)
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.Notifications,
                        title = stringResource(R.string.settings_notifications)
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.Language,
                        title = stringResource(R.string.settings_language),
                        value = stringResource(R.string.settings_value_english)
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.Palette,
                        title = stringResource(R.string.settings_theme),
                        value = stringResource(R.string.settings_value_dark)
                    )
                )
            )

            SettingsGroup(
                title = stringResource(R.string.settings_group_support),
                items = listOf(
                    SettingsItem.Link(
                        icon = Icons.Outlined.Info,
                        title = stringResource(R.string.settings_about)
                    ),
                    SettingsItem.Link(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = stringResource(R.string.settings_help_support)
                    )
                )
            )

            LogOutButton(onClick = { showLogOutDialog = true })
        }
    }

    if (showLogOutDialog) {
        LogOutDialog(
            onConfirm = {
                showLogOutDialog = false
                onLogOut()
            },
            onDismiss = { showLogOutDialog = false }
        )
    }
}

// كارت المستخدم اللي فوق (الاسم والرقم مؤقتين لحد ما نربط الحساب)
@Composable
private fun ProfileCard(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(Dimens.CardPaddingHorizontal),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.LeadingIconSize)
                .clip(CircleShape)
                .background(AppColors.TextSecondary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = AppColors.Background,
                modifier = Modifier.size(Dimens.LeadingGlyphSize)
            )
        }

        Spacer(Modifier.width(Dimens.CardInnerGap))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_username_placeholder),
                color = AppColors.TextPrimary,
                fontSize = TextSizes.Title,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.settings_phone_placeholder),
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Body
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = AppColors.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

// زرار تسجيل الخروج: حدود حمرا من غير تعبئة، فهو واضح من غير ما يشد العين أول ما تفتحي الصفحة
@Composable
private fun LogOutButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(Dimens.CardRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .border(1.dp, AppColors.DangerText.copy(alpha = 0.5f), shape)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.Logout,
            contentDescription = null,
            tint = AppColors.DangerText,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.settings_log_out),
            color = AppColors.DangerText,
            fontSize = TextSizes.SectionTitle,
            fontWeight = FontWeight.Medium
        )
    }
}

// نافذة تأكيد تسجيل الخروج
@Composable
private fun LogOutDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        title = {
            Text(
                text = stringResource(R.string.settings_log_out_title),
                color = AppColors.TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = stringResource(R.string.settings_log_out_message),
                color = AppColors.TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.settings_log_out),
                    color = AppColors.DangerText
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = AppColors.Teal
                )
            }
        }
    )
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun SettingsScreenPreview() {
    SettingsScreen()
}