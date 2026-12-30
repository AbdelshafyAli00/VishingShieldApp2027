package com.vishingshield.ai.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 هيدر الصفحات اللي بتتفتح من صفحة تانية (Profile / Edit profile / Call analysis / ...):
 سهم رجوع + عنوان (نفس حجم عنوان باقي الصفحات) + أزرار اختيارية على اليمين.
 هو المصدر الوحيد لشكل الهيدر ده، فأي صفحة فرعية جديدة تستخدمه وتطلع بنفس المسافات بالظبط.
 (صفحات التابات الأربعة بتستخدم ScreenHeader/ScreenContainer.)
 ============================================================
 */
@Composable
fun DetailHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            // start = 8dp عشان السهم (جوه مربع 48dp) يبان على حافة الصفحة (20dp) زي باقي العناصر
            .padding(start = 8.dp, end = Dimens.ScreenHorizontal, top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)                        // 48dp = أقل مساحة مريحة للضغط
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
            text = title,
            color = AppColors.TextPrimary,
            fontSize = TextSizes.ScreenTitle,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        actions()
    }
}