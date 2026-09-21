package com.example.hongocanhapp.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.hongocanhapp.data.ble.BleViewModel
import com.example.hongocanhapp.ui.model.HomeUiState
import com.example.hongocanhapp.ui.screen.FanSettingsScreen
import com.example.hongocanhapp.ui.screen.HomeScreen
import com.example.hongocanhapp.ui.screen.ScanDeviceScreen

private enum class Screen { HOME, SCAN, FAN_SETTINGS }

private const val SETTINGS_NAME = "fan_settings"
private const val KEY_AUTO_MODE = "auto_mode"
private const val KEY_TEMPERATURE_THRESHOLD = "temperature_threshold"

@Composable
fun SmartHomeApp(bleViewModel: BleViewModel) {
    val context = LocalContext.current
    val fanSettings = remember(context) {
        context.getSharedPreferences(SETTINGS_NAME, android.content.Context.MODE_PRIVATE)
    }
    val sensor by bleViewModel.sensorData.collectAsState()
    val connected by bleViewModel.connected.collectAsState()
    val relayOn by bleViewModel.relayOn.collectAsState()
    val devices by bleViewModel.devices.collectAsState()
    val scanning by bleViewModel.scanning.collectAsState()
    val connecting by bleViewModel.connecting.collectAsState()

    var screen by remember { mutableStateOf(Screen.HOME) }
    var autoMode by remember { mutableStateOf(fanSettings.getBoolean(KEY_AUTO_MODE, false)) }
    var threshold by remember {
        mutableFloatStateOf(fanSettings.getFloat(KEY_TEMPERATURE_THRESHOLD, 30f))
    }

    fun requiredPermissions(): Array<String> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    fun hasPermissions() = requiredPermissions().all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.all { it }) {
            screen = Screen.SCAN
            bleViewModel.startScan()
        }
    }

    LaunchedEffect(connected) {
        if (connected && screen == Screen.SCAN) screen = Screen.HOME
    }

    // Điều khiển quạt tự động theo nhiệt độ nhận từ ESP32.
    // Dùng độ trễ 1°C để relay không bật/tắt liên tục quanh ngưỡng.
    LaunchedEffect(sensor.temperature, autoMode, threshold, connected, relayOn) {
        if (!connected || !autoMode || sensor.temperature == 0f) return@LaunchedEffect

        when {
            sensor.temperature >= threshold && !relayOn -> bleViewModel.setRelay(true)
            sensor.temperature <= threshold - 1f && relayOn -> bleViewModel.setRelay(false)
        }
    }

    val homeState = HomeUiState(
        temperature = sensor.temperature,
        humidity = sensor.humidity,
        fanEnabled = relayOn,
        autoMode = autoMode,
        temperatureThreshold = threshold,
        connected = connected
    )

    BackHandler(enabled = screen != Screen.HOME) {
        if (screen == Screen.SCAN) bleViewModel.stopScan()
        screen = Screen.HOME
    }

    when (screen) {
        Screen.HOME -> HomeScreen(
            state = homeState,
            onFanChanged = {
                bleViewModel.setRelay(it)
                if (autoMode) {
                    autoMode = false
                    fanSettings.edit().putBoolean(KEY_AUTO_MODE, false).apply()
                }
            },
            onAddDevice = {
                if (hasPermissions()) {
                    screen = Screen.SCAN
                    bleViewModel.startScan()
                } else permissionLauncher.launch(requiredPermissions())
            },
            onOpenFanSettings = { screen = Screen.FAN_SETTINGS }
        )

        Screen.SCAN -> ScanDeviceScreen(
            devices = devices,
            scanning = scanning,
            connecting = connecting,
            onDeviceClick = bleViewModel::connect,
            onScanAgain = bleViewModel::startScan,
            onBack = {
                bleViewModel.stopScan()
                screen = Screen.HOME
            }
        )

        Screen.FAN_SETTINGS -> FanSettingsScreen(
            relayOn, autoMode, threshold,
            onFanChanged = {
                bleViewModel.setRelay(it)
                if (autoMode) {
                    autoMode = false
                    fanSettings.edit().putBoolean(KEY_AUTO_MODE, false).apply()
                }
            },
            onSave = { savedAutoMode, savedThreshold ->
                autoMode = savedAutoMode
                threshold = savedThreshold
                fanSettings.edit()
                    .putBoolean(KEY_AUTO_MODE, savedAutoMode)
                    .putFloat(KEY_TEMPERATURE_THRESHOLD, savedThreshold)
                    .apply()
                screen = Screen.HOME
            },
            onBack = { screen = Screen.HOME }
        )
    }
}
