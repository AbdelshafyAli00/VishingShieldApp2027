package com.vishingshield.ai.ui.screens.welcome

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.HeadlineColor
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import kotlin.math.abs

private const val ReferenceWidth = 258f

@Composable
fun WelcomeScreen() {

    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val h = maxHeight
        val k = maxWidth.value / ReferenceWidth

        val illustrationHeight =
            (h * 0.34f).coerceIn(220.dp, 290.dp)

        val illustrationToHeadingGap =
            (h * 0.028f).coerceIn(16.dp, 24.dp)

        val descriptionToIndicatorsGap =
            (h * 0.052f).coerceIn(28.dp, 46.dp)

        val indicatorsToButtonGap =
            (h * 0.050f).coerceIn(26.dp, 44.dp)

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
            (h - fixedHeightBeforeButton).coerceAtLeast(0.dp)

        val bottomSpacerHeight =
            remainingHeight * (0.7f / 2.9f)

        val buttonTop =
            h - bottomSpacerHeight - 48.dp

        val logoSize =
            (h * 0.115f).coerceIn(72.dp, 108.dp)

        val fieldSpacing =
            (h * 0.022f).coerceIn(12.dp, 20.dp)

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

        val topSpacerHeight = loginWeightedSpace * (1.25f / 3.20f)

        // Logo + App name + Tagline
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = topSpacerHeight),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VishingLogo(size = logoSize)

            Spacer(Modifier.height(4.dp * k))

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = colors.onBackground)) {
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

            Text(
                text = "Detect, Block, Stay Safe",
                style = typography.bodyMedium.copy(
                    fontSize = 16.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = HeadlineColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.offset(y = 2.dp * k)
            )
        }

        // Existing waves image
        Image(
            painter = painterResource(R.drawable.welcome_waves),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = h * 0.70f)
                .fillMaxWidth()
                .alpha(0.20f),
            contentScale = ContentScale.FillWidth
        )

        // Footer
        Text(
            text = "AI - powered protection\nagainst scam calls.",
            style = typography.bodyMedium.copy(
                fontSize = 16.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Medium
            ),
            color = HeadlineColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = h * 0.895f)
        )
    }
}

@Composable
private fun VishingLogo(size: androidx.compose.ui.unit.Dp) {
    val context = LocalContext.current

    val logo = remember {
        loadTrimmedLogo(context)
    }

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (logo != null) {
            Image(
                bitmap = logo,
                contentDescription = "Vishing Shield logo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.High
            )
        } else {
            Image(
                painter = painterResource(R.drawable.vishing_shield_logo),
                contentDescription = "Vishing Shield logo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}

private fun loadTrimmedLogo(context: Context): ImageBitmap? = try {
    val options = BitmapFactory.Options().apply {
        inScaled = false
    }

    val src = BitmapFactory.decodeResource(
        context.resources,
        R.drawable.vishing_shield_logo,
        options
    )

    src?.let {
        trimLogoBitmap(it).asImageBitmap()
    }
} catch (e: Exception) {
    null
}

private fun trimLogoBitmap(src: Bitmap): Bitmap {
    val w = src.width
    val h = src.height
    val px = IntArray(w * h)

    src.getPixels(px, 0, w, 0, 0, w, h)

    val bg = px[0]
    val bgOpaque = (bg ushr 24) > 16

    fun isContent(p: Int): Boolean {
        if ((p ushr 24) <= 16) return false
        if (!bgOpaque) return true

        val dr = abs(((p shr 16) and 0xFF) - ((bg shr 16) and 0xFF))
        val dg = abs(((p shr 8) and 0xFF) - ((bg shr 8) and 0xFF))
        val db = abs((p and 0xFF) - (bg and 0xFF))

        return dr + dg + db > 40
    }

    var minX = w
    var minY = h
    var maxX = -1
    var maxY = -1

    for (y in 0 until h) {
        for (x in 0 until w) {
            if (isContent(px[y * w + x])) {
                if (x < minX) minX = x
                if (x > maxX) maxX = x
                if (y < minY) minY = y
                if (y > maxY) maxY = y
            }
        }
    }

    if (maxX < minX || maxY < minY) return src

    return Bitmap.createBitmap(
        src,
        minX,
        minY,
        maxX - minX + 1,
        maxY - minY + 1
    )
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun WelcomeScreenPreview() {
    VishingShieldTheme {
        WelcomeScreen()
    }
}