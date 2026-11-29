package com.vishingshield.ai.model

/*
 ملخص الحماية اللي بيظهر في صفحة البروفايل. بيتحسب من المكالمات الفعلية (مش أرقام ثابتة).
   analyzed = كل المكالمات اللي اتحللت
   scams    = اللي التحليل اعتبرها نصب (ومش مصححة بـ "This is not a scam")
   blocked  = المحظورة دلوقتي
 */
data class CallStats(
    val analyzed: Int = 0,
    val scams: Int = 0,
    val blocked: Int = 0
)

fun List<CallRecord>.stats(): CallStats = CallStats(
    analyzed = size,
    scams = count { !it.isSafe && !it.userMarkedSafe },
    blocked = count { it.status == CallStatus.Blocked }
)