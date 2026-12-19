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
import com.trolygiaovien.data.local.entity.StudentEntity
import com.trolygiaovien.ui.theme.ErrorRed
import com.trolygiaovien.ui.theme.InfoBlue
import com.trolygiaovien.ui.theme.SuccessGreen
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class AttendanceHistoryLog(
    val date: String,
    val session: String,
    val totalStudents: Int,
    val presentCount: Int,
    val absentCount: Int,
    val absentStudents: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceModuleScreen(
    students: List<StudentEntity> = defaultRealStudents()
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0: Điểm danh mới, 1: Lịch sử & Thống kê

    var selectedDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var selectedSession by remember { mutableStateOf("Sáng") }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    val attendanceMap = remember {
        mutableStateMapOf<Long, String>().apply {
            students.forEach { this[it.id] = "PRESENT" }
        }
    }

    val presentCount = attendanceMap.values.count { it == "PRESENT" }
    val absentCount = students.size - presentCount

    // Mock History Logs
    val historyLogs = remember {
        listOf(
            AttendanceHistoryLog("2026-12-18", "Sáng", 12, 11, 1, listOf("Trần Văn Trấn (Không phép)")),
            AttendanceHistoryLog("2026-12-17", "Sáng", 12, 12, 0, emptyList()),
            AttendanceHistoryLog("2026-12-16", "Sáng", 12, 12, 0, emptyList()),
            AttendanceHistoryLog("2026-12-15", "Sáng", 12, 11, 1, listOf("Lê Thị Diệu (Có phép)")),
            AttendanceHistoryLog("2026-12-12", "Chiều", 12, 11, 1, listOf("Trần Gia Duy (Có phép)")),
            AttendanceHistoryLog("2026-12-10", "Sáng", 12, 11, 1, listOf("Trần Gia Duy (Có phép)"))
        )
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
                text = { Text("📋 Điểm danh mới", fontWeight = FontWeight.Bold) }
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
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📋 Điểm danh Lớp 3A6 ($selectedDate)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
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
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = selectedSession == "Sáng",
                                onClick = { selectedSession = "Sáng" },
                                label = { Text("Buổi Sáng") }
                            )
                            FilterChip(
                                selected = selectedSession == "Chiều",
                                onClick = { selectedSession = "Chiều" },
                                label = { Text("Buổi Chiều") }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Real Student Attendance List
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(students) { index, student ->
                        val status = attendanceMap[student.id] ?: "PRESENT"

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${index + 1}. ${student.fullName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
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

                                Row {
                                    AttendanceChip(
                                        label = "Có mặt",
                                        color = SuccessGreen,
                                        isSelected = status == "PRESENT",
                                        onClick = { attendanceMap[student.id] = "PRESENT" }
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    AttendanceChip(
                                        label = "Có phép",
                                        color = InfoBlue,
                                        isSelected = status == "EXCUSED",
                                        onClick = { attendanceMap[student.id] = "EXCUSED" }
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    AttendanceChip(
                                        label = "K.Phép",
                                        color = ErrorRed,
                                        isSelected = status == "UNEXCUSED",
                                        onClick = { attendanceMap[student.id] = "UNEXCUSED" }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        Toast.makeText(context, "Đã lưu điểm danh Lớp 3A6 buổi $selectedSession ($selectedDate) thành công!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Lưu điểm danh Lớp 3A6 ($selectedSession)")
                }
            }
        } else {
            // ---------------- TAB 2: THỐNG KÊ & LỊCH SỬ ----------------
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                item {
                    // Summary Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "📊 Tổng quan Chuyên cần Lớp 3A6",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "• Sĩ số lớp: 12 học sinh\n• Tổng số buổi đã điểm danh: 42 buổi\n• Tỷ lệ chuyên cần trung bình: 98.8%",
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

                itemsIndexed(students) { index, student ->
                    val totalAbsences = when (student.studentCode) {
                        "HS3A6_02" -> "1 buổi (Có phép)"
                        "HS3A6_03" -> "2 buổi (Có phép)"
                        "HS3A6_09" -> "1 buổi (Không phép)"
                        else -> "0 buổi"
                    }
                    val isAbsent = totalAbsences != "0 buổi"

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
                                fontWeight = FontWeight.SemiBold
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isAbsent) Color.Red.copy(alpha = 0.12f) else SuccessGreen.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = totalAbsences,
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

                items(historyLogs) { log ->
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
                            selectedDate = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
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
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) color else color.copy(alpha = 0.12f))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) Color.White else color,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

private fun defaultRealStudents(): List<StudentEntity> {
    return listOf(
        StudentEntity(1, 1, "HS3A6_01", "Võ Ngọc Kim Chi", "Nữ", "05/07/2015", placeOfBirth = "Bệnh viện đa khoa Đồng Tháp, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0813507768", parentName = "Võ Văn Toàn", parentPhone = "0813507768", isMonitor = true),
        StudentEntity(2, 1, "HS3A6_02", "Lê Thị Diệu", "Nữ", "23/05/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Long Thạnh, Xã Long Phú Thuận, Đồng Tháp", phone = "0358571127", parentName = "Lâm Thị Ngọc Liền", parentPhone = "0358571127"),
        StudentEntity(3, 1, "HS3A6_03", "Trần Gia Duy", "Nam", "27/04/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0328352835", parentName = "Võ Thị Ngà", parentPhone = "0328352835", notes = "HS có khó khăn học tập"),
        StudentEntity(4, 1, "HS3A6_04", "Trần Nguyễn Khả Hân", "Nữ", "06/08/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Long Thạnh, Xã Long Phú Thuận, Đồng Tháp", phone = "0384480893", parentName = "Nguyễn Thị Vàng", parentPhone = "0384480893"),
        StudentEntity(5, 1, "HS3A6_05", "Trần Thị Kim Hân", "Nữ", "11/05/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0867654089", parentName = "Dương Thị Mộng Quyền", parentPhone = "0867654089"),
        StudentEntity(6, 1, "HS3A6_06", "Huỳnh Phi Học", "Nam", "16/06/2018", placeOfBirth = "Bệnh viện đa khoa, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Tân Long, Đồng Tháp", phone = "0339361129", parentName = "Lý Thị Diễm Kiều", parentPhone = "0339361129"),
        StudentEntity(7, 1, "HS3A6_07", "Huỳnh Nguyễn Bảo Ngọc", "Nữ", "20/10/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Tân Châu, tỉnh An Giang", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0917659228", parentName = "Nguyễn Thị Mai", parentPhone = "0917659228"),
        StudentEntity(8, 1, "HS3A6_08", "Lý Nguyễn Anh Thư", "Nữ", "22/09/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0858098821", parentName = "Nguyễn Thị Trúc Mai", parentPhone = "0858098821"),
        StudentEntity(9, 1, "HS3A6_09", "Trần Văn Trấn", "Nam", "11/02/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0793353291", parentName = "Nguyễn Thị Diễm My", parentPhone = "0793353291", notes = "HS có khó khăn học tập"),
        StudentEntity(10, 1, "HS3A6_10", "Hồ Thị Tường Vy", "Nữ", "09/04/2017", placeOfBirth = "Phường Cai Lậy, Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0379233050", parentName = "Hồ Thị Nu", parentPhone = "0379233050", notes = "HS chỉ có mẹ"),
        StudentEntity(11, 1, "HS3A6_11", "Nguyễn Tuấn Vỹ", "Nam", "28/02/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi A, Xã Long Phú Thuận, Đồng Tháp", phone = "0358533420", parentName = "Phạm Thị Lệ Trinh", parentPhone = "0358533420"),
        StudentEntity(12, 1, "HS3A6_12", "Tô Ngọc Yến", "Nữ", "11/12/2018", placeOfBirth = "Bệnh viện đa khoa, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0343425014", parentName = "Lê Thanh Tuyền", parentPhone = "0343425014", notes = "HS có khó khăn học tập")
    )
}
