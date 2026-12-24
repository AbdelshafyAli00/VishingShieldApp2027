
package com.vishingshield.ai.ui.screens.login

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.HeadlineColor
import com.vishingshield.ai.ui.theme.InputFieldBackground
import com.vishingshield.ai.ui.theme.NavyBackground
import com.vishingshield.ai.ui.theme.Turquoise
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import com.vishingshield.ai.ui.theme.White

@Composable
fun ResetPasswordScreen(
    modifier: Modifier = Modifier,
    onResetPasswordClick: (
        newPassword: String,
        confirmNewPassword: String
    ) -> Unit = { _, _ -> }
) {
    var newPassword by rememberSaveable {
        mutableStateOf("")
    }

    var confirmNewPassword by rememberSaveable {
        mutableStateOf("")
    }

    var newPasswordVisible by rememberSaveable {
        mutableStateOf(false)
    }

    var confirmNewPasswordVisible by rememberSaveable {
        mutableStateOf(false)
    }

    var errorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current

    val validateAndSubmit = {
        focusManager.clearFocus()

        when {
            newPassword.isBlank() || confirmNewPassword.isBlank() -> {
                errorMessage = "Please fill in both password fields."
            }

            newPassword != confirmNewPassword -> {
                errorMessage = "Passwords do not match."
            }

            else -> {
                errorMessage = null
                onResetPasswordClick(
                    newPassword,
                    confirmNewPassword
                )
            }
        }
    }

    VishingShieldTheme {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(NavyBackground)
        ) {
            val screenHeight = maxHeight

            // Same button positioning calculations as LoginScreen / Onboarding 3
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
                (screenHeight - fixedHeightBeforeButton)
                    .coerceAtLeast(0.dp)

            val bottomSpacerHeight =
                remainingHeight * (0.7f / 2.9f)

            val buttonTop =
                screenHeight - bottomSpacerHeight - 48.dp

            val logoSize =
                (screenHeight * 0.115f).coerceIn(72.dp, 108.dp)

            val fieldSpacing =
                (screenHeight * 0.022f).coerceIn(12.dp, 20.dp)

            // Match LoginScreen's exact vertical positions
            val brandHeaderHeight =
                logoSize +
                        10.dp +
                        with(density) { 28.sp.toDp() } +
                        4.dp +
                        with(density) { 19.sp.toDp() }

            val titleBlockHeight =
                with(density) { 28.sp.toDp() } +
                        8.dp +
                        with(density) { 19.sp.toDp() }

            val firstFieldHeight =
                with(density) { 19.sp.toDp() } +
                        6.dp +
                        48.dp

            val secondFieldHeight =
                fieldSpacing +
                        with(density) { 19.sp.toDp() } +
                        6.dp +
                        48.dp

            // Matches LoginScreen's Forget Password row height
            val loginForgotRowHeight =
                8.dp +
                        with(density) { 18.sp.toDp() } +
                        8.dp

            val loginFixedContentHeight =
                brandHeaderHeight +
                        titleBlockHeight +
                        firstFieldHeight +
                        secondFieldHeight +
                        loginForgotRowHeight

            val loginWeightedSpace =
                (buttonTop - loginFixedContentHeight)
                    .coerceAtLeast(0.dp)

            val topSpacerHeight =
                loginWeightedSpace * (1.25f / 3.20f)

            val brandToTitleGap =
                loginWeightedSpace * (0.55f / 3.20f)

            val descToFieldGap =
                loginWeightedSpace * (0.45f / 3.20f)

            Box(modifier = Modifier.fillMaxSize()) {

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

                    ResetPasswordBrandHeader(
                        logoSize = logoSize
                    )

                    Spacer(
                        modifier = Modifier.height(brandToTitleGap)
                    )

                    Text(
                        text = "Reset Password",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 24.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Create a new password for your account.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 16.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = HeadlineColor,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(descToFieldGap)
                    )

                    ResetPasswordInputLabel(
                        text = "New Password"
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    ResetPasswordInputField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            if (errorMessage != null) {
                                errorMessage = null
                            }
                        },
                        placeholder = "New Password",
                        visualTransformation = if (newPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                focusManager.moveFocus(
                                    FocusDirection.Down
                                )
                            }
                        ),
                        trailingContent = {
                            IconButton(
                                onClick = {
                                    newPasswordVisible =
                                        !newPasswordVisible
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                ResetPasswordVisibilityIcon(
                                    visible = newPasswordVisible,
                                    tint = HeadlineColor,
                                    contentDescription =
                                        if (newPasswordVisible) {
                                            "Hide new password"
                                        } else {
                                            "Show new password"
                                        },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(fieldSpacing)
                    )

                    ResetPasswordInputLabel(
                        text = "Confirm New Password"
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    ResetPasswordInputField(
                        value = confirmNewPassword,
                        onValueChange = {
                            confirmNewPassword = it
                            if (errorMessage != null) {
                                errorMessage = null
                            }
                        },
                        placeholder = "Confirm New Password",
                        visualTransformation =
                            if (confirmNewPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                validateAndSubmit()
                            }
                        ),
                        trailingContent = {
                            IconButton(
                                onClick = {
                                    confirmNewPasswordVisible =
                                        !confirmNewPasswordVisible
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                ResetPasswordVisibilityIcon(
                                    visible = confirmNewPasswordVisible,
                                    tint = HeadlineColor,
                                    contentDescription =
                                        if (confirmNewPasswordVisible) {
                                            "Hide confirm new password"
                                        } else {
                                            "Show confirm new password"
                                        },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    )

                    if (errorMessage != null) {
                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Reset Password button in the exact same position as LoginScreen
                ResetPasswordPrimaryButton(
                    onClick = validateAndSubmit,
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
private fun ResetPasswordBrandHeader(
    logoSize: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.vishing_shield_logo
            ),
            contentDescription = "Vishing Shield Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(logoSize)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = White)) {
                    append("Vishing ")
                }

                withStyle(SpanStyle(color = Turquoise)) {
                    append("Shield")
                }
            },
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 24.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Detect, Block, Stay Safe.",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Normal
            ),
            color = HeadlineColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ResetPasswordInputLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = 18.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Bold
        ),
        color = White,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun ResetPasswordInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember {
        MutableInteractionSource()
    }

    val shape = RoundedCornerShape(12.dp)

    val containerModifier = modifier
        .clip(shape)
        .background(InputFieldBackground)
        .padding(
            start = 14.dp,
            end = if (trailingContent != null) 6.dp else 14.dp
        )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = White,
            fontSize = 14.5.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Medium
        ),
        cursorBrush = SolidColor(Turquoise),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interactionSource,
        modifier = containerModifier,
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = HeadlineColor.copy(alpha = 0.85f)
                        )
                    }

                    innerTextField()
                }

                if (trailingContent != null) {
                    Spacer(
                        modifier = Modifier.width(6.dp)
                    )

                    trailingContent()
                }
            }
        }
    )
}

@Composable
private fun ResetPasswordPrimaryButton(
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
            text = "Reset Password",
            style = MaterialTheme.typography.labelLarge,
            color = NavyBackground,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ResetPasswordVisibilityIcon(
    visible: Boolean,
    tint: Color,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.semantics {
            this.contentDescription = contentDescription
        }
    ) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.09f

        val eyePath = Path().apply {
            moveTo(w * 0.08f, h * 0.50f)

            cubicTo(
                w * 0.28f, h * 0.20f,
                w * 0.72f, h * 0.20f,
                w * 0.92f, h * 0.50f
            )

            cubicTo(
                w * 0.72f, h * 0.80f,
                w * 0.28f, h * 0.80f,
                w * 0.08f, h * 0.50f
            )

            close()
        }

        drawPath(
            path = eyePath,
            color = tint,
            style = Stroke(
                width = strokeWidth,
                join = StrokeJoin.Round
            )
        )

        drawCircle(
            color = tint,
            radius = w * 0.14f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = Stroke(width = strokeWidth)
        )

        if (!visible) {
            drawLine(
                color = tint,
                start = Offset(w * 0.18f, h * 0.82f),
                end = Offset(w * 0.82f, h * 0.18f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = false,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun ResetPasswordScreenPreview() {
    VishingShieldTheme {
        ResetPasswordScreen()
    }
}
