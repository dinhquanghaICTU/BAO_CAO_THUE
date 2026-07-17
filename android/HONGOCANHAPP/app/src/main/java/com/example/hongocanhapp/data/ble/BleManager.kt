package com.example.hongocanhapp.data.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.hongocanhapp.data.model.SensorData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.util.UUID

data class BleDeviceInfo(val name: String, val address: String)

class BleManager(private val context: Context) {
    companion object {
        private const val TAG = "BleManager"
        val SERVICE_UUID: UUID = UUID.fromString("6E400001-B5A3-F393-E0A9-E50E24DCCA9E")
        val RX_UUID: UUID = UUID.fromString("6E400002-B5A3-F393-E0A9-E50E24DCCA9E")
        val TX_UUID: UUID = UUID.fromString("6E400003-B5A3-F393-E0A9-E50E24DCCA9E")
        val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805F9B34FB")
    }

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val foundDevices = mutableMapOf<String, BluetoothDevice>()
    private val handler = Handler(Looper.getMainLooper())
    private val stopScanTask = Runnable { stopScan() }
    private var bluetoothGatt: BluetoothGatt? = null
    private var rxCharacteristic: BluetoothGattCharacteristic? = null

    private val _sensorData = MutableStateFlow(SensorData())
    val sensorData: StateFlow<SensorData> = _sensorData.asStateFlow()

    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected.asStateFlow()

    private val _relayOn = MutableStateFlow(false)
    val relayOn: StateFlow<Boolean> = _relayOn.asStateFlow()

    private val _connecting = MutableStateFlow(false)
    val connecting: StateFlow<Boolean> = _connecting.asStateFlow()

    private val _scanning = MutableStateFlow(false)
    val scanning: StateFlow<Boolean> = _scanning.asStateFlow()

    private val _devices = MutableStateFlow<List<BleDeviceInfo>>(emptyList())
    val devices: StateFlow<List<BleDeviceInfo>> = _devices.asStateFlow()

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val name = result.scanRecord?.deviceName
                ?: result.device.name
                ?: "Thiết bị không tên"

            foundDevices[result.device.address] = result.device
            val currentDevices = _devices.value.associateBy { it.address }.toMutableMap()
            currentDevices[result.device.address] = BleDeviceInfo(name, result.device.address)
            _devices.value = currentDevices.values.sortedWith(
                compareBy<BleDeviceInfo> { it.name == "Thiết bị không tên" }
                    .thenBy { it.name.lowercase() }
            )
        }

        override fun onScanFailed(errorCode: Int) {
            _scanning.value = false
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED) {
                Log.d(TAG, "GATT connected, requesting MTU")
                if (!gatt.requestMtu(128)) {
                    gatt.discoverServices()
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                Log.d(TAG, "GATT disconnected, status=$status")
                _connected.value = false
                _connecting.value = false
                rxCharacteristic = null
                gatt.close()
            }
        }

        @SuppressLint("MissingPermission")
        override fun onMtuChanged(gatt: BluetoothGatt, mtu: Int, status: Int) {
            Log.d(TAG, "MTU changed: mtu=$mtu status=$status")
            gatt.discoverServices()
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                _connecting.value = false
                return
            }

            val service = gatt.getService(SERVICE_UUID) ?: run {
                _connecting.value = false
                return
            }
            val txCharacteristic = service.getCharacteristic(TX_UUID) ?: run {
                _connecting.value = false
                return
            }
            rxCharacteristic = service.getCharacteristic(RX_UUID)
            if (rxCharacteristic == null || !enableNotification(gatt, txCharacteristic)) {
                Log.e(TAG, "Không thể bật notification hoặc không tìm thấy RX")
                _connecting.value = false
            }
        }

        override fun onDescriptorWrite(gatt: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            if (descriptor.uuid != CCCD_UUID) return

            val subscribed = status == BluetoothGatt.GATT_SUCCESS
            Log.d(TAG, "CCCD subscription result: status=$status subscribed=$subscribed")
            _connected.value = subscribed
            _connecting.value = false
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) = handleNotification(value)

        @Deprecated("Callback dành cho Android cũ")
        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            @Suppress("DEPRECATION")
            handleNotification(characteristic.value)
        }
    }

    private fun handleNotification(value: ByteArray) {
        val text = value.toString(Charsets.UTF_8).trim()
        Log.d(TAG, "Notification (${value.size} bytes): $text")
        if (!text.startsWith("{")) {
            when (text) {
                "RELAY_ON" -> _relayOn.value = true
                "RELAY_OFF" -> _relayOn.value = false
                else -> Log.d(TAG, "Notification không xác định: $text")
            }
            return
        }

        runCatching {
            val json = JSONObject(text)
            _sensorData.value = SensorData(
                temperature = json.optDouble("temperature", 0.0).toFloat(),
                humidity = json.optDouble("humidity", 0.0).toFloat()
            )
        }.onFailure { Log.e(TAG, "JSON không đầy đủ/hợp lệ: $text", it) }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        val scanner = bluetoothManager.adapter?.bluetoothLeScanner ?: return
        foundDevices.clear()
        _devices.value = emptyList()
        _scanning.value = true
        scanner.startScan(scanCallback)
        handler.removeCallbacks(stopScanTask)
        handler.postDelayed(stopScanTask, 10_000)
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        bluetoothManager.adapter?.bluetoothLeScanner?.stopScan(scanCallback)
        handler.removeCallbacks(stopScanTask)
        _scanning.value = false
    }

    @SuppressLint("MissingPermission")
    fun connect(address: String) {
        val device = foundDevices[address] ?: return
        stopScan()
        _connecting.value = true
        bluetoothGatt?.close()
        bluetoothGatt = device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
    }

    @SuppressLint("MissingPermission")
    fun setRelay(enabled: Boolean) {
        val gatt = bluetoothGatt ?: return
        val characteristic = rxCharacteristic ?: return
        val data = (if (enabled) "RELAY_ON" else "RELAY_OFF").toByteArray()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gatt.writeCharacteristic(characteristic, data, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT)
        } else {
            @Suppress("DEPRECATION")
            characteristic.value = data
            @Suppress("DEPRECATION")
            gatt.writeCharacteristic(characteristic)
        }
    }

    @SuppressLint("MissingPermission")
    private fun enableNotification(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic): Boolean {
        if (!gatt.setCharacteristicNotification(characteristic, true)) {
            Log.e(TAG, "setCharacteristicNotification() thất bại")
            return false
        }

        val descriptor = characteristic.getDescriptor(CCCD_UUID) ?: run {
            Log.e(TAG, "Không tìm thấy CCCD 0x2902")
            return false
        }

        val started = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gatt.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE) == BluetoothGatt.GATT_SUCCESS
        } else {
            @Suppress("DEPRECATION")
            descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
            @Suppress("DEPRECATION")
            gatt.writeDescriptor(descriptor)
        }
        Log.d(TAG, "Bắt đầu ghi CCCD: $started")
        return started
    }

    @SuppressLint("MissingPermission")
    fun close() {
        stopScan()
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
    }
}
