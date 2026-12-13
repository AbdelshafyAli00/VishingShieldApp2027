package com.vishingshield.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 قلب صفحات التشغيل/القفل (Call protection / Offline mode):
 دايرة بأيقونة في النص + عنوان الحالة + جملة + زرار تشغيل أو قفل.
 مكتوب مرة واحدة هنا عشان الصفحتين (وأي صفحة شبههم بعد كده) تطلع بنفس الشكل بالظبط.
 ============================================================
 */
private val CircleSize = 104.dp
private val CircleIconSize = 52.dp
private val ButtonWidth = 240.dp
private val ButtonHeight = 48.dp

@Composable
fun StatusHero(
    icon: ImageVector,
    accent: Color,                                  // لون الدايرة والأيقونة
    title: String,
    subtitle: String,
    buttonText: String,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = accent,
    subtitleColor: Color = AppColors.TextSecondary,
    filledButton: Boolean = false                   // true = زرار تيل مصمت (تشغيل)، false = بحدود بس (قفل)
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(CircleSize)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f))
                .border(1.5.dp, accent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,   // زخرفية: العنوان تحتها هو المعنى
                tint = accent,
                modifier = Modifier.size(CircleIconSize)
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = title,
            color = titleColor,
            fontSize = TextSizes.CardTitle,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = subtitle,
            color = subtitleColor,
            fontSize = TextSizes.Body,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        HeroButton(text = buttonText, filled = filledButton, onClick = onButtonClick)
    }
}

// زرار بنوعين: مصمت تيل (تشغيل) أو بحدود بس (قفل)
@Composable
private fun HeroButton(
    text: String,
    filled: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(Dimens.CardRadius)
    val contentColor = if (filled) AppColors.Background else AppColors.TextPrimary

    var modifier = Modifier
        .width(ButtonWidth)
        .height(ButtonHeight)
        .clip(shape)
    modifier = if (filled) {
        modifier.background(AppColors.Teal)
    } else {
        modifier.border(1.dp, AppColors.TextSecondary.copy(alpha = 0.5f), shape)
    }

    Row(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (filled) {
            Icon(
                imageVector = Icons.Filled.PowerSettingsNew,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = contentColor,
            fontSize = TextSizes.SectionTitle,
            fontWeight = FontWeight.Medium
        )
    }
}