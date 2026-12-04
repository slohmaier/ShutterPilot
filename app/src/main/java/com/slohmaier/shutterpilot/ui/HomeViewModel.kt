package com.slohmaier.shutterpilot.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slohmaier.shutterpilot.camera.CameraState
import com.slohmaier.shutterpilot.camera.CameraTransport
import com.slohmaier.shutterpilot.camera.CaptureResult
import com.slohmaier.shutterpilot.camera.MockCameraTransport
import com.slohmaier.shutterpilot.camera.PreviewFrame
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    transportFactory: (CoroutineScope) -> CameraTransport = { scope -> MockCameraTransport(scope) },
) : ViewModel() {

    private val transport: CameraTransport = transportFactory(viewModelScope)

    val state: StateFlow<CameraState> = transport.state
    val preview: StateFlow<PreviewFrame?> = transport.preview

    private val _lastCapture = MutableStateFlow<CaptureResult?>(null)
    val lastCapture: StateFlow<CaptureResult?> = _lastCapture.asStateFlow()

    fun connect() {
        viewModelScope.launch { transport.connect() }
    }

    fun disconnect() {
        viewModelScope.launch { transport.disconnect() }
    }

    fun capture() {
        viewModelScope.launch { _lastCapture.value = transport.capture() }
    }

    override fun onCleared() {
        transport.close()
        super.onCleared()
    }
}
