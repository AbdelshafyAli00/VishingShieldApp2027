package com.vishingshield.ai.ui.screens.welcome

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.HeadlineColor
import com.vishingshield.ai.ui.theme.NavyBackground
import com.vishingshield.ai.ui.theme.Turquoise
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import com.vishingshield.ai.ui.theme.White
import kotlin.math.abs
import kotlin.math.roundToInt

private data class Onboarding2ImageBounds(
    val visibleWidthFraction: Float,
    val visibleHeightFraction: Float,
    val centerXFraction: Float,
    val centerYFraction: Float,
    val aspectRatio: Float
)

@Composable
fun Onboarding2Screen(
    modifier: Modifier = Modifier,
    onNextClick: () -> Unit = {}
) {
    val density = LocalDensity.current

    VishingShieldTheme {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(NavyBackground)
        ) {
            val screenWidth = maxWidth
            val screenHeight = maxHeight

            // Same illustration dimensions as Onboarding Screen 1
            val maxIllustrationWidth = minOf(screenWidth * 0.84f, 304.dp)
            val maxIllustrationHeight =
                (screenHeight * 0.34f).coerceIn(220.dp, 290.dp)

            // Same spacing as Onboarding Screen 1
            val illustrationToHeadingGap =
                (screenHeight * 0.028f).coerceIn(16.dp, 24.dp)

            val descriptionToIndicatorsGap =
                (screenHeight * 0.052f).coerceIn(28.dp, 46.dp)

            val indicatorsToButtonGap =
                (screenHeight * 0.050f).coerceIn(26.dp, 44.dp)

            // Exact button positioning calculation from LoginScreen
            val illustrationHeight = maxIllustrationHeight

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

            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(buttonTop),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.weight(1f))

                    Onboarding2HeroIllustration(
                        maxVisibleWidth = maxIllustrationWidth,
                        maxVisibleHeight = maxIllustrationHeight,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(illustrationToHeadingGap))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Heading
                        Text(
                            text = "Smart Detection\nPowered by AI",
                            style = MaterialTheme.typography.headlineMedium,
                            lineHeight = 23.sp,
                            color = White,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Description
                        Text(
                            text = "Detects patterns, analyzes content\nand warns you in real time -\nno internet required.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = HeadlineColor,
                            textAlign = TextAlign.Center
                        )

                        Spacer(
                            modifier = Modifier.height(descriptionToIndicatorsGap)
                        )

                        // Page indicators: second page selected
                        Onboarding2PageIndicators(
                            totalCount = 3,
                            selectedIndex = 1
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(indicatorsToButtonGap)
                    )
                }

                // Next button: same position and size as LoginScreen
                Onboarding2NextButton(
                    onClick = onNextClick,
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
private fun Onboarding2HeroIllustration(
    maxVisibleWidth: Dp,
    maxVisibleHeight: Dp,
    modifier: Modifier = Modifier
) {
    val imageBounds =
        rememberOnboarding2ImageBounds(R.drawable.onboarding2_logo)

    val visibleAspectRatio =
        (imageBounds.aspectRatio * imageBounds.visibleWidthFraction) /
                imageBounds.visibleHeightFraction

    val effectiveVisibleWidth =
        if (maxIllustrationWidthExceedsHeight(
                maxVisibleWidth,
                visibleAspectRatio,
                maxVisibleHeight
            )
        ) {
            maxVisibleHeight * visibleAspectRatio
        } else {
            maxVisibleWidth
        }

    val canvasWidth = effectiveVisibleWidth / imageBounds.visibleWidthFraction
    val canvasHeight = canvasWidth / imageBounds.aspectRatio

    val offsetX = canvasWidth * (0.5f - imageBounds.centerXFraction)
    val offsetY = canvasHeight * (0.5f - imageBounds.centerYFraction)

    Box(
        modifier = modifier.height(maxVisibleHeight),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.onboarding2_logo),
            contentDescription = "Smart Detection AI Shield Illustration",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .requiredSize(width = canvasWidth, height = canvasHeight)
                .offset(x = offsetX, y = offsetY)
        )
    }
}

private fun maxIllustrationWidthExceedsHeight(
    width: Dp,
    aspectRatio: Float,
    height: Dp
): Boolean {
    return width / aspectRatio > height
}

@Composable
private fun Onboarding2NextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nextTextWidthPx by remember { mutableIntStateOf(0) }

    val arrowSize = 16.dp
    val arrowGap = 7.dp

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
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Next",
                style = MaterialTheme.typography.labelLarge,
                color = NavyBackground,
                onTextLayout = { nextTextWidthPx = it.size.width },
                modifier = Modifier.align(Alignment.Center)
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = NavyBackground,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset {
                        val arrowOffsetX =
                            (nextTextWidthPx / 2f) +
                                    (arrowSize.toPx() / 2f) +
                                    arrowGap.toPx()

                        IntOffset(
                            x = arrowOffsetX.roundToInt(),
                            y = 0
                        )
                    }
                    .size(arrowSize)
            )
        }
    }
}

@Composable
private fun Onboarding2PageIndicators(
    totalCount: Int,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    dotSize: Dp = 4.5.dp
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(
            14.dp,
            Alignment.CenterHorizontally
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalCount) { index ->
            val dotColor = if (index == selectedIndex) {
                Turquoise
            } else {
                HeadlineColor.copy(alpha = 0.20f)
            }

            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Composable
private fun rememberOnboarding2ImageBounds(
    @DrawableRes resId: Int
): Onboarding2ImageBounds {
    val context = LocalContext.current
    val resources = LocalResources.current

    return remember(resId, resources, context) {
        val fallback = Onboarding2ImageBounds(
            visibleWidthFraction = 1f,
            visibleHeightFraction = 1f,
            centerXFraction = 0.5f,
            centerYFraction = 0.5f,
            aspectRatio = 1f
        )

        var bitmap = BitmapFactory.decodeResource(resources, resId)

        if (bitmap == null) {
            val drawable =
                ContextCompat.getDrawable(context, resId)
                    ?: return@remember fallback

            val intrinsicW = drawable.intrinsicWidth.takeIf { it > 0 } ?: 320
            val intrinsicH = drawable.intrinsicHeight.takeIf { it > 0 } ?: 320

            val scale = minOf(1f, 640f / maxOf(intrinsicW, intrinsicH))
            val sampleW = (intrinsicW * scale).roundToInt().coerceAtLeast(1)
            val sampleH = (intrinsicH * scale).roundToInt().coerceAtLeast(1)

            val rendered = createBitmap(
                sampleW,
                sampleH,
                Bitmap.Config.ARGB_8888
            )

            val canvas = AndroidCanvas(rendered)

            drawable.setBounds(0, 0, sampleW, sampleH)
            drawable.draw(canvas)

            bitmap = rendered
        }

        val width = bitmap.width
        val height = bitmap.height

        if (width <= 0 || height <= 0) {
            bitmap.recycle()
            return@remember fallback
        }

        val pixels = IntArray(width * height)

        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        bitmap.recycle()

        val cornerPixel = pixels[0]
        val cornerAlpha = (cornerPixel ushr 24) and 0xFF

        val hasTransparentBackground = cornerAlpha < 24

        val bgR = (cornerPixel ushr 16) and 0xFF
        val bgG = (cornerPixel ushr 8) and 0xFF
        val bgB = cornerPixel and 0xFF

        fun isVisiblePixel(pixel: Int): Boolean {
            val alpha = (pixel ushr 24) and 0xFF

            if (alpha <= 24) return false
            if (hasTransparentBackground) return true

            val r = (pixel ushr 16) and 0xFF
            val g = (pixel ushr 8) and 0xFF
            val b = pixel and 0xFF

            return abs(r - bgR) > 16 ||
                    abs(g - bgG) > 16 ||
                    abs(b - bgB) > 16
        }

        var visMinX = width
        var visMaxX = -1
        var visMinY = height
        var visMaxY = -1

        var coreMinX = width
        var coreMaxX = -1

        for (y in 0 until height) {
            val rowOffset = y * width

            for (x in 0 until width) {
                val pixel = pixels[rowOffset + x]

                if (!isVisiblePixel(pixel)) continue

                if (x < visMinX) visMinX = x
                if (x > visMaxX) visMaxX = x
                if (y < visMinY) visMinY = y
                if (y > visMaxY) visMaxY = y

                val alpha = (pixel ushr 24) and 0xFF
                val r = (pixel ushr 16) and 0xFF
                val g = (pixel ushr 8) and 0xFF
                val b = pixel and 0xFF

                val isBrightCore =
                    alpha > 200 && (r > 180 || b > 170 || g > 170)

                if (isBrightCore) {
                    if (x < coreMinX) coreMinX = x
                    if (x > coreMaxX) coreMaxX = x
                }
            }
        }

        if (visMaxX >= visMinX && visMaxY >= visMinY) {
            val centerX = if (coreMaxX >= coreMinX) {
                (coreMinX + coreMaxX) / 2f
            } else {
                (visMinX + visMaxX) / 2f
            }

            val visibleW =
                ((visMaxX - visMinX + 1).toFloat() / width.toFloat())
                    .coerceIn(0.15f, 1f)

            val visibleH =
                ((visMaxY - visMinY + 1).toFloat() / height.toFloat())
                    .coerceIn(0.15f, 1f)

            Onboarding2ImageBounds(
                visibleWidthFraction = visibleW,
                visibleHeightFraction = visibleH,
                centerXFraction = centerX / width.toFloat(),
                centerYFraction = ((visMinY + visMaxY) / 2f) / height.toFloat(),
                aspectRatio = width.toFloat() / height.toFloat()
            )
        } else {
            fallback.copy(
                aspectRatio = width.toFloat() / height.toFloat()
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
private fun Onboarding2ScreenPreview() {
    VishingShieldTheme {
        Onboarding2Screen()
    }
}