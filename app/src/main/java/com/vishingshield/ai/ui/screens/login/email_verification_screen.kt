
package com.vishingshield.ai.ui.screens.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.VishingShieldTheme

private const val OTP_LENGTH = 6

@Composable
fun VerifyCodeScreen(
    email: String,
    modifier: Modifier = Modifier,
    onVerifyClick: (code: String) -> Unit = {},
    onResendCodeClick: () -> Unit = {}
) {
    // Store six fixed slots as a String for rememberSaveable persistence.
    // A space represents an empty slot.
    var otpSlots by rememberSaveable {
        mutableStateOf(" ".repeat(OTP_LENGTH))
    }

    val colors = LocalAppColors.current
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current

    val maskedEmail = remember(email) {
        maskEmailAddress(email)
    }

    val otpCode = remember(otpSlots) {
        otpSlots.filter { it.isDigit() }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val screenWidth = maxWidth
        val screenHeight = maxHeight

        // Keep the same button positioning calculation used by the login screens.
        val illustrationHeight =
            (screenHeight * 0.34f).coerceIn(220.dp, 290.dp)

        val illustrationToHeadingGap =
            (screenHeight * 0.028f).coerceIn(16.dp, 24.dp)

        val descriptionToIndicatorsGap =
            (screenHeight * 0.052f).coerceIn(28.dp, 46.dp)

        val indicatorsToButtonGap =
            (screenHeight * 0.050f).coerceIn(26.dp, 44.dp)

        val onboardingTextHeight = with(density) {
            23.sp.toDp() * 2 + 21.sp.toDp() * 3
        }

        val fixedHeightBeforeButton =
            illustrationHeight +
                    illustrationToHeadingGap +
                    onboardingTextHeight +
                    14.dp +
                    descriptionToIndicatorsGap +
                    4.5.dp +
                    indicatorsToButtonGap +
                    48.dp

        val remainingHeight =
            (screenHeight - fixedHeightBeforeButton).coerceAtLeast(0.dp)

        val bottomSpacerHeight =
            remainingHeight * (0.7f / 2.9f)

        val buttonTop =
            screenHeight - bottomSpacerHeight - 48.dp

        // Keep the logo alignment consistent with LoginScreen.
        val referenceLogoSize =
            (screenHeight * 0.115f).coerceIn(72.dp, 108.dp)

        val fieldSpacing =
            (screenHeight * 0.022f).coerceIn(12.dp, 20.dp)

        val loginColumnFixedHeight = with(density) {
            referenceLogoSize +
                    10.dp +
                    28.sp.toDp() +
                    4.dp +
                    19.sp.toDp() +
                    28.sp.toDp() +
                    8.dp +
                    19.sp.toDp() +
                    19.sp.toDp() +
                    6.dp +
                    48.dp +
                    fieldSpacing +
                    19.sp.toDp() +
                    6.dp +
                    48.dp +
                    8.dp +
                    18.sp.toDp() +
                    8.dp
        }

        val loginWeightedSpace =
            (buttonTop - loginColumnFixedHeight).coerceAtLeast(0.dp)

        val topSpacerHeight =
            loginWeightedSpace * (1.25f / 3.20f)

        val logoSize =
            (screenHeight * 0.12f).coerceIn(76.dp, 112.dp)

        val otpBoxSpacing =
            if (screenWidth < 360.dp) 6.dp else 10.dp

        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonTop)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(
                    modifier = Modifier.height(topSpacerHeight)
                )

                Image(
                    painter = painterResource(
                        id = R.drawable.verification_logo
                    ),
                    contentDescription = stringResource(
                        R.string.login_verify_email_logo_cd
                    ),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(logoSize)
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                Text(
                    text = stringResource(
                        R.string.login_verify_email_title
                    ),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text(
                    text = stringResource(
                        R.string.login_verify_email_description
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )

                if (maskedEmail.isNotEmpty()) {
                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = maskedEmail,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 16.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(
                    modifier = Modifier.weight(0.45f)
                )

                VerifyOtpRow(
                    otpSlots = otpSlots,
                    onOtpSlotsChange = { otpSlots = it },
                    boxSpacing = otpBoxSpacing,
                    onDone = {
                        focusManager.clearFocus()

                        if (otpCode.length == OTP_LENGTH) {
                            onVerifyClick(otpCode)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                VerifyResendFooter(
                    onResendCodeClick = onResendCodeClick
                )

                Spacer(
                    modifier = Modifier.weight(1.35f)
                )
            }

            VerifyCodePrimaryButton(
                onClick = {
                    focusManager.clearFocus()

                    if (otpCode.length == OTP_LENGTH) {
                        onVerifyClick(otpCode)
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = buttonTop)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(48.dp)
            )
        }
    }
}

@Composable
private fun VerifyOtpRow(
    otpSlots: String,
    onOtpSlotsChange: (String) -> Unit,
    boxSpacing: Dp,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequesters = remember {
        List(OTP_LENGTH) { FocusRequester() }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(boxSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until OTP_LENGTH) {
            val currentDigit = otpSlots.getOrNull(index)
                ?.takeIf { it.isDigit() }
                ?.toString()
                ?: ""

            OtpDigitBox(
                digit = currentDigit,
                isLastBox = index == OTP_LENGTH - 1,
                focusRequester = focusRequesters[index],
                onDigitEntered = { input ->
                    val digitsOnly = input.filter { it.isDigit() }
                    val chars = otpSlots
                        .padEnd(OTP_LENGTH, ' ')
                        .toCharArray()

                    when {
                        digitsOnly.isEmpty() -> {
                            chars[index] = ' '
                            onOtpSlotsChange(String(chars))
                        }

                        digitsOnly.length == 1 -> {
                            chars[index] = digitsOnly[0]
                            onOtpSlotsChange(String(chars))

                            if (index < OTP_LENGTH - 1) {
                                focusRequesters[index + 1].requestFocus()
                            }
                        }

                        digitsOnly.length == 2 && currentDigit.isNotEmpty() -> {
                            val newDigit =
                                if (digitsOnly[0].toString() == currentDigit) {
                                    digitsOnly[1]
                                } else {
                                    digitsOnly[0]
                                }

                            chars[index] = newDigit
                            onOtpSlotsChange(String(chars))

                            if (index < OTP_LENGTH - 1) {
                                focusRequesters[index + 1].requestFocus()
                            }
                        }

                        else -> {
                            // Support pasting up to six digits.
                            var writeIndex = index

                            for (ch in digitsOnly) {
                                if (writeIndex >= OTP_LENGTH) break

                                chars[writeIndex] = ch
                                writeIndex++
                            }

                            onOtpSlotsChange(String(chars))

                            val nextFocus =
                                writeIndex.coerceAtMost(OTP_LENGTH - 1)

                            focusRequesters[nextFocus].requestFocus()
                        }
                    }
                },
                onBackspaceOnEmpty = {
                    if (index > 0) {
                        val chars = otpSlots
                            .padEnd(OTP_LENGTH, ' ')
                            .toCharArray()

                        chars[index - 1] = ' '
                        onOtpSlotsChange(String(chars))

                        focusRequesters[index - 1].requestFocus()
                    }
                },
                onDone = onDone,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
            )
        }
    }
}

@Composable
private fun OtpDigitBox(
    digit: String,
    isLastBox: Boolean,
    focusRequester: FocusRequester,
    onDigitEntered: (String) -> Unit,
    onBackspaceOnEmpty: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    var isFocused by remember {
        mutableStateOf(false)
    }

    val shape = RoundedCornerShape(12.dp)
    val borderWidth = if (isFocused) 1.8.dp else 1.2.dp

    val fieldValue = TextFieldValue(
        text = digit,
        selection = TextRange(digit.length)
    )

    BasicTextField(
        value = fieldValue,
        onValueChange = { updated ->
            onDigitEntered(updated.text)
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.headlineMedium.copy(
            color = colors.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        ),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = if (isLastBox) {
                ImeAction.Done
            } else {
                ImeAction.Next
            }
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone() }
        ),
        modifier = modifier
            .clip(shape)
            .background(colors.inputBackground)
            .border(
                width = borderWidth,
                color = colors.primary,
                shape = shape
            )
            .focusRequester(focusRequester)
            .onFocusChanged {
                isFocused = it.isFocused
            }
            .onPreviewKeyEvent { keyEvent ->
                if (
                    keyEvent.type == KeyEventType.KeyDown &&
                    keyEvent.key == Key.Backspace &&
                    digit.isEmpty()
                ) {
                    onBackspaceOnEmpty()
                    true
                } else {
                    false
                }
            },
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                innerTextField()
            }
        }
    )
}

@Composable
private fun VerifyResendFooter(
    onResendCodeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(
                R.string.login_verify_resend_prompt
            ),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium
            ),
            color = colors.textSecondary
        )

        Text(
            text = stringResource(
                R.string.login_verify_resend
            ),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Bold
            ),
            color = colors.primary,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(onClick = onResendCodeClick)
                .padding(
                    horizontal = 2.dp,
                    vertical = 2.dp
                )
        )
    }
}

@Composable
private fun VerifyCodePrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.background
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = stringResource(
                R.string.login_verify_button
            ),
            style = MaterialTheme.typography.labelLarge,
            color = colors.background,
            textAlign = TextAlign.Center
        )
    }
}

private fun maskEmailAddress(email: String): String {
    val trimmed = email.trim()

    if (trimmed.isEmpty()) return ""

    val atIndex = trimmed.indexOf('@')

    if (atIndex <= 0) return trimmed

    val localPart = trimmed.substring(0, atIndex)
    val domainPart = trimmed.substring(atIndex)

    if (localPart.contains('*')) return trimmed

    return "${localPart.first()}${"*".repeat(8)}$domainPart"
}

@Preview(
    showBackground = true,
    showSystemUi = false,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun VerifyCodeScreenPreview() {
    VishingShieldTheme {
        VerifyCodeScreen(
            email = "omar@gmail.com"
        )
    }
}
