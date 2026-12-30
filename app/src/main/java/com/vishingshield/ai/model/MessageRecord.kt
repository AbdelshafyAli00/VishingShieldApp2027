package com.vishingshield.ai.model
import com.vishingshield.ai.ui.theme.AppColors
/*
 نوع الرسالة: بيحدد الأيقونة واللون، وهل تتحسب "Security Alert".
 لو ضفتي نوع جديد، ضيفيه هنا وفي MessageListItem (شكله) بس.
 */
enum class MessageType {
    SuspiciousNumber,   // رقم مشبوه
    NumberUpdate,       // تحديث سمعة أو بلاغ أو حظر (معلومة مش تحذير)
    Analysis,      // نتايج تحليل التسجيلات
    Protection,    // حالة فحص الأرقام
    Privacy        // تذكيرات الخصوصية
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
    MessageRecord("m1", "Suspicious Number Identified", "A number in your history is marked suspicious.", millisAgo(minutes = 2), MessageType.SuspiciousNumber),
    MessageRecord("m3", "Analysis Completed", "Your recording analysis result is ready.", millisAgo(hours = 1), MessageType.Analysis),
    MessageRecord("m4", "Call History Checking Active", "Number checking is turned on.", millisAgo(hours = 3), MessageType.Protection),
    MessageRecord("m5", "Number Reputation Updated", "The reputation of a number has changed.", millisAgo(days = 1), MessageType.NumberUpdate, isRead = true),
    MessageRecord("m6", "Number Report Saved", "Your report was saved on this phone.", millisAgo(days = 2), MessageType.NumberUpdate, isRead = true),
    MessageRecord("m7", "Number Added to Blocked List", "The number is on your blocked list in the app.", millisAgo(days = 3), MessageType.NumberUpdate, isRead = true),
    MessageRecord("m8", "Privacy Reminder", "Review how Vishing Shield handles your data.", millisAgo(days = 4), MessageType.Privacy, isRead = true)
)