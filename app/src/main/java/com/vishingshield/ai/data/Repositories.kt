
package com.vishingshield.ai.data

import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.MessageRecord
import com.vishingshield.ai.model.sampleCalls
import com.vishingshield.ai.model.sampleMessages
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/*
 * Data source for the application.
 * Screens and ViewModels interact only with these interfaces.
 * When connecting the model or server, a new implementation
 * can be added without modifying any screen.
 *
 * Fake implementations use sample data for testing.
 */

interface CallsRepository {

    val calls: Flow<List<CallRecord>>

    // All blocked numbers, including numbers manually added by the user.
    val blockedNumbers: Flow<Set<String>>

    // Block or unblock a number.
    suspend fun setBlocked(number: String, blocked: Boolean)

    // Mark a call as safe while preserving its original analysis.
    suspend fun markSafe(number: String)

    // Undo "not a scam" and restore the original classification.
    suspend fun undoMarkSafe(number: String)
}

interface MessagesRepository {
    val messages: Flow<List<MessageRecord>>
}

interface ProtectionRepository {
    val isProtected: Flow<Boolean>

    suspend fun setProtected(value: Boolean)
}

// Fake implementation: stores user choices in memory.
class FakeCallsRepository(
    private val base: List<CallRecord> = sampleCalls
) : CallsRepository {

    private val choices = MutableStateFlow(UserChoices())

    override val calls: Flow<List<CallRecord>> =
        choices.map { currentChoices ->
            base.map(currentChoices::applyTo)
        }

    override val blockedNumbers: Flow<Set<String>> =
        choices.map { currentChoices ->
            currentChoices.blockedNumbers(base)
        }

    override suspend fun setBlocked(
        number: String,
        blocked: Boolean
    ) {
        choices.update { currentChoices ->
            currentChoices.withBlocked(number, blocked)
        }
    }

    override suspend fun markSafe(number: String) {
        choices.update { currentChoices ->
            currentChoices.withMarkedSafe(number)
        }
    }

    override suspend fun undoMarkSafe(number: String) {
        choices.update { currentChoices ->
            currentChoices.withUnmarkedSafe(number)
        }
    }
}

class FakeMessagesRepository(
    private val data: List<MessageRecord> = sampleMessages
) : MessagesRepository {

    override val messages: Flow<List<MessageRecord>> =
        flowOf(data)
}

class FakeProtectionRepository(
    initial: Boolean = true
) : ProtectionRepository {

    private val state = MutableStateFlow(initial)

    override val isProtected: Flow<Boolean> = state

    override suspend fun setProtected(value: Boolean) {
        state.value = value
    }
}
