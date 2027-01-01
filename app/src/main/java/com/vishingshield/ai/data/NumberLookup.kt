
package com.vishingshield.ai.data

import com.vishingshield.ai.model.Reputation

data class NumberInfo(
    val reputation: Reputation,
    val reportCount: Int,
    val name: String? = null
)

// The only integration point with the API.
// null means the number was not found in the database.
fun interface NumberLookup {
    suspend fun lookup(number: String): NumberInfo?
}

object NumberLookupProvider {

    // Empty database for now.
    // Replace this implementation when the real API is ready.
    val instance: NumberLookup = NumberLookup {
        null
    }
}
