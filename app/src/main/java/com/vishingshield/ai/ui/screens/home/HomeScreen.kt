
package com.vishingshield.ai.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.sampleCalls
import com.vishingshield.ai.ui.components.CallListItem
import com.vishingshield.ai.ui.components.ProfileButton
import com.vishingshield.ai.ui.components.ScreenHeader
import com.vishingshield.ai.ui.components.TurnOffProtectionDialog
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

@Composable
fun HomeScreen(
    calls: List<CallRecord> = sampleCalls,
    isProtected: Boolean = true,
    onViewAll: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onProtectionClick: () -> Unit = {},
    onCallClick: (CallRecord) -> Unit = {},
    analysisCount: Int = 0,
    onAnalyzeRecording: () -> Unit = {},
    onAnalysisHistory: () -> Unit = {},
    isChecking: Boolean = isProtected,
    needsPermission: Boolean = false
) {
    val appColors = LocalAppColors.current

    var showTurnOffDialog by rememberSaveable {
        mutableStateOf(false)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
            .padding(horizontal = Dimens.ScreenHorizontal),
        verticalArrangement = Arrangement.spacedBy(Dimens.ListSpacing)
    ) {
        item {
            HomeHeader(
                onProfileClick = onProfileClick
            )
        }

        item {
            ProtectionStatusCard(
                isProtected = isProtected,
                isChecking = isChecking,
                needsPermission = needsPermission,
                onClick = {
                    if (isProtected && !needsPermission) {
                        showTurnOffDialog = true
                    } else {
                        onProtectionClick()
                    }
                }
            )
        }

        item {
            Spacer(Modifier.height(4.dp))
        }

        item {
            RecordingAnalysisCard(
                historyCount = analysisCount,
                onAnalyzeClick = onAnalyzeRecording,
                onHistoryClick = onAnalysisHistory
            )
        }

        item {
            Spacer(Modifier.height(4.dp))
        }

        item {
            FeaturesCard(
                isProtected = isChecking,
                onClick = onViewAll
            )
        }

        item {
            RecentActivityTitle(
                onViewAll = onViewAll
            )
        }

        items(
            calls.sortedByDescending { it.timestamp }.take(4)
        ) { call ->
            CallListItem(
                call = call,
                onClick = { onCallClick(call) }
            )
        }
    }

    if (showTurnOffDialog) {
        TurnOffProtectionDialog(
            onConfirm = {
                showTurnOffDialog = false
                onProtectionClick()
            },
            onDismiss = {
                showTurnOffDialog = false
            }
        )
    }
}

@Composable
private fun HomeHeader(
    onProfileClick: () -> Unit
) {
    val appColors = LocalAppColors.current

    val vishing = stringResource(R.string.app_title_vishing)
    val shield = stringResource(R.string.app_title_shield)

    ScreenHeader(
        title = buildAnnotatedString {
            withStyle(
                SpanStyle(color = appColors.textPrimary)
            ) {
                append("$vishing ")
            }

            withStyle(
                SpanStyle(color = appColors.primary)
            ) {
                append(shield)
            }
        }
    ) {
        ProfileButton(
            onClick = onProfileClick
        )
    }
}

@Composable
fun ProtectionStatusCard(
    isProtected: Boolean,
    onClick: () -> Unit = {},
    isChecking: Boolean = isProtected,
    needsPermission: Boolean = false
) {
    val appColors = LocalAppColors.current

    val cardColor = if (isProtected) {
        appColors.protectedCard
    } else {
        appColors.dangerCard
    }

    val borderColor = if (isProtected) {
        appColors.primary
    } else {
        appColors.dangerText
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(cardColor)
            .border(
                1.dp,
                borderColor,
                RoundedCornerShape(Dimens.CardRadius)
            )
            .clickable(
                role = Role.Switch,
                onClick = onClick
            )
            .padding(Dimens.CardPaddingHorizontal),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProtectionShield(
            isProtected = isProtected,
            modifier = Modifier.size(56.dp)
        )

        Spacer(Modifier.width(Dimens.CardInnerGap))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(R.string.home_call_protection),
                color = appColors.textPrimary,
                fontSize = TextSizes.CardTitle,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = stringResource(
                    when {
                        needsPermission -> R.string.home_needs_permission
                        isChecking -> R.string.home_checking_on
                        else -> R.string.home_checking_off
                    }
                ),
                color = appColors.textPrimary,
                fontSize = TextSizes.Body
            )
        }

        Switch(
            checked = isProtected,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = appColors.background,
                checkedTrackColor = appColors.primary,
                checkedBorderColor = appColors.primary,
                uncheckedThumbColor = appColors.textPrimary,
                uncheckedTrackColor = appColors.inset,
                uncheckedBorderColor = appColors.dangerText
            )
        )
    }
}

@Composable
fun ProtectionShield(
    isProtected: Boolean,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current

    val lineColor = if (isProtected) {
        appColors.overlay.copy(alpha = 0.85f)
    } else {
        appColors.dangerText
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Outer shield shape.
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.04f)
            lineTo(w * 0.92f, h * 0.27f)
            lineTo(w * 0.87f, h * 0.55f)

            cubicTo(
                w * 0.82f, h * 0.77f,
                w * 0.65f, h * 0.91f,
                w * 0.5f, h * 0.98f
            )

            cubicTo(
                w * 0.35f, h * 0.91f,
                w * 0.18f, h * 0.77f,
                w * 0.13f, h * 0.55f
            )

            lineTo(w * 0.08f, h * 0.27f)
            close()
        }

        // Check mark when protected, X when protection is off.
        val symbol = Path().apply {
            if (isProtected) {
                moveTo(w * 0.32f, h * 0.52f)
                lineTo(w * 0.45f, h * 0.65f)
                lineTo(w * 0.70f, h * 0.36f)
            } else {
                moveTo(w * 0.36f, h * 0.36f)
                lineTo(w * 0.64f, h * 0.64f)

                moveTo(w * 0.64f, h * 0.36f)
                lineTo(w * 0.36f, h * 0.64f)
            }
        }

        val stroke = Stroke(
            width = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        drawPath(
            path = shield,
            color = lineColor,
            style = stroke
        )

        drawPath(
            path = symbol,
            color = lineColor,
            style = stroke
        )
    }
}

@Composable
fun FeaturesCard(
    isProtected: Boolean = true,
    onClick: () -> Unit = {}
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.surface)
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(vertical = Dimens.ListSpacing)
    ) {
        FeatureRow(
            icon = Icons.Default.Call,
            title = stringResource(R.string.title_call_history),
            statusText = stringResource(
                if (isProtected) {
                    R.string.feature_active
                } else {
                    R.string.feature_off
                }
            ),
            statusColor = if (isProtected) {
                appColors.primary
            } else {
                appColors.textSecondary
            }
        )
    }
}

@Composable
fun FeatureRow(
    icon: ImageVector,
    title: String,
    statusText: String,
    statusColor: Color = Color.Unspecified
) {
    val appColors = LocalAppColors.current

    val actualStatusColor = if (statusColor == Color.Unspecified) {
        appColors.primary
    } else {
        statusColor
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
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
                text = statusText,
                color = actualStatusColor,
                fontSize = TextSizes.Body,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun RecentActivityTitle(
    onViewAll: () -> Unit = {}
) {
    val appColors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = Dimens.SectionGap,
                bottom = 4.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.home_recent_activity),
            color = appColors.textPrimary,
            fontSize = TextSizes.SectionTitle,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = stringResource(R.string.home_view_all),
            color = appColors.blue,
            fontSize = TextSizes.Link,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable {
                onViewAll()
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
fun HomeScreenPreview() {
    HomeScreen(isProtected = true)
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
fun HomeScreenNotProtectedPreview() {
    HomeScreen(isProtected = false)
}
