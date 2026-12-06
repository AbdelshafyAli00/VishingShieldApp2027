package com.vishingshield.ai.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.GppMaybe
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.model.CallStats
import com.vishingshield.ai.model.UserProfile
import com.vishingshield.ai.model.formatBirthDate
import com.vishingshield.ai.ui.components.ProfileAvatar
import com.vishingshield.ai.model.sampleProfile
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 صفحة البروفايل.
 stateless زي باقي الصفحات: بتاخد البيانات من بره وبتبعت الأحداث لبره (رجوع / تسجيل خروج).
 الألوان والمقاسات من AppColors وDimens.
 الكارت اللي فوق: صورة + الاسم + الرقم + حالة الحماية (بتتبع حالة الحماية الفعلية).
 ============================================================
 */
@Composable
fun ProfileScreen(
    profile: UserProfile = sampleProfile,
    stats: CallStats = CallStats(),
    isProtected: Boolean = true,
    onBack: () -> Unit = {},
    onEdit: () -> Unit = {},          // زرار Edit وأي صف: بيفتح صفحة تعديل البيانات
    onChangePhoto: () -> Unit = {},   // زرار الكاميرا: بيفتح اختيار الصور
    onLogOut: () -> Unit = {}         // لسه مش متوصل بحساب حقيقي
) {
    // النافذة بتفضل مفتوحة حتى لو الشاشة اتلفت
    var showLogOutDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
    ) {
        ProfileHeader(onBack = onBack, onEdit = onEdit)

        // المحتوى بيتسحب لو الشاشة صغيرة، وزرار الخروج تحت ثابت
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {
            ProfileHeroCard(profile = profile, isProtected = isProtected, onChangePhoto = onChangePhoto)
            StatsRow(stats = stats)
            PersonalInfoSection(profile = profile, onEdit = onEdit)
        }

        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.CardInnerGap)
        ) {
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

// ------------------------------------------------------------
// الهيدر: سهم رجوع + العنوان (نفس هيدر صفحة تفاصيل المكالمة)
// ------------------------------------------------------------
@Composable
private fun ProfileHeader(onBack: () -> Unit, onEdit: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = Dimens.ScreenHorizontal, top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)                        // 48dp = الحد المناسب للمس بالصباع
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = AppColors.TextPrimary
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.profile_title),
            color = AppColors.TextPrimary,
            fontSize = TextSizes.ScreenTitle,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onEdit) {
            Text(
                text = stringResource(R.string.profile_edit),
                color = AppColors.Teal,
                fontSize = TextSizes.SectionTitle,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ------------------------------------------------------------
// الكارت اللي فوق: الحروف الأولى + الاسم + الرقم + حالة الحماية
// ------------------------------------------------------------
@Composable
private fun ProfileHeroCard(
    profile: UserProfile,
    isProtected: Boolean,
    onChangePhoto: () -> Unit
) {
    val shape = RoundedCornerShape(Dimens.CardRadius)
    // لون الحالة: تيل لو محمية، أحمر هادي لو الحماية مقفولة (زي كارت Home)
    val statusColor = if (isProtected) AppColors.Teal else AppColors.DangerText

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isProtected) AppColors.ProtectedCard else AppColors.DangerCard)
            .border(1.dp, statusColor.copy(alpha = 0.6f), shape)
            .padding(vertical = 24.dp, horizontal = Dimens.CardInnerGap),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // الصورة: الحروف الأولى، وعليها زرار كاميرا صغير تحت على اليمين
        Box(modifier = Modifier.size(100.dp)) {
            ProfileAvatar(
                profile = profile,
                size = 100.dp,
                textSize = 36.sp,
                accent = statusColor
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(statusColor)
                    .clickable(role = Role.Button, onClick = onChangePhoto),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = stringResource(R.string.cd_change_photo),
                    tint = AppColors.Background,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Text(
            text = profile.fullName,
            color = AppColors.TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            text = profile.phone,
            color = AppColors.TextSecondary,          // رمادي فاتح: أوضح من التيل على الكارت التيل
            fontSize = TextSizes.SectionTitle,
            modifier = Modifier.padding(top = 2.dp)
        )

        // كبسولة الحالة
        Row(
            modifier = Modifier
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(50))
                .background(statusColor.copy(alpha = 0.15f))
                .border(1.dp, statusColor.copy(alpha = 0.6f), RoundedCornerShape(50))
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isProtected) Icons.Outlined.GppGood else Icons.Outlined.GppMaybe,
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(if (isProtected) R.string.home_protected else R.string.home_not_protected),
                color = statusColor,
                fontSize = TextSizes.Link,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ------------------------------------------------------------
// تلات أرقام بتلخّص الحماية (من المكالمات الفعلية)
// ------------------------------------------------------------
@Composable
private fun StatsRow(stats: CallStats) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.ListSpacing)) {
        StatCard(stats.analyzed, R.string.profile_stat_calls, Modifier.weight(1f))
        StatCard(stats.scams, R.string.profile_stat_scams, Modifier.weight(1f))
        StatCard(stats.blocked, R.string.profile_stat_blocked, Modifier.weight(1f))
    }
}

@Composable
private fun StatCard(value: Int, labelRes: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString(),
            color = AppColors.TextPrimary,
            fontSize = TextSizes.ScreenTitle,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(labelRes),
            color = AppColors.TextSecondary,
            fontSize = TextSizes.Caption,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

// ------------------------------------------------------------
// المعلومات الشخصية: عنوان صغير فوق، وكارت فيه الإيميل وتاريخ الميلاد والمكان
// (الاسم والرقم في الكارت اللي فوق، فمش بنكررهم)
// ------------------------------------------------------------
@Composable
private fun PersonalInfoSection(profile: UserProfile, onEdit: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.profile_personal_information),
            color = AppColors.TextSecondary,
            fontSize = TextSizes.Body,
            modifier = Modifier.padding(start = 4.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dimens.CardRadius))
                .background(AppColors.Card)
                .padding(horizontal = Dimens.CardInnerGap)
        ) {
            InfoRow(
                icon = Icons.Outlined.Email,
                labelRes = R.string.profile_email_address,
                value = profile.email,
                onClick = onEdit
            )
            RowDivider()
            InfoRow(
                icon = Icons.Outlined.CalendarMonth,
                labelRes = R.string.profile_date_of_birth,
                value = formatBirthDate(profile.dateOfBirth),
                emptyHintRes = R.string.profile_add_dob,
                onClick = onEdit
            )
            RowDivider()
            InfoRow(
                icon = Icons.Outlined.LocationOn,
                labelRes = R.string.profile_location,
                value = profile.location,
                emptyHintRes = R.string.profile_add_location,
                onClick = onEdit
            )
        }
    }
}

// عنوان صغير فوق وقيمة أكبر تحته. الصف كله بيتضغط وبيفتح صفحة التعديل.
// لو القيمة فاضية بتظهر دعوة بلون تيل ("Add ...").
@Composable
private fun InfoRow(
    icon: ImageVector,
    labelRes: Int,
    value: String?,
    emptyHintRes: Int? = null,
    onClick: () -> Unit = {}
) {
    val isEmpty = value.isNullOrBlank() && emptyHintRes != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppColors.Teal,                    // تيل فاتح: باين على الكارت (زي Settings)
            modifier = Modifier.size(Dimens.LeadingGlyphSize)
        )
        Spacer(Modifier.width(Dimens.CardInnerGap))
        Column {
            Text(
                text = stringResource(labelRes),
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Body
            )
            Text(
                text = if (isEmpty) stringResource(emptyHintRes!!) else value.orEmpty(),
                color = if (isEmpty) AppColors.Teal else AppColors.TextPrimary,
                fontSize = TextSizes.Title,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

// خط فاصل هادي بين الصفوف
@Composable
private fun RowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.06f))
    )
}

// ------------------------------------------------------------
// زرار تسجيل الخروج (تحت، ثابت)
// ------------------------------------------------------------
@Composable
private fun LogOutButton(onClick: () -> Unit) {
    // نفس شكل زرار Log out في Settings بالظبط: حدود حمرا من غير تعبئة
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

// نافذة تأكيد تسجيل الخروج (نفس نصوص Settings)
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
private fun ProfilePreview() {
    ProfileScreen()
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun ProfileNotProtectedPreview() {
    ProfileScreen(isProtected = false)
}