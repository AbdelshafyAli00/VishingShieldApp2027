package com.vishingshield.ai.ui.components

import androidx.compose.ui.res.stringResource
import com.vishingshield.ai.R

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.LocalAppColors

/*
 ============================================================
 الشريط السفلي المشترك (تصميم Pill):
 - التاب المختار: كبسولة ملونة فيها الأيقونة + الاسم.
 - باقي التابات: أيقونة فاضية (Outline) من غير اسم.
 - لما تختاري تاب تاني، الكبسولة بتتحرك وبتتغير بحركة ناعمة.

 selectedIndex: رقم التاب المختار (0 = Home, 1 = Calls, 2 = Messages, 3 = Settings)
 onTabSelected: بتتنادى لما تدوسي على تاب (هنربطها بالـ Navigation بعدين)
 ============================================================
*/

// بيانات كل تاب: الاسم + أيقونة وهو مختار (مليانة) + أيقونة وهو مش مختار (Outline)
private data class NavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun BottomNavBar(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit = {}
) {
    val appColors = LocalAppColors.current

    val items = listOf(
        NavItem(stringResource(R.string.nav_home), Icons.Filled.Home, Icons.Outlined.Home),
        NavItem(stringResource(R.string.nav_calls), Icons.Filled.Call, Icons.Outlined.Call),
        NavItem(stringResource(R.string.nav_messages), Icons.AutoMirrored.Filled.Message, Icons.AutoMirrored.Outlined.Message),
        NavItem(stringResource(R.string.nav_settings), Icons.Filled.Settings, Icons.Outlined.Settings)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(appColors.surface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            NavBarItem(
                item = item,
                selected = index == selectedIndex,
                appColors = appColors,
                onClick = { onTabSelected(index) }
            )
        }
    }
}

// تاب واحد: لو مختار بيبقى كبسولة فيها أيقونة + اسم، وغير كده أيقونة بس
@Composable
private fun NavBarItem(
    item: NavItem,
    selected: Boolean,
    appColors: AppColors,
    onClick: () -> Unit
) {
    // الألوان بتتغير بحركة ناعمة بدل ما تقفز
    val pillColor by animateColorAsState(
        targetValue = if (selected) appColors.primary else Color.Transparent,
        label = "pillColor"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) appColors.background else appColors.textSecondary,
        label = "contentColor"
    )

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(pillColor)
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )

        // الاسم بيظهر ويتمدد بس لما التاب يكون مختار
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally()
        ) {
            Text(
                text = item.label,
                color = contentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF18253F, widthDp = 412)
@Composable
private fun BottomNavBarHomePreview() {
    BottomNavBar(selectedIndex = 0)
}

@Preview(showBackground = true, backgroundColor = 0xFF18253F, widthDp = 412)
@Composable
private fun BottomNavBarMessagesPreview() {
    BottomNavBar(selectedIndex = 2)
}