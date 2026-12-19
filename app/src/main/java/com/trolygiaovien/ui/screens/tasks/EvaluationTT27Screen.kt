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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.trolygiaovien.domain.TT27GradeCalculator
import com.trolygiaovien.ui.theme.PurplePrimary
import com.trolygiaovien.ui.theme.SuccessGreen
import com.trolygiaovien.ui.theme.WarningOrange

@Composable
fun EvaluationTT27Screen() {
    val context = LocalContext.current
    var selectedTerm by remember { mutableStateOf("HK1") }
    val terms = listOf("GK1", "HK1", "GK2", "CN")

    // Mock initial 5 students for 3A6 demo UI
    val sampleStudents = remember {
        listOf(
            "Nguyễn An Bình", "Trần Quốc Bảo", "Lê Thị Cẩm", "Phạm Đăng Khoa", "Vũ Hoàng Dung"
        )
    }

    val studentScores = remember {
        mutableStateMapOf(
            "Nguyễn An Bình" to "9.5",
            "Trần Quốc Bảo" to "8.0",
            "Lê Thị Cẩm" to "10.0",
            "Phạm Đăng Khoa" to "4.5",
            "Vũ Hoàng Dung" to "7.5"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Term Selector Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kỳ đánh giá:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row {
                terms.forEach { term ->
                    FilterChip(
                        selected = selectedTerm == term,
                        onClick = { selectedTerm = term },
                        label = { Text(term) },
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Grade Table Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PurplePrimary.copy(alpha = 0.1f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Họ và tên học sinh", fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
                Text("Điểm KTĐK", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Mức TT27", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Student Roster & Evaluation List
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(sampleStudents) { studentName ->
                val currentScoreText = studentScores[studentName] ?: "0.0"
                val score = currentScoreText.toDoubleOrNull() ?: 0.0
                val calculatedLevel = TT27GradeCalculator.calculateSubjectLevel(score)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = studentName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(2f)
                        )

                        OutlinedTextField(
                            value = currentScoreText,
                            onValueChange = { studentScores[studentName] = it },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .padding(end = 8.dp),
                            singleLine = true
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when (calculatedLevel) {
                                        "T" -> SuccessGreen.copy(alpha = 0.15f)
                                        "H" -> PurplePrimary.copy(alpha = 0.15f)
                                        else -> WarningOrange.copy(alpha = 0.15f)
                                    }
                                )
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = TT27GradeCalculator.getLevelDisplay(calculatedLevel),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = when (calculatedLevel) {
                                    "T" -> SuccessGreen
                                    "H" -> PurplePrimary
                                    else -> WarningOrange
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                Toast.makeText(context, "Đã tự động tính toán & lưu Sổ TT27 ($selectedTerm) thành công!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
        ) {
            Text("⚡ Tự động gợi ý & Lưu Sổ TT27 ($selectedTerm)")
        }
    }
}
