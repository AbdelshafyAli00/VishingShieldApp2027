
package com.vishingshield.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

@Composable
fun <T> FilterChipRow(
    items: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false
) {
    val appColors = LocalAppColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (scrollable) {
                    Modifier.horizontalScroll(rememberScrollState())
                } else {
                    Modifier
                }
            )
            .padding(
                start = Dimens.ScreenHorizontal,
                end = Dimens.ScreenHorizontal,
                top = 4.dp,
                bottom = 12.dp
            ),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->

            val isSelected = item == selected

            Box(
                modifier = Modifier
                    .then(
                        if (scrollable) {
                            Modifier
                        } else {
                            Modifier.weight(1f)
                        }
                    )
                    .height(Dimens.ChipHeight)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isSelected) {
                            appColors.primary.copy(alpha = 0.15f)
                        } else {
                            appColors.surface
                        }
                    )
                    .clickable {
                        onSelect(item)
                    }
                    .padding(
                        horizontal = if (scrollable) 16.dp else 4.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(item),
                    color = if (isSelected) {
                        appColors.primary
                    } else {
                        appColors.textPrimary
                    },
                    fontSize = TextSizes.Chip,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}
