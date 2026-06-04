package com.smartnutrition.feature.scanner.di

import com.smartnutrition.core.analysis.NutritionAnalysisPipeline
import com.smartnutrition.feature.scanner.ScannerViewModel
import com.smartnutrition.feature.scanner.ocr.MlKitNutritionOcrEngine
import com.smartnutrition.feature.scanner.ocr.NutritionOcrEngine
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val nutritionScannerModule = module {
    single { NutritionAnalysisPipeline() }
    single<NutritionOcrEngine> { MlKitNutritionOcrEngine() }
    viewModel { ScannerViewModel(get(), get(), get()) }
}
