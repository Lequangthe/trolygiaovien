package com.trolygiaovien.ui.screens.tasks

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import com.trolygiaovien.domain.ExcelTimetablePpctImporterExporter
import com.trolygiaovien.domain.ParsedPpctEntry
import com.trolygiaovien.domain.ParsedTimetableEntry
import com.trolygiaovien.domain.getFullSurveyPpctEntries

enum class TimetableTab { TKB, PPCT }

@Composable
fun TimetablePpctModuleScreen() {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(TimetableTab.TKB) }
    var selectedSubjectFilter by remember { mutableStateOf("ALL") }

    val timetableList = remember {
        mutableStateListOf(
            // Thứ 2
            ParsedTimetableEntry("Thứ 2", "Sáng", 1, "Hoạt động trải nghiệm (Sinh hoạt dưới cờ)", "3A6"),
            ParsedTimetableEntry("Thứ 2", "Sáng", 2, "Tiếng Việt (Tập đọc)", "3A6"),
            ParsedTimetableEntry("Thứ 2", "Sáng", 3, "Tiếng Việt (Việt ngữ)", "3A6"),
            ParsedTimetableEntry("Thứ 2", "Sáng", 4, "Toán (Ôn tập phép tính)", "3A6"),
            ParsedTimetableEntry("Thứ 2", "Chiều", 2, "TC - TV (Luyện đọc & viết)", "3A6"),
            ParsedTimetableEntry("Thứ 2", "Chiều", 3, "Tự nhiên & Xã hội (Họ hàng nội ngoại)", "3A6"),
            ParsedTimetableEntry("Thứ 2", "Chiều", 4, "TC - Toán (Luyện giải bài tập)", "3A6"),

            // Thứ 3
            ParsedTimetableEntry("Thứ 3", "Sáng", 1, "Toán (Cộng trừ số có 3 chữ số)", "3A6"),
            ParsedTimetableEntry("Thứ 3", "Sáng", 2, "Tiếng Việt (Chính tả)", "3A6"),
            ParsedTimetableEntry("Thứ 3", "Sáng", 3, "Tự nhiên & Xã hội (Trường học của em)", "3A6"),
            ParsedTimetableEntry("Thứ 3", "Sáng", 4, "Tiếng Anh (Unit 1)", "3A6"),
            ParsedTimetableEntry("Thứ 3", "Chiều", 2, "Giáo dục thể chất (Đội hình đội ngũ)", "3A6"),
            ParsedTimetableEntry("Thứ 3", "Chiều", 3, "Tin học (Khám phá máy tính)", "3A6"),
            ParsedTimetableEntry("Thứ 3", "Chiều", 4, "Tiếng Anh (Unit 1: Lesson 2)", "3A6"),

            // Thứ 4
            ParsedTimetableEntry("Thứ 4", "Sáng", 1, "Tiếng Việt (Luyện từ và câu)", "3A6"),
            ParsedTimetableEntry("Thứ 4", "Sáng", 2, "Âm nhạc (Học hát bài mới)", "3A6"),
            ParsedTimetableEntry("Thứ 4", "Sáng", 3, "Tiếng Việt (Tập làm văn)", "3A6"),
            ParsedTimetableEntry("Thứ 4", "Sáng", 4, "Toán (Bảng nhân & chia)", "3A6"),
            ParsedTimetableEntry("Thứ 4", "Chiều", 2, "Đạo đức (Kính trọng thầy cô)", "3A6"),
            ParsedTimetableEntry("Thứ 4", "Chiều", 3, "TC - TV (Rèn kỹ năng đọc)", "3A6"),
            ParsedTimetableEntry("Thứ 4", "Chiều", 4, "Tiếng Anh (Unit 1: Review)", "3A6"),

            // Thứ 5
            ParsedTimetableEntry("Thứ 5", "Sáng", 1, "Tiếng Việt (Tập đọc câu chuyện)", "3A6"),
            ParsedTimetableEntry("Thứ 5", "Sáng", 2, "Tiếng Anh (Unit 2: Family)", "3A6"),
            ParsedTimetableEntry("Thứ 5", "Sáng", 3, "Hoạt động trải nghiệm (Rèn luyện)", "3A6"),
            ParsedTimetableEntry("Thứ 5", "Sáng", 4, "Toán (Luyện tập hình học)", "3A6"),
            ParsedTimetableEntry("Thứ 5", "Chiều", 2, "TC - Toán (Giải toán có lời văn)", "3A6"),
            ParsedTimetableEntry("Thứ 5", "Chiều", 3, "Công nghệ (Đồ dùng học tập)", "3A6"),
            ParsedTimetableEntry("Thứ 5", "Chiều", 4, "Mĩ thuật (Vẽ tranh tự chọn)", "3A6"),

            // Thứ 6
            ParsedTimetableEntry("Thứ 6", "Sáng", 1, "Toán (Kiểm tra & luyện tập)", "3A6"),
            ParsedTimetableEntry("Thứ 6", "Sáng", 2, "Tiếng Việt (Đọc mở rộng)", "3A6"),
            ParsedTimetableEntry("Thứ 6", "Sáng", 3, "Giáo dục thể chất (Bài tập chung)", "3A6"),
            ParsedTimetableEntry("Thứ 6", "Sáng", 4, "Hoạt động trải nghiệm (Sinh hoạt lớp)", "3A6")
        )
    }

    val ppctList = remember {
        mutableStateListOf<ParsedPpctEntry>().apply {
            addAll(getFullSurveyPpctEntries())
        }
    }

    val subjectFilters = listOf(
        "ALL" to "Tất cả Môn",
        "Toán" to "Toán",
        "Tiếng Việt" to "Tiếng Việt",
        "HĐTN" to "HĐTN",
        "TNXH" to "TNXH",
        "Tiếng Anh" to "Tiếng Anh",
        "Đạo đức" to "Đạo đức",
        "Mỹ Thuật" to "Mỹ Thuật",
        "Âm Nhạc" to "Âm Nhạc",
        "Tin Học" to "Tin Học",
        "Công Nghệ" to "Công Nghệ",
        "TC-Toán" to "TC-Toán",
        "TC - TV" to "TC-TV"
    )

    val filteredPpctList = ppctList.filter {
        selectedSubjectFilter == "ALL" || it.notes.contains(selectedSubjectFilter, ignoreCase = true) || it.notes == selectedSubjectFilter
    }

    // SAF Launchers
    val tkbTemplateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openOutputStream(it)?.use { os ->
                    ExcelTimetablePpctImporterExporter.generatePersonalTimetableTemplateXlsx(os)
                }
                Toast.makeText(context, "Đã lưu tệp mẫu TKB cá nhân (.xlsx) thành công!", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi khi lưu mẫu TKB: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val ppctTemplateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openOutputStream(it)?.use { os ->
                    ExcelTimetablePpctImporterExporter.generatePpctTemplateXlsx(os)
                }
                Toast.makeText(context, "Đã lưu tệp mẫu PPCT (.xlsx) thành công!", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi khi lưu mẫu PPCT: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val importTkbLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { isStream ->
                    val imported = ExcelTimetablePpctImporterExporter.parsePersonalTimetableXlsx(isStream)
                    if (imported.isNotEmpty()) {
                        timetableList.clear()
                        timetableList.addAll(imported)
                        Toast.makeText(context, "Đã nhập ${imported.size} tiết TKB từ Excel!", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi khi đọc file TKB: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val importPpctLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { isStream ->
                    val imported = ExcelTimetablePpctImporterExporter.parsePpctXlsx(isStream)
                    if (imported.isNotEmpty()) {
                        ppctList.clear()
                        ppctList.addAll(imported)
                        Toast.makeText(context, "Đã nhập ${imported.size} bài PPCT từ Excel!", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi khi đọc file PPCT: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Tab Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTab == TimetableTab.TKB,
                onClick = { selectedTab = TimetableTab.TKB },
                label = { Text("Thời khóa biểu cá nhân") }
            )
            FilterChip(
                selected = selectedTab == TimetableTab.PPCT,
                onClick = { selectedTab = TimetableTab.PPCT },
                label = { Text("Phân phối chương trình (PPCT)") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selectedTab == TimetableTab.TKB) {
                OutlinedButton(
                    onClick = { tkbTemplateLauncher.launch("Mau_TKB_ca_nhan.xlsx") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tải mẫu TKB", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = { importTkbLauncher.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "*/*")) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Upload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nhập TKB Excel", style = MaterialTheme.typography.labelMedium)
                }
            } else {
                OutlinedButton(
                    onClick = { ppctTemplateLauncher.launch("Mau_nhap_PPCT.xlsx") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tải mẫu PPCT", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = { importPpctLauncher.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "*/*")) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Upload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nhập PPCT Excel", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Content List
        if (selectedTab == TimetableTab.TKB) {
            Text(
                text = "Thời khóa biểu cá nhân (${timetableList.size} tiết)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn {
                items(timetableList) { entry ->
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
                            Column {
                                Text(
                                    text = "${entry.dayOfWeek} • ${entry.session} • Tiết ${entry.period}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Môn: ${entry.subject} ${if (entry.className.isNotEmpty()) "(${entry.className})" else ""}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Subject Filter Bar for PPCT
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(subjectFilters) { (filterKey, labelText) ->
                    FilterChip(
                        selected = selectedSubjectFilter == filterKey,
                        onClick = { selectedSubjectFilter = filterKey },
                        label = { Text(labelText) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Phân phối chương trình Lớp 3A6 (${filteredPpctList.size} bài)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn {
                items(filteredPpctList) { entry ->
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
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Tiết PPCT ${entry.periodPpct} • ${entry.week}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (entry.notes.isNotEmpty()) {
                                    Text(
                                        text = entry.notes,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = entry.lessonName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
