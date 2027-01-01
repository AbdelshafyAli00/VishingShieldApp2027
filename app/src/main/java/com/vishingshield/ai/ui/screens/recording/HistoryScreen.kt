package com.vishingshield.ai.ui.screens.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.data.AnalysisRecord
import com.vishingshield.ai.model.dayGroupOf
import com.vishingshield.ai.ui.components.DayGroupedList
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

@Composable
fun HistoryScreen(
    records: List<AnalysisRecord>,
    onBack: () -> Unit,
    onOpen: (AnalysisRecord) -> Unit,
    onDelete: (AnalysisRecord) -> Unit,
    onAnalyze: () -> Unit
) {
    val appColors = LocalAppColors.current

    var deleteId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val toDelete = records.firstOrNull {
        it.id == deleteId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(R.string.recording_history_title),
            onBack = onBack
        )

        if (records.isEmpty()) {
            EmptyHistory(onAnalyze = onAnalyze)
        } else {
            DayGroupedList(
                entries = records,
                groupOf = { dayGroupOf(it.timestamp) },
                key = { it.id },
                modifier = Modifier.fillMaxSize()
            ) { record ->
                HistoryItem(
                    record = record,
                    onClick = { onOpen(record) },
                    onDeleteClick = { deleteId = record.id }
                )
            }
        }
    }

    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteId = null },
            containerColor = appColors.surface,
            titleContentColor = appColors.textPrimary,
            textContentColor = appColors.textSecondary,
            title = {
                Text(stringResource(R.string.history_delete_title))
            },
            text = {
                Text(stringResource(R.string.history_delete_message))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteId = null
                        onDelete(toDelete)
                    }
                ) {
                    Text(
                        stringResource(R.string.history_delete_confirm),
                        color = appColors.dangerText
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteId = null }
                ) {
                    Text(
                        stringResource(R.string.history_delete_cancel),
                        color = appColors.textPrimary
                    )
                }
            }
        )
    }
}

@Composable
private fun HistoryItem(
    record: AnalysisRecord,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val appColors = LocalAppColors.current

    // Same score thresholds used on the Result screen.
    val (color, levelRes) = when {
        record.score >= 70 ->
            appColors.dangerText to R.string.result_high

        record.score >= 40 ->
            appColors.warning to R.string.result_medium

        else ->
            appColors.primary to R.string.result_low
    }

    val patterns = if (record.patterns > 0) {
        stringResource(
            R.string.history_patterns,
            record.patterns
        )
    } else {
        stringResource(R.string.history_no_patterns)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.surface)
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(
                start = Dimens.CardPaddingHorizontal,
                top = 12.dp,
                bottom = 12.dp,
                end = 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.LeadingIconSize)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                record.score.toString(),
                color = color,
                fontSize = TextSizes.Title,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(
            Modifier.weight(1f)
        ) {
            Text(
                record.name,
                color = appColors.textPrimary,
                fontSize = TextSizes.Empty,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                stringResource(levelRes),
                color = color,
                fontSize = TextSizes.Body,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                "${formatDuration(record.durationMs)} · $patterns",
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption
            )
        }

        IconButton(
            onClick = onDeleteClick
        ) {
            Icon(
                Icons.Outlined.DeleteOutline,
                contentDescription = stringResource(R.string.history_delete),
                tint = appColors.textSecondary
            )
        }
    }
}

@Composable
private fun EmptyHistory(
    onAnalyze: () -> Unit
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(appColors.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.History,
                contentDescription = null,
                tint = appColors.primary,
                modifier = Modifier
                    .offset(x = (-2).dp)
                    .size(40.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            stringResource(R.string.history_empty_title),
            color = appColors.textPrimary,
            fontSize = TextSizes.CardTitle,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            stringResource(R.string.history_empty_subtitle),
            color = appColors.textSecondary,
            fontSize = TextSizes.Body,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onAnalyze,
            shape = RoundedCornerShape(Dimens.CardRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = appColors.primary,
                contentColor = appColors.background
            ),
            modifier = Modifier.height(48.dp)
        ) {
            Text(
                stringResource(R.string.history_empty_action),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}