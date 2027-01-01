
package com.vishingshield.ai.ui.screens.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import com.vishingshield.ai.viewmodel.ForgetPasswordViewModel

@Composable
fun ForgetPasswordScreen(
    modifier: Modifier = Modifier,
    forgetPasswordViewModel: ForgetPasswordViewModel = viewModel(),
    onSendResetCodeClick: (email: String) -> Unit = {},
    onLoginClick: () -> Unit = {}
) {
    val uiState = forgetPasswordViewModel.uiState
    val colors = LocalAppColors.current

    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current

    val validateAndSubmit = {
        focusManager.clearFocus()

        if (forgetPasswordViewModel.validateEmail()) {
            onSendResetCodeClick(uiState.email.trim())
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val screenHeight = maxHeight

        // Same button and footer positioning calculations as LoginScreen.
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

        val footerTopGap =
            (bottomSpacerHeight * 0.18f).coerceIn(8.dp, 14.dp)

        // Match LoginScreen's vertical positions.
        val brandHeaderHeight =
            logoSize +
                    10.dp +
                    with(density) { 28.sp.toDp() } +
                    4.dp +
                    with(density) { 19.sp.toDp() }

        val loginTitleBlockHeight =
            with(density) { 28.sp.toDp() } +
                    8.dp +
                    with(density) { 19.sp.toDp() }

        val emailSectionHeight =
            with(density) { 19.sp.toDp() } +
                    6.dp +
                    48.dp

        val loginPasswordAndForgotHeight =
            fieldSpacing +
                    with(density) { 19.sp.toDp() } +
                    6.dp +
                    48.dp +
                    8.dp +
                    with(density) { 18.sp.toDp() } +
                    8.dp

        val loginFixedContentHeight =
            brandHeaderHeight +
                    loginTitleBlockHeight +
                    emailSectionHeight +
                    loginPasswordAndForgotHeight

        val loginWeightedSpace =
            (buttonTop - loginFixedContentHeight)
                .coerceAtLeast(0.dp)

        val topSpacerHeight =
            loginWeightedSpace * (1.25f / 3.20f)

        val brandToTitleGap =
            loginWeightedSpace * (0.55f / 3.20f)

        val loginDescToEmailGap =
            loginWeightedSpace * (0.45f / 3.20f)

        // Keep the email field aligned with LoginScreen.
        val extraDescriptionLineHeight =
            with(density) { 19.sp.toDp() }

        val descToEmailGap =
            (loginDescToEmailGap - extraDescriptionLineHeight)
                .coerceAtLeast(12.dp)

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

                ForgetPasswordBrandHeader(
                    logoSize = logoSize
                )

                Spacer(
                    modifier = Modifier.height(brandToTitleGap)
                )

                Text(
                    text = stringResource(
                        R.string.forget_password_title
                    ),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = stringResource(
                        R.string.forget_password_description
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(descToEmailGap)
                )

                ForgetPasswordInputLabel(
                    text = stringResource(
                        R.string.login_email_label
                    )
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                ForgetPasswordInputField(
                    value = uiState.email,
                    onValueChange = {
                        forgetPasswordViewModel.onEmailChange(it)
                    },
                    placeholder = stringResource(
                        R.string.forget_password_email_placeholder
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            validateAndSubmit()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )
            }

            // Send Reset Code button - original position preserved.
            ForgetPasswordPrimaryButton(
                onClick = validateAndSubmit,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = buttonTop)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(48.dp)
            )

            // Footer - original position preserved.
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(bottomSpacerHeight)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                ForgetPasswordFooter(
                    onLoginClick = onLoginClick,
                    modifier = Modifier.padding(
                        top = footerTopGap
                    )
                )
            }
        }
    }
}

@Composable
private fun ForgetPasswordBrandHeader(
    logoSize: Dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.vishing_shield_logo
            ),
            contentDescription = stringResource(
                R.string.cd_app_logo
            ),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(logoSize)
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(color = colors.textPrimary)
                ) {
                    append("Vishing ")
                }

                withStyle(
                    SpanStyle(color = colors.primary)
                ) {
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

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = stringResource(
                R.string.app_tagline
            ),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Normal
            ),
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ForgetPasswordInputLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = 18.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Bold
        ),
        color = colors.textPrimary,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun ForgetPasswordInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val colors = LocalAppColors.current

    val interactionSource = remember {
        MutableInteractionSource()
    }

    val isFocused by interactionSource.collectIsFocusedAsState()

    val shape = RoundedCornerShape(12.dp)

    val containerModifier = modifier
        .clip(shape)
        .background(colors.inputBackground)
        .border(
            width = 1.dp,
            color = if (isFocused) {
                colors.primary
            } else {
                Color.Transparent
            },
            shape = shape
        )
        .padding(
            start = 14.dp,
            end = if (trailingContent != null) 6.dp else 14.dp
        )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = colors.textPrimary,
            fontSize = 14.5.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Medium
        ),
        cursorBrush = SolidColor(colors.primary),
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
                if (leadingContent != null) {
                    leadingContent()

                    Spacer(
                        modifier = Modifier.width(10.dp)
                    )
                }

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
                            color = colors.textSecondary.copy(
                                alpha = 0.85f
                            )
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
private fun ForgetPasswordPrimaryButton(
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
                R.string.forget_password_send_code
            ),
            style = MaterialTheme.typography.labelLarge,
            color = colors.background,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ForgetPasswordFooter(
    onLoginClick: () -> Unit,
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
                R.string.forget_password_remember
            ),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium
            ),
            color = colors.textSecondary
        )

        Text(
            text = stringResource(
                R.string.login_button
            ),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Bold
            ),
            color = colors.primary,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(onClick = onLoginClick)
                .padding(
                    horizontal = 2.dp,
                    vertical = 2.dp
                )
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = false,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun ForgetPasswordScreenPreview() {
    VishingShieldTheme {
        ForgetPasswordScreen()
    }
}
