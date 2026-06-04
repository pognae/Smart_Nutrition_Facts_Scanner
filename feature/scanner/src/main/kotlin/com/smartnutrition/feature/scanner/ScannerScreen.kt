package com.smartnutrition.feature.scanner

import android.Manifest
import android.graphics.BitmapFactory
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.smartnutrition.core.designsystem.theme.SnfColors
import com.smartnutrition.core.model.ParseConfidence
import com.smartnutrition.feature.scanner.R
import org.koin.androidx.compose.koinViewModel
import java.io.File
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun NutritionScannerRoute(
    modifier: Modifier = Modifier,
    viewModel: ScannerViewModel = koinViewModel(),
) {
    val camPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    val captureExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose { captureExecutor.shutdown() }
    }

    LaunchedEffect(camPermission.status.isGranted, previewViewRef, lifecycleOwner) {
        val pv = previewViewRef
        if (!camPermission.status.isGranted || pv == null) return@LaunchedEffect
        val provider = context.getCameraProviderSuspending()
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(pv.surfaceProvider) }
        val capture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()
        imageCapture = capture
        provider.unbindAll()
        provider.bindToLifecycle(
            lifecycleOwner,
            CameraSelector.DEFAULT_BACK_CAMERA,
            preview,
            capture,
        )
    }

    LaunchedEffect(camPermission.status.isGranted) {
        if (!camPermission.status.isGranted) {
            camPermission.launchPermissionRequest()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        when {
            !camPermission.status.isGranted -> {
                PermissionRequired(
                    onRequest = { camPermission.launchPermissionRequest() },
                )
            }

            else -> {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            previewViewRef = this
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.scanner_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
                    Button(
                        onClick = {
                            val ic = imageCapture ?: return@Button
                            val file = File(context.cacheDir, "snf_${System.currentTimeMillis()}.jpg")
                            ic.takePicture(
                                ImageCapture.OutputFileOptions.Builder(file).build(),
                                captureExecutor,
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                        val bmp = BitmapFactory.decodeFile(file.absolutePath)
                                        mainExecutor.execute {
                                            if (bmp != null) {
                                                viewModel.analyzeCapturedPhoto(bmp, file)
                                            } else {
                                                file.delete()
                                                viewModel.showError(
                                                    context.getString(R.string.capture_decode_error),
                                                )
                                            }
                                        }
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        mainExecutor.execute {
                                            viewModel.showError(
                                                exception.message
                                                    ?: context.getString(R.string.capture_failed),
                                            )
                                        }
                                    }
                                },
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state !is ScannerUiState.Analyzing && imageCapture != null,
                    ) {
                        Text(stringResource(R.string.scanner_analyze))
                    }
                }

                if (state is ScannerUiState.Analyzing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text(stringResource(R.string.scanner_analyzing))
                        }
                    }
                }

                when (val s = state) {
                    is ScannerUiState.ResultUi -> {
                        ResultDialog(
                            scan = s.scan,
                            onDismiss = { viewModel.backToPreview() },
                            onRetry = { viewModel.backToPreview() },
                        )
                    }

                    is ScannerUiState.ErrorUi -> {
                        AlertDialog(
                            onDismissRequest = { viewModel.backToPreview() },
                            confirmButton = {
                                TextButton(onClick = { viewModel.backToPreview() }) {
                                    Text(stringResource(R.string.result_close))
                                }
                            },
                            title = { Text(stringResource(R.string.scanner_title)) },
                            text = { Text(s.message) },
                        )
                    }

                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun PermissionRequired(onRequest: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.scanner_permission_rationale),
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRequest) {
            Text(stringResource(R.string.scanner_request_permission))
        }
    }
}

@Composable
private fun ResultDialog(
    scan: com.smartnutrition.core.model.ScanResult,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
) {
    val labelFound = scan.isNutritionLabelFound
    val scoreColor = when {
        scan.health.score >= 80 -> SnfColors.ScoreHigh
        scan.health.score >= 50 -> SnfColors.ScoreMid
        else -> SnfColors.ScoreLow
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onRetry) {
                Text(stringResource(R.string.result_retry))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.result_close))
            }
        },
        title = { Text(stringResource(R.string.result_health_score)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        if (labelFound) {
                            Text(
                                text = "${scan.health.score} · ${scan.health.label}",
                                style = MaterialTheme.typography.headlineLarge,
                                color = scoreColor,
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.result_label_not_found),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.result_label_not_found_hint),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                if (labelFound) {
                    Text(
                        text = stringResource(R.string.result_nutrients),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(formatNutrients(scan))
                    Text(
                        text = stringResource(R.string.result_ocr_confidence) + ": " + confidenceLabel(scan.parseConfidence),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.score_factors),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    scan.health.factors.forEach { f ->
                        Text(
                            text = "• ${f.name}: ${f.detail}",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun confidenceLabel(c: ParseConfidence): String = when (c) {
    ParseConfidence.High -> stringResource(R.string.conf_high)
    ParseConfidence.Partial -> stringResource(R.string.conf_partial)
    ParseConfidence.Low -> stringResource(R.string.conf_low)
}

@Composable
private fun formatNutrients(scan: com.smartnutrition.core.model.ScanResult): String {
    val n = scan.nutrients
    val cal = n.caloriesKcal?.let { String.format("%.0f", it) } ?: stringResource(R.string.value_unknown)
    val sug = n.sugarG?.let { String.format("%.1f", it) } ?: stringResource(R.string.value_unknown)
    val na = n.sodiumMg?.let { String.format("%.0f", it) } ?: stringResource(R.string.value_unknown)
    return buildString {
        append(stringResource(R.string.nutrient_calories, cal))
        append("\n")
        append(stringResource(R.string.nutrient_sugar, sug))
        append("\n")
        append(stringResource(R.string.nutrient_sodium, na))
    }
}

private suspend fun android.content.Context.getCameraProviderSuspending(): ProcessCameraProvider {
    val future = ProcessCameraProvider.getInstance(this)
    return suspendCoroutine { cont ->
        future.addListener(
            { cont.resume(future.get()) },
            ContextCompat.getMainExecutor(this),
        )
    }
}
