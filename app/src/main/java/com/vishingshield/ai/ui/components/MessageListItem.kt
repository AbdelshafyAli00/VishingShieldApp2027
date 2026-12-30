package com.vishingshield.ai.ui.components

import androidx.compose.ui.draw.clip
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
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.model.MessageRecord
import com.vishingshield.ai.model.MessageType
import com.vishingshield.ai.model.millisAgo
import com.vishingshield.ai.model.timeLabel
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 كارت الرسالة المشترك (صفحة Messages، وممكن أي صفحة تانية تحتاجه).
 شكل كل نوع رسالة متعرّف هنا مرة واحدة: لون النقطة، والمربع الملون اللي على اليمين، والأيقونة.
 الرسالة المقروءة بتبان أهدى شوية (النص أخف) عن الجديدة.
 ============================================================
*/

private data class MessageStyle(
    val icon: ImageVector,
    val tileColor: Color,
    val iconTint: Color,
    val dotColor: Color
)

@Composable
private fun MessageType.style(): MessageStyle {
    val appColors = LocalAppColors.current

    return when (this) {
        MessageType.Analysis -> MessageStyle(
            icon = Icons.Filled.GraphicEq,
            tileColor = appColors.primary,
            iconTint = appColors.background,
            dotColor = appColors.primary
        )

        MessageType.SuspiciousNumber -> MessageStyle(
            icon = Icons.Filled.GppMaybe,
            tileColor = appColors.warning,
            iconTint = appColors.background,
            dotColor = appColors.warning
        )

        MessageType.NumberUpdate -> MessageStyle(
            icon = Icons.Filled.Info,
            tileColor = appColors.inputBackground,
            iconTint = appColors.primary,
            dotColor = appColors.textSecondary
        )

        MessageType.Protection -> MessageStyle(
            icon = Icons.Filled.GppGood,
            tileColor = appColors.primary,
            iconTint = appColors.background,
            dotColor = appColors.primary
        )

        MessageType.Privacy -> MessageStyle(
            icon = Icons.Filled.Lock,
            tileColor = appColors.textSecondary,
            iconTint = appColors.background,
            dotColor = appColors.textSecondary
        )
    }
}

@Composable
fun MessageListItem(
    message: MessageRecord,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val appColors = LocalAppColors.current
    val style = message.type.style()

    // المقروءة: العنوان أخف شوية عشان الجديدة تلفت النظر أكتر
    val titleColor = if (message.isRead) {
        appColors.textPrimary.copy(alpha = 0.75f)
    } else {
        appColors.textPrimary
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.surface)
            .clickable { onClick() }
            .padding(
                horizontal = Dimens.CardPaddingHorizontal,
                vertical = Dimens.CardPaddingVertical
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // weight(1f) عشان النص الطويل ما يزقش المربع الملون
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = message.title,
                color = titleColor,
                fontSize = TextSizes.Title,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // النقطة + نص الرسالة
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(style.dotColor)
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    text = message.body,
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Body,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // الوقت: بيبدأ من نفس مكان نص الرسالة (بعد النقطة)
            Text(
                text = message.timeLabel(),
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption,
                modifier = Modifier.padding(start = 14.dp, top = 4.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        // المربع الملون اللي فيه أيقونة النوع (حجم ثابت)
        Box(
            modifier = Modifier
                .size(Dimens.LeadingIconSize)
                .clip(RoundedCornerShape(Dimens.TileRadius))
                .background(style.tileColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.iconTint,
                modifier = Modifier.size(Dimens.LeadingGlyphSize)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF18253F, widthDp = 412)
@Composable
private fun MessageListItemPreview() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MessageListItem(
            MessageRecord(
                "p1",
                "Suspicious Number Identified",
                "A number is marked suspicious.",
                millisAgo(minutes = 2),
                MessageType.SuspiciousNumber
            )
        )

        MessageListItem(
            MessageRecord(
                "p2",
                "Protection Is Active",
                "Your protection settings are enabled.",
                millisAgo(hours = 1),
                MessageType.Protection
            )
        )

        MessageListItem(
            MessageRecord(
                "p3",
                "Privacy Reminder",
                "Review how Vishing Shield handles your data.",
                millisAgo(days = 1),
                MessageType.Privacy,
                isRead = true
            )
        )
    }
}
