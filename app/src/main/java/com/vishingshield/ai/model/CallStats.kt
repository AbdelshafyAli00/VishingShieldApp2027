
package com.vishingshield.ai.model

// Number statistics: each phone number is counted only once.
data class CallStats(
    val checked: Int = 0,
    val suspicious: Int = 0,
    val blocked: Int = 0
)

fun List<CallRecord>.stats(): CallStats = CallStats(
    checked = map { it.number }
        .distinct()
        .size,

    suspicious = filter {
        it.reputation == Reputation.Suspicious
    }
        .map { it.number }
        .distinct()
        .size,

    blocked = filter {
        it.isBlocked
    }
        .map { it.number }
        .distinct()
        .size
)
