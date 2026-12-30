package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AnalyzerScreen
import com.example.ui.theme.KillerBossTheme
import com.example.viewmodel.AnalyzerViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: AnalyzerViewModel = viewModel()
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      KillerBossTheme(darkTheme = state.darkTheme) {
        AnalyzerScreen(viewModel = viewModel)
      }
    }
  }
}
