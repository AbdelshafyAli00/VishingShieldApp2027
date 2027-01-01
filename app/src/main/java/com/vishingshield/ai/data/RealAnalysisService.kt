
package com.vishingshield.ai.data

import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow

// API layer: an implementation can be added when the endpoints are defined.
interface AnalysisApi {

    // Both progress values range from 0 to 100.
    suspend fun analyze(
        request: AnalysisRequest,
        onUploadProgress: (Int) -> Unit,
        onAnalysisProgress: (Int) -> Unit
    ): AnalysisResponse
}

class RealAnalysisService(
    private val api: AnalysisApi
) : AnalysisService {

    override fun analyze(request: AnalysisRequest): Flow<AnalysisState> =
        channelFlow {
            var percent = 0

            try {
                send(AnalysisState(percent))

                // Upload: 0–30%, analysis: 30–85%.
                fun report(value: Int) {
                    percent = maxOf(percent, value)
                    trySend(AnalysisState(percent))
                }

                val response = api.analyze(
                    request = request,
                    onUploadProgress = { progress ->
                        report(progress.coerceIn(0, 100) * 30 / 100)
                    },
                    onAnalysisProgress = { progress ->
                        report(30 + progress.coerceIn(0, 100) * 55 / 100)
                    }
                )

                send(
                    AnalysisState(
                        100,
                        transcript = response.transcript,
                        response = response
                    )
                )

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
