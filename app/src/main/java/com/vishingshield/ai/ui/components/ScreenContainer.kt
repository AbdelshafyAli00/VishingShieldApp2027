package com.vishingshield.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 هيكل الصفحة المشترك: الخلفية + المسافة تحت شريط الساعة + الهيدر + مكان المحتوى.
 كل صفحة جديدة (Settings مثلاً) تستخدمه فتطلع بنفس الشكل بالظبط من غير ما تنسخي الكود.
 actions = الأزرار اللي على يمين العنوان (بحث، بروفايل، ...).
 ============================================================
*/
@Composable
fun ScreenContainer(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
            .imePadding()
    ) {
        ScreenHeader(
            title = title,
            modifier = Modifier.padding(horizontal = Dimens.ScreenHorizontal),
            actions = actions
        )
        content()
    }
}

// رسالة بتظهر في نص الشاشة لو مفيش حاجة تتعرض (بتتغير حسب الفلتر أو البحث)
@Composable
fun EmptyState(text: String, modifier: Modifier = Modifier) {
    val appColors = LocalAppColors.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = appColors.textSecondary,
            fontSize = TextSizes.Empty
        )
    }
}
