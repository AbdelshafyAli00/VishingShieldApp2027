package com.vishingshield.ai.model
import com.vishingshield.ai.ui.theme.AppColors

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/*
 بيانات صفحة البروفايل. الحقول اللي ممكن تكون فاضية (null) بتظهر في الصفحة كدعوة للإضافة
 (زي "Add date of birth").
 dateOfBirth بيتخزن بالشكل ده "2000-05-21" (ISO)، والصفحة بتعرضه "May 21, 2000".
 photoPath = مكان الصورة جوه ملفات التطبيق (null = مفيش صورة، فبنعرض الحروف الأولى).
 */
data class UserProfile(
    val fullName: String,
    val phone: String,
    val email: String,
    val dateOfBirth: String? = null,
    val location: String? = null,
    val photoPath: String? = null
)

// الحرفين الأولين من الاسم (بيظهروا في دايرة الصورة): "Ahmed Mohamed" -> "AM"
val UserProfile.initials: String
    get() = fullName.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }

// "2000-05-21" -> "May 21, 2000" (لو الشكل مش مفهوم بيرجّعه زي ما هو)
fun formatBirthDate(iso: String?): String? {
    if (iso.isNullOrBlank()) return null
    return runCatching {
        LocalDate.parse(iso).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    }.getOrDefault(iso)
}

// بروفايل فاضي: ده اللي بيظهر في أول تشغيل وبعد "Delete my data" (الصفحات بتعرض "Add your name" وهكذا)
val emptyProfile = UserProfile(
    fullName = "",
    phone = "",
    email = ""
)

// بيانات تجريبية للـ Preview بس (مش بتظهر للمستخدم)
val sampleProfile = UserProfile(
    fullName = "Ahmed Mohamed",
    phone = "+20 128 875 3506",
    email = "ahmed.mo34@gmail.com",
    dateOfBirth = null,
    location = "Cairo, Egypt"
)