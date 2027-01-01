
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
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.CallType
import com.vishingshield.ai.model.Reputation
import com.vishingshield.ai.model.millisAgo
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun Reputation.displayName(): String = stringResource(
    when (this) {
        Reputation.Safe -> R.string.status_safe
        Reputation.Suspicious -> R.string.status_suspicious
        Reputation.Unknown -> R.string.status_unknown
    }
)

@Composable
fun CallType.displayName(): String = stringResource(
    when (this) {
        CallType.Incoming -> R.string.call_incoming
        CallType.Outgoing -> R.string.call_outgoing
        CallType.Missed -> R.string.call_missed
    }
)

data class ReputationStyle(
    val icon: ImageVector,
    val color: Color
)

@Composable
fun Reputation.style(): ReputationStyle {
    val appColors = LocalAppColors.current

    return when (this) {
        Reputation.Safe -> ReputationStyle(
            Icons.Filled.GppGood,
            appColors.primary
        )

        Reputation.Suspicious -> ReputationStyle(
            Icons.Filled.GppMaybe,
            appColors.dangerText
        )

        Reputation.Unknown -> ReputationStyle(
            Icons.Filled.QuestionMark,
            appColors.textSecondary
        )
    }
}

fun callDateText(timestamp: Long): String =
    SimpleDateFormat(
        "d MMM, h:mm a",
        Locale.getDefault()
    ).format(Date(timestamp))

@Composable
fun CallListItem(
    call: CallRecord,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val appColors = LocalAppColors.current
    val style = call.reputation.style()
    val statusLabel = call.reputation.displayName()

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

        Box(
            modifier = Modifier
                .size(Dimens.LeadingIconSize)
                .clip(CircleShape)
                .background(style.color.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = statusLabel,
                tint = style.color,
                modifier = Modifier.size(Dimens.LeadingGlyphSize)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = call.number,
                color = appColors.textPrimary,
                fontSize = TextSizes.Title,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = statusLabel,
                    color = style.color,
                    fontSize = TextSizes.Body,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = " · ${call.type.displayName()}" +
                            if (call.isBlocked) {
                                " · ${stringResource(R.string.status_blocked)}"
                            } else {
                                ""
                            },
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Body
                )
            }

            Text(
                text = callDateText(call.timestamp),
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption,
                modifier = Modifier.padding(top = 2.dp)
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
private fun CallListItemPreview() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CallListItem(
            CallRecord(
                "+20 155 592 5145",
                true,
                millisAgo(hours = 2)
            )
        )

        CallListItem(
            CallRecord(
                "+20 108 084 6306",
                false,
                millisAgo(hours = 5),
                reason = "Possible bank impersonation"
            )
        )

        CallListItem(
            CallRecord(
                "+20 127 961 3224",
                false,
                millisAgo(days = 3),
                isBlocked = true,
                reason = "Reported as scam"
            )
        )
    }
}
