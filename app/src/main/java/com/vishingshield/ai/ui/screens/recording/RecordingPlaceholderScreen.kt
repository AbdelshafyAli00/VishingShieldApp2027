package com.vishingshield.ai.ui.screens.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

// Pages opened from the recording analysis card on Home.
enum class RecordingPage(val titleRes: Int) {
    Upload(R.string.recording_screen_title),
    Analyzing(R.string.analysis_title),
    Result(R.string.recording_result_title),
    History(R.string.recording_history_title)
}

// Temporary screen for pages that are not implemented yet.
@Composable
fun RecordingPlaceholderScreen(
    page: RecordingPage,
    onBack: () -> Unit
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(page.titleRes),
            onBack = onBack
        )

        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.recording_coming_soon),
                color = appColors.textSecondary,
                fontSize = TextSizes.Empty
            )
        }
    }
}