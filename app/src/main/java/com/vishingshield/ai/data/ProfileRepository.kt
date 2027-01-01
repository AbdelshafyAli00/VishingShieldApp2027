
package com.vishingshield.ai.data

import com.vishingshield.ai.model.UserProfile
import com.vishingshield.ai.model.sampleProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/*
 * Profile data source.
 * Screens and ViewModels interact with this interface only.
 */
interface ProfileRepository {

    val profile: Flow<UserProfile>

    // Saves profile text information.
    suspend fun update(profile: UserProfile)

    // Saves a new photo URI or removes the photo when null.
    // Returns true on success and false if photo reading fails.
    suspend fun setPhoto(uri: String?): Boolean
}

// In-memory implementation for previews and testing.
class FakeProfileRepository(
    initial: UserProfile = sampleProfile,
    private val photoWorks: Boolean = true
) : ProfileRepository {

    private val state = MutableStateFlow(initial)

    override val profile: Flow<UserProfile> = state

    override suspend fun update(profile: UserProfile) {
        state.update { current ->
            current.copy(
                fullName = profile.fullName,
                phone = profile.phone,
                email = profile.email,
                dateOfBirth = profile.dateOfBirth,
                location = profile.location
            )
        }
    }

    override suspend fun setPhoto(uri: String?): Boolean {
        if (!photoWorks) return false

        state.update { current ->
            current.copy(photoPath = uri)
        }

        return true
    }
}
