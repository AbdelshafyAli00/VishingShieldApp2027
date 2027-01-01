
package com.vishingshield.ai.data

import com.vishingshield.ai.model.CallRecord

/*
 * User decisions for calls:
 * Block, unblock, "This is not a scam", and Undo.
 *
 * This class has no Android dependencies, so it can be tested on the JVM.
 * Both FakeCallsRepository and DataStoreCallsRepository use this class
 * to ensure consistent behavior.
 *
 * We store phone numbers only, not the calls themselves.
 * The original analysis remains unchanged.
 *
 * blocked   = blocked by the user
 * unblocked = unblocked by the user
 * safe      = marked as "This is not a scam"
 *
 * Important:
 * Marking a call as safe does not modify the stored block decision.
 * While a call is marked safe, it is considered unblocked.
 * Undo removes the safe mark and restores the previous block state.
 */

data class UserChoices(
    val blocked: Set<String> = emptySet(),
    val unblocked: Set<String> = emptySet(),
    val safe: Set<String> = emptySet()
) {

    // Returns all currently blocked numbers.
    fun blockedNumbers(base: List<CallRecord>): Set<String> =
        blocked + base
            .map(::applyTo)
            .filter { it.isBlocked }
            .map { it.number }

    // Block or unblock a number.
    fun withBlocked(
        number: String,
        isBlocked: Boolean
    ): UserChoices =
        if (isBlocked) {
            copy(
                blocked = blocked + number,
                unblocked = unblocked - number,
                safe = safe - number
            )
        } else {
            copy(
                blocked = blocked - number,
                unblocked = unblocked + number
            )
        }

    // "This is not a scam".
    fun withMarkedSafe(number: String): UserChoices =
        copy(safe = safe + number)

    // Undo "not a scam".
    fun withUnmarkedSafe(number: String): UserChoices =
        copy(safe = safe - number)

    // Apply user decisions without modifying the original analysis.
    fun applyTo(call: CallRecord): CallRecord {
        val number = call.number
        val userMarkedSafe = number in safe

        val isBlockedNow = when {
            userMarkedSafe -> false
            number in blocked -> true
            number in unblocked -> false
            else -> call.isBlocked
        }

        return call.copy(
            isBlocked = isBlockedNow,
            userMarkedSafe = userMarkedSafe
        )
    }
}
