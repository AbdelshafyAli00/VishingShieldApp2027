package com.vishingshield.ai.ui.screens.settings

/*
 صفحات Settings الفرعية. MainActivity محتفظة بصفحة واحدة مفتوحة بس (SettingsPage?)،
 فأي صفحة جديدة بتتضاف بالخطوات دي:
   1) تضيفي اسمها هنا
   2) تكتبي شاشتها
   3) تضيفي سطر لها في when بتاع MainActivity
   4) تخلي صفها في SettingsScreen يبعت onOpenPage(SettingsPage.اسمها)
 */
enum class SettingsPage {
    CallProtection,
    BlockedNumbers,

    Permissions,
    Privacy,
    About,
    Help
}