package com.vishingshield.ai.data
import com.vishingshield.ai.ui.theme.AppColors

import org.json.JSONArray
import org.json.JSONObject

// نماذج مقترحة، تتظبط على الـ API الفعلي. at = مكان الجملة في التسجيل (من 0 لـ 1)
data class AnalysisRequest(val uri: String)

enum class FindingType { Impersonation, Pressure, CodeRequest, Other }

data class TranscriptSegment(val at: Float, val text: String, val type: FindingType? = null)

data class Finding(val type: FindingType, val quote: String, val reason: String, val at: Float)

data class AnalysisResponse(
    val score: Int,
    val transcript: List<TranscriptSegment> = emptyList(),
    val findings: List<Finding> = emptyList(),
    val isDemo: Boolean = false
) {
    // للحفظ في السجل
    fun toJson(): JSONObject = JSONObject()
        .put("score", score)
        .put("isDemo", isDemo)
        .put("transcript", JSONArray(transcript.map {
            JSONObject().put("at", it.at.toDouble()).put("text", it.text).put("type", it.type?.name)
        }))
        .put("findings", JSONArray(findings.map {
            JSONObject().put("type", it.type.name).put("quote", it.quote)
                .put("reason", it.reason).put("at", it.at.toDouble())
        }))

    companion object {
        fun fromJson(o: JSONObject): AnalysisResponse {
            fun <T> list(key: String, map: (JSONObject) -> T): List<T> {
                val array = o.getJSONArray(key)
                return List(array.length()) { map(array.getJSONObject(it)) }
            }
            return AnalysisResponse(
                score = o.getInt("score"),
                isDemo = o.getBoolean("isDemo"),
                transcript = list("transcript") {
                    TranscriptSegment(
                        it.getDouble("at").toFloat(), it.getString("text"),
                        if (it.has("type")) FindingType.valueOf(it.getString("type")) else null
                    )
                },
                findings = list("findings") {
                    Finding(
                        FindingType.valueOf(it.getString("type")), it.getString("quote"),
                        it.getString("reason"), it.getDouble("at").toFloat()
                    )
                }
            )
        }
    }
}