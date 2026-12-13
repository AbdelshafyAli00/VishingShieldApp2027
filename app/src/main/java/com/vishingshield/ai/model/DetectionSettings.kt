package com.vishingshield.ai.model

/*
 الفئات اللي التطبيق بيفحصها في المكالمات (صفحة Call protection).
 كلها شغالة افتراضياً. لو المستخدم قفلها كلها والحماية شغالة، الصفحة بتنبّهه إن مفيش فحص.
 لحد ما يتوصل تحليل حقيقي للمكالمات، الإعدادات دي بتتحفظ بس.
 */
data class DetectionSettings(
    val suspiciousPatterns: Boolean = true,   // سلوك شائع في مكالمات النصب
    val urgentMoney: Boolean = true,          // ضغط لدفع فلوس بسرعة
    val otpRequests: Boolean = true,          // طلب أكواد (OTP / PIN) أو بيانات كارت
    val impersonation: Boolean = true         // انتحال شخصية بنك أو شركة
) {
    // في فئة واحدة على الأقل شغالة؟
    val anyEnabled: Boolean
        get() = suspiciousPatterns || urgentMoney || otpRequests || impersonation
}