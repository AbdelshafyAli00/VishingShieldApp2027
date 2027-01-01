
package com.vishingshield.ai.ui.screens.settings.preferences

import androidx.compose.ui.platform.LocalContext
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.DarkColors
import com.vishingshield.ai.ui.theme.LightColors

@Composable
fun ThemeScreen(
    onBackClick: () -> Unit = {},
    onApplyClick: (String) -> Unit = {}
) {
    val colors = LocalAppColors.current

    val context = LocalContext.current
    val savedTheme = context
        .getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        .getString("app_theme", "Dark Mode") ?: "Dark Mode"

    var selectedTheme by remember {
        mutableStateOf(savedTheme)
    }

    val isChanged = selectedTheme != savedTheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 20.dp,
                    vertical = 28.dp
                )
        ) {

            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "←",
                    color = colors.textPrimary,
                    fontSize = 30.sp,
                    modifier = Modifier.clickable {
                        onBackClick()
                    }
                )

                Spacer(modifier = Modifier.width(18.dp))

                Column {
                    Text(
                        text = stringResource(R.string.theme_screen_title),
                        color = colors.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(R.string.theme_screen_description),
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Dark Mode
            ThemeOption(
                title = stringResource(R.string.theme_screen_dark_mode),
                description = stringResource(R.string.theme_screen_dark_description),
                selected = selectedTheme == "Dark Mode",
                themeType = "dark",
                onClick = {
                    selectedTheme = "Dark Mode"
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Light Mode
            ThemeOption(
                title = stringResource(R.string.theme_screen_light_mode),
                description = stringResource(R.string.theme_screen_light_description),
                selected = selectedTheme == "Light Mode",
                themeType = "light",
                onClick = {
                    selectedTheme = "Light Mode"
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // System Mode
            ThemeOption(
                title = stringResource(R.string.theme_screen_system_mode),
                description = stringResource(R.string.theme_screen_system_description),
                selected = selectedTheme == "System Mode",
                themeType = "system",
                onClick = {
                    selectedTheme = "System Mode"
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Apply Button
            Button(
                onClick = {
                    onApplyClick(selectedTheme)
                },
                enabled = isChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.background,
                    disabledContainerColor = colors.inputBackground,
                    disabledContentColor = colors.textSecondary
                )
            ) {
                Text(
                    text = stringResource(R.string.theme_screen_apply),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isChanged) {
                    stringResource(R.string.theme_screen_apply_hint)
                } else {
                    stringResource(R.string.theme_screen_select_hint)
                },
                color = colors.textSecondary,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 2.dp)
            )
        }
    }
}

@Composable
private fun ThemeOption(
    title: String,
    description: String,
    selected: Boolean,
    themeType: String,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current

    val borderColor = if (selected) {
        colors.primary
    } else {
        colors.textSecondary.copy(alpha = 0.45f)
    }

    val backgroundColor = if (selected) {
        colors.inputBackground
    } else {
        colors.surface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable {
                onClick()
            }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Radio Button
        Box(
            modifier = Modifier
                .size(24.dp)
                .border(
                    width = if (selected) 2.dp else 1.5.dp,
                    color = if (selected) {
                        colors.primary
                    } else {
                        colors.textSecondary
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
                            colors.primary,
                            CircleShape
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Text
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                color = colors.textSecondary,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Theme Preview Illustration
        ThemePreviewIllustration(
            themeType = themeType
        )
    }
}

@Composable
private fun ThemePreviewIllustration(
    themeType: String
) {
    val colors = LocalAppColors.current

    val previewColors = when (themeType) {
        "light" -> LightColors
        "system" -> LightColors
        else -> DarkColors
    }

    val phoneBackground = previewColors.background
    val lineColor = previewColors.inputBackground
    val buttonColor = previewColors.primary

    Box(
        modifier = Modifier
            .width(53.dp)
            .height(65.dp)
            .background(
                phoneBackground,
                RoundedCornerShape(11.dp)
            )
            .border(
                width = 1.dp,
                color = colors.textSecondary.copy(alpha = 0.45f),
                shape = RoundedCornerShape(11.dp)
            )
            .padding(5.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(4.dp)
                    .background(
                        previewColors.textPrimary,
                        RoundedCornerShape(4.dp)
                    )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        lineColor,
                        RoundedCornerShape(5.dp)
                    )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        lineColor,
                        RoundedCornerShape(5.dp)
                    )
            )

            if (themeType == "system") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .background(
                            DarkColors.background,
                            RoundedCornerShape(4.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(LightColors.background)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(buttonColor)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .background(
                            buttonColor,
                            RoundedCornerShape(4.dp)
                        )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ThemeScreenPreview() {
    ThemeScreen()
}
