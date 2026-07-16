package com.example.hongocanhapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hongocanhapp.ui.theme.HONGOCANHAPPTheme

private val Green = Color(0xFF087F5B)
private val DeepGreen = Color(0xFF075E4B)
private val Mint = Color(0xFFE8F5EF)
private val ScreenBackground = Color(0xFFF4F6F5)
private val MainText = Color(0xFF17332C)
private val SecondaryText = Color(0xFF6D7D78)
private val Orange = Color(0xFFFFA62B)
private val Blue = Color(0xFF3B82F6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HONGOCANHAPPTheme(dynamicColor = false) {
                SmartHomeApp()
            }
        }
    }
}

private enum class Screen { HOME, FAN_SETTINGS }

@Composable
private fun SmartHomeApp() {
    var screen by remember { mutableStateOf(Screen.HOME) }
    var fanEnabled by remember { mutableStateOf(false) }
    var autoMode by remember { mutableStateOf(true) }
    var temperatureThreshold by remember { mutableFloatStateOf(30f) }

    when (screen) {
        Screen.HOME -> HomeScreen(
            temperature = 28.6f,
            humidity = 72f,
            fanEnabled = fanEnabled,
            autoMode = autoMode,
            threshold = temperatureThreshold,
            onFanChanged = { fanEnabled = it },
            onOpenFanSettings = { screen = Screen.FAN_SETTINGS }
        )

        Screen.FAN_SETTINGS -> FanSettingsScreen(
            fanEnabled = fanEnabled,
            autoMode = autoMode,
            threshold = temperatureThreshold,
            onFanChanged = { fanEnabled = it },
            onAutoModeChanged = { autoMode = it },
            onThresholdChanged = { temperatureThreshold = it },
            onBack = { screen = Screen.HOME }
        )
    }
}

@Composable
private fun HomeScreen(
    temperature: Float,
    humidity: Float,
    fanEnabled: Boolean,
    autoMode: Boolean,
    threshold: Float,
    onFanChanged: (Boolean) -> Unit,
    onOpenFanSettings: () -> Unit
) {
    Scaffold(containerColor = ScreenBackground) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
        ) {
            SensorHeader(temperature, humidity)

            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Thiết bị của bạn", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MainText)
                        Text("1 thiết bị đang kết nối", fontSize = 13.sp, color = SecondaryText)
                    }
                    StatusPill("●  Trực tuyến")
                }

                FanControlCard(
                    enabled = fanEnabled,
                    autoMode = autoMode,
                    threshold = threshold,
                    onEnabledChange = onFanChanged,
                    onLongPress = onOpenFanSettings
                )

                Text(
                    "Nhấn giữ thẻ quạt để cài đặt nhiệt độ tự động",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    color = SecondaryText
                )

                Text("Tổng quan hôm nay", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MainText)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard("Nhiệt độ cao nhất", "31.2°C", Orange, Modifier.weight(1f))
                    SummaryCard("Độ ẩm trung bình", "70%", Blue, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SensorHeader(temperature: Float, humidity: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Green, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .statusBarsPadding()
            .padding(horizontal = 22.dp, vertical = 24.dp)
    ) {
        Column {
            Text("Xin chào, Ngọc Anh", color = Color.White, fontSize = 14.sp)
            Text("Không gian của bạn", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Dữ liệu được cập nhật vừa xong", color = Color.White.copy(alpha = .72f), fontSize = 12.sp)
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("NHIỆT ĐỘ", "%.1f°C".format(temperature), "●  Dễ chịu", Orange, Modifier.weight(1f))
                MetricCard("ĐỘ ẨM", "%.0f%%".format(humidity), "●  Bình thường", Blue, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, status: String, accent: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = .14f)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = Color.White.copy(alpha = .75f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(status, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun FanControlCard(
    enabled: Boolean,
    autoMode: Boolean,
    threshold: Float,
    onEnabledChange: (Boolean) -> Unit,
    onLongPress: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = {}, onLongClick = onLongPress),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(if (enabled) Mint else ScreenBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✣", fontSize = 29.sp, color = if (enabled) Green else SecondaryText)
                }
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text("Quạt phòng", color = MainText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(if (enabled) "Đang hoạt động" else "Đang tắt", color = if (enabled) Green else SecondaryText, fontSize = 13.sp)
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onEnabledChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = Green)
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE9EEEC)))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("TỰ ĐỘNG", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Green,
                    modifier = Modifier.background(Mint, RoundedCornerShape(8.dp)).padding(horizontal = 9.dp, vertical = 5.dp))
                Spacer(Modifier.weight(1f))
                Text(
                    if (autoMode) "Bật khi trên ${threshold.toInt()}°C" else "Đã tắt chế độ tự động",
                    fontSize = 12.sp,
                    color = SecondaryText
                )
                Text("  ›", fontSize = 22.sp, color = SecondaryText)
            }
        }
    }
}

@Composable
private fun FanSettingsScreen(
    fanEnabled: Boolean,
    autoMode: Boolean,
    threshold: Float,
    onFanChanged: (Boolean) -> Unit,
    onAutoModeChanged: (Boolean) -> Unit,
    onThresholdChanged: (Float) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(containerColor = ScreenBackground) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = MainText)
                ) { Text("‹", fontSize = 32.sp) }
                Text("Cài đặt quạt", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MainText)
            }

            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(Color.White)) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(52.dp).clip(CircleShape).background(Mint), contentAlignment = Alignment.Center) {
                            Text("✣", fontSize = 29.sp, color = Green)
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                            Text("Quạt phòng", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = MainText)
                            Text(if (fanEnabled) "Đang hoạt động" else "Đang tắt", color = SecondaryText)
                        }
                        Switch(fanEnabled, onFanChanged, colors = SwitchDefaults.colors(checkedTrackColor = Green))
                    }
                }

                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(Color.White)) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Điều khiển tự động", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = MainText)
                                Text("Bật quạt theo nhiệt độ phòng", color = SecondaryText, fontSize = 13.sp)
                            }
                            Switch(autoMode, onAutoModeChanged, colors = SwitchDefaults.colors(checkedTrackColor = Green))
                        }
                        Spacer(Modifier.height(24.dp))
                        Text("BẬT QUẠT KHI NHIỆT ĐỘ TRÊN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                        Text("${threshold.toInt()}°C", fontSize = 38.sp, fontWeight = FontWeight.Bold, color = Green)
                        Slider(
                            value = threshold,
                            onValueChange = onThresholdChanged,
                            valueRange = 20f..40f,
                            steps = 19,
                            enabled = autoMode
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("20°C", color = SecondaryText, fontSize = 12.sp)
                            Text("40°C", color = SecondaryText, fontSize = 12.sp)
                        }
                    }
                }

                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(Mint)) {
                    Text(
                        "Khi nhiệt độ vượt ${threshold.toInt()}°C, quạt sẽ tự động bật. Bạn vẫn có thể điều khiển thủ công bất cứ lúc nào.",
                        modifier = Modifier.padding(16.dp), color = DeepGreen, fontSize = 13.sp
                    )
                }

                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green)
                ) {
                    Text("Lưu cài đặt", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StatusPill(text: String) {
    Text(
        text,
        color = Green,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.background(Mint, RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 6.dp)
    )
}

@Composable
private fun SummaryCard(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.height(12.dp))
            Text(value, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MainText)
            Text(title, fontSize = 12.sp, color = SecondaryText)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomePreview() {
    HONGOCANHAPPTheme(dynamicColor = false) { SmartHomeApp() }
}
