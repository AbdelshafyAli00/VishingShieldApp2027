package com.vishingshield.ai.model
import com.vishingshield.ai.ui.theme.AppColors

/*
 حالة المكالمة: ثلاث حالات بس، وهي المصدر الوحيد للحقيقة.
 كل الصفحات (Home و Calls وأي صفحة جاية) بتسأل المكالمة عن حالتها من هنا،
 فمستحيل نفس المكالمة تبان بشكلين مختلفين.
 label هو الكلمة اللي بتظهر للمستخدم.
 */
enum class CallStatus {
    Safe,
    Suspicious,
    Blocked
}

/*
 أسباب الاشتباه اللي بتظهر في صفحة تفاصيل المكالمة.
 الموديل بيرجّع النوع بس، والصفحة هي اللي بتحدد النص والأيقونة (من strings.xml).
 */
enum class ScamReason {
    Impersonation,      // انتحال شخصية شركة أو بنك
    UrgentMoneyRequest, // طلب فلوس مستعجل
    OtpRequest,         // طلب كود تحقق
    FakePrize,          // عرض جايزة وهمية
    ReportedScam        // مبلّغ عنه كنصب
}

/*
 شكل بيانات المكالمة الواحدة:
 الرقم، آمنة ولا لأ، ووقت المكالمة الحقيقي، وهل اتحظرت، وسبب التصنيف.

 timestamp = وقت المكالمة بالمللي ثانية (نفس الشكل اللي بيرجع من الـ Database أو الـ Server).
 كلمة "2h ago" وعنوان "Today" بيتحسبوا منه تحت، مش متخزنين.
 */
// سمعة الرقم من قاعدة البيانات. الحظر مش منها: هو isBlocked لوحده
enum class Reputation { Safe, Suspicious, Unknown }

enum class CallType { Incoming, Outgoing, Missed }

data class CallRecord(
    val number: String,
    val isSafe: Boolean,
    val timestamp: Long,
    val isBlocked: Boolean = false,
    val reason: String? = null,     // سبب التصنيف (بيظهر تحت المكالمات المشبوهة والمحظورة بس)
    val reasons: List<ScamReason> = emptyList(),   // الأسباب بالتفصيل (صفحة تفاصيل المكالمة)
    val confidence: Int? = null,    // نسبة ثقة الموديل من 0 لـ 100 (null = مش متاحة)
    // المستخدم ضغط "This is not a scam". التحليل الأصلي (الأسباب والثقة) بيفضل محفوظ،
    // والمكالمة بتتعامل كآمنة. وUndo بيشيل العلامة دي ويرجّع التصنيف الأصلي.
    val userMarkedSafe: Boolean = false,
    val reputation: Reputation = Reputation.Unknown,
    val type: CallType = CallType.Incoming,
    val reportCount: Int = 0
)

// بتحسب الحالة من البيانات: المحظورة الأول، بعدين الآمنة (أصلاً أو بقرار المستخدم)، وغير كده مشبوهة
val CallRecord.status: CallStatus
    get() = when {
        isBlocked -> CallStatus.Blocked
        isSafe || userMarkedSafe -> CallStatus.Safe
        else -> CallStatus.Suspicious
    }

// بتحسب المجموعة (Today / Yesterday / ...) من وقت المكالمة
fun CallRecord.group(now: Long = System.currentTimeMillis()): DayGroup = dayGroupOf(timestamp, now)

// بتطلع "منذ كام" زي: Just now / 5m ago / 2h ago / 3 days ago / 1 week ago / 2 months ago
// now بياخد الوقت الحالي، وبنقدر نبعته بإيدينا في الاختبارات.
fun CallRecord.timeAgo(now: Long = System.currentTimeMillis()): String {
    val diff = (now - timestamp).coerceAtLeast(0L)   // لو الوقت في المستقبل بالغلط نعتبره دلوقتي
    val days = diff / DAY_MS
    return when {
        diff < MINUTE_MS -> "Just now"
        diff < HOUR_MS -> "${diff / MINUTE_MS}m ago"
        diff < DAY_MS -> "${diff / HOUR_MS}h ago"
        days == 1L -> "1 day ago"
        days < 7 -> "$days days ago"
        days < 14 -> "1 week ago"
        days < 30 -> "${days / 7} weeks ago"
        days < 60 -> "1 month ago"
        else -> "${days / 30} months ago"
    }
}

// بيانات تجريبية لحد ما نربط التطبيق بالموديل أو الـ Database
val sampleCalls = listOf(
    CallRecord("+20 155 592 5145", true, millisAgo(hours = 2), reputation = Reputation.Safe, type = CallType.Outgoing, reportCount = 0),
    CallRecord(
        "+20 108 084 6306", false, millisAgo(hours = 5), reputation = Reputation.Suspicious, type = CallType.Incoming, reportCount = 12,
        reason = "Possible bank impersonation",
        reasons = listOf(ScamReason.Impersonation, ScamReason.UrgentMoneyRequest, ScamReason.OtpRequest),
        confidence = 85
    ),
    CallRecord("+20 115 565 9984", true, millisAgo(days = 1), reputation = Reputation.Safe, type = CallType.Incoming, reportCount = 0),
    CallRecord(
        "+20 102 406 2506", false, millisAgo(days = 2), reputation = Reputation.Suspicious, type = CallType.Missed, reportCount = 3,
        reason = "Asked for verification code",
        reasons = listOf(ScamReason.OtpRequest),
        confidence = 78
    ),
    CallRecord(
        "+20 127 961 3224", false, millisAgo(days = 3), reputation = Reputation.Suspicious, type = CallType.Incoming, reportCount = 20, isBlocked = true,
        reason = "Reported as scam",
        reasons = listOf(ScamReason.ReportedScam),
        confidence = 91
    ),
    CallRecord("+20 102 218 8728", true, millisAgo(days = 5), reputation = Reputation.Unknown, type = CallType.Outgoing, reportCount = 0),
    CallRecord(
        "+20 106 446 5441", false, millisAgo(days = 7), reputation = Reputation.Suspicious, type = CallType.Incoming, reportCount = 5,
        reason = "Urgent payment request",
        reasons = listOf(ScamReason.UrgentMoneyRequest),
        confidence = 72
    ),
    CallRecord("+20 102 931 2028", true, millisAgo(days = 9), reputation = Reputation.Safe, type = CallType.Missed, reportCount = 0),
    CallRecord("+20 101 901 0517", true, millisAgo(days = 14), reputation = Reputation.Safe, type = CallType.Incoming, reportCount = 0),
    CallRecord(
        "+20 114 370 2202", false, millisAgo(days = 16), reputation = Reputation.Suspicious, type = CallType.Missed, reportCount = 2,
        reason = "Fake prize offer",
        reasons = listOf(ScamReason.FakePrize),
        confidence = 64
    )
)