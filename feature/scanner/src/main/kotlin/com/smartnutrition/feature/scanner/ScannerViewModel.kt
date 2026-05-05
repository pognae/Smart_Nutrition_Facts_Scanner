package com.smartnutrition.feature.scanner

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartnutrition.core.analysis.NutritionAnalysisPipeline
import com.smartnutrition.core.model.ScanResult
import com.smartnutrition.feature.scanner.ocr.NutritionOcrEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ScannerUiState {
    data object Preview : ScannerUiState()
    data object Analyzing : ScannerUiState()
    data class ResultUi(val scan: ScanResult) : ScannerUiState()
    data class ErrorUi(val message: String) : ScannerUiState()
}

class ScannerViewModel(
    private val pipeline: NutritionAnalysisPipeline,
    private val ocrEngine: NutritionOcrEngine,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScannerUiState>(ScannerUiState.Preview)
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    fun analyzeFrame(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = ScannerUiState.Analyzing
            runCatching {
                val text = ocrEngine.recognizeText(bitmap)
                pipeline.analyze(text)
            }.onSuccess { result ->
                _uiState.value = ScannerUiState.ResultUi(result)
            }.onFailure { e ->
                _uiState.value = ScannerUiState.ErrorUi(e.message ?: "분석 실패")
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
