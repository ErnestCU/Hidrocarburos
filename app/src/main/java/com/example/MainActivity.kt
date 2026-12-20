package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import com.example.ui.ViscosityAppScreen
import com.example.ui.ViscosityViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.sync.SyncWorker

class MainActivity : ComponentActivity() {
  private val viewModel: ViscosityViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    // Schedule periodic cloud synchronization tasks on application launch
    try {
        SyncWorker.schedule(applicationContext)
    } catch (e: Exception) {
        android.util.Log.e("MainActivity", "Error scheduling SyncWorker: ", e)
    }

    setContent {
      val uiState = viewModel.uiState.collectAsState().value
      val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
      val darkTheme = when (uiState.userSelectedDarkMode) {
          true -> true
          false -> false
          null -> systemDark
      }
      MyApplicationTheme(darkTheme = darkTheme) {
        ViscosityAppScreen(
          viewModel = viewModel,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}
