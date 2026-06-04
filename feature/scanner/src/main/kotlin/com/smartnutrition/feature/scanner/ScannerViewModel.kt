package com.smartnutrition.feature.scanner

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartnutrition.core.analysis.NutritionAnalysisPipeline
import com.smartnutrition.core.model.AppLanguage
import com.smartnutrition.core.model.ScanResult
import com.smartnutrition.feature.scanner.ocr.NutritionOcrEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed class ScannerUiState {
    data object Preview : ScannerUiState()
    data object Analyzing : ScannerUiState()
    data class ResultUi(val scan: ScanResult) : ScannerUiState()
    data class ErrorUi(val message: String) : ScannerUiState()
}

class ScannerViewModel(
    private val pipeline: NutritionAnalysisPipeline,
    private val ocrEngine: NutritionOcrEngine,
    application: Application,
) : ViewModel() {

    private val appLanguage = AppLanguage.fromLanguageTag(
        application.resources.configuration.locales[0].language,
    )
    private val analysisFailedMessage = application.getString(R.string.analysis_failed)

    private val _uiState = MutableStateFlow<ScannerUiState>(ScannerUiState.Preview)
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    fun analyzeCapturedPhoto(bitmap: Bitmap, jpegFile: File) {
        viewModelScope.launch {
            _uiState.value = ScannerUiState.Analyzing
            jpegFile.delete()
            runCatching {
                val text = ocrEngine.recognizeText(bitmap)
                pipeline.analyze(text, appLanguage)
            }.onSuccess { result ->
                _uiState.value = ScannerUiState.ResultUi(result)
            }.onFailure {
                _uiState.value = ScannerUiState.ErrorUi(analysisFailedMessage)
            }
        }
    }

    fun showError(message: String) {
        _uiState.value = ScannerUiState.ErrorUi(message)
    }

    fun backToPreview() {
        _uiState.value = ScannerUiState.Preview
    }
}
