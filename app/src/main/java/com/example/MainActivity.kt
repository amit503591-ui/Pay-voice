package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppThemeMode
import com.example.ui.ChimePayRoot
import com.example.ui.ChimePayViewModel
import com.example.ui.theme.ChimePayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val chimePayApp = application as ChimePayApp
        setContent {
            val vm: ChimePayViewModel = viewModel(
                factory = ChimePayViewModel.Factory(
                    application = chimePayApp,
                    container = chimePayApp.container,
                ),
            )
            val settings by vm.settings.collectAsStateWithLifecycle()
            val darkTheme = when (AppThemeMode.fromId(settings.themeMode)) {
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            ChimePayTheme(darkTheme = darkTheme) {
                ChimePayRoot(viewModel = vm)
            }
        }
    }
}
