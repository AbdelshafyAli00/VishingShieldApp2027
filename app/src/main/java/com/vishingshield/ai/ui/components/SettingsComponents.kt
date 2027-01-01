
package com.vishingshield.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

internal val RowMinHeight = 52.dp
internal val IconSlot = 28.dp
internal val IconGlyph = 24.dp
internal val IconTextGap = 14.dp

sealed interface SettingsItem {
    val icon: ImageVector
    val title: String

    data class Link(
        override val icon: ImageVector,
        override val title: String,
        val value: String? = null,
        val onClick: () -> Unit = {},
        val description: String? = null,
        val external: Boolean = false
    ) : SettingsItem

    data class Toggle(
        override val icon: ImageVector,
        override val title: String,
        val checked: Boolean,
        val onCheckedChange: (Boolean) -> Unit,
        val description: String? = null,
        val enabled: Boolean = true
    ) : SettingsItem

    data class Info(
        override val icon: ImageVector,
        override val title: String,
        val description: String? = null,
        val value: String? = null,
        val highlight: Boolean = false
    ) : SettingsItem

    data class Permission(
        override val icon: ImageVector,
        override val title: String,
        val description: String,
        val tag: String,
        val tagColor: Color,
        val status: PermissionStatus,
        val statusText: String,
        val actionText: String,
        val emphasized: Boolean = false,
        val onClick: () -> Unit = {}
    ) : SettingsItem
}

enum class PermissionStatus {
    Allowed,
    NotAllowed,
    Blocked
}

@Composable
fun GroupTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current

    Text(
        text = text,
        color = appColors.textSecondary,
        fontSize = TextSizes.SectionHeader,
        fontWeight = FontWeight.Medium,
        modifier = modifier.padding(
            start = 4.dp,
            bottom = 6.dp
        )
    )
}

@Composable
fun SettingsGroup(
    title: String,
    items: List<SettingsItem>,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        if (title.isNotBlank()) {
            GroupTitle(title)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dimens.CardRadius))
                .background(appColors.surface)
        ) {
            items.forEachIndexed { index, item ->

                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(
                            start = Dimens.CardPaddingHorizontal +
                                    IconSlot + IconTextGap
                        ),
                        thickness = 0.5.dp,
                        color = appColors.inputBackground.copy(alpha = 0.6f)
                    )
                }

                when (item) {
                    is SettingsItem.Link -> SettingsLinkRow(item)
                    is SettingsItem.Toggle -> SettingsToggleRow(item)
                    is SettingsItem.Info -> SettingsInfoRow(item)
                    is SettingsItem.Permission -> SettingsPermissionRow(item)
                }
            }
        }
    }
}

@Composable
private fun SettingsIcon(icon: ImageVector) {
    val appColors = LocalAppColors.current

    Box(
        modifier = Modifier.size(IconSlot),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = appColors.primary,
            modifier = Modifier.size(IconGlyph)
        )
    }
}

@Composable
private fun SettingsRowText(
    title: String,
    description: String?,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current

    Column(modifier = modifier) {
        Text(
            text = title,
            color = appColors.textPrimary,
            fontSize = TextSizes.SectionTitle,
            fontWeight = FontWeight.Medium
        )

        if (description != null) {
            Text(
                text = description,
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption
            )
        }
    }
}

@Composable
private fun SettingsLinkRow(item: SettingsItem.Link) {
    val appColors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight)
            .clickable(
                role = Role.Button,
                onClick = item.onClick
            )
            .padding(
                horizontal = Dimens.CardPaddingHorizontal,
                vertical = Dimens.CardPaddingVertical
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(item.icon)

        Spacer(Modifier.width(IconTextGap))

        SettingsRowText(
            title = item.title,
            description = item.description,
            modifier = Modifier.weight(1f)
        )

        if (item.value != null) {
            Text(
                text = item.value,
                color = appColors.textSecondary,
                fontSize = TextSizes.Body
            )

            Spacer(Modifier.width(4.dp))
        }

        Icon(
            imageVector = if (item.external) {
                Icons.AutoMirrored.Outlined.OpenInNew
            } else {
                Icons.AutoMirrored.Filled.KeyboardArrowRight
            },
            contentDescription = null,
            tint = appColors.textSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsInfoRow(item: SettingsItem.Info) {
    val appColors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight)
            .padding(
                horizontal = Dimens.CardPaddingHorizontal,
                vertical = Dimens.CardPaddingVertical
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(item.icon)

        Spacer(Modifier.width(IconTextGap))

        SettingsRowText(
            title = item.title,
            description = item.description,
            modifier = Modifier.weight(1f)
        )

        if (item.value != null) {
            Spacer(Modifier.width(8.dp))

            if (item.highlight) {
                Text(
                    text = item.value,
                    color = appColors.primary,
                    fontSize = TextSizes.Body,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(appColors.primary.copy(alpha = 0.15f))
                        .padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                )
            } else {
                Text(
                    text = item.value,
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Body
                )
            }
        }
    }
}

@Composable
private fun SettingsPermissionRow(item: SettingsItem.Permission) {
    val appColors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight)
            .clickable(
                role = Role.Button,
                onClick = item.onClick
            )
            .padding(
                horizontal = Dimens.CardPaddingHorizontal,
                vertical = Dimens.CardPaddingVertical
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(item.icon)

        Spacer(Modifier.width(IconTextGap))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            SettingsRowText(
                title = item.title,
                description = item.description
            )

            Text(
                text = item.tag,
                color = item.tagColor,
                fontSize = TextSizes.Caption,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(item.tagColor.copy(alpha = 0.15f))
                    .padding(
                        horizontal = 8.dp,
                        vertical = 2.dp
                    )
            )
        }

        Spacer(Modifier.width(8.dp))

        when (item.status) {
            PermissionStatus.Allowed -> {
                PermissionPill(
                    text = item.statusText,
                    color = appColors.primary,
                    showCheck = true
                )
            }

            PermissionStatus.Blocked -> {
                PermissionPill(
                    text = item.statusText,
                    color = appColors.dangerText,
                    showCheck = false
                )
            }

            PermissionStatus.NotAllowed -> {
                val shape = RoundedCornerShape(50)

                Text(
                    text = item.actionText,
                    color = if (item.emphasized) {
                        appColors.background
                    } else {
                        appColors.primary
                    },
                    fontSize = TextSizes.Body,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(shape)
                        .then(
                            if (item.emphasized) {
                                Modifier.background(appColors.primary)
                            } else {
                                Modifier.border(
                                    1.dp,
                                    appColors.primary.copy(alpha = 0.6f),
                                    shape
                                )
                            }
                        )
                        .padding(
                            horizontal = 16.dp,
                            vertical = 7.dp
                        )
                )
            }
        }
    }
}

@Composable
private fun PermissionPill(
    text: String,
    color: Color,
    showCheck: Boolean
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showCheck) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )

            Spacer(Modifier.width(4.dp))
        }

        Text(
            text = text,
            color = color,
            fontSize = TextSizes.Body,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SettingsToggleRow(item: SettingsItem.Toggle) {
    val appColors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (item.enabled) 1f else 0.4f)
            .heightIn(min = RowMinHeight)
            .toggleable(
                value = item.checked,
                enabled = item.enabled,
                role = Role.Switch,
                onValueChange = item.onCheckedChange
            )
            .padding(
                horizontal = Dimens.CardPaddingHorizontal,
                vertical = Dimens.CardPaddingVertical
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(item.icon)

        Spacer(Modifier.width(IconTextGap))

        SettingsRowText(
            title = item.title,
            description = item.description,
            modifier = Modifier.weight(1f)
        )

        Switch(
            checked = item.checked,
            onCheckedChange = null,
            enabled = item.enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = appColors.background,
                checkedTrackColor = appColors.primary,
                checkedBorderColor = appColors.primary,
                uncheckedThumbColor = appColors.textSecondary,
                uncheckedTrackColor = appColors.inputBackground,
                uncheckedBorderColor = appColors.textSecondary.copy(alpha = 0.5f)
            )
        )
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFF16213E,
    widthDp = 412
)
@Composable
private fun SettingsGroupPreview() {
    Column(
        modifier = Modifier.padding(Dimens.ScreenHorizontal),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
    ) {
        SettingsGroup(
            title = "Protection",
            items = listOf(
                SettingsItem.Link(
                    Icons.Outlined.GppGood,
                    "Call protection",
                    value = "On"
                ),
                SettingsItem.Link(
                    Icons.Outlined.Lock,
                    "Privacy and security"
                )
            )
        )

        SettingsGroup(
            title = "Preferences",
            items = listOf(
                SettingsItem.Link(
                    Icons.Outlined.Notifications,
                    "Notifications"
                ),
                SettingsItem.Link(
                    Icons.Outlined.Language,
                    "Language",
                    value = "English"
                ),
                SettingsItem.Link(
                    Icons.Outlined.Palette,
                    "Theme",
                    value = "Dark"
                ),
                SettingsItem.Toggle(
                    Icons.Outlined.Info,
                    "Off example",
                    checked = false,
                    onCheckedChange = {}
                )
            )
        )
    }
}
