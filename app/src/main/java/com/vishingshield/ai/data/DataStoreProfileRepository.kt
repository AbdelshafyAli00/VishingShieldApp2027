package com.vishingshield.ai.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vishingshield.ai.model.UserProfile
import com.vishingshield.ai.model.emptyProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/*
 نسخة بتحفظ بيانات البروفايل جوه الموبايل (DataStore)، فبتفضل زي ما هي بعد قفل التطبيق.
 الصورة بتتنسخ جوه ملفات التطبيق (مش بنعتمد على رابط الصورة الأصلي لأنه بيتلغي).
 أول مرة (مفيش حاجة محفوظة) بنعرض emptyProfile. لو المستخدم مسح خانة بتتحفظ فاضية.
 */
internal val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(name = "profile")

class DataStoreProfileRepository(context: Context) : ProfileRepository {

    private val appContext = context.applicationContext
    private val dataStore = appContext.profileDataStore

    private object Keys {
        val FULL_NAME = stringPreferencesKey("full_name")
        val PHONE = stringPreferencesKey("phone")
        val EMAIL = stringPreferencesKey("email")
        val DATE_OF_BIRTH = stringPreferencesKey("date_of_birth")
        val LOCATION = stringPreferencesKey("location")
        val PHOTO_PATH = stringPreferencesKey("photo_path")
    }

    private val safeData: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    override val profile: Flow<UserProfile> = safeData.map { prefs ->
        UserProfile(
            fullName = prefs[Keys.FULL_NAME] ?: emptyProfile.fullName,
            phone = prefs[Keys.PHONE] ?: emptyProfile.phone,
            email = prefs[Keys.EMAIL] ?: emptyProfile.email,
            // لو مفيش قيمة محفوظة نستخدم الافتراضية، ولو محفوظة فاضية يبقى المستخدم مسحها
            dateOfBirth = (prefs[Keys.DATE_OF_BIRTH] ?: emptyProfile.dateOfBirth.orEmpty()).ifBlank { null },
            location = (prefs[Keys.LOCATION] ?: emptyProfile.location.orEmpty()).ifBlank { null },
            photoPath = prefs[Keys.PHOTO_PATH]?.takeIf { File(it).exists() }
        )
    }

    override suspend fun update(profile: UserProfile) {
        dataStore.edit { prefs ->
            prefs[Keys.FULL_NAME] = profile.fullName
            prefs[Keys.PHONE] = profile.phone
            prefs[Keys.EMAIL] = profile.email
            prefs[Keys.DATE_OF_BIRTH] = profile.dateOfBirth.orEmpty()
            prefs[Keys.LOCATION] = profile.location.orEmpty()
        }
    }

    override suspend fun setPhoto(uri: String?): Boolean {
        val oldPath = runCatching { safeData.first()[Keys.PHOTO_PATH] }.getOrNull()

        val newPath: String? = if (uri == null) {
            null
        } else {
            // لو النسخ فشل نسيب الصورة القديمة زي ما هي
            withContext(Dispatchers.IO) { copyPhoto(Uri.parse(uri)) } ?: return false
        }

        dataStore.edit { prefs ->
            if (newPath == null) prefs.remove(Keys.PHOTO_PATH) else prefs[Keys.PHOTO_PATH] = newPath
        }
        if (oldPath != null) withContext(Dispatchers.IO) { File(oldPath).delete() }
        return true
    }

    // بينسخ الصورة لملف جديد باسم مختلف كل مرة (فالصفحة تعرف إن الصورة اتغيرت)
    private fun copyPhoto(uri: Uri): String? {
        val file = File(appContext.filesDir, "profile_photo_${System.currentTimeMillis()}.jpg")
        return try {
            val input = appContext.contentResolver.openInputStream(uri) ?: return null
            input.use { source -> file.outputStream().use { source.copyTo(it) } }
            file.absolutePath
        } catch (e: IOException) {
            file.delete()
            null
        } catch (e: SecurityException) {
            // الصلاحية على الصورة اتسحبت قبل ما ننسخها: نتجاهل الاختيار بدل ما التطبيق يقفل
            file.delete()
            null
        }
    }
}