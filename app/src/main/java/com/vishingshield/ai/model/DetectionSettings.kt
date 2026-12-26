package com.vishingshield.ai.model

/*
 إعدادات فحص الأرقام (صفحة Call protection). كلها شغالة افتراضياً.
 لحد ما تتربط قراءة سجل المكالمات وقاعدة السمعة، الإعدادات دي بتتحفظ بس.
 */
data class DetectionSettings(
    val callHistory: Boolean = true,        // فحص سجل المكالمات
    val reputation: Boolean = true,         // البحث عن سمعة الرقم
    val suspiciousAlerts: Boolean = true    // تنبيه للأرقام المشبوهة
) {
    // فحص الأرقام محتاج الاتنين مع بعض
    val checksNumbers: Boolean
        get() = callHistory && reputation
}