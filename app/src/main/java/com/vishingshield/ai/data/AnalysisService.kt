package com.vishingshield.ai.data
import com.vishingshield.ai.ui.theme.AppColors

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

enum class AnalysisError { NoConnection, Timeout, Server }

/* percent = التقدم الكلي: الرفع من 0 لـ 30، التحليل لحد 85، وبعدها التقرير. */
data class AnalysisState(
    val percent: Int = 0,
    val error: AnalysisError? = null,
    val transcript: List<TranscriptSegment> = emptyList(),
    val response: AnalysisResponse? = null
) {
    val done get() = response != null
}

// نقطة الربط مع الـ Backend: اكتبي implementation جديد وبدليه في AnalysisViewModel
interface AnalysisService {
    fun analyze(request: AnalysisRequest): Flow<AnalysisState>
}

// محاكاة لحد ما الـ Backend يجهز: مفيش أي حاجة بتترفع
class SimulatedAnalysisService(private val isOnline: () -> Boolean) : AnalysisService {
    override fun analyze(request: AnalysisRequest): Flow<AnalysisState> = flow {
        for (percent in 0..100) {
            if (!isOnline()) {
                emit(AnalysisState(percent, AnalysisError.NoConnection))
                return@flow
            }
            val heard = demo.transcript.filter { it.at <= (percent - 30) / 55f }
            emit(AnalysisState(percent, transcript = heard, response = demo.takeIf { percent == 100 }))
            delay(100)
        }
    }
}

// بيانات المحاكاة
private val demo = AnalysisResponse(
    score = 82,
    isDemo = true,
    transcript = listOf(
        TranscriptSegment(0.06f, "أهلاً يا فندم، أنا كريم من قسم الأمان في البنك.", FindingType.Impersonation),
        TranscriptSegment(0.23f, "لاحظنا عملية مشبوهة على حسابك.", null),
        TranscriptSegment(0.39f, "عشان نوقفها لازم تتصرف حالاً.", FindingType.Pressure),
        TranscriptSegment(0.63f, "بعتلك كود على الموبايل، قولهولي عشان ألغي التحويل.", FindingType.CodeRequest)
    ),
    findings = listOf(
        Finding(FindingType.Impersonation, "أنا كريم من قسم الأمان في البنك", "Anyone can claim to work at your bank", 0.06f),
        Finding(FindingType.Pressure, "لازم تتصرف حالاً", "Rushing you leaves no time to check", 0.39f),
        Finding(FindingType.CodeRequest, "بعتلك كود على الموبايل، قولهولي", "A bank will never ask for your code", 0.63f)
    )
)