package com.vishingshield.ai.ui.screens.recording

import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.vishingshield.ai.R
import com.vishingshield.ai.data.AnalysisResponse
import com.vishingshield.ai.data.Finding
import com.vishingshield.ai.data.FindingType
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.GroupTitle
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// At 40, the risk level becomes Medium; at 70, it becomes High.
private enum class RiskLevel(
    val titleRes: Int,
    val summaryRes: Int
) {
    Low(
        R.string.result_low,
        R.string.result_low_summary
    ),
    Medium(
        R.string.result_medium,
        R.string.result_medium_summary
    ),
    High(
        R.string.result_high,
        R.string.result_high_summary
    )
}

@Composable
private fun riskLevelColor(level: RiskLevel): Color {
    val appColors = LocalAppColors.current

    return when (level) {
        RiskLevel.Low -> appColors.primary
        RiskLevel.Medium -> appColors.warning
        RiskLevel.High -> appColors.dangerText
    }
}

private fun riskLevelFor(score: Int): RiskLevel = when {
    score >= 70 -> RiskLevel.High
    score >= 40 -> RiskLevel.Medium
    else -> RiskLevel.Low
}

private val FindingType.icon: ImageVector
    get() = when (this) {
        FindingType.Impersonation -> Icons.Default.AccountBalance
        FindingType.Pressure -> Icons.Default.AccessTime
        else -> Icons.Default.VpnKey
    }

@Composable
fun ResultScreen(
    uri: String,
    response: AnalysisResponse,
    savedFile: RecordingFile? = null,
    onBack: () -> Unit,
    onDone: () -> Unit,
    onAnalyzeAnother: () -> Unit
) {
    val context = LocalContext.current
    val appColors = LocalAppColors.current

    val loadedFile by produceState(
        initialValue = RecordingFile(),
        key1 = uri
    ) {
        value = withContext(Dispatchers.IO) {
            readRecordingFile(context, Uri.parse(uri))
        }
    }

    val file = savedFile ?: loadedFile

    var player by remember(uri) {
        mutableStateOf<MediaPlayer?>(null)
    }

    var playingIndex by remember(uri) {
        mutableIntStateOf(-1)
    }

    DisposableEffect(uri) {
        val mp = MediaPlayer()

        mp.setOnPreparedListener {
            player = it
        }

        mp.setOnCompletionListener {
            playingIndex = -1
        }

        mp.setOnErrorListener { _, _, _ ->
            player = null
            playingIndex = -1
            true
        }

        try {
            mp.setDataSource(context, Uri.parse(uri))
            mp.prepareAsync()
        } catch (e: Exception) {
            // If the recording cannot be played, playback remains disabled.
        }

        onDispose {
            player = null
            playingIndex = -1
            mp.release()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        if (playingIndex != -1) {
            player?.pause()
            playingIndex = -1
        }
    }

    val score = response.score
    val level = riskLevelFor(score)
    val findings = response.findings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(R.string.result_title),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
        ) {
            SummaryCard(
                score = score,
                level = level,
                file = file,
                findings = findings
            )

            if (findings.isNotEmpty()) {
                SectionLabel(R.string.result_found)

                ResultCard {
                    findings.forEachIndexed { index, finding ->
                        FindingRow(
                            finding = finding,
                            time = formatDuration(
                                (file.durationMs * finding.at).toLong()
                            ),
                            playing = playingIndex == index,
                            enabled = player != null && file.durationMs > 0,
                            onPlayClick = {
                                player?.let { mediaPlayer ->
                                    if (playingIndex == index) {
                                        mediaPlayer.pause()
                                        playingIndex = -1
                                    } else {
                                        mediaPlayer.seekTo(
                                            (file.durationMs * finding.at).toInt()
                                        )
                                        mediaPlayer.start()
                                        playingIndex = index
                                    }
                                }
                            }
                        )
                    }
                }
            }

            if (level != RiskLevel.Low) {
                SectionLabel(R.string.result_do_now)

                ResultCard {
                    Advice(1, R.string.result_do_1)
                    Advice(2, R.string.result_do_2)
                    Advice(3, R.string.result_do_3)
                }
            } else {
                SectionLabel(R.string.result_stay_safe)

                ResultCard {
                    Advice(1, R.string.result_safe_1)
                    Advice(2, R.string.result_safe_2)
                }

                Text(
                    stringResource(R.string.result_low_note),
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Caption,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 14.dp
                        )
                )
            }
        }

        Column(
            modifier = Modifier.padding(
                horizontal = Dimens.ScreenHorizontal,
                vertical = 8.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onDone,
                shape = RoundedCornerShape(Dimens.CardRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = appColors.primary,
                    contentColor = appColors.background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    stringResource(R.string.result_done),
                    fontSize = TextSizes.SectionTitle,
                    fontWeight = FontWeight.SemiBold
                )
            }

            TextButton(
                onClick = onAnalyzeAnother
            ) {
                Text(
                    stringResource(R.string.result_analyze_another),
                    color = appColors.primary,
                    fontSize = TextSizes.Body,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ResultCard(
    content: @Composable ColumnScope.() -> Unit
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.surface)
            .padding(
                horizontal = 14.dp,
                vertical = 8.dp
            ),
        content = content
    )
}

@Composable
private fun SectionLabel(textRes: Int) {
    GroupTitle(
        stringResource(textRes),
        Modifier.padding(top = 18.dp)
    )
}

@Composable
private fun SummaryCard(
    score: Int,
    level: RiskLevel,
    file: RecordingFile,
    findings: List<Finding>
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.surface)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(104.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = appColors.inset
                val scoreColor = riskLevelColor(level)

                Canvas(Modifier.fillMaxSize()) {
                    val strokeWidth = 9.dp.toPx()
                    val topLeft = Offset(
                        strokeWidth / 2,
                        strokeWidth / 2
                    )
                    val arcSize = Size(
                        size.width - strokeWidth,
                        size.height - strokeWidth
                    )

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(strokeWidth)
                    )

                    drawArc(
                        color = scoreColor,
                        startAngle = -90f,
                        sweepAngle = 360f * score / 100f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            strokeWidth,
                            cap = StrokeCap.Round
                        )
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        score.toString(),
                        color = appColors.textPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        stringResource(R.string.result_out_of),
                        color = appColors.textSecondary,
                        fontSize = TextSizes.Caption
                    )
                }
            }

            Spacer(Modifier.width(Dimens.CardInnerGap))

            Column(
                Modifier.weight(1f)
            ) {
                Text(
                    stringResource(level.titleRes),
                    color = riskLevelColor(level),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    stringResource(level.summaryRes),
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Body
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    file.name,
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    formatDuration(file.durationMs),
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Caption
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        val suspiciousColor = riskLevelColor(level)
        val normalColor = appColors.textSecondary.copy(alpha = 0.27f)

        Waveform(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colorAt = { position ->
                val suspicious = findings.any {
                    position >= it.at && position < it.at + 0.07f
                }

                if (suspicious) suspiciousColor else normalColor
            }
        )
    }
}

@Composable
private fun FindingRow(
    finding: Finding,
    time: String,
    playing: Boolean,
    enabled: Boolean,
    onPlayClick: () -> Unit
) {
    val appColors = LocalAppColors.current

    Row(
        Modifier.padding(vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(Dimens.TileRadius))
                .background(appColors.dangerCard),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                finding.type.icon,
                contentDescription = null,
                tint = appColors.dangerText
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(
            Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(finding.type.titleRes),
                    color = appColors.textPrimary,
                    fontSize = TextSizes.Empty,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(appColors.dangerCard)
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            onClick = onPlayClick
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 9.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (playing) {
                            Icons.Default.Pause
                        } else {
                            Icons.Default.PlayArrow
                        },
                        contentDescription = stringResource(
                            if (playing) {
                                R.string.recording_pause
                            } else {
                                R.string.recording_play
                            }
                        ),
                        tint = appColors.dangerText,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(Modifier.width(3.dp))

                    Text(
                        time,
                        color = appColors.dangerText,
                        fontSize = TextSizes.Caption,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                finding.quote,
                color = appColors.textPrimary,
                style = TextStyle(
                    textDirection = TextDirection.Rtl
                ),
                fontSize = TextSizes.Body,
                textAlign = TextAlign.Right,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(appColors.inset.copy(alpha = 0.55f))
                    .padding(
                        horizontal = 10.dp,
                        vertical = 7.dp
                    )
            )

            Spacer(Modifier.height(4.dp))

            Text(
                when (finding.reason) {
                    "Anyone can claim to work at your bank" -> stringResource(R.string.reason_demo_impersonation)
                    "Rushing you leaves no time to check" -> stringResource(R.string.reason_demo_pressure)
                    "A bank will never ask for your code" -> stringResource(R.string.reason_demo_code)
                    else -> finding.reason
                },
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption
            )
        }
    }
}

@Composable
private fun Advice(
    number: Int,
    textRes: Int
) {
    val appColors = LocalAppColors.current

    Row(
        modifier = Modifier.padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(appColors.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                number.toString(),
                color = appColors.primary,
                fontSize = TextSizes.Caption,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.width(11.dp))

        Text(
            stringResource(textRes),
            color = appColors.textPrimary,
            fontSize = TextSizes.Body,
            modifier = Modifier.weight(1f)
        )
    }
}