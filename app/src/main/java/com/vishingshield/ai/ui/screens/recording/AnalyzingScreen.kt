package com.vishingshield.ai.ui.screens.recording

import android.app.Activity
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vishingshield.ai.R
import com.vishingshield.ai.data.AnalysisError
import com.vishingshield.ai.data.AnalysisResponse
import com.vishingshield.ai.data.FindingType
import com.vishingshield.ai.data.TranscriptSegment
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal val FindingType.titleRes: Int
    get() = when (this) {
        FindingType.Impersonation -> R.string.analysis_tag_impersonation
        FindingType.Pressure -> R.string.analysis_tag_pressure
        FindingType.CodeRequest -> R.string.analysis_tag_code
        FindingType.Other -> R.string.analysis_tag_other
    }

@Composable
fun AnalyzingScreen(
    uri: String,
    onBack: () -> Unit,
    onViewResult: () -> Unit,
    onFinished: (RecordingFile, AnalysisResponse) -> Unit
) {
    val appColors = LocalAppColors.current
    val context = LocalContext.current

    val file by produceState(
        initialValue = RecordingFile(),
        key1 = uri
    ) {
        value = withContext(Dispatchers.IO) {
            readRecordingFile(context, Uri.parse(uri))
        }
    }

    val analysis: AnalysisViewModel = viewModel()
    val state by analysis.state.collectAsState()

    LaunchedEffect(uri) {
        analysis.start(uri)
    }

    DisposableEffect(uri) {
        onDispose {
            if ((context as? Activity)?.isChangingConfigurations != true) {
                analysis.reset()
            }
        }
    }

    val percent = state.percent
    val error = state.error
    val progress = (percent / 100f).coerceIn(0f, 1f)
    val done = state.done

    var saved by rememberSaveable(uri) {
        mutableStateOf(false)
    }

    LaunchedEffect(done, file, state.response) {
        val response = state.response

        if (
            done &&
            !saved &&
            file.name.isNotEmpty() &&
            response != null
        ) {
            saved = true
            onFinished(file, response)
        }
    }

    val visibleLines = state.transcript
    val patterns = visibleLines.count { it.type != null }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(
                if (done) R.string.analysis_complete
                else R.string.analysis_title
            ),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                stringResource(
                    if (error == AnalysisError.NoConnection) {
                        R.string.analysis_offline
                    } else {
                        R.string.analysis_online
                    }
                ),
                color = if (error == AnalysisError.NoConnection) {
                    appColors.dangerText
                } else {
                    appColors.primary
                },
                fontSize = TextSizes.Caption
            )

            if (error != null) {
                Text(
                    stringResource(
                        when (error) {
                            AnalysisError.NoConnection -> R.string.analysis_failed
                            AnalysisError.Timeout -> R.string.analysis_timeout
                            AnalysisError.Server -> R.string.analysis_server_error
                        }
                    ),
                    color = appColors.textPrimary,
                    fontSize = TextSizes.Body
                )

                TextButton(
                    onClick = { analysis.retry(uri) }
                ) {
                    Text(
                        stringResource(R.string.analysis_retry),
                        color = appColors.primary
                    )
                }
            }

            ProgressCard(
                file = file,
                percent = percent,
                lines = visibleLines,
                failed = error != null
            )

            TranscriptCard(
                lines = visibleLines,
                patterns = patterns,
                done = done,
                durationMs = file.durationMs
            )
        }

        val buttonModifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = Dimens.ScreenHorizontal,
                vertical = 16.dp
            )
            .height(54.dp)

        val shape = RoundedCornerShape(Dimens.CardRadius)

        if (done) {
            Button(
                onClick = onViewResult,
                shape = shape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = appColors.primary,
                    contentColor = appColors.background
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
                border = BorderStroke(
                    1.dp,
                    appColors.textSecondary.copy(alpha = 0.35f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = appColors.textPrimary
                ),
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
private fun ProgressCard(
    file: RecordingFile,
    percent: Int,
    lines: List<TranscriptSegment>,
    failed: Boolean
) {
    val appColors = LocalAppColors.current
    val progress = (percent / 100f).coerceIn(0f, 1f)

    val statusRes = when {
        failed -> R.string.analysis_stopped
        percent >= 100 -> R.string.analysis_complete
        percent >= 85 -> R.string.analysis_status_reporting
        percent >= 30 -> R.string.analysis_status_detecting
        else -> R.string.analysis_status_transcribing
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.surface)
            .padding(16.dp)
    ) {
        Row {
            Text(
                file.name,
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(Modifier.width(8.dp))

            Text(
                "${formatDuration((file.durationMs * progress).toLong())} / ${
                    formatDuration(file.durationMs)
                }",
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption
            )
        }

        Spacer(Modifier.height(14.dp))

        val pendingColor = appColors.textSecondary.copy(alpha = 0.2f)
        val dangerColor = appColors.dangerText
        val doneColor = appColors.primary

        Waveform(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colorAt = { position ->
                val suspicious = lines.any {
                    it.type != null &&
                            position >= it.at &&
                            position < it.at + 0.07f
                }

                when {
                    position >= progress -> pendingColor
                    suspicious -> dangerColor
                    else -> doneColor
                }
            }
        )

        Spacer(Modifier.height(18.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(statusRes),
                color = appColors.textSecondary,
                fontSize = TextSizes.Body,
                modifier = Modifier.weight(1f)
            )

            Text(
                "$percent%",
                color = appColors.primary,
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
                .background(appColors.inset)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(appColors.primary)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Step(
                R.string.analysis_step_transcribe,
                percent,
                start = 0,
                end = 30,
                failed = failed
            )

            Step(
                R.string.analysis_step_detect,
                percent,
                start = 30,
                end = 85,
                failed = failed
            )

            Step(
                R.string.analysis_step_report,
                percent,
                start = 85,
                end = 100,
                failed = failed
            )
        }
    }
}

@Composable
private fun Step(
    labelRes: Int,
    percent: Int,
    start: Int,
    end: Int,
    failed: Boolean
) {
    val appColors = LocalAppColors.current
    val done = percent >= end
    val active = !failed && !done && percent >= start

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            done -> Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(appColors.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = appColors.background,
                    modifier = Modifier.size(13.dp)
                )
            }

            active -> CircularProgressIndicator(
                color = appColors.primary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )

            else -> Box(
                Modifier
                    .size(18.dp)
                    .border(
                        2.dp,
                        appColors.textSecondary.copy(alpha = 0.27f),
                        CircleShape
                    )
            )
        }

        Spacer(Modifier.width(7.dp))

        Text(
            stringResource(labelRes),
            color = when {
                done -> appColors.textPrimary
                active -> appColors.primary
                else -> appColors.textSecondary.copy(alpha = 0.55f)
            },
            fontSize = TextSizes.Caption,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TranscriptCard(
    lines: List<TranscriptSegment>,
    patterns: Int,
    done: Boolean,
    durationMs: Long
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(
                    if (done) R.string.analysis_transcript
                    else R.string.analysis_live_transcript
                ),
                color = appColors.textPrimary,
                fontSize = TextSizes.SectionTitle,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )

            if (patterns > 0) {
                Text(
                    stringResource(
                        R.string.analysis_patterns_found,
                        patterns
                    ),
                    color = appColors.dangerText,
                    fontSize = TextSizes.Caption,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(appColors.dangerCard)
                        .padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        )
                )
            }
        }

        CompositionLocalProvider(
            LocalLayoutDirection provides LayoutDirection.Rtl
        ) {
            lines.forEach { line ->
                TranscriptLine(
                    line = line,
                    time = formatDuration(
                        (durationMs * line.at).toLong()
                    )
                )
            }
        }
    }
}

@Composable
private fun TranscriptLine(
    line: TranscriptSegment,
    time: String
) {
    val appColors = LocalAppColors.current
    val suspicious = line.type != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(Dimens.TileRadius))
            .background(
                if (suspicious) {
                    appColors.dangerCard.copy(alpha = 0.55f)
                } else {
                    Color.Transparent
                }
            )
    ) {
        Box(
            Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(
                    if (suspicious) appColors.dangerText
                    else Color.Transparent
                )
        )

        Column(
            Modifier.padding(
                horizontal = 10.dp,
                vertical = 9.dp
            )
        ) {
            Text(
                time,
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption
            )

            Text(
                line.text,
                color = appColors.textPrimary,
                fontSize = TextSizes.Chip
            )

            line.type?.let {
                Text(
                    stringResource(it.titleRes),
                    color = appColors.dangerText,
                    fontSize = TextSizes.Caption,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}