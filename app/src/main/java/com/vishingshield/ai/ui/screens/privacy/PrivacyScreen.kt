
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DangerConfirmDialog
import com.vishingshield.ai.ui.components.DangerOutlinedButton
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.InfoNote
import com.vishingshield.ai.ui.components.SettingsGroup
import com.vishingshield.ai.ui.components.SettingsItem
import com.vishingshield.ai.ui.components.SummaryCard
import com.vishingshield.ai.ui.screens.settings.SettingsPage
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

/*
 * Privacy and Security screen.
 *
 * - Displays a summary of the current data handling approach.
 * - Provides access to permissions settings.
 * - Shows where data is stored.
 * - Opens the in-app privacy policy.
 * - Provides a confirmation dialog before requesting data deletion.
 *
 * The screen keeps its actions external through callbacks.
 */

@Composable
fun PrivacyScreen(
    onBack: () -> Unit = {},
    onOpenPage: (SettingsPage) -> Unit = {},
    onDeleteData: () -> Unit = {},
    onPrivacyPolicyClick: () -> Unit = {}
) {
    val appColors = LocalAppColors.current

    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(R.string.settings_privacy_security),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(
                Dimens.CardInnerGap
            )
        ) {
            SummaryCard(
                icon = Icons.Outlined.PrivacyTip,
                accent = appColors.primary,
                background = appColors.protectedCard,
                title = stringResource(R.string.privacy_hero_on),
                subtitle = stringResource(R.string.privacy_hero_on_sub)
            )

            InfoNote(
                text = stringResource(R.string.privacy_note)
            )

            SettingsGroup(
                title = stringResource(R.string.privacy_group_data),
                items = listOf(
                    SettingsItem.Link(
                        icon = Icons.Outlined.AdminPanelSettings,
                        title = stringResource(R.string.settings_permissions),
                        description = stringResource(
                            R.string.privacy_permissions_desc
                        ),
                        onClick = {
                            onOpenPage(SettingsPage.Permissions)
                        }
                    ),

                    SettingsItem.Info(
                        icon = Icons.Outlined.Storage,
                        title = stringResource(R.string.privacy_stored),
                        description = stringResource(
                            R.string.privacy_stored_desc
                        )
                    )
                )
            )

            SettingsGroup(
                title = stringResource(R.string.privacy_group_legal),
                items = listOf(
                    SettingsItem.Link(
                        icon = Icons.Outlined.Description,
                        title = stringResource(R.string.privacy_policy),
                        description = stringResource(
                            R.string.privacy_policy_desc
                        ),
                        onClick = onPrivacyPolicyClick
                    )
                )
            )

            DangerOutlinedButton(
                text = stringResource(R.string.privacy_delete),
                icon = Icons.Outlined.DeleteOutline,
                onClick = {
                    showDeleteDialog = true
                }
            )

            Text(
                text = stringResource(R.string.privacy_delete_hint),
                color = appColors.textSecondary,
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
            onDismiss = {
                showDeleteDialog = false
            }
        )
    }
}

// ============================================================
// Preview
// ============================================================

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun PrivacyOnPreview() {
    PrivacyScreen()
}
