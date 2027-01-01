
package com.vishingshield.ai.ui.screens.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.SettingsGroup
import com.vishingshield.ai.ui.components.SettingsItem
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

@Composable
fun AboutScreen(
    onBack: () -> Unit = {},
    onPrivacyClick: () -> Unit = {},
    onTermsClick: () -> Unit = {},
    onContactClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val appColors = LocalAppColors.current

    val versionName = remember {
        @Suppress("DEPRECATION")
        runCatching {
            context.packageManager.getPackageInfo(
                context.packageName,
                0
            ).versionName
        }.getOrNull().orEmpty()
    }

    val privacyTitle = stringResource(R.string.about_privacy)
    val privacyDesc = stringResource(R.string.about_privacy_desc)
    val termsTitle = stringResource(R.string.about_terms)
    val termsDesc = stringResource(R.string.about_terms_desc)
    val contactTitle = stringResource(R.string.about_contact)
    val contactDesc = stringResource(R.string.about_contact_desc)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(R.string.settings_about),
            onBack = onBack
        )

        BoxWithConstraints(
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenHorizontal),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.about_logo),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(96.dp)
                    )

                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(color = appColors.textPrimary)
                            ) {
                                append(
                                    stringResource(R.string.about_name_vishing)
                                )
                            }

                            withStyle(
                                SpanStyle(color = appColors.primary)
                            ) {
                                append(
                                    stringResource(R.string.about_name_shield)
                                )
                            }
                        },
                        fontSize = TextSizes.HeroTitle,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(R.string.about_tagline),
                        color = appColors.textSecondary,
                        fontSize = TextSizes.Body,
                        fontWeight = FontWeight.Medium
                    )

                    if (versionName.isNotBlank()) {
                        Text(
                            text = stringResource(
                                R.string.about_version,
                                versionName
                            ),
                            color = appColors.primary,
                            fontSize = TextSizes.Body,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    appColors.primary.copy(alpha = 0.12f)
                                )
                                .border(
                                    1.dp,
                                    appColors.primary.copy(alpha = 0.5f),
                                    RoundedCornerShape(50)
                                )
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 6.dp
                                )
                        )
                    }

                    Text(
                        text = stringResource(R.string.about_description),
                        color = appColors.textSecondary,
                        fontSize = TextSizes.Caption,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    SettingsGroup(
                        title = stringResource(R.string.about_group_info),
                        modifier = Modifier.padding(top = 14.dp),
                        items = buildList {
                            add(
                                SettingsItem.Link(
                                    icon = Icons.Filled.Lock,
                                    title = privacyTitle,
                                    description = privacyDesc,
                                    onClick = onPrivacyClick
                                )
                            )

                            add(
                                SettingsItem.Link(
                                    icon = Icons.Filled.Gavel,
                                    title = termsTitle,
                                    description = termsDesc,
                                    onClick = onTermsClick
                                )
                            )

                            add(
                                SettingsItem.Link(
                                    icon = Icons.Filled.Email,
                                    title = contactTitle,
                                    description = contactDesc,
                                    onClick = onContactClick
                                )
                            )
                        }
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.about_waves),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(411f / 110f)
                            .alpha(0.55f)
                    )

                    Text(
                        text = stringResource(R.string.about_copyright),
                        color = appColors.textSecondary,
                        fontSize = TextSizes.Caption,
                        modifier = Modifier.padding(
                            top = 4.dp,
                            bottom = 12.dp
                        )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun AboutPreview() {
    AboutScreen()
}
