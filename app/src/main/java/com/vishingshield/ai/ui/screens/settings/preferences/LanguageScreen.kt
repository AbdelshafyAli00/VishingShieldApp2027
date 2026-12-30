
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

private val LanguageBackground = Color(0xFF141F3B)
private val LanguageCard = Color(0xFF24365F)
private val LanguageTurquoise = Color(0xFF4EE1C2)
private val LanguageWhite = Color(0xFFFFFFFF)
private val LanguageMuted = Color(0xFFA9B9D0)
private val LanguageBorder = Color(0xFF405477)

@Composable
fun LanguageScreen(
    onBackClick: () -> Unit = {},
    onApplyClick: (String) -> Unit = {}
) {
    var selectedLanguage by remember {
        mutableStateOf("English")
    }

    val isChanged = selectedLanguage != "English"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LanguageBackground)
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
                    color = LanguageWhite,
                    fontSize = 30.sp,
                    modifier = Modifier.clickable {
                        onBackClick()
                    }
                )

                Spacer(modifier = Modifier.width(18.dp))

                Column {
                    Text(
                        text = "Language",
                        color = LanguageWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Choose the language for the app",
                        color = LanguageMuted,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // English Option
            LanguageOption(
                title = "English",
                subtitle = "English",
                selected = selectedLanguage == "English",
                onClick = {
                    selectedLanguage = "English"
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Arabic Option
            LanguageOption(
                title = "Arabic",
                subtitle = "العربية",
                selected = selectedLanguage == "Arabic",
                onClick = {
                    selectedLanguage = "Arabic"
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Device Language Option
            LanguageOption(
                title = "Device Language",
                subtitle = "Currently: English",
                selected = selectedLanguage == "Device Language",
                onClick = {
                    selectedLanguage = "Device Language"
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Information Text
            Text(
                text = "The app will reload when you change the language.\nArabic switches the layout to right-to-left.",
                color = LanguageMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Apply Button
            Button(
                onClick = {
                    onApplyClick(selectedLanguage)
                },
                enabled = isChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LanguageTurquoise,
                    contentColor = LanguageBackground,
                    disabledContainerColor = Color(0xFF344B78),
                    disabledContentColor = LanguageMuted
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
                    "Tap Apply to change the language"
                } else {
                    "Select a different language to enable"
                },
                color = LanguageMuted,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 2.dp)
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
    val borderColor = if (selected) {
        LanguageTurquoise
    } else {
        LanguageBorder
    }

    val backgroundColor = if (selected) {
        Color(0xFF1D4051)
    } else {
        LanguageCard
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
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
                        LanguageTurquoise
                    } else {
                        LanguageMuted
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
                            color = LanguageTurquoise,
                            shape = CircleShape
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = title,
                color = LanguageWhite,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subtitle,
                color = LanguageMuted,
                fontSize = 14.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LanguageScreenPreview() {
    LanguageScreen()
}