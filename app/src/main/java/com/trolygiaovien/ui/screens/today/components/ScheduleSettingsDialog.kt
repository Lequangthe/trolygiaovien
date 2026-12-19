package com.trolygiaovien.ui.screens.today.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trolygiaovien.data.repository.ScheduleSettingsConfig

@Composable
fun ScheduleSettingsDialog(
    initialConfig: ScheduleSettingsConfig = ScheduleSettingsConfig(),
    onDismiss: () -> Unit,
    onSaveConfig: (ScheduleSettingsConfig) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var isPersistentNotification by remember { mutableStateOf(initialConfig.isPersistentNotificationEnabled) }
    var startDateText by remember { mutableStateOf(initialConfig.startDate) }
    var endDateText by remember { mutableStateOf(initialConfig.endDate) }
    var week1AnchorDate by remember { mutableStateOf(initialConfig.week1AnchorDate) }

    val morningTimes = remember {
        mutableStateListOf<Pair<String, String>>().apply {
            addAll(initialConfig.morningTimes)
        }
    }

    val afternoonTimes = remember {
        mutableStateListOf<Pair<String, String>>().apply {
            addAll(initialConfig.afternoonTimes)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "⚙️ Cài đặt Lịch dạy",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                // ---------------- KHỐI 1: LỊCH DẠY THƯỜNG TRỰC ----------------
                Text(
                    text = "Lịch dạy thường trực",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hiển thị lịch dạy thường trực",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Switch(
                                checked = isPersistentNotification,
                                onCheckedChange = { isPersistentNotification = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
                            )
                        }
                        Text(
                            text = "Hiển thị tiết hiện tại, tiết tiếp theo và thời gian còn lại trên màn hình khóa / thanh thông báo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                Toast.makeText(context, "Đã thiết lập hiển thị thông báo!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Thiết lập hiển thị thông báo")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ---------------- KHỐI 2: MỐC NĂM HỌC ----------------
                Text(
                    text = "Mốc năm học",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = startDateText,
                    onValueChange = { startDateText = it },
                    label = { Text("Ngày bắt đầu năm học") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = endDateText,
                    onValueChange = { endDateText = it },
                    label = { Text("Ngày kết thúc năm học") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = week1AnchorDate,
                    onValueChange = { week1AnchorDate = it },
                    label = { Text("Thứ Hai của tuần 1") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    singleLine = true
                )
                Text(
                    text = "Thứ Hai tuần 1 được tự tính từ ngày bắt đầu năm học và vẫn có thể chỉnh lại.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ---------------- KHỐI 3: GIỜ HỌC THEO ĐƠN VỊ ----------------
                Text(
                    text = "Giờ học theo đơn vị",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))

                // BUỔI SÁNG
                Text(
                    text = "☀️ Buổi sáng (${morningTimes.size} Tiết)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))

                morningTimes.forEachIndexed { idx, timePair ->
                    var start by remember(idx) { mutableStateOf(timePair.first) }
                    var end by remember(idx) { mutableStateOf(timePair.second) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tiết ${idx + 1}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(52.dp)
                        )
                        OutlinedTextField(
                            value = start,
                            onValueChange = {
                                start = it
                                morningTimes[idx] = it to end
                            },
                            label = { Text("Bắt đầu") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        OutlinedTextField(
                            value = end,
                            onValueChange = {
                                end = it
                                morningTimes[idx] = start to it
                            },
                            label = { Text("Kết thúc") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        IconButton(
                            onClick = {
                                if (morningTimes.size > 1) {
                                    morningTimes.removeAt(idx)
                                }
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Xóa tiết", tint = Color.Red.copy(alpha = 0.7f))
                        }
                    }
                }

                TextButton(
                    onClick = {
                        val lastEnd = morningTimes.lastOrNull()?.second ?: "10:30"
                        morningTimes.add(lastEnd to "11:10")
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Thêm tiết Sáng")
                }

                Spacer(modifier = Modifier.height(12.dp))

                // BUỔI CHIỀU
                Text(
                    text = "🌆 Buổi chiều (${afternoonTimes.size} Tiết)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))

                afternoonTimes.forEachIndexed { idx, timePair ->
                    var start by remember(idx) { mutableStateOf(timePair.first) }
                    var end by remember(idx) { mutableStateOf(timePair.second) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tiết ${idx + 2}", // Afternoon usually starts at Period 2
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(52.dp)
                        )
                        OutlinedTextField(
                            value = start,
                            onValueChange = {
                                start = it
                                afternoonTimes[idx] = it to end
                            },
                            label = { Text("Bắt đầu") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        OutlinedTextField(
                            value = end,
                            onValueChange = {
                                end = it
                                afternoonTimes[idx] = start to it
                            },
                            label = { Text("Kết thúc") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        IconButton(
                            onClick = {
                                if (afternoonTimes.size > 1) {
                                    afternoonTimes.removeAt(idx)
                                }
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Xóa tiết", tint = Color.Red.copy(alpha = 0.7f))
                        }
                    }
                }

                TextButton(
                    onClick = {
                        val lastEnd = afternoonTimes.lastOrNull()?.second ?: "16:10"
                        afternoonTimes.add(lastEnd to "16:45")
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Thêm tiết Chiều")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = ScheduleSettingsConfig(
                        isPersistentNotificationEnabled = isPersistentNotification,
                        startDate = startDateText,
                        endDate = endDateText,
                        week1AnchorDate = week1AnchorDate,
                        morningPeriodCount = morningTimes.size,
                        afternoonPeriodCount = afternoonTimes.size,
                        morningTimes = morningTimes.toList(),
                        afternoonTimes = afternoonTimes.toList()
                    )
                    onSaveConfig(updated)
                    Toast.makeText(context, "Đã lưu cài đặt lịch dạy (${morningTimes.size} tiết sáng, ${afternoonTimes.size} tiết chiều)!", Toast.LENGTH_LONG).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Lưu cài đặt")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
