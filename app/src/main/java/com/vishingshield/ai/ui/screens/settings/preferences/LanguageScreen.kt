
package com.vishingshield.ai.ui.screens.settings.preferences

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.AppLocale
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import java.util.Locale

@Composable
fun LanguageScreen(
    onBackClick: () -> Unit = {},
    onApplyClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val appColors = LocalAppColors.current

    var selectedLanguage by remember {
        mutableStateOf(AppLocale.getSelectedLanguage(context))
    }

    val savedLanguage = AppLocale.getSelectedLanguage(context)
    val isChanged = selectedLanguage != savedLanguage

    val appLocale = context.resources.configuration.locales[0]

    val deviceLanguage = remember(appLocale) {
        val systemLocale =
            android.content.res.Resources.getSystem()
                .configuration.locales[0]

        systemLocale.getDisplayLanguage(appLocale)
            .replaceFirstChar { it.uppercase() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        DetailHeader(
            title = stringResource(R.string.language_screen_title),
            onBack = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {

            Text(
                text = stringResource(R.string.language_screen_description),
                color = appColors.textSecondary,
                fontSize = 13.sp
            )

            LanguageOption(
                title = stringResource(R.string.language_screen_english),
                subtitle = stringResource(R.string.language_screen_english_native),
                selected = selectedLanguage == AppLocale.ENGLISH,
                onClick = {
                    selectedLanguage = AppLocale.ENGLISH
                }
            )

            LanguageOption(
                title = stringResource(R.string.language_screen_arabic),
                subtitle = stringResource(R.string.language_screen_arabic_native),
                selected = selectedLanguage == AppLocale.ARABIC,
                onClick = {
                    selectedLanguage = AppLocale.ARABIC
                }
            )

            LanguageOption(
                title = stringResource(R.string.language_screen_device_language),
                subtitle = stringResource(
                    R.string.language_screen_currently,
                    deviceLanguage
                ),
                selected = selectedLanguage == AppLocale.DEVICE,
                onClick = {
                    selectedLanguage = AppLocale.DEVICE
                }
            )

            Text(
                text = stringResource(R.string.language_screen_reload_note),
                color = appColors.textSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(appColors.background)
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(top = 8.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Button(
                onClick = {
                    onApplyClick(selectedLanguage)
                },
                enabled = isChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(Dimens.CardRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = appColors.primary,
                    contentColor = appColors.background,
                    disabledContainerColor = appColors.inputBackground,
                    disabledContentColor = appColors.textSecondary
                )
            ) {
                Text(
                    text = stringResource(R.string.language_screen_apply),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    if (isChanged) {
                        R.string.language_screen_apply_hint
                    } else {
                        R.string.language_screen_select_hint
                    }
                ),
                color = appColors.textSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun LanguageOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val appColors = LocalAppColors.current

    val backgroundColor = if (selected) {
        appColors.protectedCard
    } else {
        appColors.surface
    }

    val borderColor = if (selected) {
        appColors.primary
    } else {
        appColors.inputBackground
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(backgroundColor)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(Dimens.CardRadius)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.CardPaddingHorizontal),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(24.dp)
                .border(
                    width = if (selected) 2.dp else 1.5.dp,
                    color = if (selected) {
                        appColors.primary
                    } else {
                        appColors.textSecondary
                    },
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            color = appColors.primary,
                            shape = CircleShape
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(Dimens.CardInnerGap))

        Column {
            Text(
                text = title,
                color = appColors.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subtitle,
                color = appColors.textSecondary,
                fontSize = 14.sp
            )
        }
    }
}

@Preview(
    name = "Language - Dark Mode",
    showBackground = true
)
@Composable
private fun LanguagePreview() {
    VishingShieldTheme(darkTheme = true) {
        LanguageScreen()
    }
}
