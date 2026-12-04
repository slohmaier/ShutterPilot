package com.slohmaier.shutterpilot.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.slohmaier.shutterpilot.R
import com.slohmaier.shutterpilot.camera.CameraFailure
import com.slohmaier.shutterpilot.camera.CameraState
import com.slohmaier.shutterpilot.camera.CaptureResult
import com.slohmaier.shutterpilot.ui.theme.ShutterPilotTheme

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val preview by viewModel.preview.collectAsStateWithLifecycle()
    val lastCapture by viewModel.lastCapture.collectAsStateWithLifecycle()

    HomeContent(
        state = state,
        previewJpeg = preview?.jpeg,
        lastCapture = lastCapture,
        onConnect = viewModel::connect,
        onDisconnect = viewModel::disconnect,
        onCapture = viewModel::capture,
        modifier = modifier,
    )
}

@Composable
fun HomeContent(
    state: CameraState,
    previewJpeg: ByteArray?,
    lastCapture: CaptureResult?,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onCapture: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )

            StatusLine(state = state)

            PreviewArea(
                state = state,
                previewJpeg = previewJpeg,
            )

            CaptureLine(lastCapture = lastCapture)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onCapture,
                    enabled = state is CameraState.Ready,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = stringResource(R.string.action_capture))
                }
                OutlinedButton(
                    onClick = if (state is CameraState.Disconnected) onConnect else onDisconnect,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = if (state is CameraState.Disconnected) {
                            stringResource(R.string.action_connect)
                        } else {
                            stringResource(R.string.action_disconnect)
                        },
                    )
                }
            }

            Text(
                text = stringResource(R.string.home_mock_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatusLine(state: CameraState) {
    Text(
        text = statusText(state),
        style = MaterialTheme.typography.bodyLarge,
        // Live region: TalkBack liest Zustandswechsel von selbst vor.
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun CaptureLine(lastCapture: CaptureResult?) {
    if (lastCapture == null) return
    val text = when (lastCapture) {
        is CaptureResult.Success -> stringResource(R.string.capture_success, lastCapture.fileName)
        is CaptureResult.Failure -> stringResource(
            R.string.capture_failed,
            failureText(lastCapture.failure),
        )
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun PreviewArea(state: CameraState, previewJpeg: ByteArray?) {
    val description = stringResource(
        if (previewJpeg == null) R.string.preview_none else R.string.preview_active,
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        val bitmap = remember(previewJpeg) {
            previewJpeg?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
        }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Image(
                painter = painterResource(R.drawable.placeholder_camera),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(32.dp),
            )
        }
        if (state is CameraState.Connecting) {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun statusText(state: CameraState): String = when (state) {
    CameraState.Disconnected -> stringResource(R.string.status_disconnected)
    CameraState.Connecting -> stringResource(R.string.status_connecting)
    is CameraState.Ready -> stringResource(R.string.status_ready, state.model)
    is CameraState.Capturing -> stringResource(R.string.status_capturing)
    is CameraState.Failed -> stringResource(R.string.status_failed, failureText(state.failure))
}

@Composable
private fun failureText(failure: CameraFailure): String = when (failure) {
    CameraFailure.NOT_FOUND -> stringResource(R.string.failure_not_found)
    CameraFailure.BUSY -> stringResource(R.string.failure_busy)
    CameraFailure.TIMEOUT -> stringResource(R.string.failure_timeout)
    CameraFailure.UNSUPPORTED -> stringResource(R.string.failure_unsupported)
    CameraFailure.UNKNOWN -> stringResource(R.string.failure_unknown)
}

@Preview(showBackground = true)
@Composable
private fun HomeContentDisconnectedPreview() {
    ShutterPilotTheme {
        HomeContent(
            state = CameraState.Disconnected,
            previewJpeg = null,
            lastCapture = null,
            onConnect = {},
            onDisconnect = {},
            onCapture = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentReadyPreview() {
    ShutterPilotTheme {
        HomeContent(
            state = CameraState.Ready("Mock SX740 HS"),
            previewJpeg = null,
            lastCapture = CaptureResult.Success("IMG_0001.JPG"),
            onConnect = {},
            onDisconnect = {},
            onCapture = {},
        )
    }
}
