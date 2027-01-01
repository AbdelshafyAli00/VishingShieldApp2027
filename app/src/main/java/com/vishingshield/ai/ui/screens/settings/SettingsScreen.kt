package com.vishingshield.ai.ui.screens.settings

import androidx.compose.ui.platform.LocalContext
import android.content.Context
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.ContactPhone
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.model.UserProfile
import com.vishingshield.ai.model.sampleProfile
import com.vishingshield.ai.ui.components.LogOutButton
import com.vishingshield.ai.ui.components.LogOutDialog
import com.vishingshield.ai.ui.components.ProfileAvatar
import com.vishingshield.ai.ui.components.ScreenContainer
import com.vishingshield.ai.ui.components.SettingsGroup
import com.vishingshield.ai.ui.components.SettingsItem
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

@Composable
fun SettingsScreen(
    isCallProtectionOn: Boolean = true,
    profile: UserProfile = sampleProfile,
    onOpenPage: (SettingsPage) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onLogOut: () -> Unit = {}
) {
    var showLogOutDialog by rememberSaveable {
        mutableStateOf(false)
    }

    val savedTheme = LocalContext.current
        .getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        .getString("app_theme", "Dark Mode")

    ScreenContainer(title = stringResource(R.string.nav_settings)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {
            ProfileCard(
                profile = profile,
                onClick = onProfileClick
            )

            SettingsGroup(
                title = stringResource(R.string.settings_group_protection),
                items = listOf(
                    SettingsItem.Link(
                        icon = Icons.Outlined.GppGood,
                        title = stringResource(R.string.settings_call_protection),
                        value = stringResource(
                            if (isCallProtectionOn) {
                                R.string.settings_value_on
                            } else {
                                R.string.settings_value_off
                            }
                        ),
                        onClick = {
                            onOpenPage(SettingsPage.CallProtection)
                        }
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.Block,
                        title = stringResource(R.string.blocked_title),
                        onClick = {
                            onOpenPage(SettingsPage.BlockedNumbers)
                        }
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.AdminPanelSettings,
                        title = stringResource(R.string.settings_permissions),
                        onClick = {
                            onOpenPage(SettingsPage.Permissions)
                        }
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.Security,
                        title = stringResource(R.string.settings_privacy_security),
                        onClick = {
                            onOpenPage(SettingsPage.Privacy)
                        }
                    )
                )
            )

            SettingsGroup(
                title = stringResource(R.string.settings_group_preferences),
                items = listOf(
                    SettingsItem.Link(
                        icon = Icons.Outlined.ContactPhone,
                        title = stringResource(R.string.settings_my_numbers),
                        onClick = {
                            onOpenPage(SettingsPage.MyNumbers)
                        }
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.Notifications,
                        title = stringResource(R.string.settings_notifications),
                        onClick = {
                            onOpenPage(SettingsPage.Notifications)
                        }
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.Language,
                        title = stringResource(R.string.settings_language),
                        value = stringResource(
                            if (LocalConfiguration.current.locales[0].language == "ar") {
                                R.string.language_screen_arabic
                            } else {
                                R.string.settings_value_english
                            }
                        ),
                        onClick = {
                            onOpenPage(SettingsPage.Language)
                        }
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.Palette,
                        title = stringResource(R.string.settings_theme),
                        value = stringResource(
                            when (savedTheme) {
                                "Light Mode" -> R.string.settings_value_light
                                "System Mode" -> R.string.settings_value_system
                                else -> R.string.settings_value_dark
                            }
                        ),
                        onClick = {
                            onOpenPage(SettingsPage.Theme)
                        }
                    )
                )
            )

            SettingsGroup(
                title = stringResource(R.string.settings_group_support),
                items = listOf(
                    SettingsItem.Link(
                        icon = Icons.Outlined.Info,
                        title = stringResource(R.string.settings_about),
                        onClick = {
                            onOpenPage(SettingsPage.About)
                        }
                    ),
                    SettingsItem.Link(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = stringResource(R.string.settings_help_support),
                        onClick = {
                            onOpenPage(SettingsPage.Help)
                        }
                    )
                )
            )

            LogOutButton(
                onClick = {
                    showLogOutDialog = true
                }
            )
        }
    }

    if (showLogOutDialog) {
        LogOutDialog(
            onConfirm = {
                showLogOutDialog = false
                onLogOut()
            },
            onDismiss = {
                showLogOutDialog = false
            }
        )
    }
}

@Composable
private fun ProfileCard(
    profile: UserProfile,
    onClick: () -> Unit
) {
    val appColors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.surface)
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(Dimens.CardPaddingHorizontal),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileAvatar(
            profile = profile,
            size = Dimens.LeadingIconSize,
            textSize = 18.sp,
            accent = appColors.primary
        )

        Spacer(
            modifier = Modifier.width(Dimens.CardInnerGap)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {
            if (profile.fullName.isBlank()) {
                Text(
                    text = stringResource(R.string.profile_add_name),
                    color = appColors.primary,
                    fontSize = TextSizes.Title,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = stringResource(R.string.profile_setup),
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Body
                )
            } else {
                Text(
                    text = profile.fullName,
                    color = appColors.textPrimary,
                    fontSize = TextSizes.Title,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = profile.phone.ifBlank {
                        stringResource(R.string.profile_add_phone)
                    },
                    color = if (profile.phone.isBlank()) {
                        appColors.primary
                    } else {
                        appColors.textSecondary
                    },
                    fontSize = TextSizes.Body
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = appColors.textSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun SettingsScreenPreview() {
    SettingsScreen()
}