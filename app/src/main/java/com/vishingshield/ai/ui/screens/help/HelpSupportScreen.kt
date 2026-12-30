package com.vishingshield.ai.ui.screens.help

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.SettingsGroup
import com.vishingshield.ai.ui.components.SettingsItem
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 صفحة Help and support: تلات صفوف (FAQ / How to use / Report an issue).
 كل صف ليه صفحته (أو إجراؤه) لوحده، هنربطه بيها لما نعملها: onFaq / onHowTo / onReport.
 لحد ما نربطهم الصفوف بتتعرض بس.
 ============================================================
*/
@Composable
fun HelpSupportScreen(
    onBack: () -> Unit = {},
    onFaq: () -> Unit = {},
    onHowTo: () -> Unit = {},
    onReport: () -> Unit = {}
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
    ) {
        DetailHeader(title = stringResource(R.string.settings_help_support), onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {
            SettingsGroup(
                title = "",   // من غير عنوان فوق الكارت
                items = listOf(
                    SettingsItem.Link(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = stringResource(R.string.help_faq),
                        description = stringResource(R.string.help_faq_desc),
                        onClick = onFaq
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.MenuBook,
                        title = stringResource(R.string.help_how_to),
                        description = stringResource(R.string.help_how_to_desc),
                        onClick = onHowTo
                    ),
                    SettingsItem.Link(
                        icon = Icons.Outlined.Flag,
                        title = stringResource(R.string.help_report),
                        description = stringResource(R.string.help_report_desc),
                        onClick = onReport
                    )
                )
            )

            Text(
                text = stringResource(R.string.help_footer),
                color = appColors.textSecondary,
                fontSize = TextSizes.Caption,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun HelpSupportPreview() {
    HelpSupportScreen()
}
