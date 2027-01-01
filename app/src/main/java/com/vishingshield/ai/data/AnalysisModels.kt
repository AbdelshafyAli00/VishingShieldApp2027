
package com.vishingshield.ai.data

import org.json.JSONArray
import org.json.JSONObject

// Request sent to the analysis API.
data class AnalysisRequest(
    val uri: String
)

// Types of suspicious findings.
enum class FindingType {
    Impersonation,
    Pressure,
    CodeRequest,
    Other
}

// One transcript segment.
// at represents the sentence position in the recording (0.0 to 1.0).
data class TranscriptSegment(
    val at: Float,
    val text: String,
    val type: FindingType? = null
)

// One suspicious finding detected during analysis.
data class Finding(
    val type: FindingType,
    val quote: String,
    val reason: String,
    val at: Float
)

// Complete analysis response.
data class AnalysisResponse(
    val score: Int,
    val transcript: List<TranscriptSegment> = emptyList(),
    val findings: List<Finding> = emptyList(),
    val isDemo: Boolean = false
) {

    // Convert the response into JSON for local history storage.
    fun toJson(): JSONObject = JSONObject()
        .put("score", score)
        .put("isDemo", isDemo)
        .put(
            "transcript",
            JSONArray(
                transcript.map { segment ->
                    JSONObject()
                        .put("at", segment.at.toDouble())
                        .put("text", segment.text)
                        .put("type", segment.type?.name)
                }
            )
        )
        .put(
            "findings",
            JSONArray(
                findings.map { finding ->
                    JSONObject()
                        .put("type", finding.type.name)
                        .put("quote", finding.quote)
                        .put("reason", finding.reason)
                        .put("at", finding.at.toDouble())
                }
            )
        )

    companion object {

        // Restore the response from JSON.
        fun fromJson(o: JSONObject): AnalysisResponse {

            fun <T> readList(
                key: String,
                map: (JSONObject) -> T
            ): List<T> {

                val array = o.optJSONArray(key) ?: return emptyList()

                return buildList {
                    for (index in 0 until array.length()) {
                        val item = array.optJSONObject(index) ?: continue

                        runCatching {
                            add(map(item))
                        }
                    }
                }
            }

            return AnalysisResponse(
                score = o.optInt("score", 0),

                isDemo = o.optBoolean("isDemo", false),

                transcript = readList("transcript") { item ->

                    val type = item.optString("type")
                        .takeIf { it.isNotBlank() && it != "null" }
                        ?.let { value ->
                            runCatching {
                                FindingType.valueOf(value)
                            }.getOrNull()
                        }

                    TranscriptSegment(
                        at = item.optDouble("at", 0.0).toFloat(),
                        text = item.optString("text", ""),
                        type = type
                    )
                },

                findings = readList("findings") { item ->

                    val type = FindingType.valueOf(
                        item.getString("type")
                    )

                    Finding(
                        type = type,
                        quote = item.optString("quote", ""),
                        reason = item.optString("reason", ""),
                        at = item.optDouble("at", 0.0).toFloat()
                    )
                }
            )
        }
    }
}
