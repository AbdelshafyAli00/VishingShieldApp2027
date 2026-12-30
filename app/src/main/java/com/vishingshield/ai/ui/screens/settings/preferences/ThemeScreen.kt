
package com.vishingshield.ai.ui.screens.settings.preferences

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

private val ThemeBackground = Color(0xFF141F3B)
private val ThemeCard = Color(0xFF24365F)
private val ThemeTurquoise = Color(0xFF4EE1C2)
private val ThemeWhite = Color(0xFFFFFFFF)
private val ThemeMuted = Color(0xFFA9B9D0)
private val ThemeBorder = Color(0xFF405477)

@Composable
fun ThemeScreen(
    onBackClick: () -> Unit = {},
    onApplyClick: (String) -> Unit = {}
) {
    var selectedTheme by remember {
        mutableStateOf("Dark Mode")
    }

    val isChanged = selectedTheme != "Dark Mode"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeBackground)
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
                    color = ThemeWhite,
                    fontSize = 30.sp,
                    modifier = Modifier.clickable {
                        onBackClick()
                    }
                )

                Spacer(modifier = Modifier.width(18.dp))

                Column {
                    Text(
                        text = "Theme",
                        color = ThemeWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Choose how the app looks",
                        color = ThemeMuted,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Dark Mode
            ThemeOption(
                title = "Dark Mode",
                description = "Easier on the eyes at night",
                selected = selectedTheme == "Dark Mode",
                themeType = "dark",
                onClick = {
                    selectedTheme = "Dark Mode"
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Light Mode
            ThemeOption(
                title = "Light Mode",
                description = "Bright and clear in daylight",
                selected = selectedTheme == "Light Mode",
                themeType = "light",
                onClick = {
                    selectedTheme = "Light Mode"
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // System Mode
            ThemeOption(
                title = "System Mode",
                description = "Matches your device settings",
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
                    containerColor = ThemeTurquoise,
                    contentColor = ThemeBackground,
                    disabledContainerColor = Color(0xFF344B78),
                    disabledContentColor = ThemeMuted
                )
            ) {
                Text(
                    text = "Apply",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isChanged) {
                    "Tap Apply to change the theme"
                } else {
                    "Select a different theme to enable"
                },
                color = ThemeMuted,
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
    val borderColor = if (selected) {
        ThemeTurquoise
    } else {
        ThemeBorder
    }

    val backgroundColor = if (selected) {
        Color(0xFF1D4051)
    } else {
        ThemeCard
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
                        ThemeTurquoise
                    } else {
                        ThemeMuted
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
                            ThemeTurquoise,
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
                color = ThemeWhite,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                color = ThemeMuted,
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
    val phoneBackground = when (themeType) {
        "light" -> Color(0xFFF5F7FC)
        "system" -> Color(0xFFF5F7FC)
        else -> Color(0xFF101A32)
    }

    val lineColor = when (themeType) {
        "light" -> Color(0xFFDCE2EE)
        "system" -> Color(0xFFDCE2EE)
        else -> Color(0xFF293A60)
    }

    val buttonColor = Color(0xFF28B99D)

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
                color = ThemeBorder,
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
                        if (themeType == "system") {
                            Color(0xFF18253F)
                        } else if (themeType == "light") {
                            Color(0xFF18253F)
                        } else {
                            ThemeWhite
                        },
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
                            Color(0xFF18253F),
                            RoundedCornerShape(4.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(ThemeWhite)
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
