package com.trolygiaovien.ui.screens.tasks

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class MockTaskItem(
    val id: Int,
    val title: String,
    val category: String, // "CHUYEN_MON", "CHU_NHIEM", "CUOC_HOP"
    val dueDate: String,
    var isDone: Boolean,
    val meetingLocation: String = "",
    val meetingChairperson: String = "",
    val meetingMinutes: String = "",
    val meetingConclusion: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskNotesModuleScreen() {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("ALL") }
    var showNewMeetingDialog by remember { mutableStateOf(false) }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    var editingTask by remember { mutableStateOf<MockTaskItem?>(null) }
    var taskToDelete by remember { mutableStateOf<MockTaskItem?>(null) }

    var selectedTaskDate by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))) }

    val taskList = remember {
        mutableStateListOf(
            MockTaskItem(
                id = 1,
                title = "Hội nghị Cán bộ Công chức năm học 2026-2027",
                category = "CUOC_HOP",
                dueDate = "23/10/2026 13:30",
                isDone = false,
                meetingLocation = "Trường TH Long Phú Thuận",
                meetingChairperson = "Hiệu trưởng",
                meetingMinutes = "Triển khai nhiệm vụ năm học mới và chỉ tiêu các tổ chuyên môn.",
                meetingConclusion = "100% cán bộ giáo viên thống nhất chỉ tiêu."
            ),
            MockTaskItem(
                id = 2,
                title = "Sinh hoạt Chuyên môn Tuần 8 - Tổ 3",
                category = "CUOC_HOP",
                dueDate = "30/10/2026 14:20",
                isDone = false,
                meetingLocation = "Phòng Máy tính 2",
                meetingChairperson = "Tổ trưởng Chuyên môn",
                meetingMinutes = "Thống nhất kế hoạch bài dạy STEM và lịch báo giảng tuần 9-10.",
                meetingConclusion = "Hoàn thiện hồ sơ giáo án trước thứ 6."
            ),
            MockTaskItem(3, "Nộp Lịch báo giảng tuần 10 lên Tổ trưởng", "CHUYEN_MON", "20/11/2024", false),
            MockTaskItem(4, "Nhắc phụ huynh em Đăng Khoa đóng Quỹ lớp", "CHU_NHIEM", "25/11/2024", true)
        )
    }

    var newTaskTitle by remember { mutableStateOf("") }

    val filteredTasks = taskList.filter {
        selectedCategory == "ALL" || it.category == selectedCategory
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Filter Chips (2 buttons per row)
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == "ALL",
                    onClick = { selectedCategory = "ALL" },
                    label = { Text("Tất cả") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedCategory == "CUOC_HOP",
                    onClick = { selectedCategory = "CUOC_HOP" },
                    label = { Text("Ghi chép Cuộc họp") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == "CHUYEN_MON",
                    onClick = { selectedCategory = "CHUYEN_MON" },
                    label = { Text("Chuyên môn") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedCategory == "CHU_NHIEM",
                    onClick = { selectedCategory = "CHU_NHIEM" },
                    label = { Text("Chủ nhiệm") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Add Input Field (Slightly Rounded Rectangle 12dp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newTaskTitle,
                onValueChange = { newTaskTitle = it },
                label = { Text("Thêm nhắc việc mới...") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { showDatePickerDialog = true }) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = "Chọn ngày", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
            Spacer(modifier = Modifier.width(6.dp))
            Button(
                onClick = {
                    if (newTaskTitle.isNotEmpty()) {
                        taskList.add(
                            MockTaskItem(
                                id = taskList.size + 1,
                                title = newTaskTitle,
                                category = if (selectedCategory == "ALL") "CHUYEN_MON" else selectedCategory,
                                dueDate = selectedTaskDate,
                                isDone = false
                            )
                        )
                        newTaskTitle = ""
                        Toast.makeText(context, "Đã thêm việc mới ngày $selectedTaskDate!", Toast.LENGTH_SHORT).show()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("+ Thêm")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Prominent Create Meeting Note Button
        Button(
            onClick = { showNewMeetingDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.Groups, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("📝 TẠO BIÊN BẢN / GHI CHÉP CUỘC HỌP MỚI", fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Task & Meeting List
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(filteredTasks) { task ->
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Checkbox(
                                    checked = task.isDone,
                                    onCheckedChange = { isChecked ->
                                        val index = taskList.indexOfFirst { it.id == task.id }
                                        if (index != -1) {
                                            taskList[index] = taskList[index].copy(isDone = isChecked)
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (task.isDone) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "Thời hạn: ${task.dueDate} • Thẻ: ${getCategoryLabel(task.category)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                    )
                                }
                            }

                            // Edit & Delete Action Buttons
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { editingTask = task }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Sửa",
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                    )
                                }
                                IconButton(onClick = { taskToDelete = task }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Xóa",
                                        tint = Color.Red.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }

                        // Detailed Meeting Notes
                        if (task.category == "CUOC_HOP" && (task.meetingMinutes.isNotEmpty() || task.meetingLocation.isNotEmpty())) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Column {
                                    if (task.meetingLocation.isNotEmpty()) {
                                        Text(text = "📍 Địa điểm: ${task.meetingLocation}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (task.meetingChairperson.isNotEmpty()) {
                                        Text(text = "👤 Chủ trì: ${task.meetingChairperson}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (task.meetingMinutes.isNotEmpty()) {
                                        Text(text = "📄 Nội dung / Biên bản: ${task.meetingMinutes}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    }
                                    if (task.meetingConclusion.isNotEmpty()) {
                                        Text(text = "✅ Kết luận: ${task.meetingConclusion}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF2E7D32))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirm Delete Dialog
    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = {
                Text(
                    text = "Xác nhận xóa",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Text("Bạn có chắc chắn muốn xóa \"${task.title}\" không?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        taskList.removeIf { it.id == task.id }
                        Toast.makeText(context, "Đã xóa thành công!", Toast.LENGTH_SHORT).show()
                        taskToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Xóa", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) {
                    Text("Hủy")
                }
            }
        )
    }

    // Dialog Edit Task / Meeting Note
    editingTask?.let { task ->
        var title by remember { mutableStateOf(task.title) }
        var dueDate by remember { mutableStateOf(task.dueDate) }
        var location by remember { mutableStateOf(task.meetingLocation) }
        var chairperson by remember { mutableStateOf(task.meetingChairperson) }
        var minutes by remember { mutableStateOf(task.meetingMinutes) }
        var conclusion by remember { mutableStateOf(task.meetingConclusion) }

        AlertDialog(
            onDismissRequest = { editingTask = null },
            title = {
                Text(
                    text = if (task.category == "CUOC_HOP") "Chỉnh sửa Ghi chép Cuộc họp" else "Chỉnh sửa Nhắc việc",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Tiêu đề *") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("Thời gian / Hạn việc") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                    if (task.category == "CUOC_HOP") {
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("Địa điểm") },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        )
                        OutlinedTextField(
                            value = chairperson,
                            onValueChange = { chairperson = it },
                            label = { Text("Chủ trì") },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        )
                        OutlinedTextField(
                            value = minutes,
                            onValueChange = { minutes = it },
                            label = { Text("Nội dung / Biên bản họp") },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        )
                        OutlinedTextField(
                            value = conclusion,
                            onValueChange = { conclusion = it },
                            label = { Text("Kết luận & Nhiệm vụ") },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val index = taskList.indexOfFirst { it.id == task.id }
                        if (index != -1) {
                            taskList[index] = task.copy(
                                title = title,
                                dueDate = dueDate,
                                meetingLocation = location,
                                meetingChairperson = chairperson,
                                meetingMinutes = minutes,
                                meetingConclusion = conclusion
                            )
                        }
                        editingTask = null
                        Toast.makeText(context, "Đã lưu thay đổi!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Lưu thay đổi")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTask = null }) {
                    Text("Hủy")
                }
            }
        )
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
                            selectedTaskDate = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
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

    // Dialog Tạo Biên bản Cuộc họp mới
    if (showNewMeetingDialog) {
        var title by remember { mutableStateOf("") }
        var date by remember { mutableStateOf(selectedTaskDate) }
        var location by remember { mutableStateOf("Phòng họp Chuyên môn") }
        var chairperson by remember { mutableStateOf("Tổ trưởng") }
        var minutes by remember { mutableStateOf("") }
        var conclusion by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showNewMeetingDialog = false },
            title = {
                Text(
                    text = "Tạo Ghi chép / Biên bản Cuộc họp",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Tên cuộc họp *") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Thời gian họp (dd/MM/yyyy)") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Địa điểm") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                    OutlinedTextField(
                        value = chairperson,
                        onValueChange = { chairperson = it },
                        label = { Text("Chủ trì cuộc họp") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                    OutlinedTextField(
                        value = minutes,
                        onValueChange = { minutes = it },
                        label = { Text("Nội dung / Biên bản cuộc họp") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                    OutlinedTextField(
                        value = conclusion,
                        onValueChange = { conclusion = it },
                        label = { Text("Kết luận & Nhiệm vụ phân công") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotEmpty()) {
                            taskList.add(
                                MockTaskItem(
                                    id = taskList.size + 1,
                                    title = title,
                                    category = "CUOC_HOP",
                                    dueDate = date,
                                    isDone = false,
                                    meetingLocation = location,
                                    meetingChairperson = chairperson,
                                    meetingMinutes = minutes,
                                    meetingConclusion = conclusion
                                )
                            )
                            showNewMeetingDialog = false
                            Toast.makeText(context, "Đã lưu biên bản cuộc họp mới!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Lưu biên bản")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewMeetingDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

fun getCategoryLabel(category: String): String {
    return when (category) {
        "CHUYEN_MON" -> "Chuyên môn"
        "CHU_NHIEM" -> "Chủ nhiệm"
        "CUOC_HOP" -> "Ghi chép Cuộc họp"
        else -> category
    }
}
