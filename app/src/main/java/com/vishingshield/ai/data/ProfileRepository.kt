package com.vishingshield.ai.data

import com.vishingshield.ai.model.UserProfile
import com.vishingshield.ai.model.sampleProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/*
 مصدر بيانات البروفايل. الشاشات والـ ViewModel بيتعاملوا مع الـ interface ده بس،
 فلما نربط حساب حقيقي (Server / Login) نكتب implementation جديد من غير ما نلمس أي شاشة.
 */
interface ProfileRepository {
    val profile: Flow<UserProfile>

    // بيحفظ البيانات النصية (الاسم والرقم والإيميل وتاريخ الميلاد والمكان). الصورة ليها دالة لوحدها.
    suspend fun update(profile: UserProfile)

    // بيحفظ صورة جديدة (uri من اختيار الصور) أو بيمسحها لو null.
    // بيرجّع true لو نجح، وfalse لو الصورة ماتقراش (والصورة القديمة بتفضل زي ما هي).
    suspend fun setPhoto(uri: String?): Boolean
}

// النسخة التجريبية (في الذاكرة بس)، بتستخدم في الاختبارات
class FakeProfileRepository(
    initial: UserProfile = sampleProfile,
    private val photoWorks: Boolean = true      // false = نحاكي فشل قراءة الصورة
) : ProfileRepository {
    private val state = MutableStateFlow(initial)
    override val profile: Flow<UserProfile> = state

    override suspend fun update(profile: UserProfile) {
        state.update { it.copy(
            fullName = profile.fullName,
            phone = profile.phone,
            email = profile.email,
            dateOfBirth = profile.dateOfBirth,
            location = profile.location
        ) }
    }

    override suspend fun setPhoto(uri: String?): Boolean {
        if (!photoWorks) return false
        state.update { it.copy(photoPath = uri) }
        return true
    }
}