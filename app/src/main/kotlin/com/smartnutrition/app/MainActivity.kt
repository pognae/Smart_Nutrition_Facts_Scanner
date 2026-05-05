package com.smartnutrition.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.smartnutrition.core.designsystem.theme.SmartNutritionTheme
import com.smartnutrition.feature.scanner.NutritionScannerRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartNutritionTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NutritionScannerRoute()
                }
            }
        }
    }
}
