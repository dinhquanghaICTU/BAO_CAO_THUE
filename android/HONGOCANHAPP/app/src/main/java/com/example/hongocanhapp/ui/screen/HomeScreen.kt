package com.example.hongocanhapp.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.hongocanhapp.ui.component.FanControlCard
import com.example.hongocanhapp.ui.component.SensorHeader
import com.example.hongocanhapp.ui.component.StatusPill
import com.example.hongocanhapp.ui.component.SummaryCard
import com.example.hongocanhapp.ui.model.HomeUiState
import com.example.hongocanhapp.ui.theme.AppBackground
import com.example.hongocanhapp.ui.theme.AppBlue
import com.example.hongocanhapp.ui.theme.AppMainText
import com.example.hongocanhapp.ui.theme.AppOrange
import com.example.hongocanhapp.ui.theme.AppSecondaryText

@Composable
fun HomeScreen(
    state: HomeUiState,
    onFanChanged: (Boolean) -> Unit,
    onOpenFanSettings: () -> Unit
) {
    Scaffold(containerColor = AppBackground) { padding ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding)) {
            SensorHeader(state.temperature, state.humidity)
            Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Thiết bị của bạn", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AppMainText)
                        Text("1 thiết bị đang kết nối", fontSize = 13.sp, color = AppSecondaryText)
                    }
                    StatusPill(state.connected)
                }
                FanControlCard(state.fanEnabled, state.autoMode, state.temperatureThreshold, onFanChanged, onOpenFanSettings)
                Text("Nhấn giữ thẻ quạt để cài đặt nhiệt độ tự động", Modifier.fillMaxWidth(), color = AppSecondaryText,
                    fontSize = 12.sp, textAlign = TextAlign.Center)
                Text("Tổng quan hôm nay", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppMainText)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard("Nhiệt độ cao nhất", "31.2°C", AppOrange, Modifier.weight(1f))
                    SummaryCard("Độ ẩm trung bình", "70%", AppBlue, Modifier.weight(1f))
                }
            }
        }
    }
}
