
package com.vishingshield.ai.ui.screens.signup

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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.HeadlineColor
import com.vishingshield.ai.ui.theme.InputFieldBackground
import com.vishingshield.ai.ui.theme.NavyBackground
import com.vishingshield.ai.ui.theme.Turquoise
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import com.vishingshield.ai.ui.theme.White
import com.vishingshield.ai.viewmodel.OtpViewModel

private const val OTP_LENGTH = 6

@Composable
fun PhoneVerificationScreen(
    phoneNumber: String,
    modifier: Modifier = Modifier,
    onVerifyClick: (code: String) -> Unit = {},
    onResendCodeClick: () -> Unit = {},
    otpViewModel: OtpViewModel = viewModel()
) {
    val uiState = otpViewModel.uiState

    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current

    val maskedPhoneNumber = remember(phoneNumber) {
        maskPhoneNumber(phoneNumber)
    }

    val verifyAndSubmit: () -> Unit = {
        focusManager.clearFocus()

        if (otpViewModel.validateOtp()) {
            onVerifyClick(
                uiState.otpSlots.filter { it.isDigit() }
            )
        }
    }

    VishingShieldTheme {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(NavyBackground)
        ) {
            val screenWidth = maxWidth
            val screenHeight = maxHeight

            // Exact same button vertical position calculation as LoginScreen / PhoneSetup1Screen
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

            // Reference top-edge calculation from LoginScreen / PhoneSetup1Screen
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

            val topSpacerHeight = loginWeightedSpace * (1.25f / 3.20f)

            val logoSize =
                (screenHeight * 0.12f).coerceIn(76.dp, 112.dp)

            val otpBoxSpacing = if (screenWidth < 360.dp) 6.dp else 10.dp

            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(buttonTop)
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(topSpacerHeight))

                    Image(
                        painter = painterResource(id = R.drawable.verification_logo),
                        contentDescription = "Phone Verification Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(logoSize)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Verify Your Phone",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 24.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "We've sent a verification code to your phone number",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 16.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = HeadlineColor,
                        textAlign = TextAlign.Center
                    )

                    if (maskedPhoneNumber.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = maskedPhoneNumber,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 16.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = HeadlineColor,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.weight(0.45f))

                    VerifyOtpRow(
                        otpSlots = uiState.otpSlots,
                        onOtpSlotsChange = {
                            otpViewModel.onOtpSlotsChange(it)
                        },
                        boxSpacing = otpBoxSpacing,
                        onDone = verifyAndSubmit,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    VerifyResendFooter(
                        onResendCodeClick = onResendCodeClick
                    )

                    Spacer(modifier = Modifier.weight(1.35f))
                }

                // Verify Code button - same original position and design
                VerifyCodePrimaryButton(
                    onClick = verifyAndSubmit,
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
                    val chars = otpSlots.padEnd(OTP_LENGTH, ' ').toCharArray()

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
                            // Support pasting up to 6 digits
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
    var isFocused by remember { mutableStateOf(false) }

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
            color = White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        ),
        cursorBrush = SolidColor(Turquoise),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = if (isLastBox) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone() }
        ),
        modifier = modifier
            .clip(shape)
            .background(InputFieldBackground)
            .border(
                width = borderWidth,
                color = Turquoise,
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
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Didn't receive the code? ",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium
            ),
            color = HeadlineColor
        )

        Text(
            text = "Resend Code",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Bold
            ),
            color = Turquoise,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(onClick = onResendCodeClick)
                .padding(horizontal = 2.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun VerifyCodePrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Turquoise,
            contentColor = NavyBackground
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = "Verify Code",
            style = MaterialTheme.typography.labelLarge,
            color = NavyBackground,
            textAlign = TextAlign.Center
        )
    }
}

private fun maskPhoneNumber(phoneNumber: String): String {
    val trimmed = phoneNumber.trim()

    if (trimmed.isEmpty()) return ""
    if (trimmed.contains('*')) return trimmed

    val visiblePrefixCount =
        if (trimmed.startsWith("+")) 5 else 3

    val visibleSuffixCount = 2

    if (trimmed.length <= visiblePrefixCount + visibleSuffixCount) {
        return trimmed
    }

    val prefix = trimmed.take(visiblePrefixCount)
    val suffix = trimmed.takeLast(visibleSuffixCount)

    val maskedCount =
        trimmed.length - visiblePrefixCount - visibleSuffixCount

    return "$prefix${"*".repeat(maskedCount)}$suffix"
}

@Preview(
    showBackground = true,
    showSystemUi = false,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun PhoneVerificationScreenPreview() {
    VishingShieldTheme {
        PhoneVerificationScreen(
            phoneNumber = "+201012345678"
        )
    }
}
