package com.vishingshield.ai.model
/*
 نوع الرسالة: بيحدد الأيقونة واللون، وهل تتحسب "Security Alert".
 لو ضفتي نوع جديد، ضيفيه هنا وفي MessageListItem (شكله) بس.
 */
enum class MessageType(val isSecurityAlert: Boolean) {
    SuspiciousCall(isSecurityAlert = true),   // مكالمة مشبوهة اتكشفت
    Protection(isSecurityAlert = false),      // حالة الحماية (شغالة / اتقفلت)
    Privacy(isSecurityAlert = false)          // تذكيرات الخصوصية
}

/*
 شكل بيانات الرسالة الواحدة (إشعار من التطبيق لليوزر):
 id = معرّف ثابت للرسالة (من الـ Server أو الـ Database)، عشان نعرف نعلّمها "مقروءة" ونحدّث القائمة صح.
 timestamp = وقت الرسالة بالمللي ثانية، و"2 min ago" و"Today" بيتحسبوا منه.
 */
data class MessageRecord(
    val id: String,
    val title: String,
    val body: String,
    val timestamp: Long,
    val type: MessageType,
    val isRead: Boolean = false
)

// بتحسب المجموعة (Today / Yesterday / ...) من وقت الرسالة
fun MessageRecord.group(now: Long = System.currentTimeMillis()): DayGroup = dayGroupOf(timestamp, now)

// بتطلع الوقت بالشكل اللي في التصميم: Just now / 2 min ago / 1 hour ago / Yesterday / 3 days ago ...
fun MessageRecord.timeLabel(now: Long = System.currentTimeMillis()): String {
    val diff = (now - timestamp).coerceAtLeast(0L)
    val days = diff / DAY_MS
    return when {
        diff < MINUTE_MS -> "Just now"
        diff < HOUR_MS -> "${diff / MINUTE_MS} min ago"
        group(now) == DayGroup.Yesterday -> "Yesterday"   // تحت عنوان Yesterday نكتب Yesterday
        diff < DAY_MS -> {
            val hours = diff / HOUR_MS
            if (hours == 1L) "1 hour ago" else "$hours hours ago"
        }
        days < 7 -> "$days days ago"
        days < 14 -> "1 week ago"
        days < 30 -> "${days / 7} weeks ago"
        days < 60 -> "1 month ago"
        else -> "${days / 30} months ago"
    }
}

// بيانات تجريبية لحد ما نربط التطبيق بالموديل أو الـ Server
val sampleMessages = listOf(
    MessageRecord(
        id = "m1",
        title = "Suspicious Call Detected",
        body = "A call showed potential scam indicators.",
        timestamp = millisAgo(minutes = 2),
        type = MessageType.SuspiciousCall
    ),
    MessageRecord(
        id = "m2",
        title = "Protection Is Active",
        body = "Your protection settings are enabled.",
        timestamp = millisAgo(hours = 1),
        type = MessageType.Protection
    ),
    MessageRecord(
        id = "m3",
        title = "Privacy Reminder",
        body = "Review how Vishing Shield handles your data.",
        timestamp = millisAgo(days = 1),
        type = MessageType.Privacy,
        isRead = true
    )
)
