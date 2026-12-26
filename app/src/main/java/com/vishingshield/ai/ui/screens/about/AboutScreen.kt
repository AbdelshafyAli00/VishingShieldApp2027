package com.vishingshield.ai.ui.screens.about

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 صفحة About:
   - الشعار + الاسم + الشعار اللفظي + رقم الإصدار (بيتقرأ من التطبيق نفسه، مش مكتوب باليد).
   - وصف قصير.
   - صفوف Privacy policy / Terms of use / Contact us: كل صف بيظهر بس لو الرابط (أو الإيميل) اتحط
     في strings (strings_privacy.xml و strings_about.xml). رابط Privacy policy هو نفسه اللي في صفحة Privacy.
   - الموجة تحت بشفافية خفيفة + حقوق النشر.
 الصفحة stateless.
 ============================================================
 */
@Composable
fun AboutScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    // رقم الإصدار من الـ manifest (بيتغير لوحده لما نغير versionName في build.gradle)
    val versionName = remember {
        @Suppress("DEPRECATION")
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull().orEmpty()
    }

    val termsUrl = stringResource(R.string.terms_url)
    val supportEmail = stringResource(R.string.support_email)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
    ) {
        DetailHeader(title = stringResource(R.string.settings_about), onBack = onBack)

        // كل الصفحة بتتسحب مع بعض: المحتوى فوق والموجة في آخرها (مفيش حاجة بتغطي على حاجة).
        // الحد الأدنى لطول المحتوى = طول الشاشة، فلو الصفحة قصيرة الموجة بتفضل تحت خالص.
        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenHorizontal),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.about_logo),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(96.dp)
                    )

                    // "Vishing" أبيض و"Shield" تيل
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = AppColors.TextPrimary)) {
                                append(stringResource(R.string.about_name_vishing))
                            }
                            withStyle(SpanStyle(color = AppColors.Teal)) {
                                append(stringResource(R.string.about_name_shield))
                            }
                        },
                        fontSize = TextSizes.HeroTitle,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(R.string.about_tagline),
                        color = AppColors.TextSecondary,
                        fontSize = TextSizes.SectionTitle
                    )

                    if (versionName.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.about_version, versionName),
                            color = AppColors.Teal,
                            fontSize = TextSizes.Body,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(AppColors.Teal.copy(alpha = 0.12f))
                                .border(1.dp, AppColors.Teal.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.about_description),
                        color = AppColors.TextSecondary,
                        fontSize = TextSizes.Body,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Text(
                        text = stringResource(R.string.about_group_info),
                        color = AppColors.TextSecondary,
                        fontSize = TextSizes.SectionTitle,
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    )
                    if (termsUrl.isNotBlank()) {
                        AboutLink(Icons.Outlined.Checklist, R.string.about_terms, R.string.about_terms_desc) {
                            runCatching { uriHandler.openUri(termsUrl) }
                        }
                    }
                    if (supportEmail.isNotBlank()) {
                        AboutLink(Icons.Outlined.Contacts, R.string.about_contact, R.string.about_contact_desc) {
                            runCatching { uriHandler.openUri("mailto:$supportEmail") }
                        }
                    }
                }

                // الموجة وتحتها حقوق النشر (في آخر الصفحة، مش فوق أي حاجة)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.about_waves),
                        contentDescription = null,
                        // الصورة فيها هامش فاضي فوق وتحت، فبنقصه (Crop) عشان الحقوق تبان من غير سحب
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(411f / 110f)
                            .alpha(0.55f)
                    )
                    Text(
                        text = stringResource(R.string.about_copyright),
                        color = AppColors.TextSecondary,
                        fontSize = TextSizes.Caption,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutLink(icon: ImageVector, titleRes: Int, descRes: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = AppColors.Teal)
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(titleRes), color = AppColors.TextPrimary, fontSize = TextSizes.Title, fontWeight = FontWeight.SemiBold)
            Text(stringResource(descRes), color = AppColors.TextSecondary, fontSize = TextSizes.Caption)
        }
        Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, tint = AppColors.TextSecondary)
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun AboutPreview() {
    AboutScreen()
}