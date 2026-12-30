package com.vishingshield.ai.data

import com.vishingshield.ai.model.CallRecord

/*
 ============================================================
 قرارات المستخدم على المكالمات (حظر / فك حظر / "This is not a scam" / Undo).
 كلاس عادي من غير أي حاجة من Android، فبنقدر نختبره على الـ JVM.

 النسخة التجريبية (FakeCallsRepository) ونسخة الحفظ على الموبايل (DataStoreCallsRepository)
 الاتنين بيستخدموا الكلاس ده، فمستحيل يتصرفوا بشكل مختلف.

 بنخزن أرقام بس، مش المكالمات نفسها (التحليل الأصلي بيفضل زي ما هو):
   blocked   = المستخدم حظرها
   unblocked = المستخدم فك حظرها (حتى لو كانت محظورة أصلاً)
   safe      = المستخدم ضغط "مش نصب"

 قاعدة مهمة: "مش نصب" ما بتلمسش الحظر المخزن. بس طول ما المكالمة "آمنة بقرار المستخدم"
 بنعتبرها مش محظورة، فلما Undo يشيل العلامة، حالة الحظر القديمة بترجع زي ما كانت بالظبط
 (محظورة من الأصل بترجع محظورة).
 ============================================================
 */
data class UserChoices(
    val blocked: Set<String> = emptySet(),
    val unblocked: Set<String> = emptySet(),
    val safe: Set<String> = emptySet()
) {

    // حظر أو فك حظر. لو المكالمة كانت "آمنة بقرار المستخدم" وحظرها، نشيل علامة الأمان
    // (المستخدم غيّر رأيه)، فتبقى محظورة وتصنيفها الأصلي ظاهر.
    // المحظور فعلياً: اختيارات المستخدم + المحظور أصلاً اللي ما اتفكش
    fun blockedNumbers(base: List<CallRecord>): Set<String> =
        blocked + base.map(::applyTo).filter { it.isBlocked }.map { it.number }

    fun withBlocked(number: String, isBlocked: Boolean): UserChoices =
        if (isBlocked) {
            copy(blocked = blocked + number, unblocked = unblocked - number, safe = safe - number)
        } else {
            copy(blocked = blocked - number, unblocked = unblocked + number)
        }

    // "This is not a scam"
    fun withMarkedSafe(number: String): UserChoices = copy(safe = safe + number)

    // Undo "not a scam": بيرجّع التصنيف الأصلي وحالة الحظر اللي كانت قبلها
    fun withUnmarkedSafe(number: String): UserChoices = copy(safe = safe - number)

    // بتطبق القرارات فوق المكالمة الأصلية. التحليل (الأسباب والثقة) ما بيتلمسش أبداً.
    fun applyTo(call: CallRecord): CallRecord {
        val number = call.number
        val userMarkedSafe = number in safe
        val isBlockedNow = when {
            userMarkedSafe -> false                 // "مش نصب" بتفك الحظر طول ما هي سارية
            number in blocked -> true
            number in unblocked -> false
            else -> call.isBlocked                  // الحالة الأصلية
        }
        return call.copy(isBlocked = isBlockedNow, userMarkedSafe = userMarkedSafe)
    }
}