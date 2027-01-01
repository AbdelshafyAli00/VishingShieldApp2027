
package com.vishingshield.ai.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

// Recording analysis card on the Home screen.
@Composable
fun RecordingAnalysisCard(
    historyCount: Int,
    onAnalyzeClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.surface)
            .padding(vertical = Dimens.ListSpacing)
    ) {
        RecordingRow(
            icon = Icons.Default.GraphicEq,
            title = stringResource(R.string.recording_analyze_title),
            subtitle = stringResource(R.string.recording_analyze_subtitle),
            onClick = onAnalyzeClick
        )

        RecordingRow(
            icon = Icons.Default.History,
            title = stringResource(R.string.recording_history_title),
            subtitle = stringResource(R.string.recording_history_subtitle),
            onClick = onHistoryClick,
            count = historyCount
        )
    }
}

@Composable
private fun RecordingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    count: Int = 0
) {
    val appColors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(
                horizontal = Dimens.CardPaddingHorizontal,
                vertical = Dimens.CardPaddingVertical
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.LeadingIconSize)
                .clip(RoundedCornerShape(Dimens.TileRadius))
                .background(appColors.overlay.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = appColors.primary
            )
        }

        Spacer(Modifier.width(Dimens.CardInnerGap))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = appColors.textPrimary,
                fontSize = TextSizes.SectionTitle,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = subtitle,
                color = appColors.textSecondary,
                fontSize = TextSizes.Body,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Show the count only when saved analyses exist.
        if (count > 0) {
            Spacer(Modifier.width(Dimens.ListSpacing))

            Text(
                text = count.toString(),
                color = appColors.textSecondary,
                fontSize = TextSizes.Body
            )
        }

        Spacer(Modifier.width(Dimens.ListSpacing))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = appColors.textSecondary
        )
    }
}
