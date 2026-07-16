package com.example.hongocanhapp.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hongocanhapp.data.ble.BleDeviceInfo
import com.example.hongocanhapp.ui.theme.AppBackground
import com.example.hongocanhapp.ui.theme.AppGreen
import com.example.hongocanhapp.ui.theme.AppMainText
import com.example.hongocanhapp.ui.theme.AppMint
import com.example.hongocanhapp.ui.theme.AppSecondaryText

@Composable
fun ScanDeviceScreen(
    devices: List<BleDeviceInfo>,
    scanning: Boolean,
    connecting: Boolean,
    onDeviceClick: (String) -> Unit,
    onScanAgain: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(containerColor = AppBackground) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).statusBarsPadding().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onBack, colors = ButtonDefaults.buttonColors(Color.Transparent, contentColor = AppMainText)) {
                    Text("‹", fontSize = 32.sp)
                }
                Column {
                    Text("Thêm thiết bị", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AppMainText)
                    Text("Chọn ESP32 ở gần để kết nối", fontSize = 13.sp, color = AppSecondaryText)
                }
            }

            when {
                connecting -> CenterStatus(true, "Đang kết nối…")
                devices.isEmpty() -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    if (scanning) CircularProgressIndicator(color = AppGreen)
                    Text(if (scanning) "Đang tìm thiết bị BLE ở gần…" else "Không tìm thấy thiết bị",
                        Modifier.padding(16.dp), color = AppMainText, textAlign = TextAlign.Center)
                    if (!scanning) Button(onClick = onScanAgain, colors = ButtonDefaults.buttonColors(AppGreen)) { Text("Quét lại") }
                }
                else -> {
                    Text("THIẾT BỊ TÌM THẤY", Modifier.padding(top = 24.dp, bottom = 10.dp),
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AppSecondaryText)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(devices, key = { it.address }) { device ->
                            Card(Modifier.fillMaxWidth().clickable { onDeviceClick(device.address) },
                                shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color.White)) {
                                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Card(shape = CircleShape, colors = CardDefaults.cardColors(AppMint)) {
                                        Text("⌁", Modifier.padding(16.dp), fontSize = 22.sp, color = AppGreen)
                                    }
                                    Column(Modifier.padding(start = 14.dp)) {
                                        Text(device.name, fontWeight = FontWeight.Bold, color = AppMainText)
                                        Text(device.address, fontSize = 12.sp, color = AppSecondaryText)
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text("Kết nối  ›", color = AppGreen, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CenterStatus(progress: Boolean, message: String) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        if (progress) CircularProgressIndicator(color = AppGreen)
        Text(message, Modifier.padding(top = 16.dp), color = AppMainText)
    }
}
