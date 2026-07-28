package com.example.hongocanhapp.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hongocanhapp.ui.component.FanIcon
import com.example.hongocanhapp.ui.theme.AppBackground
import com.example.hongocanhapp.ui.theme.AppDeepGreen
import com.example.hongocanhapp.ui.theme.AppGreen
import com.example.hongocanhapp.ui.theme.AppMainText
import com.example.hongocanhapp.ui.theme.AppMint
import com.example.hongocanhapp.ui.theme.AppSecondaryText

@Composable
fun FanSettingsScreen(
    fanEnabled: Boolean,
    autoMode: Boolean,
    threshold: Float,
    onFanChanged: (Boolean) -> Unit,
    onSave: (autoMode: Boolean, threshold: Float) -> Unit,
    onBack: () -> Unit
) {
    var draftAutoMode by remember(autoMode) { mutableStateOf(autoMode) }
    var draftThreshold by remember(threshold) { mutableFloatStateOf(threshold) }

    Scaffold(containerColor = AppBackground) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onBack, colors = ButtonDefaults.buttonColors(Color.Transparent, contentColor = AppMainText)) { Text("‹", fontSize = 32.sp) }
                Text("Cài đặt quạt", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = AppMainText)
            }
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(Color.White)) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        FanIcon(fanEnabled)
                        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                            Text("Quạt phòng", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = AppMainText)
                            Text(if (fanEnabled) "Đang hoạt động" else "Đang tắt", color = AppSecondaryText)
                        }
                        Switch(fanEnabled, onFanChanged, colors = SwitchDefaults.colors(checkedTrackColor = AppGreen))
                    }
                }
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(Color.White)) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Điều khiển tự động", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = AppMainText)
                                Text("Bật quạt theo nhiệt độ phòng", color = AppSecondaryText, fontSize = 13.sp)
                            }
                            Switch(draftAutoMode, { draftAutoMode = it }, colors = SwitchDefaults.colors(checkedTrackColor = AppGreen))
                        }
                        Spacer(Modifier.height(24.dp))
                        Text("BẬT QUẠT KHI NHIỆT ĐỘ TRÊN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AppSecondaryText)
                        Text("${draftThreshold.toInt()}°C", fontSize = 38.sp, fontWeight = FontWeight.Bold, color = AppGreen)
                        Slider(draftThreshold, { draftThreshold = it }, valueRange = 20f..40f, steps = 19, enabled = draftAutoMode)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("20°C", color = AppSecondaryText, fontSize = 12.sp)
                            Text("40°C", color = AppSecondaryText, fontSize = 12.sp)
                        }
                    }
                }
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(AppMint)) {
                    Text("Khi nhiệt độ vượt ${draftThreshold.toInt()}°C, quạt sẽ tự động bật. Bạn vẫn có thể điều khiển thủ công bất cứ lúc nào.",
                        Modifier.padding(16.dp), color = AppDeepGreen, fontSize = 13.sp)
                }
                Button(onClick = { onSave(draftAutoMode, draftThreshold) }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(AppGreen)) { Text("Lưu cài đặt", fontWeight = FontWeight.Bold) }
            }
        }
    }
}
