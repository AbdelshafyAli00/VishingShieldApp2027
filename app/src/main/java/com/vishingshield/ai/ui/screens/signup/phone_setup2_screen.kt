
package com.vishingshield.ai.ui.screens.signup

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.vishingshield.ai.ui.theme.HeadlineColor
import com.vishingshield.ai.ui.theme.InputFieldBackground
import com.vishingshield.ai.ui.theme.NavyBackground
import com.vishingshield.ai.ui.theme.Turquoise
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import com.vishingshield.ai.ui.theme.White
import com.vishingshield.ai.viewmodel.PhoneSetup2ViewModel
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
private const val PHONE_SETUP2_SIM_OPTION = "SIM"
private const val PHONE_SETUP2_ESIM_OPTION = "eSIM"

@Composable
fun PhoneSetup2Screen(
    modifier: Modifier = Modifier,
    onAddNumberClick: (phoneNumber: String, selectedType: String) -> Unit = { _, _ -> },
    onSkipClick: () -> Unit = {},
    phoneSetup2ViewModel: PhoneSetup2ViewModel = viewModel()
) {
    val uiState = phoneSetup2ViewModel.uiState

    var descriptionLineCount by remember {
        mutableIntStateOf(3)
    }

    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()

    VishingShieldTheme {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(NavyBackground)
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

            val brandHeaderHeight = with(density) {
                logoSize + 10.dp + 28.sp.toDp() + 4.dp + 19.sp.toDp()
            }

            val formTop = topSpacerHeight + brandHeaderHeight

            val setup2BrandToHeadingGap =
                (brandToHeadingGap - 20.dp).coerceAtLeast(20.dp)

            val extraDescriptionLines =
                (descriptionLineCount - 1).coerceAtLeast(0)

            val descriptionToFieldGap = with(density) {
                (
                        subtitleToFieldGap +
                                (brandToHeadingGap - setup2BrandToHeadingGap) -
                                19.sp.toDp() * extraDescriptionLines
                        ).coerceAtLeast(16.dp)
            }

            val buttonGap = 14.dp

            val addButtonTop =
                (buttonTop - buttonGap - 48.dp).coerceAtLeast(0.dp)

            val imeBottom = with(density) {
                WindowInsets.ime.getBottom(this).toDp()
            }

            val formViewportHeight =
                (minOf(addButtonTop, screenHeight - imeBottom) - formTop)
                    .coerceAtLeast(0.dp)

            Box(modifier = Modifier.fillMaxSize()) {

                PhoneSetup2BrandHeader(
                    logoSize = logoSize,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = topSpacerHeight)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = formTop)
                        .fillMaxWidth()
                        .height(formViewportHeight)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Spacer(
                        modifier = Modifier.height(setup2BrandToHeadingGap)
                    )

                    Text(
                        text = "Add Another Number",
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
                        text = "You can add a second number to protect all your calls. This is optional, you can skip it for now.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 16.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = HeadlineColor,
                        textAlign = TextAlign.Center,
                        onTextLayout = { result ->
                            descriptionLineCount = result.lineCount
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(descriptionToFieldGap)
                    )

                    PhoneSetup2InputLabel(
                        text = "Phone Number"
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    PhoneSetup2PhoneInputField(
                        value = uiState.phoneNumber,
                        onValueChange = { input ->
                            phoneSetup2ViewModel.onPhoneNumberChange(input)
                        },
                        onDone = {
                            focusManager.clearFocus()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    )

                    uiState.phoneNumberError?.let { error ->
                        Text(
                            text = error,
                            color = Color(0xFFFF6B6B),
                            fontSize = 12.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(fieldSpacing))

                    PhoneSetup2InputLabel(
                        text = "SIM Type"
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        PhoneSetup2SimOptionCard(
                            label = PHONE_SETUP2_SIM_OPTION,
                            selected = uiState.selectedType ==
                                    PHONE_SETUP2_SIM_OPTION,
                            onClick = {
                                phoneSetup2ViewModel.onSimTypeChange(
                                    PHONE_SETUP2_SIM_OPTION
                                )
                            },
                            icon = {
                                PhoneSetup2SimCardIcon(
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        )

                        PhoneSetup2SimOptionCard(
                            label = PHONE_SETUP2_ESIM_OPTION,
                            selected = uiState.selectedType ==
                                    PHONE_SETUP2_ESIM_OPTION,
                            onClick = {
                                phoneSetup2ViewModel.onSimTypeChange(
                                    PHONE_SETUP2_ESIM_OPTION
                                )
                            },
                            icon = {
                                PhoneSetup2ESimDocumentIcon(
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        )
                    }

                    uiState.selectedTypeError?.let { error ->
                        Text(
                            text = error,
                            color = Color(0xFFFF6B6B),
                            fontSize = 12.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(fieldSpacing))
                }

                PhoneSetup2PrimaryButton(
                    text = "Add Number",
                    onClick = {
                        focusManager.clearFocus()

                        if (phoneSetup2ViewModel.validatePhoneSetup()) {
                            onAddNumberClick(
                                uiState.phoneNumber,
                                uiState.selectedType
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = addButtonTop)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(48.dp)
                )

                PhoneSetup2PrimaryButton(
                    text = "Skip",
                    onClick = {
                        focusManager.clearFocus()
                        phoneSetup2ViewModel.skipPhoneSetup()
                        onSkipClick()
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
}

@Composable
private fun PhoneSetup2BrandHeader(
    logoSize: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.vishing_shield_logo),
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
private fun PhoneSetup2InputLabel(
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
private fun PhoneSetup2PhoneInputField(
    value: String,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            color = White,
            fontSize = 14.5.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Medium
        ),
        cursorBrush = SolidColor(Turquoise),
        interactionSource = interactionSource,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone() }
        ),
        modifier = modifier
            .clip(shape)
            .background(InputFieldBackground)
            .border(
                width = 1.dp,
                color = if (isFocused) Turquoise else Color.Transparent,
                shape = shape
            )
            .padding(horizontal = 14.dp),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PhoneSetup2EgyptFlagIcon(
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
                    color = White
                )

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(HeadlineColor.copy(alpha = 0.45f))
                )

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = "Enter your phone number",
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
            }
        }
    )
}

@Composable
private fun PhoneSetup2SimOptionCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(InputFieldBackground)
            .then(
                if (selected) {
                    Modifier.border(
                        width = 1.8.dp,
                        color = Turquoise,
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
            color = White
        )
    }
}

@Composable
private fun PhoneSetup2PrimaryButton(
    text: String,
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
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = NavyBackground,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PhoneSetup2EgyptFlagIcon(
    modifier: Modifier = Modifier
) {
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
            color = White,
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
private fun PhoneSetup2SimCardIcon(
    modifier: Modifier = Modifier
) {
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
            color = White
        )

        val chipLeft = w * 0.30f
        val chipTop = h * 0.44f
        val chipW = w * 0.44f
        val chipH = h * 0.36f
        val lineStroke = w * 0.07f

        drawRoundRect(
            color = InputFieldBackground,
            topLeft = Offset(chipLeft, chipTop),
            size = Size(chipW, chipH),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
            style = Stroke(width = lineStroke)
        )

        drawLine(
            color = InputFieldBackground,
            start = Offset(chipLeft + chipW * 0.5f, chipTop),
            end = Offset(chipLeft + chipW * 0.5f, chipTop + chipH),
            strokeWidth = lineStroke
        )

        drawLine(
            color = InputFieldBackground,
            start = Offset(chipLeft, chipTop + chipH * 0.5f),
            end = Offset(chipLeft + chipW, chipTop + chipH * 0.5f),
            strokeWidth = lineStroke
        )
    }
}

@Composable
private fun PhoneSetup2ESimDocumentIcon(
    modifier: Modifier = Modifier
) {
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
            color = White,
            style = Stroke(
                width = stroke,
                join = StrokeJoin.Round
            )
        )

        drawLine(
            color = White,
            start = Offset(w * 0.62f, h * 0.08f),
            end = Offset(w * 0.62f, h * 0.30f),
            strokeWidth = stroke * 0.85f,
            cap = StrokeCap.Round
        )

        drawLine(
            color = White,
            start = Offset(w * 0.62f, h * 0.30f),
            end = Offset(w * 0.86f, h * 0.30f),
            strokeWidth = stroke * 0.85f,
            cap = StrokeCap.Round
        )

        drawRoundRect(
            color = White,
            topLeft = Offset(w * 0.33f, h * 0.44f),
            size = Size(w * 0.36f, h * 0.32f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = stroke * 0.85f)
        )

        drawLine(
            color = White,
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
private fun PhoneSetup2ScreenPreview() {
    VishingShieldTheme {
        PhoneSetup2Screen()
    }
}
