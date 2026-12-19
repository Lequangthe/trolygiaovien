package com.trolygiaovien.ui.screens.classroom

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trolygiaovien.data.local.entity.StudentEntity

@Composable
fun StudentTimelineDialog(
    student: StudentEntity,
    onDismiss: () -> Unit,
    onSaveStudent: (StudentEntity) -> Unit = {}
) {
    val context = LocalContext.current
    var isEditing by remember { mutableStateOf(false) }

    // Form fields
    var fullName by remember { mutableStateOf(student.fullName) }
    var studentCode by remember { mutableStateOf(student.studentCode) }
    var dateOfBirth by remember { mutableStateOf(student.dateOfBirth) }
    var gender by remember { mutableStateOf(student.gender) }
    var placeOfBirth by remember { mutableStateOf(student.placeOfBirth) }
    var ethnicity by remember { mutableStateOf(student.ethnicity) }
    var address by remember { mutableStateOf(student.address) }
    var phone by remember { mutableStateOf(student.phone) }
    var parentName by remember { mutableStateOf(student.parentName) }
    var parentPhone by remember { mutableStateOf(student.parentPhone) }
    var notes by remember { mutableStateOf(student.notes) }
    var isMonitor by remember { mutableStateOf(student.isMonitor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Thông tin học sinh",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Lớp 3A6 ${if (isMonitor) "• 🌟 Lớp trưởng" else ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }

                TextButton(onClick = { isEditing = !isEditing }) {
                    Icon(
                        imageVector = if (isEditing) Icons.Default.Save else Icons.Default.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isEditing) "Lưu" else "Sửa")
                }
            }
        },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!isEditing) {
                                // ----------------- XEM THÔNG TIN -----------------
                                StudentDetailField(label = "Họ và tên", value = fullName)
                                StudentDetailField(label = "Mã học sinh", value = studentCode)
                                StudentDetailField(label = "Ngày sinh", value = dateOfBirth.ifEmpty { "Chưa cập nhật" })
                                StudentDetailField(label = "Giới tính", value = gender)
                                if (placeOfBirth.isNotEmpty()) {
                                    StudentDetailField(label = "Nơi sinh", value = placeOfBirth)
                                }
                                if (ethnicity.isNotEmpty()) {
                                    StudentDetailField(label = "Dân tộc", value = ethnicity)
                                }
                                if (address.isNotEmpty()) {
                                    StudentDetailField(label = "Chỗ ở hiện tại", value = address)
                                }
                                if (phone.isNotEmpty()) {
                                    StudentDetailField(label = "Số điện thoại", value = phone)
                                }
                                if (parentName.isNotEmpty()) {
                                    StudentDetailField(label = "Họ tên phụ huynh", value = parentName)
                                }
                                if (parentPhone.isNotEmpty()) {
                                    StudentDetailField(label = "SĐT phụ huynh", value = parentPhone)
                                }
                                if (notes.isNotEmpty()) {
                                    StudentDetailField(label = "Ghi chú", value = notes, isHighlight = true)
                                }
                                if (isMonitor) {
                                    StudentDetailField(label = "Chức vụ", value = "🌟 Lớp trưởng", isHighlight = true)
                                }
                            } else {
                                // ----------------- CHỈNH SỬA THÔNG TIN -----------------
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text("Họ và tên *") },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                                OutlinedTextField(
                                    value = studentCode,
                                    onValueChange = { studentCode = it },
                                    label = { Text("Mã học sinh") },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                                OutlinedTextField(
                                    value = dateOfBirth,
                                    onValueChange = { dateOfBirth = it },
                                    label = { Text("Ngày sinh (dd/MM/yyyy)") },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                                OutlinedTextField(
                                    value = gender,
                                    onValueChange = { gender = it },
                                    label = { Text("Giới tính (Nam/Nữ)") },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                                OutlinedTextField(
                                    value = placeOfBirth,
                                    onValueChange = { placeOfBirth = it },
                                    label = { Text("Nơi sinh") },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                                OutlinedTextField(
                                    value = ethnicity,
                                    onValueChange = { ethnicity = it },
                                    label = { Text("Dân tộc") },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                                OutlinedTextField(
                                    value = address,
                                    onValueChange = { address = it },
                                    label = { Text("Chỗ ở hiện tại") },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Số điện thoại học sinh") },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                                OutlinedTextField(
                                    value = parentName,
                                    onValueChange = { parentName = it },
                                    label = { Text("Họ tên phụ huynh") },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                                OutlinedTextField(
                                    value = parentPhone,
                                    onValueChange = { parentPhone = it },
                                    label = { Text("SĐT phụ huynh") },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                                OutlinedTextField(
                                    value = notes,
                                    onValueChange = { notes = it },
                                    label = { Text("Ghi chú") },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Checkbox(
                                        checked = isMonitor,
                                        onCheckedChange = { isMonitor = it },
                                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Đánh dấu là Lớp trưởng",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Quick call / message buttons for parent
                    if (!isEditing && parentPhone.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$parentPhone"))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Gọi: $parentPhone", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Gọi phụ huynh", fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:$parentPhone"))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Nhắn tin: $parentPhone", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Message, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Nhắn tin", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = student.copy(
                        fullName = fullName,
                        studentCode = studentCode,
                        dateOfBirth = dateOfBirth,
                        gender = gender,
                        placeOfBirth = placeOfBirth,
                        ethnicity = ethnicity,
                        address = address,
                        phone = phone,
                        parentName = parentName,
                        parentPhone = parentPhone,
                        notes = notes,
                        isMonitor = isMonitor
                    )
                    onSaveStudent(updated)
                    Toast.makeText(context, "Đã lưu thông tin học sinh ${student.fullName}!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(if (isEditing) "Lưu thay đổi" else "Đóng")
            }
        }
    )
}

@Composable
fun StudentDetailField(label: String, value: String, isHighlight: Boolean = false) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = if (isHighlight) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurface
        )
    }
}
