package com.trolygiaovien.ui.screens.today.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trolygiaovien.data.repository.DailyPeriodItem
import com.trolygiaovien.ui.theme.ErrorRed
import com.trolygiaovien.ui.theme.InfoBlue
import com.trolygiaovien.ui.theme.PurplePrimary

@Composable
fun PeriodActionDialog(
    item: DailyPeriodItem,
    onDismiss: () -> Unit,
    onEditTopic: (String) -> Unit,
    onMarkCancelled: () -> Unit,
    onSwapPeriod: (customSubject: String, customTopic: String) -> Unit,
    onResetOriginal: () -> Unit
) {
    var actionType by remember { mutableStateOf("MENU") } // "MENU", "EDIT_TOPIC", "SWAP"
    var topicText by remember { mutableStateOf(item.topicName) }
    var swapSubjectText by remember { mutableStateOf(item.subjectName) }
    var swapTopicText by remember { mutableStateOf(item.topicName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Thao tác Tiết ${item.periodIndex} (${item.periodTimeRange})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${item.subjectName} • ${item.className}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(12.dp))

                when (actionType) {
                    "MENU" -> {
                        Button(
                            onClick = { actionType = "EDIT_TOPIC" },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                        ) {
                            Text("📝 Sửa tên bài dạy PPCT")
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { actionType = "SWAP" },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🔄 Đổi tiết / Dạy bù (Chỉ hôm nay)")
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                onMarkCancelled()
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                        ) {
                            Text("🚫 Nghỉ tiết (Chỉ hôm nay)")
                        }

                        if (item.isCancelled || item.isSwapped || item.isCustom) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = {
                                    onResetOriginal()
                                    onDismiss()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("↩️ Khôi phục Thời khóa biểu gốc")
                            }
                        }
                    }

                    "EDIT_TOPIC" -> {
                        OutlinedTextField(
                            value = topicText,
                            onValueChange = { topicText = it },
                            label = { Text("Tên bài dạy PPCT") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                onEditTopic(topicText)
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                        ) {
                            Text("Lưu tên bài dạy")
                        }
                    }

                    "SWAP" -> {
                        OutlinedTextField(
                            value = swapSubjectText,
                            onValueChange = { swapSubjectText = it },
                            label = { Text("Môn học thay thế") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = swapTopicText,
                            onValueChange = { swapTopicText = it },
                            label = { Text("Tên bài dạy / Lý do đổi tiết") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                onSwapPeriod(swapSubjectText, swapTopicText)
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = InfoBlue)
                        ) {
                            Text("Xác nhận Đổi tiết (Chỉ hôm nay)")
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}
