package com.vishingshield.ai.ui.screens.recording

import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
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
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// رقم الخطر التجريبي. غيريه لـ 12 عشان تشوفي شكل Low risk، أو 55 لـ Medium
internal const val DEMO_SCORE = 82

// عند 40 يبقى Medium، وعند 70 يبقى High
private enum class RiskLevel(val titleRes: Int, val summaryRes: Int, val color: Color) {
    Low(R.string.result_low, R.string.result_low_summary, AppColors.Teal),
    Medium(R.string.result_medium, R.string.result_medium_summary, AppColors.Warning),
    High(R.string.result_high, R.string.result_high_summary, AppColors.DangerText)
}

private fun riskLevelFor(score: Int): RiskLevel = when {
    score >= 70 -> RiskLevel.High
    score >= 40 -> RiskLevel.Medium
    else -> RiskLevel.Low
}

// at = مكان الجملة في التسجيل (من 0 لـ 1)
private data class Finding(
    val icon: ImageVector,
    val titleRes: Int,
    val quoteRes: Int,
    val whyRes: Int,
    val at: Float
)

// داتا المحاكاة. لما نربط الباك اند، ده اللي هيتبدل
private val demoFindings = listOf(
    Finding(Icons.Default.AccountBalance, R.string.analysis_tag_impersonation,
        R.string.result_impersonation_quote, R.string.result_impersonation_why, 0.06f),
    Finding(Icons.Default.AccessTime, R.string.analysis_tag_pressure,
        R.string.result_pressure_quote, R.string.result_pressure_why, 0.39f),
    Finding(Icons.Default.VpnKey, R.string.analysis_tag_code,
        R.string.result_code_quote, R.string.result_code_why, 0.63f)
)

@Composable
fun ResultScreen(
    uri: String,
    score: Int = DEMO_SCORE,
    savedFile: RecordingFile? = null,   // بيانات التحليل المحفوظ، لو فاتحينه من History
    onBack: () -> Unit,
    onDone: () -> Unit,
    onAnalyzeAnother: () -> Unit
) {
    val context = LocalContext.current
    val loadedFile by produceState(initialValue = RecordingFile(), uri) {
        value = withContext(Dispatchers.IO) { readRecordingFile(context, Uri.parse(uri)) }
    }
    val file = savedFile ?: loadedFile

    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingIndex by remember { mutableIntStateOf(-1) }

    DisposableEffect(uri) {
        val mp = MediaPlayer()
        mp.setOnPreparedListener { player = it }
        mp.setOnCompletionListener { playingIndex = -1 }
        mp.setOnErrorListener { _, _, _ ->
            player = null
            playingIndex = -1
            true
        }
        try {
            mp.setDataSource(context, Uri.parse(uri))
            mp.prepareAsync()
        } catch (e: Exception) {
            // الملف مش بيتشغل: أزرار التشغيل بتفضل مقفولة
        }
        onDispose {
            player = null
            mp.release()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        if (playingIndex != -1) {
            player?.pause()
            playingIndex = -1
        }
    }

    val level = riskLevelFor(score)
    val findings = if (level == RiskLevel.Low) emptyList() else demoFindings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DetailHeader(title = stringResource(R.string.result_title), onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
        ) {
            SummaryCard(score = score, level = level, file = file, findings = findings)

            if (findings.isNotEmpty()) {
                SectionLabel(R.string.result_found)
                ResultCard {
                    findings.forEachIndexed { index, finding ->
                        FindingRow(
                            finding = finding,
                            time = formatDuration((file.durationMs * finding.at).toLong()),
                            playing = playingIndex == index,
                            enabled = player != null && file.durationMs > 0,
                            onPlayClick = {
                                player?.let {
                                    if (playingIndex == index) {
                                        it.pause()
                                        playingIndex = -1
                                    } else {
                                        it.seekTo((file.durationMs * finding.at).toInt())
                                        it.start()
                                        playingIndex = index
                                    }
                                }
                            }
                        )
                    }
                }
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
                    color = AppColors.TextSecondary,
                    fontSize = TextSizes.Caption,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }

            Text(
                stringResource(R.string.result_demo_note),
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Caption,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = Dimens.ScreenHorizontal, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onDone,
                shape = RoundedCornerShape(Dimens.CardRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Teal,
                    contentColor = AppColors.Background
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
            TextButton(onClick = onAnalyzeAnother) {
                Text(
                    stringResource(R.string.result_analyze_another),
                    color = AppColors.Teal,
                    fontSize = TextSizes.Body,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ResultCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        content = content
    )
}

@Composable
private fun SectionLabel(textRes: Int) {
    Text(
        stringResource(textRes),
        color = AppColors.TextSecondary,
        fontSize = TextSizes.SectionHeader,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
    )
}

@Composable
private fun SummaryCard(score: Int, level: RiskLevel, file: RecordingFile, findings: List<Finding>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(104.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val width = 9.dp.toPx()
                    val topLeft = Offset(width / 2, width / 2)
                    val arcSize = Size(size.width - width, size.height - width)
                    drawArc(
                        color = AppColors.Background,
                        startAngle = 0f, sweepAngle = 360f, useCenter = false,
                        topLeft = topLeft, size = arcSize, style = Stroke(width)
                    )
                    drawArc(
                        color = level.color,
                        startAngle = -90f, sweepAngle = 360f * score / 100f, useCenter = false,
                        topLeft = topLeft, size = arcSize, style = Stroke(width, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        score.toString(),
                        color = AppColors.TextPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        stringResource(R.string.result_out_of),
                        color = AppColors.TextSecondary,
                        fontSize = TextSizes.Caption
                    )
                }
            }
            Spacer(Modifier.width(Dimens.CardInnerGap))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(level.titleRes),
                    color = level.color,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(level.summaryRes),
                    color = AppColors.TextSecondary,
                    fontSize = TextSizes.Body
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    file.name,
                    color = AppColors.TextSecondary,
                    fontSize = TextSizes.Caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    formatDuration(file.durationMs),
                    color = AppColors.TextSecondary,
                    fontSize = TextSizes.Caption
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Waveform(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colorAt = { position ->
                val suspicious = findings.any { position >= it.at && position < it.at + 0.07f }
                if (suspicious) level.color else AppColors.TextSecondary.copy(alpha = 0.27f)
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
    Row(Modifier.padding(vertical = 10.dp)) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(Dimens.TileRadius))
                .background(AppColors.DangerCard),
            contentAlignment = Alignment.Center
        ) {
            Icon(finding.icon, contentDescription = null, tint = AppColors.DangerText)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(finding.titleRes),
                    color = AppColors.TextPrimary,
                    fontSize = TextSizes.Empty,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AppColors.DangerCard)
                        .clickable(enabled = enabled, role = Role.Button, onClick = onPlayClick)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = stringResource(
                            if (playing) R.string.recording_pause else R.string.recording_play
                        ),
                        tint = AppColors.DangerText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        time,
                        color = AppColors.DangerText,
                        fontSize = TextSizes.Caption,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(finding.quoteRes),
                color = AppColors.TextPrimary,
                style = TextStyle(textDirection = TextDirection.Rtl),
                fontSize = TextSizes.Body,
                textAlign = TextAlign.Right,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppColors.Background.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(finding.whyRes),
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Caption
            )
        }
    }
}

@Composable
private fun Advice(number: Int, textRes: Int) {
    Row(
        modifier = Modifier.padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(AppColors.Teal.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                number.toString(),
                color = AppColors.Teal,
                fontSize = TextSizes.Caption,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.width(11.dp))
        Text(
            stringResource(textRes),
            color = AppColors.TextPrimary,
            fontSize = TextSizes.Body,
            modifier = Modifier.weight(1f)
        )
    }
}