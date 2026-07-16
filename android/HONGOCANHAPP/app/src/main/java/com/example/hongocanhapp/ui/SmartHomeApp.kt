package com.example.hongocanhapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.hongocanhapp.ui.model.HomeUiState
import com.example.hongocanhapp.ui.screen.FanSettingsScreen
import com.example.hongocanhapp.ui.screen.HomeScreen

private enum class Screen { HOME, FAN_SETTINGS }

/**
 * Điểm nối giữa UI và logic ứng dụng.
 * Sau này có ViewModel/BLE thì thay state demo ở đây bằng state từ ViewModel.
 */
@Composable
fun SmartHomeApp() {
    var screen by remember { mutableStateOf(Screen.HOME) }
    var fanEnabled by remember { mutableStateOf(false) }
    var autoMode by remember { mutableStateOf(true) }
    var threshold by remember { mutableFloatStateOf(30f) }

    val homeState = HomeUiState(
        temperature = 28.6f,
        humidity = 72f,
        fanEnabled = fanEnabled,
        autoMode = autoMode,
        temperatureThreshold = threshold
    )

    when (screen) {
        Screen.HOME -> HomeScreen(
            state = homeState,
            onFanChanged = { fanEnabled = it },
            onOpenFanSettings = { screen = Screen.FAN_SETTINGS }
        )

        Screen.FAN_SETTINGS -> FanSettingsScreen(
            fanEnabled = fanEnabled,
            autoMode = autoMode,
            threshold = threshold,
            onFanChanged = { fanEnabled = it },
            onAutoModeChanged = { autoMode = it },
            onThresholdChanged = { threshold = it },
            onBack = { screen = Screen.HOME }
        )
    }
}
