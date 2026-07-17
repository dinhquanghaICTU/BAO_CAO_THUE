package com.example.hongocanhapp.data.ble

import android.app.Application
import androidx.lifecycle.AndroidViewModel

class BleViewModel(application: Application) : AndroidViewModel(application) {
    private val manager = BleManager(application.applicationContext)

    val sensorData = manager.sensorData
    val connected = manager.connected
    val relayOn = manager.relayOn
    val connecting = manager.connecting
    val scanning = manager.scanning
    val devices = manager.devices

    fun startScan() = manager.startScan()
    fun stopScan() = manager.stopScan()
    fun connect(address: String) = manager.connect(address)
    fun setRelay(enabled: Boolean) = manager.setRelay(enabled)

    override fun onCleared() {
        manager.close()
        super.onCleared()
    }
}
