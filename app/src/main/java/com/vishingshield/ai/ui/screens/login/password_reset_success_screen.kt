
package com.vishingshield.ai.ui.screens.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.HeadlineColor
import com.vishingshield.ai.ui.theme.NavyBackground
import com.vishingshield.ai.ui.theme.Turquoise
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import com.vishingshield.ai.ui.theme.White
import androidx.compose.ui.graphics.graphicsLayer
@Composable
fun PasswordResetSuccessScreen(
    modifier: Modifier = Modifier,
    onBackToLoginClick: () -> Unit = {}
) {
    val density = LocalDensity.current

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

            // Same brand header position as LoginScreen
            val brandHeaderHeight =
                logoSize + 10.dp +
                        with(density) { 28.sp.toDp() } +
                        4.dp +
                        with(density) { 19.sp.toDp() }

            val loginTitleBlockHeight =
                with(density) { 28.sp.toDp() } +
                        8.dp +
                        with(density) { 19.sp.toDp() }

            val loginFirstFieldHeight =
                with(density) { 19.sp.toDp() } +
                        6.dp + 48.dp

            val loginSecondFieldHeight =
                fieldSpacing +
                        with(density) { 19.sp.toDp() } +
                        6.dp + 48.dp

            val loginForgotRowHeight =
                8.dp +
                        with(density) { 18.sp.toDp() } +
                        8.dp

            val loginFixedContentHeight =
                brandHeaderHeight +
                        loginTitleBlockHeight +
                        loginFirstFieldHeight +
                        loginSecondFieldHeight +
                        loginForgotRowHeight

            val loginWeightedSpace =
                (buttonTop - loginFixedContentHeight)
                    .coerceAtLeast(0.dp)

            val topSpacerHeight =
                loginWeightedSpace * (1.25f / 3.20f)

            // Slightly larger success logo
            val successLogoSize =
                (screenHeight * 0.165f).coerceIn(108.dp, 160.dp)

            val successLogoToTitleGap =
                (screenHeight * 0.028f).coerceIn(16.dp, 28.dp)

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

                    SuccessBrandHeader(
                        logoSize = logoSize
                    )

                    Spacer(
                        modifier = Modifier.weight(0.75f)
                    )

                    Image(
                        painter = painterResource(
                            id = R.drawable.successful_logo
                        ),
                        contentDescription = "Password Reset Successful",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(successLogoSize)
                            .graphicsLayer(
                                scaleX = 1.4f,
                                scaleY = 1.4f
                            )
                    )



                    Spacer(
                        modifier = Modifier.height(successLogoToTitleGap)
                    )

                    Text(
                        text = "Password Reset\nSuccessful!",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 28.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "Your password has been reset\nsuccessfully.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 16.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = HeadlineColor,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.weight(1.05f)
                    )
                }

                SuccessPrimaryButton(
                    onClick = onBackToLoginClick,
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
private fun SuccessBrandHeader(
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

        Spacer(
            modifier = Modifier.height(10.dp)
        )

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

        Spacer(
            modifier = Modifier.height(4.dp)
        )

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
private fun SuccessPrimaryButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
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
            text = "Back To Login",
            style = MaterialTheme.typography.labelLarge,
            color = NavyBackground,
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
private fun PasswordResetSuccessScreenPreview() {
    VishingShieldTheme {
        PasswordResetSuccessScreen()
    }
}
