
package com.vishingshield.ai.ui.components

import com.vishingshield.ai.model.group
import com.vishingshield.ai.model.DayGroup
import com.vishingshield.ai.model.MINUTE_MS
import com.vishingshield.ai.model.HOUR_MS
import com.vishingshield.ai.model.DAY_MS
import com.vishingshield.ai.R
import androidx.compose.ui.res.stringResource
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
import androidx.compose.ui.draw.clip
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

// Shows built-in message texts in the selected language.
@Composable
private fun localizedMessageText(text: String): String = when (text) {
    "Suspicious Number Identified" -> stringResource(R.string.msg_suspicious_title)
    "A number in your history is marked suspicious." -> stringResource(R.string.msg_suspicious_body)
    "Analysis Completed" -> stringResource(R.string.msg_analysis_title)
    "Your recording analysis result is ready." -> stringResource(R.string.msg_analysis_body)
    "Call History Checking Active" -> stringResource(R.string.msg_checking_title)
    "Number checking is turned on." -> stringResource(R.string.msg_checking_body)
    "Number Reputation Updated" -> stringResource(R.string.msg_reputation_title)
    "The reputation of a number has changed." -> stringResource(R.string.msg_reputation_body)
    "Number Report Saved" -> stringResource(R.string.msg_report_title)
    "Your report was saved on this phone." -> stringResource(R.string.msg_report_body)
    "Number Added to Blocked List" -> stringResource(R.string.msg_blocked_title)
    "The number is on your blocked list in the app." -> stringResource(R.string.msg_blocked_body)
    "Privacy Reminder" -> stringResource(R.string.msg_privacy_title)
    "Review how Vishing Shield handles your data." -> stringResource(R.string.msg_privacy_body)
    else -> text
}

// Same rules as MessageRecord.timeLabel(), using string resources.
@Composable
private fun localizedTimeLabel(message: MessageRecord): String {
    val now = System.currentTimeMillis()
    val diff = (now - message.timestamp).coerceAtLeast(0L)
    val days = (diff / DAY_MS).toInt()

    return when {
        diff < MINUTE_MS -> stringResource(R.string.time_now)
        diff < HOUR_MS -> stringResource(R.string.time_minutes, (diff / MINUTE_MS).toInt())
        message.group(now) == DayGroup.Yesterday -> stringResource(R.string.time_yesterday)
        diff < DAY_MS -> {
            val hours = (diff / HOUR_MS).toInt()
            if (hours == 1) stringResource(R.string.time_hour)
            else stringResource(R.string.time_hours, hours)
        }
        days < 7 -> stringResource(R.string.time_days, days)
        days < 14 -> stringResource(R.string.time_week)
        days < 30 -> stringResource(R.string.time_weeks, days / 7)
        days < 60 -> stringResource(R.string.time_month)
        else -> stringResource(R.string.time_months, days / 30)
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
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = localizedMessageText(message.title),
                color = titleColor,
                fontSize = TextSizes.Title,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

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
                    text = localizedMessageText(message.body),
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Body,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = localizedTimeLabel(message),
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption,
                modifier = Modifier.padding(
                    start = 14.dp,
                    top = 4.dp
                )
            )
        }

        Spacer(Modifier.width(12.dp))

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

@Preview(
    showBackground = true,
    backgroundColor = 0xFF18253F,
    widthDp = 412
)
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
