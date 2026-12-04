package com.slohmaier.shutterpilot.ui

import com.slohmaier.shutterpilot.camera.CameraFailure
import com.slohmaier.shutterpilot.camera.CameraState
import com.slohmaier.shutterpilot.camera.CameraTransport
import com.slohmaier.shutterpilot.camera.CaptureResult
import com.slohmaier.shutterpilot.camera.PreviewFrame
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeTransport : CameraTransport {
        var captureResult: CaptureResult = CaptureResult.Success("IMG_0001.JPG")

        private val _state = MutableStateFlow<CameraState>(CameraState.Disconnected)
        override val state: StateFlow<CameraState> = _state.asStateFlow()

        private val _preview = MutableStateFlow<PreviewFrame?>(null)
        override val preview: StateFlow<PreviewFrame?> = _preview.asStateFlow()

        var connectCount = 0
        var disconnectCount = 0
        var closed = false

        override suspend fun connect() {
            connectCount += 1
            _state.value = CameraState.Ready("Fake")
        }

        override suspend fun disconnect() {
            disconnectCount += 1
            _state.value = CameraState.Disconnected
        }

        override suspend fun capture(): CaptureResult = captureResult

        override fun close() {
            closed = true
        }
    }

    private fun HomeViewModelTest.withViewModel(
        transport: FakeTransport = FakeTransport(),
        block: TestScope.(HomeViewModel, FakeTransport) -> Unit,
    ) = runTest(mainDispatcherRule.testDispatcher.scheduler) {
        block(HomeViewModel { transport }, transport)
    }

    @Test
    fun `startet ohne Kamera`() = withViewModel { viewModel, _ ->
        assertEquals(CameraState.Disconnected, viewModel.state.value)
        assertNull(viewModel.preview.value)
        assertNull(viewModel.lastCapture.value)
    }

    @Test
    fun `verbinden schaltet auf bereit`() = withViewModel { viewModel, transport ->
        viewModel.connect()
        advanceUntilIdle()

        assertEquals(1, transport.connectCount)
        assertEquals(CameraState.Ready("Fake"), viewModel.state.value)
    }

    @Test
    fun `ausloesen meldet den Dateinamen`() = withViewModel { viewModel, _ ->
        viewModel.connect()
        advanceUntilIdle()

        viewModel.capture()
        advanceUntilIdle()

        assertEquals(CaptureResult.Success("IMG_0001.JPG"), viewModel.lastCapture.value)
    }

    @Test
    fun `ausloesen ohne Kamera meldet den Fehler`() = withViewModel { viewModel, transport ->
        transport.captureResult = CaptureResult.Failure(CameraFailure.NOT_FOUND)

        viewModel.capture()
        advanceUntilIdle()

        assertEquals(CaptureResult.Failure(CameraFailure.NOT_FOUND), viewModel.lastCapture.value)
    }

    @Test
    fun `trennen setzt den Zustand zurueck`() = withViewModel { viewModel, transport ->
        viewModel.connect()
        advanceUntilIdle()

        viewModel.disconnect()
        advanceUntilIdle()

        assertEquals(1, transport.disconnectCount)
        assertEquals(CameraState.Disconnected, viewModel.state.value)
    }
}
