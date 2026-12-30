package com.vishingshield.ai.data

import com.vishingshield.ai.model.Reputation

data class NumberInfo(
    val reputation: Reputation,
    val reportCount: Int,
    val name: String? = null
)

// مكان الربط الوحيد مع الـ API: null معناها الرقم مش موجود في قاعدة البيانات
fun interface NumberLookup {
    suspend fun lookup(number: String): NumberInfo?
}

object NumberLookupProvider {
    // قاعدة البيانات فاضية حالياً. لما الـ API يجهز بدّلي السطر ده بالـ implementation الحقيقي
    val instance: NumberLookup = NumberLookup { null }
}