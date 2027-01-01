
package com.vishingshield.ai.ui.screens.recording

import android.app.Application
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vishingshield.ai.data.AnalysisRequest
import com.vishingshield.ai.data.AnalysisService
import com.vishingshield.ai.data.AnalysisState
import com.vishingshield.ai.data.SimulatedAnalysisService
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Keeps the analysis running across screen rotation
// to prevent uploading the same recording more than once.
class AnalysisViewModel(
    application: Application
) : AndroidViewModel(application) {

    // Replace with RealAnalysisService(api) when the real API is connected.
    private val service: AnalysisService =
        SimulatedAnalysisService(::isOnline)

    private val _state = MutableStateFlow(AnalysisState())
    val state = _state.asStateFlow()

    private var job: Job? = null

    fun start(uri: String) {
        if (job != null) return

        job = viewModelScope.launch {
            service.analyze(
                AnalysisRequest(uri)
            ).collect {
                _state.value = it
            }
        }
    }

    fun retry(uri: String) {
        reset()
        start(uri)
    }

    fun reset() {
        job?.cancel()
        job = null
        _state.value = AnalysisState()
    }

    private fun isOnline(): Boolean {
        val manager = getApplication<Application>()
            .getSystemService(
                ConnectivityManager::class.java
            )

        val capabilities = manager.getNetworkCapabilities(
            manager.activeNetwork
        )

        return capabilities?.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) == true
    }
}
