package com.slohmaier.shutterpilot.camera

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import java.io.ByteArrayOutputStream
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Platzhalter-Anbindung für die Entwicklung: verhält sich wie eine Kamera,
 * liefert aber selbst erzeugte Bilder. Existiert, damit Oberfläche, Ansagen und
 * Auslöseverhalten ohne Kamera geprüft werden können.
 */
class MockCameraTransport(
    private val scope: CoroutineScope,
    private val model: String = "Mock SX740 HS",
    private val frameIntervalMs: Long = 250,
    private val frameRenderer: (Int) -> ByteArray = ::renderMockFrame,
) : CameraTransport {

    private val _state = MutableStateFlow<CameraState>(CameraState.Disconnected)
    override val state: StateFlow<CameraState> = _state.asStateFlow()

    private val _preview = MutableStateFlow<PreviewFrame?>(null)
    override val preview: StateFlow<PreviewFrame?> = _preview.asStateFlow()

    private var previewJob: Job? = null
    private var frameIndex = 0
    private var captureIndex = 0

    override suspend fun connect() {
        if (_state.value is CameraState.Ready || _state.value is CameraState.Capturing) return
        _state.value = CameraState.Connecting
        delay(600)
        _state.value = CameraState.Ready(model)
        startPreview()
    }

    override suspend fun disconnect() {
        previewJob?.cancel()
        previewJob = null
        _preview.value = null
        _state.value = CameraState.Disconnected
    }

    override suspend fun capture(): CaptureResult {
        val current = _state.value
        if (current !is CameraState.Ready) {
            return CaptureResult.Failure(CameraFailure.NOT_FOUND)
        }
        _state.value = CameraState.Capturing(model)
        delay(350)
        captureIndex += 1
        _state.value = CameraState.Ready(model)
        return CaptureResult.Success(String.format(Locale.ROOT, "IMG_%04d.JPG", captureIndex))
    }

    override fun close() {
        previewJob?.cancel()
        previewJob = null
    }

    private fun startPreview() {
        previewJob?.cancel()
        previewJob = scope.launch {
            while (isActive) {
                _preview.value = PreviewFrame(frameRenderer(frameIndex))
                frameIndex += 1
                delay(frameIntervalMs)
            }
        }
    }

}

/**
 * Zeichnet ein Testbild. Getrennt von der Klasse, damit Unit-Tests eine eigene
 * Zeichenfunktion einsetzen können und keinen Android-Grafikstack brauchen.
 */
fun renderMockFrame(index: Int): ByteArray {
    val width = 640
    val height = 360
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(Color.rgb(0x1A, 0x23, 0x30))

    val accent = Paint().apply {
        color = Color.rgb(0xE2, 0xEB, 0xFC)
        style = Paint.Style.FILL
    }
    val thin = Paint().apply {
        color = Color.rgb(0xB4, 0xC2, 0xD8)
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    // Wandernder Balken, damit Bewegung im Bild sichtbar und im Test messbar ist.
    val offset = (index * 24) % (width - 160)
    canvas.drawRect(offset.toFloat(), height * 0.55f, offset + 160f, height * 0.75f, accent)

    // Rasterlinien als Anhaltspunkt für die Bildaufteilung.
    for (step in 1..2) {
        val y = height * step / 3f
        canvas.drawLine(0f, y, width.toFloat(), y, thin)
    }

    val label = Paint().apply {
        color = Color.rgb(0xE2, 0xEB, 0xFC)
        textSize = 32f
        isAntiAlias = true
    }
    // Technische Kennzeichnung, kein uebersetzbarer Benutzertext.
    canvas.drawText("MOCK", 24f, 56f, label)

    val out = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
    bitmap.recycle()
    return out.toByteArray()
}

