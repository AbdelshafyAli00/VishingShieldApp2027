package com.vishingshield.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vishingshield.ai.ui.MainViewModel
import com.vishingshield.ai.ui.MainViewModelFactory
import com.vishingshield.ai.ui.components.BottomNavBar
import com.vishingshield.ai.ui.screens.calls.CallsScreen
import com.vishingshield.ai.ui.screens.home.HomeScreen
import com.vishingshield.ai.ui.screens.messages.MessagesScreen
import com.vishingshield.ai.ui.screens.settings.SettingsScreen
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.VishingShieldApp2027Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // نثبّت أيقونات شريط الحالة والتنقل فاتحة (Dark style) لأن خلفية التطبيق كحلي غامق دايمًا،
        // وإلا الساعة والبطارية هتبقى سودا ومش باينة لو الموبايل على الـ Light mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            VishingShieldApp2027Theme {
                MainScreen()
            }
        }
    }
}

/*
 ============================================================
 الشاشة الأم: فيها الشريط السفلي مرة واحدة بس، والمحتوى فوقه بيتبدل.
 عشان كده حركة الكبسولة بتشتغل: نفس الـ BottomNavBar عايشة طول الوقت
 والـ selectedIndex بس هو اللي بيتغير.

 0 = Home, 1 = Calls, 2 = Messages, 3 = Settings
 ============================================================
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MainScreen(
    viewModel: MainViewModel = viewModel(
        factory = MainViewModelFactory(LocalContext.current.applicationContext)
    )
) {
    // الداتا من الـ ViewModel، والشاشات بتاخدها جاهزة
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // rememberSaveable: التاب المختار ما يضيعش لو الشاشة اتلفت
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // زرار Back: من أي تاب غير Home يرجّع لـ Home الأول، ولو إحنا في Home يقفل التطبيق عادي
    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    // بيحفظ حالة كل شاشة (فلتر/بحث في Calls مثلاً) لما نروح لتاب تاني ونرجع
    val stateHolder = rememberSaveableStateHolder()

    // بنخفي الشريط لما الكيبورد يفتح عشان ما يطلعش فوقه
    val isKeyboardVisible = WindowInsets.isImeVisible

    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets(0),   // كل شاشة بتتعامل مع الـ insets بتاعتها
        bottomBar = {
            AnimatedVisibility(visible = !isKeyboardVisible) {
                BottomNavBar(
                    selectedIndex = selectedTab,
                    onTabSelected = { selectedTab = it }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            // الجديدة بتبدأ تظهر فوراً (من غير delay) والقديمة بتختفي في نفس الوقت،
            // فمفيش لحظة بتبقى فيها الشاشة فاضية.
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val enter = fadeIn(
                        animationSpec = tween(220, easing = LinearOutSlowInEasing)
                    ) + scaleIn(
                        initialScale = 0.98f,
                        animationSpec = tween(220, easing = LinearOutSlowInEasing)
                    )
                    val exit = fadeOut(animationSpec = tween(120, easing = FastOutLinearInEasing))
                    enter togetherWith exit
                },
                label = "tabContent"
            ) { tab ->
                stateHolder.SaveableStateProvider(tab) {
                    if (uiState.isLoading) {
                        LoadingScreen()
                    } else {
                        when (tab) {
                            0 -> HomeScreen(
                                calls = uiState.calls,
                                isProtected = uiState.isProtected,
                                isOfflineMode = uiState.isOfflineMode,
                                onViewAll = { selectedTab = 1 },   // View All يفتح Calls
                                onProtectionClick = viewModel::toggleProtection
                            )
                            1 -> CallsScreen(calls = uiState.calls)
                            2 -> MessagesScreen(messages = uiState.messages)
                            3 -> SettingsScreen(
                                isCallProtectionOn = uiState.isProtected,
                                isOfflineMode = uiState.isOfflineMode,
                                onOfflineModeChange = viewModel::setOfflineMode
                            )
                        }
                    }
                }
            }
        }
    }
}

// بتظهر لحظة لحد ما الداتا توصل
@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = AppColors.Teal)
    }
}
