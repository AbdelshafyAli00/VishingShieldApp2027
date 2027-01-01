package com.vishingshield.ai.ui.screens.recording

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun UploadRecordingScreen(
    uri: String?,
    onUriChange: (String) -> Unit,
    onBack: () -> Unit,
    onHistory: () -> Unit,
    onStart: () -> Unit
) {
    // System file picker; no storage permission is required.
    val context = LocalContext.current
    val appColors = LocalAppColors.current

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { picked ->
        if (picked != null) {
            // Keep read permission so the recording can be accessed from History later.
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    picked,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

            onUriChange(picked.toString())
        }
    }

    val browse = {
        picker.launch(arrayOf("audio/*"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(R.string.recording_screen_title),
            onBack = onBack
        ) {
            IconButton(onClick = onHistory) {
                Icon(
                    Icons.Default.History,
                    contentDescription = stringResource(
                        R.string.recording_history_title
                    ),
                    tint = appColors.primary
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
        ) {
            if (uri == null) {
                EmptyPicker(onBrowse = browse)
            } else {
                key(uri) {
                    SelectedRecording(
                        uri = Uri.parse(uri),
                        onChange = browse
                    )
                }
            }
        }

        Column(
            Modifier.padding(
                horizontal = Dimens.ScreenHorizontal,
                vertical = 16.dp
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = appColors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    stringResource(R.string.recording_privacy),
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Caption
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onStart,
                enabled = uri != null,
                shape = RoundedCornerShape(Dimens.CardRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = appColors.primary,
                    contentColor = appColors.background,
                    disabledContainerColor = appColors.surface,
                    disabledContentColor = appColors.textSecondary.copy(
                        alpha = 0.4f
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    stringResource(R.string.recording_start),
                    fontSize = TextSizes.SectionTitle,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun EmptyPicker(
    onBrowse: () -> Unit
) {
    val appColors = LocalAppColors.current
    val shape = RoundedCornerShape(Dimens.CardRadius)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(appColors.surface.copy(alpha = 0.4f))
            .border(
                1.dp,
                appColors.primary.copy(alpha = 0.4f),
                shape
            )
            .clickable(
                role = Role.Button,
                onClick = onBrowse
            )
            .padding(
                horizontal = 16.dp,
                vertical = 48.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(appColors.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.GraphicEq,
                contentDescription = null,
                tint = appColors.primary,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            stringResource(R.string.recording_choose_title),
            color = appColors.textPrimary,
            fontSize = TextSizes.CardTitle,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            stringResource(R.string.recording_choose_subtitle),
            color = appColors.textSecondary,
            fontSize = TextSizes.Body,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(28.dp))

        Box(
            modifier = Modifier
                .border(
                    1.dp,
                    appColors.primary,
                    CircleShape
                )
                .padding(
                    horizontal = 30.dp,
                    vertical = 12.dp
                )
        ) {
            Text(
                stringResource(R.string.recording_browse),
                color = appColors.primary,
                fontSize = TextSizes.Empty,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            stringResource(R.string.recording_formats),
            color = appColors.textSecondary,
            fontSize = TextSizes.Caption
        )
    }
}

@Composable
private fun SelectedRecording(
    uri: Uri,
    onChange: () -> Unit
) {
    val context = LocalContext.current
    val appColors = LocalAppColors.current

    val file by produceState(
        initialValue = RecordingFile(),
        key1 = uri
    ) {
        value = withContext(Dispatchers.IO) {
            readRecordingFile(context, uri)
        }
    }

    var player by remember {
        mutableStateOf<MediaPlayer?>(null)
    }

    var failed by remember {
        mutableStateOf(false)
    }

    var playing by remember {
        mutableStateOf(false)
    }

    var positionMs by remember {
        mutableLongStateOf(0L)
    }

    DisposableEffect(uri) {
        val mp = MediaPlayer()

        mp.setOnPreparedListener {
            player = it
        }

        mp.setOnCompletionListener {
            playing = false
            positionMs = 0L
        }

        mp.setOnErrorListener { _, _, _ ->
            player = null
            playing = false
            positionMs = 0L
            failed = true
            true
        }

        try {
            mp.setDataSource(context, uri)
            mp.prepareAsync()
        } catch (e: Exception) {
            failed = true
        }

        onDispose {
            player = null
            playing = false
            positionMs = 0L
            mp.release()
        }
    }

    // Stop playback when the app goes to the background.
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        if (playing) {
            player?.pause()
            playing = false
        }
    }

    LaunchedEffect(playing) {
        while (playing) {
            positionMs = player?.currentPosition?.toLong() ?: 0L
            delay(200)
        }
    }

    val details = buildList {
        if (file.durationMs > 0) {
            add(formatDuration(file.durationMs))
        }

        if (file.sizeBytes > 0) {
            add(formatSize(file.sizeBytes))
        }

        if (file.format.isNotEmpty()) {
            add(file.format)
        }
    }.joinToString(" · ")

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
                modifier = Modifier
                    .size(Dimens.LeadingIconSize)
                    .clip(RoundedCornerShape(Dimens.TileRadius))
                    .background(appColors.overlay.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = appColors.primary
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                Modifier.weight(1f)
            ) {
                Text(
                    file.name,
                    color = appColors.textPrimary,
                    fontSize = TextSizes.Chip,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    details,
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Caption
                )
            }

            TextButton(onClick = onChange) {
                Text(
                    stringResource(R.string.recording_change),
                    color = appColors.primary,
                    fontSize = TextSizes.Body,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        val durationMs = file.durationMs.coerceAtLeast(1L)
        val fraction = (
                positionMs.toFloat() / durationMs
                ).coerceIn(0f, 1f)

        val playedColor = appColors.primary
        val restColor = appColors.primary.copy(alpha = 0.55f)

        Waveform(
            colorAt = { position ->
                if (position < fraction) {
                    playedColor
                } else {
                    restColor
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(Dimens.TileRadius))
                .background(appColors.inset)
                .border(
                    1.dp,
                    appColors.primary.copy(alpha = 0.35f),
                    RoundedCornerShape(Dimens.TileRadius)
                )
                .padding(
                    horizontal = 12.dp,
                    vertical = 12.dp
                )
        )

        Spacer(Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledIconButton(
                onClick = {
                    player?.let {
                        if (playing) {
                            it.pause()
                            playing = false
                        } else {
                            it.start()
                            playing = true
                        }
                    }
                },
                enabled = player != null,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = appColors.primary,
                    contentColor = appColors.background
                ),
                modifier = Modifier.size(48.dp)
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
                    )
                )
            }

            Spacer(Modifier.width(10.dp))

            Text(
                formatDuration(positionMs),
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption
            )

            Slider(
                value = fraction,
                onValueChange = {
                    positionMs = (it * durationMs).toLong()
                    player?.seekTo(positionMs.toInt())
                },
                enabled = player != null && file.durationMs > 0,
                colors = SliderDefaults.colors(
                    thumbColor = appColors.primary,
                    activeTrackColor = appColors.primary,
                    inactiveTrackColor = appColors.overlay.copy(
                        alpha = 0.12f
                    )
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )

            Text(
                formatDuration(file.durationMs),
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption
            )
        }
    }

    Spacer(Modifier.height(16.dp))

    Text(
        stringResource(
            if (failed) {
                R.string.recording_play_error
            } else {
                R.string.recording_listen_hint
            }
        ),
        color = if (failed) {
            appColors.dangerText
        } else {
            appColors.textSecondary
        },
        fontSize = TextSizes.Body,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}