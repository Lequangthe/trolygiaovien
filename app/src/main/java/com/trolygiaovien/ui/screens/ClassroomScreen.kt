package com.trolygiaovien.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.trolygiaovien.data.local.entity.StudentEntity
import com.trolygiaovien.domain.ExcelStudentImporterExporter
import com.trolygiaovien.domain.TeacherProfile
import com.trolygiaovien.ui.screens.classroom.ClassroomViewModel
import com.trolygiaovien.ui.screens.classroom.StudentTimelineDialog

enum class StudentSortMode {
    ORIGINAL, ASCENDING, DESCENDING
}

fun extractGivenName(fullName: String): String {
    val parts = fullName.trim().split("\\s+".toRegex())
    if (parts.isEmpty()) return fullName
    val givenName = parts.last()
    val familyName = parts.dropLast(1).joinToString(" ")
    return "$givenName $familyName"
}

@Composable
fun ClassroomScreen(
    teacherProfile: TeacherProfile = TeacherProfile(),
    viewModel: ClassroomViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val studentList by viewModel.studentList.collectAsState()

    var sortMode by remember { mutableStateOf(StudentSortMode.ORIGINAL) }
    var showSortMenu by remember { mutableStateOf(false) }

    val sortedStudentList = remember(studentList, sortMode) {
        when (sortMode) {
            StudentSortMode.ORIGINAL -> studentList.sortedBy { it.id }
            StudentSortMode.ASCENDING -> studentList.sortedBy { extractGivenName(it.fullName) }
            StudentSortMode.DESCENDING -> studentList.sortedByDescending { extractGivenName(it.fullName) }
        }
    }

    var selectedStudentFor360 by remember { mutableStateOf<StudentEntity?>(null) }
    var studentToDelete by remember { mutableStateOf<StudentEntity?>(null) }

    // SAF Launchers for Import/Export Excel
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }

    val createTemplateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openOutputStream(it)?.use { os ->
                    ExcelStudentImporterExporter.generateStudentImportTemplateXlsx(os)
                }
                Toast.makeText(context, "Đã lưu tệp mẫu Excel thành công!", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi khi lưu tệp mẫu: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val exportDataLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        uri?.let {
            try {
                val listWithClass = sortedStudentList.map { student -> student to "Lớp 3A6" }
                context.contentResolver.openOutputStream(it)?.use { os ->
                    ExcelStudentImporterExporter.exportStudentsToXlsx(os, listWithClass)
                }
                Toast.makeText(context, "Đã xuất ${sortedStudentList.size} học sinh ra Excel thành công!", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi khi xuất tệp Excel: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val importDataLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            pendingImportUri = it
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                .background(MaterialTheme.colorScheme.primary)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column {
                Text(
                    text = "🏫 ${teacherProfile.className} • Năm học ${teacherProfile.schoolYear}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${teacherProfile.schoolName} • GVCN ${teacherProfile.teacherName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Action Buttons: Tải mẫu / Xuất / Nhập Excel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = { createTemplateLauncher.launch("Mau_import_nhieu_lop_va_hoc_sinh.xlsx") },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.FileDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(2.dp))
                Text("Tải mẫu", style = MaterialTheme.typography.labelSmall)
            }

            OutlinedButton(
                onClick = { exportDataLauncher.launch("Danh_sach_hoc_sinh_toan_truong.xlsx") },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(2.dp))
                Text("Xuất Excel", style = MaterialTheme.typography.labelSmall)
            }

            OutlinedButton(
                onClick = { importDataLauncher.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "text/csv", "*/*")) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Upload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(2.dp))
                Text("Nhập Excel", style = MaterialTheme.typography.labelSmall)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Student List Header with Sort Menu & Add Student Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Danh sách Học sinh (${sortedStudentList.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Box {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Sắp xếp",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("a. Theo file gốc (Mặc định)") },
                            onClick = {
                                sortMode = StudentSortMode.ORIGINAL
                                showSortMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("b. Tăng dần (A ➔ Z)") },
                            onClick = {
                                sortMode = StudentSortMode.ASCENDING
                                showSortMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("c. Giảm dần (Z ➔ A)") },
                            onClick = {
                                sortMode = StudentSortMode.DESCENDING
                                showSortMenu = false
                            }
                        )
                    }
                }
            }

            IconButton(
                onClick = {
                    val newIndex = studentList.size + 1
                    val newStudent = StudentEntity(
                        classId = 1,
                        studentCode = "HS3A6_%02d".format(newIndex),
                        fullName = "Học sinh Mới $newIndex",
                        gender = if (newIndex % 2 == 0) "Nam" else "Nữ",
                        dateOfBirth = "01/01/2016"
                    )
                    viewModel.addStudent(newStudent)
                    Toast.makeText(context, "Đã thêm và lưu học sinh mới thành công!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Thêm học sinh", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Student Roster Cards with Delete Button
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp)
        ) {
            itemsIndexed(sortedStudentList) { index, student ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { selectedStudentFor360 = student },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = student.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (student.isMonitor) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(MaterialTheme.colorScheme.primary)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "Lớp trưởng",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Mã: ${student.studentCode} • GT: ${student.gender} • NS: ${student.dateOfBirth}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                                if (student.notes.isNotEmpty()) {
                                    Text(
                                        text = "📌 ${student.notes}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD97706),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // Delete Student Icon Button
                        IconButton(
                            onClick = { studentToDelete = student }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Xóa học sinh",
                                tint = Color.Red.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }

    // Confirm Delete Dialog
    studentToDelete?.let { student ->
        AlertDialog(
            onDismissRequest = { studentToDelete = null },
            title = {
                Text(
                    text = "Xác nhận xóa học sinh",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Text("Bạn có chắc chắn muốn xóa học sinh \"${student.fullName}\" (${student.studentCode}) khỏi danh sách Lớp 3A6 không?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteStudent(student.id)
                        Toast.makeText(context, "Đã xóa học sinh ${student.fullName} thành công!", Toast.LENGTH_SHORT).show()
                        studentToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Xóa học sinh", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { studentToDelete = null }) {
                    Text("Hủy")
                }
            }
        )
    }

    // Import Overwrite Strategy Selection Dialog (Tùy chọn Nhập Excel)
    pendingImportUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImportUri = null },
            title = {
                Text(
                    text = "Tùy chọn Nhập dữ liệu Học sinh",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Text("Chọn quy tắc cập nhật danh sách học sinh từ file đã chọn:")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val imported = processImport(context, uri)
                        if (imported.isNotEmpty()) {
                            val newEntities = imported.mapIndexed { idx, parsed ->
                                StudentEntity(
                                    classId = 1,
                                    studentCode = parsed.studentCode.ifEmpty { "HS3A6_%02d".format(idx + 1) },
                                    fullName = parsed.fullName,
                                    gender = parsed.gender.ifEmpty { "Nam" },
                                    dateOfBirth = parsed.dateOfBirth,
                                    placeOfBirth = parsed.placeOfBirth,
                                    ethnicity = parsed.ethnicity,
                                    address = parsed.address,
                                    phone = parsed.phone,
                                    parentName = parsed.parentName,
                                    parentPhone = parsed.parentPhone,
                                    notes = parsed.notes
                                )
                            }
                            viewModel.saveImportedStudents(newEntities)
                            Toast.makeText(context, "Đã cập nhật/ghi đè ${imported.size} học sinh vào CSDL!", Toast.LENGTH_LONG).show()
                        }
                        pendingImportUri = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Ghi đè / Cập nhật")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        val imported = processImport(context, uri)
                        if (imported.isNotEmpty()) {
                            val newEntities = imported.mapIndexed { idx, parsed ->
                                StudentEntity(
                                    classId = 1,
                                    studentCode = parsed.studentCode.ifEmpty { "HS3A6_%02d".format(idx + 1) },
                                    fullName = parsed.fullName,
                                    gender = parsed.gender.ifEmpty { "Nam" },
                                    dateOfBirth = parsed.dateOfBirth,
                                    placeOfBirth = parsed.placeOfBirth,
                                    ethnicity = parsed.ethnicity,
                                    address = parsed.address,
                                    phone = parsed.phone,
                                    parentName = parsed.parentName,
                                    parentPhone = parsed.parentPhone,
                                    notes = parsed.notes
                                )
                            }
                            viewModel.saveImportedStudents(newEntities)
                            Toast.makeText(context, "Đã thêm mới học sinh vào CSDL!", Toast.LENGTH_LONG).show()
                        }
                        pendingImportUri = null
                    }
                ) {
                    Text("Chỉ thêm mới")
                }
            }
        )
    }

    // Student 360 Profile Timeline Dialog (View & Edit)
    selectedStudentFor360?.let { student ->
        StudentTimelineDialog(
            student = student,
            onDismiss = { selectedStudentFor360 = null },
            onSaveStudent = { updatedStudent ->
                viewModel.updateStudent(updatedStudent)
            }
        )
    }
}

private fun processImport(context: android.content.Context, uri: Uri): List<com.trolygiaovien.domain.ParsedStudent> {
    return try {
        val fileName = uri.path ?: ""
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            if (fileName.endsWith(".csv", ignoreCase = true)) {
                ExcelStudentImporterExporter.parseStudentsFromCsv(inputStream)
            } else {
                ExcelStudentImporterExporter.parseStudentsFromXlsx(inputStream)
            }
        } ?: emptyList()
    } catch (e: Exception) {
        Toast.makeText(context, "Lỗi khi đọc file Excel: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        emptyList()
    }
}
