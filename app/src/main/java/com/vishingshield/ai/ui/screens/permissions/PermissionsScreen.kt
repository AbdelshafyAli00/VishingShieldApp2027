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
import androidx.compose.material.icons.outlined.Sms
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
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 صفحة Permissions: كارت ملخص فوق (الحماية شغالة؟)، وتحته كارت واحد فيه 3 صلاحيات
 كل واحدة بتصنيفها (Required / Recommended / Optional) وحالتها (Allowed / Allow / Blocked).

 الصفحة نسختين:
   PermissionsScreen  = بتسأل النظام عن الحالة وتطلب الصلاحيات (محتاجة Context).
   PermissionsContent = بترسم الشكل بس من الحالات اللي بتاخدها (عشان الـ Preview والاختبار).

 الضغط على الصف (الصلاحية المسموحة صف للعرض بس، لأن أندرويد مش بيسمح للتطبيق يسحبها):
   - لسه مش مسموحة → بيطلب الصلاحية من النظام.
   - Blocked        → بيفتح إعدادات التطبيق.
 ولو المستخدم عايز يسحب صلاحية، فيه رابط "Manage in phone settings" تحت الكارت.
 Blocked = المستخدم رفض مرتين، فأندرويد مش بيعرض نافذة الطلب تاني. بنكتشفها لما الطلب
 يرجع مرفوض وshouldShowRequestPermissionRationale بـ false، وكارت "Open settings" بيظهر.
 ============================================================
 */

// الصلاحيات الحقيقية اللي ورا كل صف
private val PhonePermissions = listOf(
    Manifest.permission.READ_PHONE_STATE,
    Manifest.permission.READ_CALL_LOG
)
private val SmsPermissions = listOf(Manifest.permission.READ_SMS)

private enum class PermissionKind { Phone, Notifications, Sms }

@Composable
fun PermissionsScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current

    // بنرجع نقرا الحالة كل ما المستخدم يرجع من إعدادات النظام
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }

    val phoneAllowed = remember(refresh) { context.allGranted(PhonePermissions) }
    val smsAllowed = remember(refresh) { context.allGranted(SmsPermissions) }
    val notificationsAllowed = remember(refresh) {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    // Blocked = اتطلبت قبل كده، ومش مسموحة، والنظام مش هيعرض الطلب تاني.
    // السجل محفوظ على الموبايل، فالحالة بتفضل صح حتى لو الصفحة اتقفلت واتفتحت تاني.
    val phoneBlocked = remember(refresh) { context.isBlocked(PermissionKind.Phone, PhonePermissions) }
    val smsBlocked = remember(refresh) { context.isBlocked(PermissionKind.Sms, SmsPermissions) }
    val notificationsBlocked = remember(refresh) {
        context.isBlocked(PermissionKind.Notifications, listOf(Manifest.permission.POST_NOTIFICATIONS))
    }

    // الصلاحيات اللي النظام منعنا نطلبها تاني، والصلاحية اللي الطلب الحالي بتاعها
    var pending by remember { mutableStateOf<PermissionKind?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        val kind = pending
        pending = null
        // بنسجّل إننا طلبنا الصلاحية دي، عشان نعرف بعد كده لو النظام بطّل يسأل
        if (kind != null) context.markRequested(kind)
        refresh++
    }

    fun request(kind: PermissionKind, permissions: List<String>) {
        val missing = permissions.filter { !context.isGranted(it) }
        if (missing.isEmpty()) return
        pending = kind
        launcher.launch(missing.toTypedArray())
    }

    fun statusOf(allowed: Boolean, blocked: Boolean) = when {
        allowed -> PermissionStatus.Allowed
        blocked -> PermissionStatus.Blocked
        else -> PermissionStatus.NotAllowed
    }

    val phoneStatus = statusOf(phoneAllowed, phoneBlocked)
    val notificationsStatus = statusOf(notificationsAllowed, notificationsBlocked)
    val smsStatus = statusOf(smsAllowed, smsBlocked)

    PermissionsContent(
        phone = phoneStatus,
        notifications = notificationsStatus,
        sms = smsStatus,
        onBack = onBack,
        onPhoneClick = {
            if (phoneStatus == PermissionStatus.NotAllowed) request(PermissionKind.Phone, PhonePermissions)
            else context.openAppSettings()   // Blocked
        },
        onNotificationsClick = {
            when {
                notificationsStatus != PermissionStatus.NotAllowed -> context.openNotificationSettings()
                // قبل أندرويد 13 مفيش نافذة طلب للإشعارات، فنفتح الإعدادات
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                    request(PermissionKind.Notifications, listOf(Manifest.permission.POST_NOTIFICATIONS))
                else -> context.openNotificationSettings()
            }
        },
        onSmsClick = {
            if (smsStatus == PermissionStatus.NotAllowed) request(PermissionKind.Sms, SmsPermissions)
            else context.openAppSettings()
        },
        onOpenSettings = { context.openAppSettings() }
    )
}

@Composable
fun PermissionsContent(
    phone: PermissionStatus,
    notifications: PermissionStatus,
    sms: PermissionStatus,
    onBack: () -> Unit = {},
    onPhoneClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onSmsClick: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val allowedText = stringResource(R.string.perm_status_allowed)
    val blockedText = stringResource(R.string.perm_status_blocked)
    val allowText = stringResource(R.string.perm_action_allow)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
    ) {
        DetailHeader(title = stringResource(R.string.settings_permissions), onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {
            // الحماية الأساسية بتعتمد على صلاحية الـ Phone بس
            when (phone) {
                PermissionStatus.Allowed -> PermissionsSummary(
                    isOk = true,
                    title = stringResource(R.string.perm_hero_ok),
                    subtitle = stringResource(R.string.perm_hero_ok_sub)
                )
                PermissionStatus.Blocked -> PermissionsSummary(
                    isOk = false,
                    title = stringResource(R.string.perm_hero_blocked),
                    subtitle = stringResource(R.string.perm_hero_blocked_sub)
                )
                PermissionStatus.NotAllowed -> PermissionsSummary(
                    isOk = false,
                    title = stringResource(R.string.perm_hero_need),
                    subtitle = stringResource(R.string.perm_hero_need_sub)
                )
            }

            SettingsGroup(
                title = stringResource(R.string.perm_group),
                items = listOf(
                    SettingsItem.Permission(
                        icon = Icons.Outlined.Call,
                        title = stringResource(R.string.perm_phone),
                        description = stringResource(R.string.perm_phone_desc),
                        tag = stringResource(R.string.perm_tag_required),
                        tagColor = AppColors.Warning,
                        status = phone,
                        statusText = if (phone == PermissionStatus.Blocked) blockedText else allowedText,
                        actionText = allowText,
                        emphasized = true,   // الأساسية: زرار Allow مصمت
                        onClick = onPhoneClick
                    ),
                    SettingsItem.Permission(
                        icon = Icons.Outlined.Notifications,
                        title = stringResource(R.string.perm_notifications),
                        description = stringResource(R.string.perm_notifications_desc),
                        tag = stringResource(R.string.perm_tag_recommended),
                        tagColor = AppColors.Teal,
                        status = notifications,
                        statusText = if (notifications == PermissionStatus.Blocked) blockedText else allowedText,
                        actionText = allowText,
                        onClick = onNotificationsClick
                    ),
                    SettingsItem.Permission(
                        icon = Icons.Outlined.Sms,
                        title = stringResource(R.string.perm_sms),
                        description = stringResource(R.string.perm_sms_desc),
                        tag = stringResource(R.string.perm_tag_optional),
                        tagColor = AppColors.TextSecondary,
                        status = sms,
                        statusText = if (sms == PermissionStatus.Blocked) blockedText else allowedText,
                        actionText = allowText,
                        onClick = onSmsClick
                    )
                )
            )

            // كارت "Open settings" بيظهر بس لو في صلاحية اتمنعت فعلاً، وإلا رابط هادي لإعدادات النظام
            if (listOf(phone, notifications, sms).any { it == PermissionStatus.Blocked }) {
                BlockedCard(onOpenSettings = onOpenSettings)
            } else {
                ManageLink(onClick = onOpenSettings)
            }

            InfoNote(text = stringResource(R.string.perm_local_note))
        }
    }
}

// الكارت اللي فوق: أخضر لو الحماية شغالة، أحمر لو الصلاحية الأساسية ناقصة (نفس ألوان كارت Home)
@Composable
private fun PermissionsSummary(isOk: Boolean, title: String, subtitle: String) {
    SummaryCard(
        icon = if (isOk) Icons.Outlined.GppGood else Icons.Outlined.GppBad,
        accent = if (isOk) AppColors.Teal else AppColors.DangerText,
        background = if (isOk) AppColors.ProtectedCard else AppColors.DangerCard,
        title = title,
        subtitle = subtitle
    )
}

// رابط هادي لسحب أي صلاحية من إعدادات النظام
@Composable
private fun ManageLink(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.perm_manage_settings),
            color = AppColors.Teal,
            fontSize = TextSizes.Body,
            fontWeight = FontWeight.Medium
        )
    }
}

// تنبيه برتقالي + زرار بيفتح إعدادات التطبيق
@Composable
private fun BlockedCard(onOpenSettings: () -> Unit) {
    val buttonShape = RoundedCornerShape(Dimens.CardRadius)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Warning.copy(alpha = 0.12f))
            .padding(Dimens.CardPaddingHorizontal)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = AppColors.Warning,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.perm_blocked_note),
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Body
            )
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(buttonShape)
                .background(AppColors.Teal)
                .clickable(role = Role.Button, onClick = onOpenSettings),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.perm_open_settings),
                color = AppColors.Background,
                fontSize = TextSizes.SectionTitle,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ------------------------------------------------------------
// أدوات صغيرة للتعامل مع النظام
// ------------------------------------------------------------
private fun Context.isGranted(permission: String): Boolean =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

private fun Context.allGranted(permissions: List<String>): Boolean =
    permissions.all { isGranted(it) }

// سجل الطلبات: shouldShowRequestPermissionRationale بترجّع false قبل أول طلب وبعد "Don't ask again" كمان،
// فمن غير السجل ده مش هنفرّق بين "لسه ما طلبناش" و"اتمنعت نهائياً".
private const val RequestsPrefs = "permission_requests"

private fun Context.markRequested(kind: PermissionKind) {
    getSharedPreferences(RequestsPrefs, Context.MODE_PRIVATE).edit().putBoolean(kind.name, true).apply()
}

private fun Context.wasRequested(kind: PermissionKind): Boolean =
    getSharedPreferences(RequestsPrefs, Context.MODE_PRIVATE).getBoolean(kind.name, false)

// Blocked: اتطلبت قبل كده، وفيه صلاحية ناقصة، والنظام مش هيعرض الطلب تاني
private fun Context.isBlocked(kind: PermissionKind, permissions: List<String>): Boolean {
    if (!wasRequested(kind)) return false
    val activity = findActivity() ?: return false
    val missing = permissions.filter { !isGranted(it) }
    return missing.isNotEmpty() &&
            missing.none { ActivityCompat.shouldShowRequestPermissionRationale(activity, it) }
}

// الـ Context في Compose ممكن يكون ملفوف، فبنفكّه لحد ما نوصل للـ Activity
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun Context.openAppSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
    }
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // مفيش شاشة إعدادات تفتح (نادر جداً): مفيش حاجة نعملها
    }
}

private fun Context.openNotificationSettings() {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    }
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        openAppSettings()
    }
}

// ------------------------------------------------------------
// المعاينة: الحالات التلاتة اللي في التصميم
// ------------------------------------------------------------
@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun PermissionsAllowedPreview() {
    PermissionsContent(
        phone = PermissionStatus.Allowed,
        notifications = PermissionStatus.Allowed,
        sms = PermissionStatus.NotAllowed
    )
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun PermissionsNeededPreview() {
    PermissionsContent(
        phone = PermissionStatus.NotAllowed,
        notifications = PermissionStatus.NotAllowed,
        sms = PermissionStatus.NotAllowed
    )
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun PermissionsBlockedPreview() {
    PermissionsContent(
        phone = PermissionStatus.Blocked,
        notifications = PermissionStatus.NotAllowed,
        sms = PermissionStatus.NotAllowed
    )
}