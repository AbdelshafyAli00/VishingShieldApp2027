
package com.vishingshield.ai.ui.screens.signup

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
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
import com.vishingshield.ai.viewmodel.PhoneSetup1ViewModel

private const val SIM_OPTION = "SIM"
private const val ESIM_OPTION = "eSIM"

@Composable
fun PhoneSetup1Screen(
    modifier: Modifier = Modifier,
    phoneSetupViewModel: PhoneSetup1ViewModel = viewModel(),
    onContinueClick: (phoneNumber: String, selectedType: String) -> Unit = { _, _ -> },
    onLoginClick: () -> Unit = {}
) {
    val uiState = phoneSetupViewModel.uiState
    val colors = LocalAppColors.current

    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current

    fun validateAndContinue() {
        focusManager.clearFocus()

        if (phoneSetupViewModel.validatePhoneSetup()) {
            onContinueClick(
                uiState.phoneNumber,
                uiState.selectedType
            )
        }
    }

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

        val buttonTop =
            screenHeight - bottomSpacerHeight - 48.dp

        val logoSize =
            (screenHeight * 0.115f).coerceIn(72.dp, 108.dp)

        val fieldSpacing =
            (screenHeight * 0.022f).coerceIn(12.dp, 20.dp)

        val footerTopGap =
            (bottomSpacerHeight * 0.18f).coerceIn(8.dp, 14.dp)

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

        val brandToHeadingGap =
            loginWeightedSpace * (0.55f / 3.20f)

        val subtitleToFieldGap =
            loginWeightedSpace * (0.45f / 3.20f)

        Box(modifier = Modifier.fillMaxSize()) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonTop)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(topSpacerHeight))

                PhoneSetupBrandHeader(logoSize = logoSize)

                Spacer(modifier = Modifier.height(brandToHeadingGap))

                Text(
                    text = stringResource(R.string.phone_setup_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.phone_setup_description),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(subtitleToFieldGap))

                PhoneSetupInputLabel(
                    text = stringResource(R.string.phone_setup_phone_label)
                )

                Spacer(modifier = Modifier.height(6.dp))

                PhoneNumberInputField(
                    value = uiState.phoneNumber,
                    onValueChange = phoneSetupViewModel::onPhoneNumberChange,
                    onDone = {
                        focusManager.clearFocus()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )

                if (uiState.phoneNumberError != null) {
                    Text(
                        text = stringResource(uiState.phoneNumberError),
                        color = Color(0xFFFF6B6B),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(fieldSpacing))

                PhoneSetupInputLabel(
                    text = stringResource(R.string.phone_setup_sim_type)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SimTypeOptionCard(
                        label = SIM_OPTION,
                        selected = uiState.selectedType == SIM_OPTION,
                        onClick = {
                            phoneSetupViewModel.onSimTypeChange(SIM_OPTION)
                        },
                        icon = {
                            SimCardIcon(modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )

                    SimTypeOptionCard(
                        label = ESIM_OPTION,
                        selected = uiState.selectedType == ESIM_OPTION,
                        onClick = {
                            phoneSetupViewModel.onSimTypeChange(ESIM_OPTION)
                        },
                        icon = {
                            ESimDocumentIcon(modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )
                }

                if (uiState.selectedTypeError != null) {
                    Text(
                        text = stringResource(uiState.selectedTypeError),
                        color = Color(0xFFFF6B6B),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
            }

            PhoneSetupPrimaryButton(
                onClick = {
                    validateAndContinue()
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = buttonTop)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(48.dp)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(bottomSpacerHeight)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                PhoneSetup1LoginFooter(
                    onLoginClick = onLoginClick,
                    modifier = Modifier.padding(top = footerTopGap)
                )
            }
        }
    }
}

@Composable
private fun PhoneSetupBrandHeader(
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
                R.string.phone_setup_logo_content_description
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
            text = stringResource(R.string.phone_setup_brand_tagline),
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
private fun PhoneSetupInputLabel(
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
private fun PhoneNumberInputField(
    value: String,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    val interactionSource = remember {
        MutableInteractionSource()
    }

    val isFocused by interactionSource.collectIsFocusedAsState()

    val shape = RoundedCornerShape(12.dp)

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
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                onDone()
            }
        ),
        modifier = modifier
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
            .padding(horizontal = 14.dp),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EgyptFlagIcon(
                    modifier = Modifier
                        .width(24.dp)
                        .height(16.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "+20",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = colors.textPrimary
                )

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(
                            colors.textSecondary.copy(alpha = 0.45f)
                        )
                )

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(
                                R.string.phone_setup_phone_placeholder
                            ),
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
            }
        }
    )
}

@Composable
private fun SimTypeOptionCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(colors.inputBackground)
            .then(
                if (selected) {
                    Modifier.border(
                        width = 1.8.dp,
                        color = colors.primary,
                        shape = shape
                    )
                } else {
                    Modifier
                }
            )
            .semantics {
                role = Role.RadioButton
                this.selected = selected
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Bold
            ),
            color = colors.textPrimary
        )
    }
}

@Composable
private fun PhoneSetupPrimaryButton(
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
            text = stringResource(R.string.phone_setup_continue),
            style = MaterialTheme.typography.labelLarge,
            color = colors.background,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PhoneSetup1LoginFooter(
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
            text = stringResource(R.string.phone_setup_login_prompt),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium
            ),
            color = colors.textSecondary
        )

        Text(
            text = stringResource(R.string.phone_setup_login),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Bold
            ),
            color = colors.primary,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(onClick = onLoginClick)
                .padding(horizontal = 2.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun EgyptFlagIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.clip(RoundedCornerShape(2.dp))) {
        val w = size.width
        val h = size.height
        val stripeH = h / 3f

        drawRect(
            color = Color(0xFFCE1126),
            topLeft = Offset.Zero,
            size = Size(w, stripeH)
        )

        drawRect(
            color = Color.White,
            topLeft = Offset(0f, stripeH),
            size = Size(w, stripeH)
        )

        drawRect(
            color = Color.Black,
            topLeft = Offset(0f, stripeH * 2f),
            size = Size(w, stripeH)
        )

        drawRoundRect(
            color = Color(0xFFC09300),
            topLeft = Offset(w * 0.44f, stripeH + stripeH * 0.18f),
            size = Size(w * 0.12f, stripeH * 0.64f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
    }
}

@Composable
private fun SimCardIcon(modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val cardPath = Path().apply {
            moveTo(w * 0.18f, h * 0.08f)
            lineTo(w * 0.64f, h * 0.08f)
            lineTo(w * 0.86f, h * 0.28f)
            lineTo(w * 0.86f, h * 0.92f)
            lineTo(w * 0.18f, h * 0.92f)
            close()
        }

        drawPath(
            path = cardPath,
            color = colors.textPrimary
        )

        val chipLeft = w * 0.30f
        val chipTop = h * 0.44f
        val chipW = w * 0.44f
        val chipH = h * 0.36f
        val lineStroke = w * 0.07f

        drawRoundRect(
            color = colors.inputBackground,
            topLeft = Offset(chipLeft, chipTop),
            size = Size(chipW, chipH),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
            style = Stroke(width = lineStroke)
        )

        drawLine(
            color = colors.inputBackground,
            start = Offset(chipLeft + chipW * 0.5f, chipTop),
            end = Offset(chipLeft + chipW * 0.5f, chipTop + chipH),
            strokeWidth = lineStroke
        )

        drawLine(
            color = colors.inputBackground,
            start = Offset(chipLeft, chipTop + chipH * 0.5f),
            end = Offset(chipLeft + chipW, chipTop + chipH * 0.5f),
            strokeWidth = lineStroke
        )
    }
}

@Composable
private fun ESimDocumentIcon(modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.095f

        val docPath = Path().apply {
            moveTo(w * 0.18f, h * 0.08f)
            lineTo(w * 0.62f, h * 0.08f)
            lineTo(w * 0.86f, h * 0.30f)
            lineTo(w * 0.86f, h * 0.92f)
            lineTo(w * 0.18f, h * 0.92f)
            close()
        }

        drawPath(
            path = docPath,
            color = colors.textPrimary,
            style = Stroke(
                width = stroke,
                join = StrokeJoin.Round
            )
        )

        drawLine(
            color = colors.textPrimary,
            start = Offset(w * 0.62f, h * 0.08f),
            end = Offset(w * 0.62f, h * 0.30f),
            strokeWidth = stroke * 0.85f,
            cap = StrokeCap.Round
        )

        drawLine(
            color = colors.textPrimary,
            start = Offset(w * 0.62f, h * 0.30f),
            end = Offset(w * 0.86f, h * 0.30f),
            strokeWidth = stroke * 0.85f,
            cap = StrokeCap.Round
        )

        drawRoundRect(
            color = colors.textPrimary,
            topLeft = Offset(w * 0.33f, h * 0.44f),
            size = Size(w * 0.36f, h * 0.32f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = stroke * 0.85f)
        )

        drawLine(
            color = colors.textPrimary,
            start = Offset(w * 0.33f, h * 0.60f),
            end = Offset(w * 0.69f, h * 0.60f),
            strokeWidth = stroke * 0.85f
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
private fun PhoneSetup1ScreenPreview() {
    VishingShieldTheme {
        PhoneSetup1Screen()
    }
}
