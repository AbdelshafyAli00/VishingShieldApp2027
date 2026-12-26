package com.vishingshield.ai.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 مسح بيانات المستخدم كلها من الموبايل (زرار Delete my data في Privacy and security).
 بيمسح البروفايل وصورته، وقرارات المكالمات (الحظر و"مش نصب")، وإعدادات الحماية
 وإعدادات الفحص، فكل حاجة بترجع لقيمتها الأولى.
 المكالمات والرسايل التجريبية مش بتاعة المستخدم، فمش بتتمسح.
 */
interface DataResetRepository {
    suspend fun deleteAll()
}

// النسخة التجريبية (للـ Preview): مفيش حاجة محفوظة أصلاً
class FakeDataResetRepository : DataResetRepository {
    override suspend fun deleteAll() = Unit
}

class DataStoreDataResetRepository(context: Context) : DataResetRepository {

    // applicationContext عشان منحتفظش بـ Activity في الذاكرة
    private val appContext = context.applicationContext

    override suspend fun deleteAll() {
        // نفس نسخ DataStore اللي بتستخدمها الـ Repositories (مينفعش نعمل نسخة تانية بنفس الاسم)
        appContext.profileDataStore.edit { it.clear() }
        appContext.callsDataStore.edit { it.clear() }
        appContext.settingsDataStore.edit { it.clear() }
        appContext.detectionDataStore.edit { it.clear() }
        appContext.reportsDataStore.edit { it.clear() }

        // صور البروفايل المنسوخة جوه ملفات التطبيق
        withContext(Dispatchers.IO) {
            appContext.filesDir
                .listFiles { file -> file.name.startsWith("profile_photo_") }
                ?.forEach { it.delete() }
        }
    }
}