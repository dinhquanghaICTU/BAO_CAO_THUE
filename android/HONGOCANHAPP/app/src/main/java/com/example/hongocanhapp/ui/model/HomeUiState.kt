package com.example.hongocanhapp.ui.model

/** Dữ liệu UI cần để vẽ màn hình chính, không chứa logic BLE. */
data class HomeUiState(
    val temperature: Float = 0f,
    val humidity: Float = 0f,
    val fanEnabled: Boolean = false,
    val autoMode: Boolean = false,
    val temperatureThreshold: Float = 30f,
    val connected: Boolean = true
)
