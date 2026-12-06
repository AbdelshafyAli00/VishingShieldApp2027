package com.vishingshield.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.CallStatus
import com.vishingshield.ai.model.millisAgo
import com.vishingshield.ai.model.status
import com.vishingshield.ai.model.timeAgo
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes
import androidx.compose.ui.res.stringResource
import com.vishingshield.ai.R

/*
 ============================================================
 كارت المكالمة المشترك (Home و Calls بيستخدموه).
 شكل كل حالة (Safe / Suspicious / Blocked) متعرّف هنا مرة واحدة:
 لون الدايرة، والأيقونة، ولون كلمة الحالة.
 ============================================================
 */
// اسم الحالة اللي بيظهر للمستخدم (من strings.xml). صفحة Calls بتستخدمه كمان.
@Composable
fun CallStatus.displayName(): String = stringResource(
    when (this) {
        CallStatus.Safe -> R.string.status_safe
        CallStatus.Suspicious -> R.string.status_suspicious
        CallStatus.Blocked -> R.string.status_blocked
    }
)

private data class CallStyle(
    val icon: ImageVector,
    val circleColor: Color,   // لون الدايرة اللي فيها الأيقونة
    val iconTint: Color,
    val statusColor: Color    // لون كلمة الحالة (Safe / Suspicious / Blocked)
)

private fun CallStatus.style(): CallStyle = when (this) {
    CallStatus.Safe -> CallStyle(
        icon = Icons.Filled.GppGood,
        circleColor = AppColors.Teal,
        iconTint = AppColors.Background,
        statusColor = AppColors.Teal
    )
    CallStatus.Suspicious -> CallStyle(
        icon = Icons.Filled.GppMaybe,
        circleColor = AppColors.Danger,
        iconTint = Color.White,
        statusColor = AppColors.DangerText
    )
    CallStatus.Blocked -> CallStyle(
        icon = Icons.Filled.Block,
        circleColor = AppColors.Warning,
        iconTint = AppColors.Background,
        statusColor = AppColors.Warning
    )
}

@Composable
fun CallListItem(
    call: CallRecord,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val status = call.status
    val style = status.style()
    val statusLabel = status.displayName()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .clickable { onClick() }
            .padding(horizontal = Dimens.CardPaddingHorizontal, vertical = Dimens.CardPaddingVertical),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // الدايرة الملونة (حجم ثابت)
        Box(
            modifier = Modifier
                .size(Dimens.LeadingIconSize)
                .clip(CircleShape)
                .background(style.circleColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = statusLabel,
                tint = style.iconTint,
                modifier = Modifier.size(Dimens.LeadingGlyphSize)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = call.number,
                color = AppColors.TextPrimary,
                fontSize = TextSizes.Title,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // الحالة + الوقت: "Safe · 2h ago"
            Row(modifier = Modifier.padding(top = 2.dp)) {
                Text(
                    text = statusLabel,
                    color = style.statusColor,
                    fontSize = TextSizes.Body,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = " · ${call.timeAgo()}",
                    color = AppColors.TextSecondary,
                    fontSize = TextSizes.Body
                )
            }

            // السبب بيظهر بس لو المكالمة مشبوهة أو محظورة
            if (status != CallStatus.Safe && !call.reason.isNullOrBlank()) {
                Text(
                    text = call.reason,
                    color = AppColors.TextSecondary,
                    fontSize = TextSizes.Caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF16213E, widthDp = 412)
@Composable
private fun CallListItemPreview() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CallListItem(CallRecord("+20 155 592 5145", true, millisAgo(hours = 2)))
        CallListItem(CallRecord("+20 108 084 6306", false, millisAgo(hours = 5), reason = "Possible bank impersonation"))
        CallListItem(CallRecord("+20 127 961 3224", false, millisAgo(days = 3), isBlocked = true, reason = "Reported as scam"))
    }
}