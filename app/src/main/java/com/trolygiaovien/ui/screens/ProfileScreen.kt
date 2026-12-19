package com.trolygiaovien.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trolygiaovien.domain.BackupRestoreEngine
import com.trolygiaovien.domain.ReportSignatureHelper
import com.trolygiaovien.domain.TeacherProfile
import com.trolygiaovien.ui.theme.AppColorPalette
import com.trolygiaovien.ui.theme.AppThemeMode
import com.trolygiaovien.ui.theme.SuccessGreen
import java.io.File
import java.io.FileOutputStream

@Composable
fun ProfileScreen(
    currentThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeChanged: (AppThemeMode) -> Unit = {},
    currentColorPalette: AppColorPalette = AppColorPalette.PURPLE,
    onColorPaletteChanged: (AppColorPalette) -> Unit = {},
    teacherProfile: TeacherProfile = TeacherProfile(),
    onTeacherProfileChanged: (TeacherProfile) -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val sigPrefs = remember { context.getSharedPreferences("teacher_signature_prefs", Context.MODE_PRIVATE) }
    var teacherSignatureName by remember { mutableStateOf(sigPrefs.getString("sigName", teacherProfile.teacherName) ?: teacherProfile.teacherName) }
    var hasSignature by remember { mutableStateOf(sigPrefs.getBoolean("hasSig", true)) }

    var showEditSignatureDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    val customSigFile = remember(hasSignature) { File(context.filesDir, "signature_custom.png") }
    val customBitmap = remember(customSigFile.lastModified(), hasSignature) {
        if (customSigFile.exists() && hasSignature) {
            try {
                BitmapFactory.decodeFile(customSigFile.absolutePath)?.asImageBitmap()
            } catch (e: Exception) { null }
        } else null
    }

    // SAF Pick Signature PNG Image Launcher
    val pickSignatureImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { imageUri ->
            try {
                context.contentResolver.openInputStream(imageUri)?.use { input ->
                    FileOutputStream(customSigFile).use { output ->
                        input.copyTo(output)
                    }
                }
                hasSignature = true
                sigPrefs.edit().putBoolean("hasSig", true).apply()
                Toast.makeText(context, "Đã tải lên tệp ảnh chữ ký PNG thành công!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi tải ảnh chữ ký: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // SAF Launchers for .tlgv Backup and Restore
    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openOutputStream(it)?.use { os ->
                    BackupRestoreEngine.createFullBackupPackage(context, os)
                }
                Toast.makeText(context, "Đã sao lưu dữ liệu (.tlgv) thành công!", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi khi sao lưu: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { isStream ->
                    val success = BackupRestoreEngine.restoreFromBackupPackage(context, isStream)
                    if (success) {
                        Toast.makeText(context, "Đã khôi phục dữ liệu từ tệp (.tlgv) thành công!", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Tệp sao lưu không hợp lệ hoặc bị hỏng!", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi khi khôi phục: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
    ) {
        // T4.1 Header Profile Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(MaterialTheme.colorScheme.primary)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Ảnh đại diện",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = teacherProfile.teacherName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "GVCN ${teacherProfile.className} • ${teacherProfile.schoolName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "Năm học: ${teacherProfile.schoolYear}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }

                IconButton(onClick = { showEditProfileDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Sửa thông tin GVCN",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bảng màu & Chế độ Giao diện Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Bảng màu Giao diện (Color Palette)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppColorPalette.entries.forEach { palette ->
                        FilterChip(
                            selected = currentColorPalette == palette,
                            onClick = { onColorPaletteChanged(palette) },
                            label = {
                                Text(
                                    when (palette) {
                                        AppColorPalette.PURPLE -> "Tím"
                                        AppColorPalette.BLUE -> "Xanh"
                                        AppColorPalette.WHITE_MINIMAL -> "Trắng"
                                        AppColorPalette.GRAY_MONO -> "Xám"
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ColorLens, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Chế độ Giao diện",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = currentThemeMode == mode,
                            onClick = { onThemeChanged(mode) },
                            label = {
                                Text(
                                    when (mode) {
                                        AppThemeMode.SYSTEM -> "Hệ thống"
                                        AppThemeMode.LIGHT -> "Chế độ Sáng"
                                        AppThemeMode.DARK -> "Chế độ Tối"
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }

        // T4.2 1-Touch Full Backup & Restore Card (.tlgv)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FolderZip, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sao lưu & Khôi phục (Trọn gói 1 tệp .tlgv)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Dữ liệu được đóng gói trọn gói thành 1 tệp duy nhất (.tlgv) gồm CSDL + Cài đặt ứng dụng.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            val defaultName = BackupRestoreEngine.generateBackupFileName()
                            backupLauncher.launch(defaultName)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sao lưu")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = {
                            restoreLauncher.launch(arrayOf("*/*", "application/octet-stream", "application/zip", "application/json"))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Khôi phục")
                    }
                }
            }
        }

        // T4.3 Report Signature Card (Icon-only buttons)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Draw, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Chữ ký Báo cáo (PNG 240x160)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = ReportSignatureHelper.getSignatureSpecInfo(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (hasSignature) {
                    if (customBitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = customBitmap,
                                contentDescription = "Ảnh chữ ký PNG",
                                modifier = Modifier
                                    .height(100.dp)
                                    .fillMaxWidth()
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SuccessGreen.copy(alpha = 0.12f))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✍️ Chữ ký điện tử \"$teacherSignatureName\" đã sẵn sàng",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Red.copy(alpha = 0.1f))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⚠️ Chưa cài đặt chữ ký điện tử",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Red
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { pickSignatureImageLauncher.launch("image/*") },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = "Tải ảnh PNG", tint = Color.White)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { showEditSignatureDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Sửa tên", tint = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            hasSignature = false
                            if (customSigFile.exists()) customSigFile.delete()
                            sigPrefs.edit().putBoolean("hasSig", false).apply()
                            Toast.makeText(context, "Đã xóa chữ ký thành công!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Red.copy(alpha = 0.12f))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Xóa chữ ký", tint = Color.Red)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Dialog Khai báo Đơn vị & GVCN (Header Trigger)
    if (showEditProfileDialog) {
        var name by remember { mutableStateOf(teacherProfile.teacherName) }
        var cls by remember { mutableStateOf(teacherProfile.className) }
        var school by remember { mutableStateOf(teacherProfile.schoolName) }
        var year by remember { mutableStateOf(teacherProfile.schoolYear) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = {
                Text(
                    text = "Khai báo Thông tin Đơn vị & GVCN",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Tên Giáo viên chủ nhiệm") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                    OutlinedTextField(
                        value = cls,
                        onValueChange = { cls = it },
                        label = { Text("Lớp chủ nhiệm") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                    OutlinedTextField(
                        value = school,
                        onValueChange = { school = it },
                        label = { Text("Tên Trường") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("Năm học") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newProf = TeacherProfile(
                            teacherName = name,
                            className = cls,
                            schoolName = school,
                            schoolYear = year
                        )
                        onTeacherProfileChanged(newProf)
                        teacherSignatureName = name
                        sigPrefs.edit().putString("sigName", name).apply()
                        showEditProfileDialog = false
                        Toast.makeText(context, "Đã cập nhật đồng bộ Header toàn bộ ứng dụng!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Lưu khai báo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    // Dialog Edit Signature Name
    if (showEditSignatureDialog) {
        var tempName by remember { mutableStateOf(teacherSignatureName) }
        AlertDialog(
            onDismissRequest = { showEditSignatureDialog = false },
            title = {
                Text(
                    text = "Cài đặt & Sửa Chữ ký Điện tử",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    Text("Nhập họ tên giáo viên xuất hiện dưới chữ ký báo cáo:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Họ tên giáo viên") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        teacherSignatureName = tempName
                        hasSignature = true
                        sigPrefs.edit().putString("sigName", tempName).putBoolean("hasSig", true).apply()
                        showEditSignatureDialog = false
                        Toast.makeText(context, "Đã cập nhật và lưu chữ ký giáo viên!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Lưu chữ ký")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditSignatureDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}
