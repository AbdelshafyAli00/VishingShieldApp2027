package com.vishingshield.ai.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 زرار ونافذة تأكيد للإجراءات الخطيرة (تسجيل الخروج / مسح البيانات).
 مكتوبين مرة واحدة هنا عشان أي إجراء خطير في التطبيق يطلع بنفس الشكل:
 زرار بحدود حمرا من غير تعبئة، ونافذة بعنوان وجملة وزرار تأكيد أحمر وزرار Cancel تيل.
 ============================================================
 */

// حدود حمرا من غير تعبئة: واضح من غير ما يشد العين أول ما تفتحي الصفحة
@Composable
fun DangerOutlinedButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current
    val dangerColor = appColors.dangerText

    val shape = RoundedCornerShape(Dimens.CardRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .border(1.dp, dangerColor.copy(alpha = 0.5f), shape)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = dangerColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            color = dangerColor,
            fontSize = TextSizes.SectionTitle,
            fontWeight = FontWeight.Medium
        )
    }
}

// نافذة تأكيد: زرار التأكيد أحمر (confirmText)، وزرار Cancel تيل
@Composable
fun DangerConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val appColors = LocalAppColors.current
    val dangerColor = appColors.dangerText

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appColors.surface,
        title = {
            Text(
                text = title,
                color = appColors.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = message,
                color = appColors.textSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmText,
                    color = dangerColor
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = appColors.primary
                )
            }
        }
    )
}
