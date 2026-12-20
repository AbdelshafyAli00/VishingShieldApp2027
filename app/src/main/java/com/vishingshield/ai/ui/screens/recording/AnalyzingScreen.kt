package com.vishingshield.ai.ui.screens.recording

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

// سطر في النص التجريبي. at = مكانه في التسجيل (من 0 لـ 1)، و tagRes = null لو مش مشبوه
private data class DemoLine(val at: Float, val textRes: Int, val tagRes: Int?)

// داتا المحاكاة. لما نوصل التحليل الحقيقي، ده اللي هيتبدل
private val demoLines = listOf(
    DemoLine(0.06f, R.string.analysis_demo_line_1, R.string.analysis_tag_impersonation),
    DemoLine(0.23f, R.string.analysis_demo_line_2, null),
    DemoLine(0.39f, R.string.analysis_demo_line_3, R.string.analysis_tag_pressure),
    DemoLine(0.63f, R.string.analysis_demo_line_4, R.string.analysis_tag_code)
)

private const val SIMULATION_STEP_MS = 100L   // 100 خطوة = حوالي 10 ثواني

@Composable
fun AnalyzingScreen(
    uri: String,
    onBack: () -> Unit,
    onViewResult: () -> Unit,
    onFinished: (RecordingFile) -> Unit
) {
    val context = LocalContext.current
    val file by produceState(initialValue = RecordingFile(), uri) {
        value = withContext(Dispatchers.IO) { readRecordingFile(context, Uri.parse(uri)) }
    }

    var percent by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (percent < 100) {
            delay(SIMULATION_STEP_MS)
            percent++
        }
    }

    val progress = percent / 100f
    val done = percent >= 100

    // أول ما التحليل يخلص نبلغ مرة واحدة بس، عشان يتحفظ في History
    var saved by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(done, file) {
        if (done && !saved && file.name.isNotEmpty()) {
            saved = true
            onFinished(file)
        }
    }
    val visibleLines = demoLines.filter { done || it.at <= progress }
    val patterns = visibleLines.count { it.tagRes != null }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(if (done) R.string.analysis_complete else R.string.analysis_title),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProgressCard(file = file, percent = percent)
            TranscriptCard(lines = visibleLines, patterns = patterns, done = done, durationMs = file.durationMs)
            Text(
                stringResource(R.string.analysis_demo_note),
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Caption
            )
        }

        val buttonModifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenHorizontal, vertical = 16.dp)
            .height(54.dp)
        val shape = RoundedCornerShape(Dimens.CardRadius)
        if (done) {
            Button(
                onClick = onViewResult,
                shape = shape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Teal,
                    contentColor = AppColors.Background
                ),
                modifier = buttonModifier
            ) {
                Text(
                    stringResource(R.string.analysis_view_result),
                    fontSize = TextSizes.SectionTitle,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            OutlinedButton(
                onClick = onBack,
                shape = shape,
                border = BorderStroke(1.dp, AppColors.TextSecondary.copy(alpha = 0.35f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.TextPrimary),
                modifier = buttonModifier
            ) {
                Text(
                    stringResource(R.string.analysis_cancel),
                    fontSize = TextSizes.SectionTitle,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ProgressCard(file: RecordingFile, percent: Int) {
    val progress = percent / 100f
    val statusRes = when {
        percent >= 100 -> R.string.analysis_complete
        percent >= 85 -> R.string.analysis_status_reporting
        percent >= 40 -> R.string.analysis_status_detecting
        else -> R.string.analysis_status_transcribing
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .padding(16.dp)
    ) {
        Row {
            Text(
                file.name,
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "${formatDuration((file.durationMs * progress).toLong())} / ${formatDuration(file.durationMs)}",
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Caption
            )
        }

        Spacer(Modifier.height(14.dp))

        Waveform(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colorAt = { position ->
                val suspicious = demoLines.any {
                    it.tagRes != null && position >= it.at && position < it.at + 0.07f
                }
                when {
                    position >= progress -> AppColors.TextSecondary.copy(alpha = 0.2f)
                    suspicious -> AppColors.DangerText
                    else -> AppColors.Teal
                }
            }
        )

        Spacer(Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(statusRes),
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Body,
                modifier = Modifier.weight(1f)
            )
            Text(
                "$percent%",
                color = AppColors.Teal,
                fontSize = TextSizes.Title,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(AppColors.Background)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(AppColors.Teal)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Step(R.string.analysis_step_transcribe, percent, start = 0, end = 40)
            Step(R.string.analysis_step_detect, percent, start = 40, end = 85)
            Step(R.string.analysis_step_report, percent, start = 85, end = 100)
        }
    }
}

@Composable
private fun Step(labelRes: Int, percent: Int, start: Int, end: Int) {
    val done = percent >= end
    val active = !done && percent >= start
    Row(verticalAlignment = Alignment.CenterVertically) {
        when {
            done -> Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(AppColors.Teal),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = AppColors.Background,
                    modifier = Modifier.size(13.dp)
                )
            }
            active -> CircularProgressIndicator(
                color = AppColors.Teal,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
            else -> Box(
                Modifier
                    .size(18.dp)
                    .border(2.dp, AppColors.TextSecondary.copy(alpha = 0.27f), CircleShape)
            )
        }
        Spacer(Modifier.width(7.dp))
        Text(
            stringResource(labelRes),
            color = when {
                done -> AppColors.TextPrimary
                active -> AppColors.Teal
                else -> AppColors.TextSecondary.copy(alpha = 0.55f)
            },
            fontSize = TextSizes.Caption,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TranscriptCard(lines: List<DemoLine>, patterns: Int, done: Boolean, durationMs: Long) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(if (done) R.string.analysis_transcript else R.string.analysis_live_transcript),
                color = AppColors.TextPrimary,
                fontSize = TextSizes.SectionTitle,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            if (patterns > 0) {
                Text(
                    stringResource(R.string.analysis_patterns_found, patterns),
                    color = AppColors.DangerText,
                    fontSize = TextSizes.Caption,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AppColors.DangerCard)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // النص عربي، فالجزء ده بس من اليمين للشمال
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            lines.forEach { line ->
                TranscriptLine(line = line, time = formatDuration((durationMs * line.at).toLong()))
            }
        }
    }
}

@Composable
private fun TranscriptLine(line: DemoLine, time: String) {
    val suspicious = line.tagRes != null
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(Dimens.TileRadius))
            .background(if (suspicious) AppColors.DangerCard.copy(alpha = 0.55f) else Color.Transparent)
    ) {
        // الخط الأحمر (في RTL أول عنصر بيطلع على اليمين)
        Box(
            Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(if (suspicious) AppColors.DangerText else Color.Transparent)
        )
        Column(Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Text(time, color = AppColors.TextSecondary, fontSize = TextSizes.Caption)
            Text(
                stringResource(line.textRes),
                color = AppColors.TextPrimary,
                fontSize = TextSizes.Chip
            )
            line.tagRes?.let {
                Text(
                    stringResource(it),
                    color = AppColors.DangerText,
                    fontSize = TextSizes.Caption,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}