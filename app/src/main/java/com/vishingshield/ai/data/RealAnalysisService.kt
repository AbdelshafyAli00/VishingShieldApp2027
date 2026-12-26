package com.vishingshield.ai.data
import com.vishingshield.ai.ui.theme.AppColors

import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow

// طبقة الـ API: يتكتب لها implementation لما الـ endpoints تتحدد
interface AnalysisApi {
    // الاتنين من 0 لـ 100. onAnalysisProgress بيتنادى لو الـ Backend بيبعت حالة التحليل
    suspend fun analyze(
        request: AnalysisRequest,
        onUploadProgress: (Int) -> Unit,
        onAnalysisProgress: (Int) -> Unit
    ): AnalysisResponse
}

class RealAnalysisService(private val api: AnalysisApi) : AnalysisService {
    override fun analyze(request: AnalysisRequest): Flow<AnalysisState> = channelFlow {
        var percent = 0
        try {
            send(AnalysisState(percent))
            // الرفع من 0 لـ 30، والتحليل من 30 لـ 85
            fun report(value: Int) {
                percent = maxOf(percent, value)
                trySend(AnalysisState(percent))
            }
            val response = api.analyze(
                request,
                onUploadProgress = { report(it.coerceIn(0, 100) * 30 / 100) },
                onAnalysisProgress = { report(30 + it.coerceIn(0, 100) * 55 / 100) }
            )
            send(AnalysisState(100, transcript = response.transcript, response = response))
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            send(AnalysisState(percent, AnalysisError.Timeout))
        } catch (e: IOException) {
            send(AnalysisState(percent, AnalysisError.NoConnection))
        } catch (e: Exception) {
            send(AnalysisState(percent, AnalysisError.Server))
        }
    }
}