package com.vishingshield.ai.ui.screens.calls

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.R
import com.vishingshield.ai.data.NumberLookupProvider
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.Reputation
import com.vishingshield.ai.model.group
import com.vishingshield.ai.model.sampleCalls
import com.vishingshield.ai.ui.components.CallListItem
import com.vishingshield.ai.ui.components.DayGroupedList
import com.vishingshield.ai.ui.components.EmptyState
import com.vishingshield.ai.ui.components.FilterChipRow
import com.vishingshield.ai.ui.components.HeaderIconButton
import com.vishingshield.ai.ui.components.ProfileButton
import com.vishingshield.ai.ui.components.ScreenContainer
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import kotlinx.coroutines.delay
import java.io.IOException

// ============================================================
// 1) الفلاتر اللي فوق (All, Safe, Suspicious, Unknown)
// status = null معناها "الكل". الباقي بيطابق حالة المكالمة من الموديل.
// ============================================================
private enum class CallFilter(@StringRes val labelRes: Int, val matches: (CallRecord) -> Boolean) {
    All(R.string.filter_all, { true }),
    Safe(R.string.status_safe, { it.reputation == Reputation.Safe }),
    Suspicious(R.string.status_suspicious, { it.reputation == Reputation.Suspicious }),
    Unknown(R.string.status_unknown, { it.reputation == Reputation.Unknown })
}

// ============================================================
// 2) دوال مساعدة صغيرة
// ============================================================

// بتسيب الأرقام بس (بتشيل المسافات و + و -)، عشان البحث يشتغل
// حتى لو كتبتي الرقم بمسافات مختلفة عن اللي متخزن.
private fun String.digitsOnly(): String = filter { it.isDigit() }

// ============================================================
// 3) الشاشة الرئيسية
// الهيدر والفلاتر والقائمة والرسالة الفاضية كلها من الـ components المشتركة
// (نفس اللي بتستخدمه صفحة Messages)، فهنا بس اللي يخص المكالمات.
// ============================================================
@Composable
fun CallsScreen(
    calls: List<CallRecord> = sampleCalls,   // زي Home: سهل نبدّلها بداتا حقيقية بعدين
    onCallClick: (CallRecord) -> Unit = {},   // بتتنادى لما تدوسي على مكالمة (بتفتح التفاصيل)
    onProfileClick: () -> Unit = {}           // أيقونة البروفايل فوق
) {
    val appColors = LocalAppColors.current

    // rememberSaveable: الفلتر والبحث ما يضيعوش لو الشاشة اتلفت
    var selectedFilter by rememberSaveable { mutableStateOf(CallFilter.All) }
    var isSearching by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    // القائمة بعد تطبيق الفلتر + البحث مع بعض
    val queryDigits = searchQuery.digitsOnly()
    // sortedByDescending: الأحدث الأول، فالمجموعات (Today ثم Yesterday...) تترتب صح حتى لو الداتا جت مش مرتبة
    val filteredCalls = calls
        .sortedByDescending { it.timestamp }
        .filter { call ->
            val matchesFilter = selectedFilter.matches(call)
            val matchesSearch = queryDigits.isEmpty() || call.number.digitsOnly().contains(queryDigits)
            matchesFilter && matchesSearch
        }

    ScreenContainer(
        title = stringResource(R.string.title_call_history),
        actions = {
            HeaderIconButton(
                icon = if (isSearching) Icons.Filled.Close else Icons.Filled.Search,
                contentDescription = stringResource(
                    if (isSearching) R.string.cd_close_search else R.string.cd_search
                ),
                tint = if (isSearching) appColors.primary else appColors.textPrimary,
                onClick = {
                    isSearching = !isSearching
                    if (!isSearching) searchQuery = ""   // نمسح الكلام لما نقفل البحث
                }
            )
            ProfileButton(onClick = onProfileClick)
        }
    ) {
        if (isSearching) {
            SearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it }
            )
        }

        FilterChipRow(
            items = CallFilter.entries,
            selected = selectedFilter,
            label = { stringResource(it.labelRes) },
            onSelect = { selectedFilter = it }
        )

        // weight(1f) = خد كل المساحة الفاضية
        Box(modifier = Modifier.weight(1f)) {
            if (filteredCalls.isEmpty() && queryDigits.length >= 10) {
                NumberSearchResult(searchQuery)
            } else if (filteredCalls.isEmpty()) {
                EmptyState(
                    text = stringResource(
                        if (searchQuery.isNotEmpty()) R.string.empty_calls_search
                        else R.string.empty_calls_category
                    )
                )
            } else {
                DayGroupedList(
                    entries = filteredCalls,
                    groupOf = { it.group() }
                ) { call ->
                    CallListItem(call = call, onClick = { onCallClick(call) })
                }
            }
        }
    }
}

// ============================================================
// 4) خانة البحث (بتفتح الكيبورد لوحدها، وكيبورد أرقام)
// ============================================================
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val appColors = LocalAppColors.current
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenHorizontal, vertical = 4.dp)
            .focusRequester(focusRequester),
        placeholder = {
            Text(
                stringResource(R.string.search_hint),
                color = appColors.textSecondary
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = appColors.textSecondary
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_clear),
                    tint = appColors.textSecondary,
                    modifier = Modifier.clickable { onQueryChange("") }
                )
            }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(Dimens.CardRadius),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = appColors.inputBackground,
            unfocusedContainerColor = appColors.inputBackground,
            focusedTextColor = appColors.textPrimary,
            unfocusedTextColor = appColors.textPrimary,
            cursorColor = appColors.primary,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

// ============================================================
// 5) المعاينة (Preview)
// ============================================================
@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun CallsScreenPreview() {
    CallsScreen()
}

@Composable
private fun NumberSearchResult(number: String) {
    var message by remember(number) { mutableStateOf<String?>(null) }
    val searching = stringResource(R.string.lookup_searching)
    val notFound = stringResource(R.string.lookup_not_found)
    val failed = stringResource(R.string.lookup_failed)
    val context = LocalContext.current

    LaunchedEffect(number) {
        delay(500)   // نستنى المستخدم يخلص كتابة
        message = try {
            NumberLookupProvider.instance.lookup(number)?.let {
                context.getString(R.string.alert_text, it.name ?: number, it.reportCount) + " · " +
                        context.getString(
                            when (it.reputation) {
                                Reputation.Safe -> R.string.status_safe
                                Reputation.Suspicious -> R.string.status_suspicious
                                Reputation.Unknown -> R.string.status_unknown
                            }
                        )
            } ?: notFound
        } catch (e: IOException) {
            failed
        }
    }

    EmptyState(text = message ?: searching)
}
