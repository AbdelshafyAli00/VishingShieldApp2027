
package com.vishingshield.ai.ui.screens.permissions

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.GppBad
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.InfoNote
import com.vishingshield.ai.ui.components.PermissionStatus
import com.vishingshield.ai.ui.components.SettingsGroup
import com.vishingshield.ai.ui.components.SettingsItem
import com.vishingshield.ai.ui.components.SummaryCard
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

// ============================================================
// Permissions
// ============================================================

// Actual system permissions associated with each permission row.
private val PhonePermissions = listOf(
    Manifest.permission.READ_CALL_LOG
)

private enum class PermissionKind {
    Phone,
    Notifications
}

// ============================================================
// Permissions screen
// ============================================================

@Composable
fun PermissionsScreen(
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current

    var refresh by remember {
        mutableIntStateOf(0)
    }

    // Refresh permission states whenever the user returns to the app.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        refresh++
    }

    val phoneAllowed = remember(refresh) {
        context.allGranted(PhonePermissions)
    }

    val notificationsAllowed = remember(refresh) {
        NotificationManagerCompat
            .from(context)
            .areNotificationsEnabled()
    }

    val phoneBlocked = remember(refresh) {
        context.isBlocked(
            PermissionKind.Phone,
            PhonePermissions
        )
    }

    val notificationsBlocked = remember(refresh) {
        context.isBlocked(
            PermissionKind.Notifications,
            listOf(Manifest.permission.POST_NOTIFICATIONS)
        )
    }

    var pending by remember {
        mutableStateOf<PermissionKind?>(null)
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        val kind = pending
        pending = null

        if (kind != null) {
            context.markRequested(kind)
        }

        refresh++
    }

    fun request(
        kind: PermissionKind,
        permissions: List<String>
    ) {
        val missing = permissions.filter {
            !context.isGranted(it)
        }

        if (missing.isEmpty()) return

        pending = kind
        launcher.launch(missing.toTypedArray())
    }

    fun statusOf(
        allowed: Boolean,
        blocked: Boolean
    ) = when {
        allowed -> PermissionStatus.Allowed
        blocked -> PermissionStatus.Blocked
        else -> PermissionStatus.NotAllowed
    }

    val phoneStatus = statusOf(
        phoneAllowed,
        phoneBlocked
    )

    val notificationsStatus = statusOf(
        notificationsAllowed,
        notificationsBlocked
    )

    PermissionsContent(
        phone = phoneStatus,
        notifications = notificationsStatus,
        onBack = onBack,

        onPhoneClick = {
            if (phoneStatus == PermissionStatus.NotAllowed) {
                request(
                    PermissionKind.Phone,
                    PhonePermissions
                )
            } else {
                context.openAppSettings()
            }
        },

        onNotificationsClick = {
            when {
                notificationsStatus != PermissionStatus.NotAllowed -> {
                    context.openNotificationSettings()
                }

                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                    request(
                        PermissionKind.Notifications,
                        listOf(Manifest.permission.POST_NOTIFICATIONS)
                    )
                }

                else -> {
                    context.openNotificationSettings()
                }
            }
        },

        onOpenSettings = {
            context.openAppSettings()
        }
    )
}

// ============================================================
// Permissions content
// ============================================================

@Composable
fun PermissionsContent(
    phone: PermissionStatus,
    notifications: PermissionStatus,
    onBack: () -> Unit = {},
    onPhoneClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val appColors = LocalAppColors.current

    val allowedText = stringResource(R.string.perm_status_allowed)
    val blockedText = stringResource(R.string.perm_status_blocked)
    val allowText = stringResource(R.string.perm_action_allow)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(R.string.settings_permissions),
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
            when (phone) {
                PermissionStatus.Allowed -> {
                    PermissionsSummary(
                        isOk = true,
                        title = stringResource(R.string.perm_hero_ok),
                        subtitle = stringResource(R.string.perm_hero_ok_sub)
                    )
                }

                PermissionStatus.Blocked -> {
                    PermissionsSummary(
                        isOk = false,
                        title = stringResource(R.string.perm_hero_blocked),
                        subtitle = stringResource(R.string.perm_hero_blocked_sub)
                    )
                }

                PermissionStatus.NotAllowed -> {
                    PermissionsSummary(
                        isOk = false,
                        title = stringResource(R.string.perm_hero_need),
                        subtitle = stringResource(R.string.perm_hero_need_sub)
                    )
                }
            }

            SettingsGroup(
                title = stringResource(R.string.perm_group),
                items = listOf(
                    SettingsItem.Permission(
                        icon = Icons.Outlined.Call,
                        title = stringResource(R.string.perm_phone),
                        description = stringResource(R.string.perm_phone_desc),
                        tag = stringResource(R.string.perm_tag_required),
                        tagColor = appColors.warning,
                        status = phone,
                        statusText = if (
                            phone == PermissionStatus.Blocked
                        ) {
                            blockedText
                        } else {
                            allowedText
                        },
                        actionText = allowText,
                        emphasized = true,
                        onClick = onPhoneClick
                    ),

                    SettingsItem.Permission(
                        icon = Icons.Outlined.Notifications,
                        title = stringResource(R.string.perm_notifications),
                        description = stringResource(R.string.perm_notifications_desc),
                        tag = stringResource(R.string.perm_tag_recommended),
                        tagColor = appColors.primary,
                        status = notifications,
                        statusText = if (
                            notifications == PermissionStatus.Blocked
                        ) {
                            blockedText
                        } else {
                            allowedText
                        },
                        actionText = allowText,
                        onClick = onNotificationsClick
                    )
                )
            )

            if (
                listOf(phone, notifications).any {
                    it == PermissionStatus.Blocked
                }
            ) {
                BlockedCard(
                    onOpenSettings = onOpenSettings
                )
            } else {
                ManageLink(
                    onClick = onOpenSettings
                )
            }

            InfoNote(
                text = stringResource(R.string.perm_local_note)
            )
        }
    }
}

// ============================================================
// Permissions summary card
// ============================================================

@Composable
private fun PermissionsSummary(
    isOk: Boolean,
    title: String,
    subtitle: String
) {
    val appColors = LocalAppColors.current

    SummaryCard(
        icon = if (isOk) {
            Icons.Outlined.GppGood
        } else {
            Icons.Outlined.GppBad
        },
        accent = if (isOk) {
            appColors.primary
        } else {
            appColors.dangerText
        },
        background = if (isOk) {
            appColors.protectedCard
        } else {
            appColors.dangerCard
        },
        title = title,
        subtitle = subtitle
    )
}

// ============================================================
// Manage settings link
// ============================================================

@Composable
private fun ManageLink(
    onClick: () -> Unit
) {
    val appColors = LocalAppColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.perm_manage_settings),
            color = appColors.primary,
            fontSize = TextSizes.Body,
            fontWeight = FontWeight.Medium
        )
    }
}

// ============================================================
// Blocked permission card
// ============================================================

@Composable
private fun BlockedCard(
    onOpenSettings: () -> Unit
) {
    val appColors = LocalAppColors.current
    val buttonShape = RoundedCornerShape(Dimens.CardRadius)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.warning.copy(alpha = 0.12f))
            .padding(Dimens.CardPaddingHorizontal)
    ) {
        Row(
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = appColors.warning,
                modifier = Modifier.size(22.dp)
            )

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Text(
                text = stringResource(R.string.perm_blocked_note),
                color = appColors.textSecondary,
                fontSize = TextSizes.Body
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(buttonShape)
                .background(appColors.primary)
                .clickable(
                    role = Role.Button,
                    onClick = onOpenSettings
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.perm_open_settings),
                color = appColors.background,
                fontSize = TextSizes.SectionTitle,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ============================================================
// System permission helpers
// ============================================================

private fun Context.isGranted(
    permission: String
): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        permission
    ) == PackageManager.PERMISSION_GRANTED
}

private fun Context.allGranted(
    permissions: List<String>
): Boolean {
    return permissions.all {
        isGranted(it)
    }
}

private const val RequestsPrefs = "permission_requests"

private fun Context.markRequested(
    kind: PermissionKind
) {
    getSharedPreferences(
        RequestsPrefs,
        Context.MODE_PRIVATE
    )
        .edit()
        .putBoolean(kind.name, true)
        .apply()
}

private fun Context.wasRequested(
    kind: PermissionKind
): Boolean {
    return getSharedPreferences(
        RequestsPrefs,
        Context.MODE_PRIVATE
    ).getBoolean(kind.name, false)
}

private fun Context.isBlocked(
    kind: PermissionKind,
    permissions: List<String>
): Boolean {
    if (!wasRequested(kind)) return false

    val activity = findActivity() ?: return false

    val missing = permissions.filter {
        !isGranted(it)
    }

    return missing.isNotEmpty() &&
            missing.none {
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    it
                )
            }
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}

// ============================================================
// Open app settings
// ============================================================

private fun Context.openAppSettings() {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS
    ).apply {
        data = Uri.fromParts(
            "package",
            packageName,
            null
        )
    }

    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // No settings screen available.
    }
}

// ============================================================
// Open notification settings
// ============================================================

private fun Context.openNotificationSettings() {
    val intent = Intent(
        Settings.ACTION_APP_NOTIFICATION_SETTINGS
    ).apply {
        putExtra(
            Settings.EXTRA_APP_PACKAGE,
            packageName
        )
    }

    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        openAppSettings()
    }
}

// ============================================================
// Previews
// ============================================================

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun PermissionsAllowedPreview() {
    PermissionsContent(
        phone = PermissionStatus.Allowed,
        notifications = PermissionStatus.Allowed
    )
}

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun PermissionsNeededPreview() {
    PermissionsContent(
        phone = PermissionStatus.NotAllowed,
        notifications = PermissionStatus.NotAllowed
    )
}

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun PermissionsBlockedPreview() {
    PermissionsContent(
        phone = PermissionStatus.Blocked,
        notifications = PermissionStatus.NotAllowed
    )
}
