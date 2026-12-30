package com.vishingshield.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

/*
 ============================================================
 الهيدر المشترك: كل الصفحات بتستخدمه، فالعنوان والأزرار
 بيفضلوا بنفس الحجم واللون وإنتي بتنقلي بين التابات.
 ============================================================
*/

// دايرة فيها أيقونة (بتستخدم للبروفايل والبحث وأي زرار جاي في الهيدر)
@Composable
fun HeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    onClick: () -> Unit = {}
) {
    val appColors = LocalAppColors.current

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(appColors.surface)
            .clickable(role = Role.Button) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint ?: appColors.textPrimary,
            modifier = Modifier.size(26.dp)
        )
    }
}

// زرار البروفايل: نفس الشكل في كل الصفحات
@Composable
fun ProfileButton(onClick: () -> Unit = {}) {
    HeaderIconButton(
        icon = Icons.Filled.Person,
        contentDescription = stringResource(R.string.cd_profile),
        onClick = onClick
    )
}

// العنوان على الشمال والأزرار (actions) على اليمين
@Composable
fun ScreenHeader(
    title: AnnotatedString,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val appColors = LocalAppColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = appColors.textPrimary,
            fontSize = TextSizes.ScreenTitle,
            fontWeight = FontWeight.Bold
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions
        )
    }
}

// نسخة مختصرة لو العنوان نص عادي بلون واحد
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) = ScreenHeader(AnnotatedString(title), modifier, actions)

@Preview(showBackground = true, backgroundColor = 0xFF16213E, widthDp = 412)
@Composable
private fun ScreenHeaderPreview() {
    ScreenHeader(title = "Call History") {
        HeaderIconButton(Icons.Filled.Search, "Search")
        ProfileButton()
    }
}
