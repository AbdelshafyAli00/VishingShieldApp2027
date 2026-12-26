package com.vishingshield.ai.ui.screens.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.Color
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
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes

@Composable
fun HistoryScreen(
    records: List<AnalysisRecord>,
    onBack: () -> Unit,
    onOpen: (AnalysisRecord) -> Unit,
    onDelete: (AnalysisRecord) -> Unit,
    onAnalyze: () -> Unit
) {
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val toDelete = records.firstOrNull { it.id == deleteId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DetailHeader(title = stringResource(R.string.recording_history_title), onBack = onBack)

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
            containerColor = AppColors.Card,
            titleContentColor = AppColors.TextPrimary,
            textContentColor = AppColors.TextSecondary,
            title = { Text(stringResource(R.string.history_delete_title)) },
            text = { Text(stringResource(R.string.history_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    deleteId = null
                    onDelete(toDelete)
                }) {
                    Text(stringResource(R.string.history_delete_confirm), color = AppColors.DangerText)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteId = null }) {
                    Text(stringResource(R.string.history_delete_cancel), color = AppColors.TextPrimary)
                }
            }
        )
    }
}

@Composable
private fun HistoryItem(record: AnalysisRecord, onClick: () -> Unit, onDeleteClick: () -> Unit) {
    // نفس حدود صفحة Result: أقل من 40 منخفض، 40 لـ 69 متوسط، 70 فأكتر عالي
    val (color, levelRes) = when {
        record.score >= 70 -> AppColors.DangerText to R.string.result_high
        record.score >= 40 -> AppColors.Warning to R.string.result_medium
        else -> AppColors.Teal to R.string.result_low
    }
    val patterns = if (record.patterns > 0) {
        stringResource(R.string.history_patterns, record.patterns)
    } else {
        stringResource(R.string.history_no_patterns)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = Dimens.CardPaddingHorizontal, top = 12.dp, bottom = 12.dp, end = 4.dp),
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

        Column(Modifier.weight(1f)) {
            Text(
                record.name,
                color = AppColors.TextPrimary,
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
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Caption
            )
        }

        IconButton(onClick = onDeleteClick) {
            Icon(
                Icons.Outlined.DeleteOutline,
                contentDescription = stringResource(R.string.history_delete),
                tint = AppColors.TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyHistory(onAnalyze: () -> Unit) {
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
                .background(AppColors.Teal.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.History,
                contentDescription = null,
                tint = AppColors.Teal,
                // سهم أيقونة History بيخلي دايرة الساعة تبان مزحزحة يمين، فبنعوضها
                modifier = Modifier.offset(x = (-2).dp).size(40.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            stringResource(R.string.history_empty_title),
            color = AppColors.TextPrimary,
            fontSize = TextSizes.CardTitle,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.history_empty_subtitle),
            color = AppColors.TextSecondary,
            fontSize = TextSizes.Body,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onAnalyze,
            shape = RoundedCornerShape(Dimens.CardRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.Teal,
                contentColor = AppColors.Background
            ),
            modifier = Modifier.height(48.dp)
        ) {
            Text(stringResource(R.string.history_empty_action), fontWeight = FontWeight.SemiBold)
        }
    }
}