
package com.vishingshield.ai.ui.screens.signup

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
import com.vishingshield.ai.viewmodel.AccountInfoViewModel

@Composable
fun AccountInfoScreen(
    modifier: Modifier = Modifier,
    accountInfoViewModel: AccountInfoViewModel = viewModel(),
    onSignUpClick: (
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ) -> Unit = { _, _, _, _ -> }
) {
    val colors = LocalAppColors.current
    val uiState = accountInfoViewModel.uiState

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val screenHeight = maxHeight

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

        // Keep the button position fixed.
        val buttonTop =
            screenHeight - bottomSpacerHeight - 48.dp

        val logoSize =
            (screenHeight * 0.115f).coerceIn(72.dp, 108.dp)

        val loginColumnFixedHeight = with(density) {
            logoSize +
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
                    12.dp +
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

        val brandHeaderHeight = with(density) {
            logoSize + 10.dp + 28.sp.toDp() + 4.dp + 19.sp.toDp()
        }

        val availableFormHeight =
            (buttonTop - topSpacerHeight - brandHeaderHeight)
                .coerceAtLeast(0.dp)

        val errorSlotHeight = 18.dp

        // Four groups: Name, Email, Password, Confirm Password.
        val fourGroupsHeight = with(density) {
            (19.sp.toDp() + 6.dp + 48.dp) * 4
        } + errorSlotHeight * 4

        val remainingFormSpace =
            (availableFormHeight - fourGroupsHeight).coerceAtLeast(0.dp)

        val baseFormToButtonGap =
            (remainingFormSpace * 0.23f).coerceIn(24.dp, 28.dp)

        val baseHeaderToFormGap =
            ((remainingFormSpace - baseFormToButtonGap) * 0.30f)
                .coerceIn(14.dp, 28.dp)

        val inputGroupGap =
            ((remainingFormSpace - baseFormToButtonGap -
                    baseHeaderToFormGap) / 3f)
                .coerceAtLeast(12.dp)

        val headerToFormGap =
            (baseHeaderToFormGap - 10.dp).coerceAtLeast(10.dp)

        val formToButtonGap =
            (remainingFormSpace - headerToFormGap -
                    inputGroupGap * 3f)
                .coerceAtLeast(24.dp)

        val imeBottom = with(density) {
            WindowInsets.ime.getBottom(this).toDp()
        }

        val formViewportHeight =
            (screenHeight - maxOf(screenHeight - buttonTop, imeBottom))
                .coerceAtLeast(0.dp)

        Box(modifier = Modifier.fillMaxSize()) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(formViewportHeight)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(topSpacerHeight))

                AccountInfoBrandHeader(logoSize = logoSize)

                Spacer(modifier = Modifier.height(headerToFormGap))

                AccountInfoLabeledField(
                    label = stringResource(R.string.signup_name_label),
                    value = uiState.name,
                    onValueChange = accountInfoViewModel::onNameChange,
                    errorMessage = uiState.nameError,
                    placeholder = stringResource(R.string.signup_name_placeholder),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Down)
                        }
                    )
                )

                Spacer(modifier = Modifier.height(inputGroupGap))

                AccountInfoLabeledField(
                    label = stringResource(R.string.signup_email_label),
                    value = uiState.email,
                    onValueChange = accountInfoViewModel::onEmailChange,
                    errorMessage = uiState.emailError,
                    placeholder = stringResource(R.string.signup_email_placeholder),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Down)
                        }
                    )
                )

                Spacer(modifier = Modifier.height(inputGroupGap))

                AccountInfoLabeledField(
                    label = stringResource(R.string.signup_password_label),
                    value = uiState.password,
                    onValueChange = accountInfoViewModel::onPasswordChange,
                    errorMessage = uiState.passwordError,
                    placeholder = stringResource(R.string.signup_password_placeholder),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Down)
                        }
                    ),
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingContent = {
                        PasswordVisibilityToggle(
                            visible = passwordVisible,
                            onToggle = {
                                passwordVisible = !passwordVisible
                            },
                            fieldLabel = stringResource(
                                R.string.signup_password_label
                            )
                        )
                    }
                )

                Spacer(modifier = Modifier.height(inputGroupGap))

                AccountInfoLabeledField(
                    label = stringResource(R.string.signup_confirm_password_label),
                    value = uiState.confirmPassword,
                    onValueChange =
                        accountInfoViewModel::onConfirmPasswordChange,
                    errorMessage = uiState.confirmPasswordError,
                    placeholder = stringResource(
                        R.string.signup_confirm_password_placeholder
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                        }
                    ),
                    visualTransformation = if (confirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingContent = {
                        PasswordVisibilityToggle(
                            visible = confirmPasswordVisible,
                            onToggle = {
                                confirmPasswordVisible =
                                    !confirmPasswordVisible
                            },
                            fieldLabel = stringResource(
                                R.string.signup_confirm_password_label
                            )
                        )
                    }
                )

                Spacer(modifier = Modifier.height(formToButtonGap))
            }

            AccountInfoPrimaryButton(
                onClick = {
                    focusManager.clearFocus()

                    if (accountInfoViewModel.validateAccountInfo()) {
                        onSignUpClick(
                            uiState.name,
                            uiState.email,
                            uiState.password,
                            uiState.confirmPassword
                        )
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
private fun AccountInfoBrandHeader(
    logoSize: Dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.vishing_shield_logo),
            contentDescription = stringResource(
                R.string.signup_logo_content_description
            ),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(logoSize)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = colors.textPrimary)) {
                    append("Vishing ")
                }
                withStyle(SpanStyle(color = colors.primary)) {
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
            text = stringResource(R.string.signup_brand_tagline),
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
private fun AccountInfoInputLabel(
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
private fun AccountInfoLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    errorMessage: Int?,
    placeholder: String,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingContent: (@Composable () -> Unit)? = null
) {
    AccountInfoInputLabel(text = label)

    Spacer(modifier = Modifier.height(6.dp))

    AccountInfoInputField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        trailingContent = trailingContent,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    )

    // Keep a fixed error-message area to prevent layout movement.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(18.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        errorMessage?.let { errorRes ->
            Text(
                text = stringResource(errorRes),
                color = Color(0xFFFF6B6B),
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AccountInfoInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val colors = LocalAppColors.current
    val shape = RoundedCornerShape(12.dp)
    val endPadding = if (trailingContent != null) 4.dp else 14.dp

    val interactionSource = remember {
        MutableInteractionSource()
    }

    val isFocused by interactionSource.collectIsFocusedAsState()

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
        interactionSource = interactionSource,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        modifier = modifier
            .clip(shape)
            .background(colors.inputBackground)
            .border(
                width = 1.dp,
                color = if (isFocused) colors.primary else Color.Transparent,
                shape = shape
            )
            .padding(start = 14.dp, end = endPadding),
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
                            color = colors.textSecondary.copy(alpha = 0.85f)
                        )
                    }

                    innerTextField()
                }

                if (trailingContent != null) {
                    trailingContent()
                }
            }
        }
    )
}

@Composable
private fun PasswordVisibilityToggle(
    visible: Boolean,
    onToggle: () -> Unit,
    fieldLabel: String
) {
    val description = stringResource(
        if (visible) {
            R.string.signup_hide_password
        } else {
            R.string.signup_show_password
        },
        fieldLabel
    )

    IconButton(
        onClick = onToggle,
        modifier = Modifier
            .size(40.dp)
            .semantics {
                contentDescription = description
            }
    ) {
        PasswordVisibilityIcon(
            visible = visible,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun PasswordVisibilityIcon(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.085f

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
            color = colors.textSecondary,
            style = Stroke(
                width = stroke,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        drawCircle(
            color = colors.textSecondary,
            radius = w * 0.14f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = Stroke(width = stroke)
        )

        if (visible) {
            drawLine(
                color = colors.inputBackground,
                start = Offset(w * 0.18f, h * 0.82f),
                end = Offset(w * 0.82f, h * 0.18f),
                strokeWidth = stroke * 1.9f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = colors.textPrimary,
                start = Offset(w * 0.18f, h * 0.82f),
                end = Offset(w * 0.82f, h * 0.18f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun AccountInfoPrimaryButton(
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
            text = stringResource(R.string.signup_button),
            style = MaterialTheme.typography.labelLarge,
            color = colors.background,
            textAlign = TextAlign.Center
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
private fun AccountInfoScreenPreview() {
    VishingShieldTheme {
        AccountInfoScreen()
    }
}
