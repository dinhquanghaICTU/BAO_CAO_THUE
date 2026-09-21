package com.example.hongocanhapp.ui.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hongocanhapp.ui.theme.AppBackground
import com.example.hongocanhapp.ui.theme.AppBlue
import com.example.hongocanhapp.ui.theme.AppGreen
import com.example.hongocanhapp.ui.theme.AppMainText
import com.example.hongocanhapp.ui.theme.AppMint
import com.example.hongocanhapp.ui.theme.AppOrange
import com.example.hongocanhapp.ui.theme.AppSecondaryText

@Composable
fun SensorHeader(temperature: Float, humidity: Float) {
    Box(
        Modifier.fillMaxWidth()
            .background(AppGreen, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .statusBarsPadding().padding(horizontal = 22.dp, vertical = 24.dp)
    ) {
        Column {
            Text("Xin chào, Ngọc Anh", color = Color.White, fontSize = 14.sp)
            Text("Không gian của bạn", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Dữ liệu được cập nhật vừa xong", color = Color.White.copy(alpha = .72f), fontSize = 12.sp)
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("NHIỆT ĐỘ", "%.1f°C".format(temperature), "●  Dễ chịu", AppOrange, Modifier.weight(1f))
                MetricCard("ĐỘ ẨM", "%.0f%%".format(humidity), "●  Bình thường", AppBlue, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, status: String, accent: Color, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(Color.White.copy(alpha = .14f)), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = Color.White.copy(alpha = .75f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(status, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FanControlCard(
    enabled: Boolean,
    autoMode: Boolean,
    threshold: Float,
    onEnabledChange: (Boolean) -> Unit,
    onLongPress: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth().combinedClickable(onClick = onLongPress, onLongClick = onLongPress),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FanIcon(enabled)
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text("Quạt phòng", color = AppMainText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(if (enabled) "Đang hoạt động" else "Đang tắt", color = if (enabled) AppGreen else AppSecondaryText, fontSize = 13.sp)
                }
                Switch(enabled, onEnabledChange, colors = SwitchDefaults.colors(checkedTrackColor = AppGreen))
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE9EEEC)))
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onLongPress() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (autoMode) "TỰ ĐỘNG" else "THỦ CÔNG",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (autoMode) AppGreen else AppSecondaryText,
                    modifier = Modifier
                        .background(if (autoMode) AppMint else Color(0xFFF0F2F1), RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                )
                Spacer(Modifier.weight(1f))
                Text(if (autoMode) "Bật khi trên ${threshold.toInt()}°C" else "Đã tắt tự động", fontSize = 12.sp, color = AppSecondaryText)
                Text("  ›", fontSize = 22.sp, color = AppSecondaryText)
            }
        }
    }
}

@Composable
fun FanIcon(enabled: Boolean = true) {
    Box(
        Modifier.size(52.dp).clip(CircleShape).background(if (enabled) AppMint else AppBackground),
        contentAlignment = Alignment.Center
    ) { Text("✣", fontSize = 29.sp, color = if (enabled) AppGreen else AppSecondaryText) }
}

@Composable
fun StatusPill(connected: Boolean) {
    Text(
        if (connected) "●  Trực tuyến" else "●  Ngoại tuyến",
        color = if (connected) AppGreen else AppSecondaryText,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.background(AppMint, RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 6.dp)
    )
}

@Composable
fun SummaryCard(title: String, value: String, accent: Color, modifier: Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.height(12.dp))
            Text(value, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = AppMainText)
            Text(title, fontSize = 12.sp, color = AppSecondaryText)
        }
    }
}
