package com.vishingshield.ai.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.sampleCalls
import com.vishingshield.ai.ui.components.CallListItem
import com.vishingshield.ai.ui.components.ProfileButton
import com.vishingshield.ai.ui.components.ScreenHeader
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.vishingshield.ai.R

@Composable
fun HomeScreen(
    calls: List<CallRecord> = sampleCalls,
    isProtected: Boolean = true,  // حالة الحماية (هنربطها بحالة حقيقية بعدين)
    isOfflineMode: Boolean = true,   // حالة Offline mode (من Settings)
    onViewAll: () -> Unit = {},   // بتتنادى لما تدوسي View All (MainActivity بتفتح بيها تاب Calls)
    onProfileClick: () -> Unit = {},   // أيقونة البروفايل فوق
    onProtectionClick: () -> Unit = {},   // بتتنادى لما تدوسي كارت الحماية
    onCallClick: (CallRecord) -> Unit = {}   // بتتنادى لما تدوسي على مكالمة (بتفتح التفاصيل)
) {
    // نافذة "تقفلي الحماية؟" (بتظهر بس لما الحماية شغالة وإنتي بتقفليها)
    var showTurnOffDialog by rememberSaveable { mutableStateOf(false) }

    // الشريط السفلي بقى في MainActivity (مرة واحدة لكل الشاشات)،
    // فهنا بنعرض المحتوى بس.
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()            // مسافة تحت شريط الساعة والبطارية
            .padding(horizontal = Dimens.ScreenHorizontal),   // نفس مسافة الجنب في كل الصفحات
        verticalArrangement = Arrangement.spacedBy(Dimens.ListSpacing)
    ) {
        item { HomeHeader(onProfileClick = onProfileClick) }
        item {
            ProtectionStatusCard(
                isProtected = isProtected,
                onClick = {
                    // تشغيل الحماية بضغطة واحدة، لكن قفلها لازم تأكيد (عشان ما تتقفلش بالغلط)
                    if (isProtected) showTurnOffDialog = true else onProtectionClick()
                }
            )
        }
        item { Spacer(Modifier.height(4.dp)) }   // مسافة إضافية بين الكارتين الكبار
        item { FeaturesCard(isProtected = isProtected, isOfflineMode = isOfflineMode) }
        item { RecentActivityTitle(onViewAll = onViewAll) }

        // نعرض آخر 4 مكالمات بس في الصفحة الرئيسية، والباقي من "View All"
        items(calls.sortedByDescending { it.timestamp }.take(4)) { call ->
            CallListItem(call = call, onClick = { onCallClick(call) })
        }
    }

    if (showTurnOffDialog) {
        TurnOffProtectionDialog(
            onConfirm = {
                showTurnOffDialog = false
                onProtectionClick()
            },
            onDismiss = { showTurnOffDialog = false }
        )
    }
}

// نافذة تأكيد قفل الحماية
@Composable
private fun TurnOffProtectionDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        title = {
            Text(
                text = stringResource(R.string.home_turn_off_title),
                color = AppColors.TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = stringResource(R.string.home_turn_off_message),
                color = AppColors.TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.home_turn_off_confirm),
                    color = AppColors.DangerText,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = AppColors.TextSecondary
                )
            }
        }
    )
}

// الهيدر بيستخدم المكون المشترك (نفس الحجم زي باقي الصفحات)
@Composable
private fun HomeHeader(onProfileClick: () -> Unit) {
    val vishing = stringResource(R.string.app_title_vishing)
    val shield = stringResource(R.string.app_title_shield)
    ScreenHeader(
        title = buildAnnotatedString {
            withStyle(SpanStyle(color = AppColors.TextPrimary)) { append("$vishing ") }
            withStyle(SpanStyle(color = AppColors.Teal)) { append(shield) }
        }
    ) {
        ProfileButton(onClick = onProfileClick)
    }
}

@Composable
fun ProtectionStatusCard(isProtected: Boolean, onClick: () -> Unit = {}) {
    val cardColor = if (isProtected) AppColors.ProtectedCard else AppColors.DangerCard
    val borderColor = if (isProtected) AppColors.Teal else AppColors.DangerText

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(cardColor)
            .border(1.dp, borderColor, RoundedCornerShape(Dimens.CardRadius))
            .clickable(role = Role.Switch, onClick = onClick)   // الكارت كله بيشتغل كمفتاح
            .padding(Dimens.CardPaddingHorizontal),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProtectionShield(
            isProtected = isProtected,
            modifier = Modifier.size(56.dp)
        )

        Spacer(Modifier.width(Dimens.CardInnerGap))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(if (isProtected) R.string.home_protected else R.string.home_not_protected),
                color = AppColors.TextPrimary,
                fontSize = TextSizes.CardTitle,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = stringResource(if (isProtected) R.string.home_device_safe else R.string.home_turn_on_protection),
                color = AppColors.TextPrimary,
                fontSize = TextSizes.Body
            )
        }

        // مفتاح تشغيل بدل السهم: بيبين إن الكارت تشغيل وإيقاف مش صفحة.
        // onCheckedChange = null لأن الكارت نفسه هو اللي بيستقبل الضغطة.
        Switch(
            checked = isProtected,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AppColors.Background,
                checkedTrackColor = AppColors.Teal,
                checkedBorderColor = AppColors.Teal,
                uncheckedThumbColor = AppColors.TextPrimary,
                uncheckedTrackColor = AppColors.Background,
                uncheckedBorderColor = AppColors.DangerText
            )
        )
    }
}

@Composable
fun ProtectionShield(
    isProtected: Boolean,
    modifier: Modifier = Modifier
) {
    val lineColor = if (isProtected) Color.White.copy(alpha = 0.85f) else AppColors.DangerText

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // شكل الدرع الخارجي
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.04f)
            lineTo(w * 0.92f, h * 0.27f)
            lineTo(w * 0.87f, h * 0.55f)
            cubicTo(
                w * 0.82f, h * 0.77f,
                w * 0.65f, h * 0.91f,
                w * 0.5f, h * 0.98f
            )
            cubicTo(
                w * 0.35f, h * 0.91f,
                w * 0.18f, h * 0.77f,
                w * 0.13f, h * 0.55f
            )
            lineTo(w * 0.08f, h * 0.27f)
            close()
        }

        // العلامة اللي جوه الدرع: صح لو محمي، وX لو مش محمي
        val symbol = Path().apply {
            if (isProtected) {
                moveTo(w * 0.32f, h * 0.52f)
                lineTo(w * 0.45f, h * 0.65f)
                lineTo(w * 0.70f, h * 0.36f)
            } else {
                moveTo(w * 0.36f, h * 0.36f)
                lineTo(w * 0.64f, h * 0.64f)
                moveTo(w * 0.64f, h * 0.36f)
                lineTo(w * 0.36f, h * 0.64f)
            }
        }

        val stroke = Stroke(
            width = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        drawPath(path = shield, color = lineColor, style = stroke)
        drawPath(path = symbol, color = lineColor, style = stroke)
    }
}

@Composable
fun FeaturesCard(isProtected: Boolean = true, isOfflineMode: Boolean = true) {
    // لو الحماية مقفولة مفيش تحليل بيحصل أصلاً، فالكارتين لازم يبينوا كده
    val offlineStatusRes = when {
        !isOfflineMode -> R.string.feature_offline_status_off   // المفتاح مقفول من Settings
        !isProtected -> R.string.feature_paused                 // المفتاح شغال بس الحماية مقفولة
        else -> R.string.feature_offline_status
    }
    val offlineIsOn = isOfflineMode && isProtected

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(AppColors.Card)
            .padding(vertical = Dimens.ListSpacing)
    ) {
        FeatureRow(
            icon = Icons.Default.Call,
            title = stringResource(R.string.feature_call_analysis),
            statusText = stringResource(
                if (isProtected) R.string.feature_active else R.string.feature_call_analysis_off
            ),
            // أخضر لو شغال، ورمادي لو مقفول
            statusColor = if (isProtected) AppColors.Teal else AppColors.TextSecondary
        )

        FeatureRow(
            icon = Icons.Default.PersonOff,
            title = stringResource(R.string.feature_offline_mode),
            statusText = stringResource(offlineStatusRes),
            statusColor = if (offlineIsOn) AppColors.Teal else AppColors.TextSecondary
        )
    }
}

@Composable
fun FeatureRow(
    icon: ImageVector,
    title: String,
    statusText: String,
    statusColor: Color = AppColors.Teal
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // كارت حالة بس (مش بيفتح صفحة): التحكم في الميزة من Settings
            .padding(horizontal = Dimens.CardPaddingHorizontal, vertical = Dimens.CardPaddingVertical),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.LeadingIconSize)
                .clip(RoundedCornerShape(Dimens.TileRadius))
                .background(Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = AppColors.Teal
            )
        }

        Spacer(Modifier.width(Dimens.CardInnerGap))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                color = AppColors.TextPrimary,
                fontSize = TextSizes.SectionTitle,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                statusText,
                color = statusColor,
                fontSize = TextSizes.Body,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun RecentActivityTitle(onViewAll: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Dimens.SectionGap, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            stringResource(R.string.home_recent_activity),
            color = AppColors.TextPrimary,
            fontSize = TextSizes.SectionTitle,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = stringResource(R.string.home_view_all),
            color = AppColors.Blue,
            fontSize = TextSizes.Link,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable { onViewAll() }
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
fun HomeScreenPreview() {
    HomeScreen(isProtected = true)
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
fun HomeScreenNotProtectedPreview() {
    HomeScreen(isProtected = false)
}