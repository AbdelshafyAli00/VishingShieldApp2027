package com.vishingshield.ai.ui.screens.details

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.GppMaybe
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.SupervisedUserCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.CallStatus
import com.vishingshield.ai.model.DayGroup
import com.vishingshield.ai.model.ScamReason
import com.vishingshield.ai.model.dayGroupOf
import com.vishingshield.ai.model.sampleCalls
import com.vishingshield.ai.model.status
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/*
 ============================================================
 صفحة تفاصيل المكالمة (Call Analysis).
 stateless: بتاخد المكالمة من بره وبتبعت الأحداث لبره (رجوع / حظر / "مش نصب").
 الألوان والمقاسات من AppColors وDimens زي باقي الصفحات.
 الصفحة بتتكيف مع حالة المكالمة: Safe (أخضر) / Suspicious (أحمر) / Blocked (برتقالي).
 ============================================================
 */

private val NumberTextSize = 24.sp     // الرقم هو أهم معلومة في الصفحة، فهو أكبر نص فيها

@Composable
fun CallDetailsScreen(
    call: CallRecord,
    onBack: () -> Unit = {},
    onBlockToggle: () -> Unit = {},   // لو المكالمة محظورة بتفك الحظر، وإلا بتحظرها
    onMarkSafe: () -> Unit = {},      // "This is not a scam": لو التحليل غلط
    onUndoSafe: () -> Unit = {}       // Undo "not a scam": بيرجّع التصنيف الأصلي
) {
    val status = call.status
    val markedSafe = call.userMarkedSafe && status == CallStatus.Safe

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
    ) {
        DetailsHeader(onBack = onBack)

        // المحتوى بيتسحب لو الشاشة صغيرة، والأزرار تحت ثابتة
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {
            SummaryCard(call = call)

            // الأسباب والثقة بتظهر لو متاحة. لو المستخدم ضغط "مش نصب" بتفضل ظاهرة
            // تحت عنوان "Original analysis" وبلون رمادي هادي، عشان متتلخبطش مع مكالمة آمنة من الأصل.
            if (call.reasons.isNotEmpty()) {
                ReasonsSection(reasons = call.reasons, muted = markedSafe)
            }
            call.confidence?.let {
                ConfidenceCard(percent = it, status = call.classification(), muted = markedSafe)
            }

            // النصيحة أهم جملة في تطبيق ضد الـ vishing، فبتظهر مع أي مكالمة مش آمنة
            if (status != CallStatus.Safe) {
                AdviceCard()
            }
        }

        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.CardInnerGap),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BlockButton(
                isBlocked = status == CallStatus.Blocked,
                onClick = onBlockToggle
            )
            // "مش نصب" بتظهر مع المشبوهة بس. في المحظورة فيه زرار Unblock واحد بدل ما يبقى فيه زرارين شبه بعض.
            if (status == CallStatus.Suspicious) {
                NotScamButton(onClick = onMarkSafe)
            }
            // بعد "مش نصب": زرار Undo بيرجّع التصنيف الأصلي (وحالة الحظر القديمة)
            if (markedSafe) {
                UndoSafeButton(onClick = onUndoSafe)
            }
        }
    }
}

// ------------------------------------------------------------
// الهيدر: سهم رجوع + العنوان
// ------------------------------------------------------------
@Composable
private fun DetailsHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // نفس مسافة ScreenHeader (16 فوق وتحت) عشان العنوان يبقى في نفس المكان في كل الصفحات
            .padding(start = 8.dp, end = Dimens.ScreenHorizontal, top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)                        // 48dp = الحد المناسب للمس بالصباع
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = AppColors.TextPrimary
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.details_title),
            color = AppColors.TextPrimary,
            fontSize = TextSizes.ScreenTitle,      // نفس حجم عنوان باقي الصفحات (24sp)
            fontWeight = FontWeight.Bold
        )
    }
}

// ------------------------------------------------------------
// شكل كل حالة (لون + أيقونة + نصوص). مكان واحد زي CallListItem.
// ------------------------------------------------------------
private data class RiskStyle(
    val icon: ImageVector,
    val accent: Color,               // لون الأيقونة والشريط (أفتح شوية عشان يتقري على الكحلي)
    @StringRes val header: Int,      // السطر الصغير فوق الرقم
    @StringRes val chip: Int         // الكبسولة الملونة
)

private fun CallStatus.riskStyle(): RiskStyle = when (this) {
    CallStatus.Safe -> RiskStyle(
        icon = Icons.Outlined.GppGood,
        accent = AppColors.Teal,
        header = R.string.details_header_safe,
        chip = R.string.details_chip_safe
    )
    CallStatus.Suspicious -> RiskStyle(
        icon = Icons.Outlined.GppMaybe,
        accent = AppColors.DangerText,
        header = R.string.details_header_suspicious,
        chip = R.string.details_chip_suspicious
    )
    CallStatus.Blocked -> RiskStyle(
        icon = Icons.Outlined.Block,
        accent = AppColors.Warning,
        header = R.string.details_header_blocked,
        chip = R.string.details_chip_blocked
    )
}

// تصنيف المكالمة بعيد عن الحظر: آمنة ولا مشبوهة (الحظر حاجة منفصلة بتتعرض ككبسولة)
// (لو المستخدم ضغط "مش نصب" بتبان آمنة، والتحليل الأصلي بيتعرض لوحده تحت)
private fun CallRecord.classification(): CallStatus =
    if (isSafe || userMarkedSafe) CallStatus.Safe else CallStatus.Suspicious

// وقت المكالمة: "Today, 2:14 PM" / "Yesterday, ..." / "Nov 21, 2026, ..."
@Composable
private fun callTimeText(timestamp: Long): String {
    val zoned = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault())
    val time = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(zoned)
    val day = when (dayGroupOf(timestamp)) {
        DayGroup.Today -> stringResource(R.string.day_today)
        DayGroup.Yesterday -> stringResource(R.string.day_yesterday)
        else -> DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).format(zoned)
    }
    return "$day, $time"
}

// الكارت اللي فوق: الدرع + السطر الصغير + الرقم الكبير + كبسولات (التصنيف / الوقت)
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SummaryCard(call: CallRecord) {
    // التصنيف (آمنة / مشبوهة) بيفضل ظاهر حتى لو المكالمة اتحظرت،
    // والحظر بيظهر ككبسولة إضافية.
    val style = call.classification().riskStyle()
    val isBlocked = call.status == CallStatus.Blocked
    // لو المستخدم ضغط "مش نصب" النصوص بتتغير: "Safe · reviewed by you" و"Marked safe by you"
    val markedSafe = call.userMarkedSafe && !isBlocked
    val headerRes = if (markedSafe) R.string.details_header_marked_safe else style.header
    val chipRes = if (markedSafe) R.string.details_chip_marked_safe else style.chip

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .padding(Dimens.CardInnerGap)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(style.accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = null,      // النص اللي جنبه بيشرح، فمش محتاجة وصف
                    tint = style.accent,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.width(Dimens.CardInnerGap))
            Column {
                Text(
                    text = stringResource(headerRes),
                    color = style.accent,
                    fontSize = TextSizes.Body,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = call.number,
                    color = AppColors.TextPrimary,
                    fontSize = NumberTextSize,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // FlowRow: لو الكبسولات متساوش في سطر واحد بتنزل للسطر اللي بعده
        FlowRow(
            modifier = Modifier.padding(top = Dimens.CardInnerGap),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InfoChip(
                text = stringResource(chipRes),
                background = style.accent.copy(alpha = 0.18f),
                textColor = style.accent
            )
            if (isBlocked) {
                InfoChip(
                    text = stringResource(R.string.details_chip_blocked),
                    background = AppColors.Warning.copy(alpha = 0.18f),
                    textColor = AppColors.Warning
                )
            }
            InfoChip(
                text = callTimeText(call.timestamp),
                background = Color.White.copy(alpha = 0.08f),
                textColor = AppColors.TextSecondary
            )
        }
    }
}

@Composable
private fun InfoChip(text: String, background: Color, textColor: Color) {
    Text(
        text = text,
        color = textColor,
        fontSize = TextSizes.Body,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

// ------------------------------------------------------------
// الأسباب: عنوان صغير فوق الكارت، وكل سبب معاه جملة بسيطة تشرحه
// ------------------------------------------------------------
private data class ReasonStyle(
    val icon: ImageVector,
    @StringRes val title: Int,
    @StringRes val description: Int
)

private fun ScamReason.style(): ReasonStyle = when (this) {
    ScamReason.Impersonation -> ReasonStyle(
        Icons.Outlined.SupervisedUserCircle, R.string.reason_impersonation, R.string.reason_impersonation_desc
    )
    ScamReason.UrgentMoneyRequest -> ReasonStyle(
        Icons.Outlined.NotificationsActive, R.string.reason_urgent_money, R.string.reason_urgent_money_desc
    )
    ScamReason.OtpRequest -> ReasonStyle(
        Icons.Outlined.Password, R.string.reason_otp, R.string.reason_otp_desc
    )
    ScamReason.FakePrize -> ReasonStyle(
        Icons.Outlined.CardGiftcard, R.string.reason_fake_prize, R.string.reason_fake_prize_desc
    )
    ScamReason.ReportedScam -> ReasonStyle(
        Icons.Outlined.Report, R.string.reason_reported, R.string.reason_reported_desc
    )
}

@Composable
private fun ReasonsSection(reasons: List<ScamReason>, muted: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(if (muted) R.string.details_original_analysis else R.string.details_why),
            color = AppColors.TextSecondary,
            fontSize = TextSizes.Body,
            modifier = Modifier.padding(start = 4.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dimens.CardRadius))
                .background(AppColors.Card)
                .padding(horizontal = Dimens.CardInnerGap)
        ) {
            reasons.forEachIndexed { index, reason ->
                if (index > 0) {
                    // خط فاصل رفيع بين الأسباب (مش بعد آخر واحد)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.08f))
                    )
                }
                ReasonRow(reason, muted)
            }
        }
    }
}

@Composable
private fun ReasonRow(reason: ScamReason, muted: Boolean = false) {
    val style = reason.style()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            // لون تحذير دافي، أو رمادي هادي لو ده التحليل الأصلي بعد "مش نصب"
            tint = if (muted) AppColors.TextSecondary else AppColors.Warning,
            modifier = Modifier.size(Dimens.LeadingGlyphSize)
        )
        Spacer(Modifier.width(Dimens.CardInnerGap))
        Column {
            Text(
                text = stringResource(style.title),
                color = AppColors.TextPrimary,
                fontSize = TextSizes.SectionTitle,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(style.description),
                color = AppColors.TextSecondary,
                fontSize = TextSizes.Body,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

// ------------------------------------------------------------
// نسبة الثقة: شريط + جملة بتشرح معناها
// ------------------------------------------------------------
@Composable
private fun ConfidenceCard(percent: Int, status: CallStatus, muted: Boolean = false) {
    val accent = if (muted) AppColors.TextSecondary else status.riskStyle().accent
    val fraction = (percent / 100f).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .padding(Dimens.CardInnerGap),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.details_confidence),
                color = AppColors.TextPrimary,
                fontSize = TextSizes.SectionTitle,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.details_confidence_value, percent),
                color = accent,
                fontSize = TextSizes.SectionTitle,
                fontWeight = FontWeight.Bold
            )
        }

        // الشريط: المسار الرمادي، وفوقه الجزء الملون بنسبة الثقة
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.10f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent)
            )
        }

        Text(
            text = stringResource(R.string.details_confidence_hint),
            color = AppColors.TextSecondary,
            fontSize = TextSizes.Body
        )
    }
}

// ------------------------------------------------------------
// كارت النصيحة
// ------------------------------------------------------------
@Composable
private fun AdviceCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Warning.copy(alpha = 0.14f))
            .padding(Dimens.CardInnerGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = AppColors.Warning,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = stringResource(R.string.details_advice),
            color = AppColors.TextPrimary,
            fontSize = TextSizes.Link
        )
    }
}

// ------------------------------------------------------------
// الأزرار: Block أحمر مصمت بنص أبيض (أو Unblock هادي لو محظور)،
// وتحته "This is not a scam" زرار هادي
// ------------------------------------------------------------
@Composable
private fun BlockButton(
    isBlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(Dimens.CardRadius)
    val container = if (isBlocked) AppColors.Card else AppColors.Danger
    val contentColor = if (isBlocked) AppColors.TextPrimary else Color.White

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .background(container)
            .then(
                if (isBlocked) Modifier.border(1.dp, AppColors.TextSecondary.copy(alpha = 0.5f), shape)
                else Modifier
            )
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isBlocked) {
            Icon(
                imageVector = Icons.Outlined.Block,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = stringResource(if (isBlocked) R.string.details_unblock else R.string.details_block),
            color = contentColor,
            fontSize = TextSizes.CardTitle,
            fontWeight = FontWeight.Bold
        )
    }
}

// زرار ثانوي: بحدود من غير تعبئة، فيبان إنه زرار مش نص عادي
@Composable
private fun NotScamButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(Dimens.CardRadius)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .border(1.dp, AppColors.TextSecondary.copy(alpha = 0.5f), shape)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.GppGood,
            contentDescription = null,
            tint = AppColors.Teal,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.details_not_scam),
            color = AppColors.TextPrimary,
            fontSize = TextSizes.SectionTitle,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// Undo "not a scam": نفس شكل الزرار الهادي، بأيقونة رجوع
@Composable
private fun UndoSafeButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(Dimens.CardRadius)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .border(1.dp, AppColors.TextSecondary.copy(alpha = 0.5f), shape)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Restore,
            contentDescription = null,
            tint = AppColors.TextSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.details_undo_not_scam),
            color = AppColors.TextPrimary,
            fontSize = TextSizes.SectionTitle,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ------------------------------------------------------------
// المعاينة: مشبوهة (زي التصميم) وآمنة ومحظورة وآمنة بقرار المستخدم
// ------------------------------------------------------------
@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun CallDetailsSuspiciousPreview() {
    CallDetailsScreen(call = sampleCalls[1])
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun CallDetailsSafePreview() {
    CallDetailsScreen(call = sampleCalls[0])
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun CallDetailsBlockedPreview() {
    CallDetailsScreen(call = sampleCalls[4])
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun CallDetailsMarkedSafePreview() {
    CallDetailsScreen(call = sampleCalls[1].copy(userMarkedSafe = true))
}