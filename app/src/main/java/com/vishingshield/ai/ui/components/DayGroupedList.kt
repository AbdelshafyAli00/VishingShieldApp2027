package com.vishingshield.ai.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.model.DayGroup
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes
import androidx.compose.ui.res.stringResource
import com.vishingshield.ai.R

/*
 ============================================================
 القائمة المشتركة المقسمة بالأيام (Today / Yesterday / ...): Calls و Messages بيستخدموها.
 العنوان، والمسافات، وتثبيت العنوان فوق وإنتي بتسحبي، كلهم متعرّفين هنا مرة واحدة.

 entries = العناصر، groupOf = بتحدد كل عنصر في أنهي يوم،
 key = معرّف ثابت لكل عنصر (اختياري) عشان الكارت يفضل ثابت مكانه لو القائمة اتغيرت،
 itemContent = شكل الكارت الواحد.
 ============================================================
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T> DayGroupedList(
    entries: List<T>,
    groupOf: (T) -> DayGroup,
    modifier: Modifier = Modifier,
    key: ((T) -> Any)? = null,
    itemContent: @Composable (T) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = Dimens.ScreenHorizontal,
            end = Dimens.ScreenHorizontal,
            top = 0.dp,
            bottom = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.ListSpacing)
    ) {
        entries.groupBy(groupOf).forEach { (group, groupEntries) ->
            stickyHeader(key = "header_${group.name}") {
                DayGroupHeader(group)
            }
            items(groupEntries, key = key) { entry ->
                itemContent(entry)
            }
        }
    }
}

// عنوان المجموعة (TODAY / YESTERDAY ...)
@Composable
fun DayGroupHeader(group: DayGroup, modifier: Modifier = Modifier) {
    Text(
        text = group.displayName().uppercase(),
        color = AppColors.TextSecondary,
        fontSize = TextSizes.SectionHeader,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp,
        modifier = modifier
            .fillMaxWidth()
            .background(AppColors.Background)   // لازم خلفية وإلا الكروت تبان من ورا العنوان
            .padding(start = 4.dp, top = 12.dp, bottom = 6.dp)
    )
}

// اسم المجموعة اللي بيظهر للمستخدم (من strings.xml)
@Composable
private fun DayGroup.displayName(): String = stringResource(
    when (this) {
        DayGroup.Today -> R.string.day_today
        DayGroup.Yesterday -> R.string.day_yesterday
        DayGroup.ThisWeek -> R.string.day_this_week
        DayGroup.Earlier -> R.string.day_earlier
    }
)