package com.vishingshield.ai.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes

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
        val onClick: () -> Unit = {}
    ) : SettingsItem

    data class Toggle(
        override val icon: ImageVector,
        override val title: String,
        val checked: Boolean,
        val onCheckedChange: (Boolean) -> Unit
    ) : SettingsItem
}

// مجموعة: عنوان صغير فوق + كارت واحد فيه الصفوف بخطوط فاصلة رفيعة
@Composable
fun SettingsGroup(
    title: String,
    items: List<SettingsItem>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = AppColors.TextSecondary,
            fontSize = TextSizes.SectionHeader,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )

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

        Text(
            text = item.title,
            color = AppColors.TextPrimary,
            fontSize = TextSizes.SectionTitle,
            fontWeight = FontWeight.Medium,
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
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = AppColors.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsToggleRow(item: SettingsItem.Toggle) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight)
            // الصف كله بيشتغل كمفتاح (أسهل في الضغط وأحسن لـ TalkBack)
            .toggleable(
                value = item.checked,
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

        Text(
            text = item.title,
            color = AppColors.TextPrimary,
            fontSize = TextSizes.SectionTitle,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )

        // onCheckedChange = null لأن الصف نفسه هو اللي بيستقبل الضغطة
        Switch(
            checked = item.checked,
            onCheckedChange = null,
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