package com.vishingshield.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 كارت ملخص الحالة اللي فوق صفحات Permissions و Privacy and security:
 دايرة بأيقونة على الشمال + عنوان بلون الحالة + جملة تحته، وحدود بنفس لون الحالة.
 مكتوب مرة واحدة هنا عشان الصفحتين (وأي صفحة شبههم) تطلع بنفس الشكل بالظبط.
 ============================================================
 */
@Composable
fun SummaryCard(
    icon: ImageVector,
    accent: Color,            // لون العنوان والأيقونة والحدود
    background: Color,        // خلفية الكارت
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(Dimens.CardRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, accent, shape)
            .padding(Dimens.CardPaddingHorizontal),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f))
                .border(1.5.dp, accent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,   // زخرفية: العنوان جنبها هو المعنى
                tint = accent,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(Modifier.width(Dimens.CardInnerGap))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = accent,
                fontSize = TextSizes.CardTitle,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Body
            )
        }
    }
}