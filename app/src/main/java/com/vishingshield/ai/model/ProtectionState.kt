package com.vishingshield.ai.model
import com.vishingshield.ai.ui.theme.AppColors

/*
 الحالة الفعلية للحماية: اختيار المستخدم (محفوظ في DataStore) + صلاحية Call Log.
 الحماية ما تتعرضش "شغالة" من غير الصلاحية، واختيار المستخدم بيفضل محفوظ
 فأول ما يسمح بالصلاحية تشتغل من غير ما يشغّلها تاني.
 */
enum class ProtectionState { On, Off, NeedsPermission }

fun protectionState(enabled: Boolean, hasCallLogPermission: Boolean): ProtectionState = when {
    !enabled -> ProtectionState.Off
    !hasCallLogPermission -> ProtectionState.NeedsPermission
    else -> ProtectionState.On
}