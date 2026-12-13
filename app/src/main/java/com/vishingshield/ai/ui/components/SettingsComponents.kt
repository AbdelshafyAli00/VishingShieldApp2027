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
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes
import androidx.compose.ui.draw.alpha

/*
 ============================================================
 مكونات صفحة Settings (مجموعة + صف عادي + صف بمفتاح تشغيل).
 الصفحة بتبعت للمجموعة قايمة SettingsItem، والمجموعة هي اللي بترسم الكارت
 والخطوط الفاصلة بين الصفوف، فكل المجموعات بتطلع بنفس الشكل بالظبط.
 ============================================================
 */

// أبعاد خاصة بالصفوف دي بس
private val RowMinHeight = 52.dp      // أقل ارتفاع للصف (مريح للضغط بالصباع)
private val IconSlot = 28.dp          // خانة الأيقونة ثابتة العرض، عشان كل النصوص تبدأ من نفس النقطة
private val IconGlyph = 24.dp         // حجم الأيقونة نفسها
private val IconTextGap = 14.dp       // المسافة بين الأيقونة والنص

// بنوع الصف: Link = بيفتح صفحة (وممكن يعرض قيمة زي English)، Toggle = مفتاح تشغيل
sealed interface SettingsItem {
    val icon: ImageVector
    val title: String

    data class Link(
        override val icon: ImageVector,
        override val title: String,
        val value: String? = null,
        val onClick: () -> Unit = {},
        val description: String? = null,    // سطر صغير تحت العنوان (اختياري)
        val external: Boolean = false       // true = بيفتح برا التطبيق (متصفح): أيقونة بدل السهم
    ) : SettingsItem

    data class Toggle(
        override val icon: ImageVector,
        override val title: String,
        val checked: Boolean,
        val onCheckedChange: (Boolean) -> Unit,
        val description: String? = null,    // سطر صغير تحت العنوان (اختياري)
        val enabled: Boolean = true         // false = باهت ومش بيستجيب للضغط
    ) : SettingsItem

    // Info = صف معلومة للعرض بس (من غير سهم ومن غير ضغط): عنوان + وصف + قيمة على الطرف.
    // highlight = true بيعرض القيمة في كبسولة تيل (زي Ready)
    data class Info(
        override val icon: ImageVector,
        override val title: String,
        val description: String? = null,
        val value: String? = null,
        val highlight: Boolean = false
    ) : SettingsItem

    // Permission = صف صلاحية: عنوان + وصف + كبسولة تصنيف (Required...) + حالة أو زرار Allow على الطرف.
    // الصف بيتضغط طول ما الصلاحية لسه مش مسموحة (الحالة والزرار شكل بس)، والمسموحة للعرض بس.
    data class Permission(
        override val icon: ImageVector,
        override val title: String,
        val description: String,
        val tag: String,
        val tagColor: Color,
        val status: PermissionStatus,
        val statusText: String,             // الكلمة اللي بتظهر لو Allowed أو Blocked
        val actionText: String,             // كلمة الزرار لو لسه (Allow)
        val emphasized: Boolean = false,    // true = زرار Allow مصمت (صلاحية أساسية ناقصة)
        val onClick: () -> Unit = {}
    ) : SettingsItem
}

// حالة الصلاحية: مسموحة / لسه / اتمنعت من النظام
enum class PermissionStatus { Allowed, NotAllowed, Blocked }

// مجموعة: عنوان صغير فوق + كارت واحد فيه الصفوف بخطوط فاصلة رفيعة
@Composable
fun SettingsGroup(
    title: String,
    items: List<SettingsItem>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // العنوان اختياري: لو فاضي الكارت بيظهر من غير عنوان فوقه
        if (title.isNotBlank()) {
            Text(
                text = title,
                color = AppColors.TextSecondary,
                fontSize = TextSizes.SectionHeader,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dimens.CardRadius))
                .background(AppColors.Card)
        ) {
            items.forEachIndexed { index, item ->
                // الخط الفاصل بيبدأ من عند النص (مش من حافة الكارت)
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(
                            start = Dimens.CardPaddingHorizontal + IconSlot + IconTextGap
                        ),
                        thickness = 0.5.dp,
                        color = AppColors.Background.copy(alpha = 0.6f)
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

// الأيقونة الخضرا (من غير مربع حواليها) في خانة ثابتة العرض
@Composable
private fun SettingsIcon(icon: ImageVector) {
    Box(
        modifier = Modifier.size(IconSlot),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,   // زخرفية: النص جنبها بيقول المعنى
            tint = AppColors.Teal,
            modifier = Modifier.size(IconGlyph)
        )
    }
}

// العنوان + الوصف الاختياري تحته (مشترك بين الصف العادي وصف المفتاح)
@Composable
private fun SettingsRowText(
    title: String,
    description: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            color = AppColors.TextPrimary,
            fontSize = TextSizes.SectionTitle,
            fontWeight = FontWeight.Medium
        )
        if (description != null) {
            Text(
                text = description,
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Caption
            )
        }
    }
}

@Composable
private fun SettingsLinkRow(item: SettingsItem.Link) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight)
            .clickable(role = Role.Button, onClick = item.onClick)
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

        // القيمة الحالية (On / English / Dark) لو موجودة
        if (item.value != null) {
            Text(
                text = item.value,
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Body
            )
            Spacer(Modifier.width(4.dp))
        }

        Icon(
            imageVector = if (item.external) Icons.AutoMirrored.Outlined.OpenInNew
            else Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = AppColors.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsInfoRow(item: SettingsItem.Info) {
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
                // كبسولة تيل خفيفة (حالة إيجابية زي Ready)
                Text(
                    text = item.value,
                    color = AppColors.Teal,
                    fontSize = TextSizes.Body,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AppColors.Teal.copy(alpha = 0.15f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            } else {
                Text(
                    text = item.value,
                    color = AppColors.TextSecondary,
                    fontSize = TextSizes.Body
                )
            }
        }
    }
}

@Composable
private fun SettingsPermissionRow(item: SettingsItem.Permission) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight)
            // الصلاحية المسموحة صف للعرض بس (أندرويد مش بيسمح للتطبيق يسحبها)
            .then(
                if (item.status == PermissionStatus.Allowed) Modifier
                else Modifier.clickable(role = Role.Button, onClick = item.onClick)
            )
            .padding(
                horizontal = Dimens.CardPaddingHorizontal,
                vertical = Dimens.CardPaddingVertical
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(item.icon)
        Spacer(Modifier.width(IconTextGap))

        Column(modifier = Modifier.weight(1f)) {
            SettingsRowText(title = item.title, description = item.description)
            // كبسولة التصنيف على سطر ثابت تحت الوصف عشان كل الصفوف تبقى بنفس الارتفاع
            Text(
                text = item.tag,
                color = item.tagColor,
                fontSize = TextSizes.Caption,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(item.tagColor.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        Spacer(Modifier.width(8.dp))

        when (item.status) {
            PermissionStatus.Allowed -> PermissionPill(
                text = item.statusText,
                color = AppColors.Teal,
                showCheck = true
            )
            PermissionStatus.Blocked -> PermissionPill(
                text = item.statusText,
                color = AppColors.DangerText,
                showCheck = false
            )
            PermissionStatus.NotAllowed -> {
                // شكل الزرار بس: الضغطة بتيجي من الصف كله
                val shape = RoundedCornerShape(50)
                Text(
                    text = item.actionText,
                    color = if (item.emphasized) AppColors.Background else AppColors.Teal,
                    fontSize = TextSizes.Body,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(shape)
                        .then(
                            if (item.emphasized) {
                                Modifier.background(AppColors.Teal)
                            } else {
                                Modifier.border(1.dp, AppColors.Teal.copy(alpha = 0.6f), shape)
                            }
                        )
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }
    }
}

// كبسولة الحالة (Allowed بعلامة صح / Blocked)
@Composable
private fun PermissionPill(text: String, color: Color, showCheck: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (item.enabled) 1f else 0.4f)   // باهت لو معطّل
            .heightIn(min = RowMinHeight)
            // الصف كله بيشتغل كمفتاح (أسهل في الضغط وأحسن لـ TalkBack)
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

        // onCheckedChange = null لأن الصف نفسه هو اللي بيستقبل الضغطة
        Switch(
            checked = item.checked,
            onCheckedChange = null,
            enabled = item.enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AppColors.Background,
                checkedTrackColor = AppColors.Teal,
                checkedBorderColor = AppColors.Teal,
                uncheckedThumbColor = AppColors.TextSecondary,
                uncheckedTrackColor = AppColors.Background,
                uncheckedBorderColor = AppColors.TextSecondary.copy(alpha = 0.5f)
            )
        )
    }
}

// ============================================================
// المعاينة: شكل مجموعتين (الأيقونات هنا مؤقتة، هنختارها في الخطوة الجاية)
// ============================================================
@Preview(showBackground = true, backgroundColor = 0xFF16213E, widthDp = 412)
@Composable
private fun SettingsGroupPreview() {
    Column(
        modifier = Modifier.padding(Dimens.ScreenHorizontal),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
    ) {
        SettingsGroup(
            title = "Protection",
            items = listOf(
                SettingsItem.Link(Icons.Outlined.GppGood, "Call protection", value = "On"),
                SettingsItem.Toggle(Icons.Outlined.WifiOff, "Offline mode", checked = true, onCheckedChange = {}),
                SettingsItem.Link(Icons.Outlined.Lock, "Privacy and security")
            )
        )
        SettingsGroup(
            title = "Preferences",
            items = listOf(
                SettingsItem.Link(Icons.Outlined.Notifications, "Notifications"),
                SettingsItem.Link(Icons.Outlined.Language, "Language", value = "English"),
                SettingsItem.Link(Icons.Outlined.Palette, "Theme", value = "Dark"),
                SettingsItem.Toggle(Icons.Outlined.Info, "Off example", checked = false, onCheckedChange = {})
            )
        )
    }
}