package com.slohmaier.shutterpilot.camera

import kotlinx.coroutines.flow.StateFlow

/** Warum eine Aktion nicht geklappt hat, ohne fertigen Text: die Oberfläche
 *  übersetzt in eine lokalisierte Meldung. */
enum class CameraFailure {
    NOT_FOUND,
    BUSY,
    TIMEOUT,
    UNSUPPORTED,
    UNKNOWN,
}

sealed interface CameraState {
    data object Disconnected : CameraState
    data object Connecting : CameraState
    data class Ready(val model: String) : CameraState
    data class Capturing(val model: String) : CameraState
    data class Failed(val failure: CameraFailure) : CameraState
}

/** Ein Liveview-Bild als JPEG, so wie libgphoto2 es liefert. */
class PreviewFrame(val jpeg: ByteArray)

sealed interface CaptureResult {
    data class Success(val fileName: String) : CaptureResult
    data class Failure(val failure: CameraFailure) : CaptureResult
}

/**
 * Abstraktion über die Kamera-Anbindung. Die Oberfläche kennt nur diese
 * Schnittstelle, damit die erste Fassung mit einer Mock-Kamera läuft und die
 * echte Anbindung (libgphoto2 über USB oder eine Brücke über HTTP) später
 * dahinter getauscht werden kann.
 */
interface CameraTransport {
    val state: StateFlow<CameraState>

    /** Letztes Liveview-Bild, null solange keine Vorschau läuft. */
    val preview: StateFlow<PreviewFrame?>

    suspend fun connect()

    suspend fun disconnect()

    suspend fun capture(): CaptureResult

    /** Gibt Ressourcen frei, wird beim Ende des ViewModels aufgerufen. */
    fun close()
}
