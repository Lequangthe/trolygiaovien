package com.trolygiaovien.ui.screens.tasks

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.trolygiaovien.ui.theme.ErrorRed
import com.trolygiaovien.ui.theme.InfoBlue
import com.trolygiaovien.ui.theme.SuccessGreen
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceModuleScreen(
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0: Điểm danh mới, 1: Lịch sử & Thống kê

    val students by viewModel.students.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedSession by viewModel.selectedSession.collectAsState()
    val savedSlotRecords by viewModel.savedSlotRecords.collectAsState()
    val allAttendanceRecords by viewModel.allAttendanceRecords.collectAsState()

    var showDatePickerDialog by remember { mutableStateOf(false) }

    val attendanceMap = remember { mutableStateMapOf<Long, String>() }

    LaunchedEffect(students, savedSlotRecords, selectedDate, selectedSession) {
        attendanceMap.clear()
        students.forEach { student ->
            attendanceMap[student.id] = savedSlotRecords[student.id] ?: "PRESENT"
        }
    }

    val presentCount = students.count { (attendanceMap[it.id] ?: "PRESENT") == "PRESENT" }
    val absentCount = students.size - presentCount
    val isAlreadySaved = savedSlotRecords.isNotEmpty()

    val historyLogs = remember(allAttendanceRecords, students) {
        AttendanceViewModel.buildHistoryLogs(allAttendanceRecords, students)
    }
    val absenceSummary = remember(allAttendanceRecords) {
        AttendanceViewModel.buildAbsenceSummary(allAttendanceRecords)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Mode Tabs: Điểm danh mới vs Lịch sử & Thống kê
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("📋 Điểm danh", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("📊 Thống kê & Lịch sử", fontWeight = FontWeight.Bold) }
            )
        }

        if (selectedTab == 0) {
            // ---------------- TAB 1: ĐIỂM DANH MỚI ----------------
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Summary & Session Selector
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "📋 Điểm danh ($selectedDate)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (isAlreadySaved) {
                                    Text(
                                        text = "✅ Đã lưu buổi $selectedSession (chạm Lưu để cập nhật)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            IconButton(onClick = { showDatePickerDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = "Chọn ngày điểm danh",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sĩ số: ${students.size} HS (Có mặt: $presentCount • Vắng: $absentCount)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = selectedSession == "Sáng",
                                onClick = { viewModel.selectSession("Sáng") },
                                label = { Text("Buổi Sáng") }
                            )
                            FilterChip(
                                selected = selectedSession == "Chiều",
                                onClick = { viewModel.selectSession("Chiều") },
                                label = { Text("Buổi Chiều") }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (students.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Chưa có học sinh trong lớp. Hãy thêm hoặc nhập Excel ở tab Lớp học.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        itemsIndexed(students, key = { _, s -> s.id }) { index, student ->
                            val status = attendanceMap[student.id] ?: "PRESENT"

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${index + 1}. ${student.fullName}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (student.isMonitor) {
                                            Text(
                                                text = "🌟 Lớp trưởng",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AttendanceChip(
                                            label = "Có mặt",
                                            color = SuccessGreen,
                                            isSelected = status == "PRESENT",
                                            onClick = { attendanceMap[student.id] = "PRESENT" },
                                            modifier = Modifier.weight(1f)
                                        )
                                        AttendanceChip(
                                            label = "Có phép",
                                            color = InfoBlue,
                                            isSelected = status == "EXCUSED",
                                            onClick = { attendanceMap[student.id] = "EXCUSED" },
                                            modifier = Modifier.weight(1f)
                                        )
                                        AttendanceChip(
                                            label = "K.Phép",
                                            color = ErrorRed,
                                            isSelected = status == "UNEXCUSED",
                                            onClick = { attendanceMap[student.id] = "UNEXCUSED" },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    enabled = students.isNotEmpty(),
                    onClick = {
                        viewModel.saveAttendance(
                            date = selectedDate,
                            session = selectedSession,
                            studentsList = students,
                            statusMap = attendanceMap.toMap()
                        )
                        Toast.makeText(
                            context,
                            "Đã lưu điểm danh buổi $selectedSession ($selectedDate)!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        if (isAlreadySaved) "Cập nhật điểm danh ($selectedSession)"
                        else "Lưu điểm danh ($selectedSession)"
                    )
                }
            }
        } else {
            // ---------------- TAB 2: THỐNG KÊ & LỊCH SỬ ----------------
            val totalSessions = historyLogs.size
            val totalChecks = allAttendanceRecords.size
            val totalPresent = allAttendanceRecords.count { it.status == "PRESENT" }
            val avgRate = if (totalChecks > 0) {
                String.format(Locale.US, "%.1f%%", totalPresent * 100.0 / totalChecks)
            } else {
                "—"
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "📊 Tổng quan Chuyên cần",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "• Sĩ số lớp: ${students.size} học sinh\n• Tổng số buổi đã điểm danh: $totalSessions buổi\n• Tỷ lệ chuyên cần trung bình: $avgRate",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "👥 THỐNG KÊ SỐ NGHỈ TỪNG HỌC SINH",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                itemsIndexed(students, key = { _, s -> "stat_${s.id}" }) { index, student ->
                    val stats = absenceSummary[student.id] ?: StudentAbsenceCount()
                    val summaryText = when {
                        stats.totalAbsent == 0 -> "0 buổi"
                        stats.excusedCount > 0 && stats.unexcusedCount > 0 ->
                            "${stats.totalAbsent} buổi (${stats.excusedCount} P, ${stats.unexcusedCount} KP)"
                        stats.excusedCount > 0 -> "${stats.excusedCount} buổi (Có phép)"
                        else -> "${stats.unexcusedCount} buổi (Không phép)"
                    }
                    val isAbsent = stats.totalAbsent > 0

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${index + 1}. ${student.fullName}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isAbsent) ErrorRed.copy(alpha = 0.12f) else SuccessGreen.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = summaryText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAbsent) ErrorRed else SuccessGreen
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "📅 NHẬT KÝ ĐIỂM DANH CÁC BUỔI GẦN ĐÂY",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                if (historyLogs.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Text(
                                text = "Chưa có buổi điểm danh nào được lưu.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(historyLogs, key = { "${it.date}_${it.session}" }) { log ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Ngày: ${log.date} (${log.session})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (log.absentCount == 0) "✅ Đủ 100%" else "⚠️ Vắng ${log.absentCount} HS",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (log.absentCount == 0) SuccessGreen else ErrorRed
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Hiện diện: ${log.presentCount}/${log.totalStudents} HS",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                )
                                if (log.absentStudents.isNotEmpty()) {
                                    Text(
                                        text = "Học sinh vắng: ${log.absentStudents.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ErrorRed,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Material 3 Date Picker Dialog
    if (showDatePickerDialog) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                            viewModel.selectDate(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        }
                        showDatePickerDialog = false
                    }
                ) { Text("Chọn ngày") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) { Text("Hủy") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun AttendanceChip(
    label: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) color else color.copy(alpha = 0.12f))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) Color.White else color,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
