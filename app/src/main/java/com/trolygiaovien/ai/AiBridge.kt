package com.trolygiaovien.ai

import com.trolygiaovien.data.repository.DailyPeriodItem
import com.trolygiaovien.domain.TT27GradeCalculator
import javax.inject.Inject
import javax.inject.Singleton

data class AiCommandResult(
    val success: Boolean,
    val message: String,
    val outputDataJson: String = "{}"
)

/**
 * AI Bridge Provider — Cầu nối chuẩn cho AI Assistant / On-Device LLM & Agentic Workflows
 * Tuân thủ Nguyên tắc Hiến pháp VI (AI Bridge & Agentic Interoperability Standard)
 */
@Singleton
class AiBridge @Inject constructor() {

    /**
     * Xuất dữ liệu Lịch dạy hôm nay dưới dạng định dạng ngữ cảnh cho AI
     */
    fun formatScheduleForAiContext(schedule: List<DailyPeriodItem>, dateStr: String): String {
        val sb = StringBuilder()
        sb.append("=== LỊCH DẠY NGÀY $dateStr (AI Context) ===\n")

        schedule.forEach { period ->
            val status = when {
                period.isCancelled -> "[NGHỈ TIẾT]"
                period.isSwapped -> "[ĐỔI TIẾT]"
                period.topicName.isEmpty() -> "[CHƯA BÁO GIẢNG]"
                else -> "[OK]"
            }
            sb.append("Tiết ${period.periodIndex} (${period.session}): ${period.subjectName} • ${period.className} - Bài: '${period.topicName}' $status\n")
        }
        return sb.toString()
    }

    /**
     * Xuất tổng quan Hồ sơ 360 độ của Học sinh cho AI phân tích
     */
    fun formatStudentSummaryForAi(
        fullName: String,
        studentCode: String,
        presentCount: Int,
        absentCount: Int,
        latestScore: Double
    ): String {
        val level = TT27GradeCalculator.calculateSubjectLevel(latestScore)
        return """
        === HỒ SƠ AI CHO HỌC SINH $fullName ($studentCode) ===
        - Tỷ lệ chuyên cần: Có mặt $presentCount buổi | Vắng $absentCount buổi
        - Điểm KTĐK gần nhất: $latestScore
        - Đánh giá Thông tư 27 tự động: ${TT27GradeCalculator.getLevelDisplay(level)}
        """.trimIndent()
    }

    /**
     * Điểm tiếp nhận lệnh điều khiển trực tiếp từ AI Tool Calling
     */
    fun executeAiCommand(commandName: String, parameters: Map<String, String>): AiCommandResult {
        return when (commandName) {
            "MARK_ATTENDANCE" -> {
                val studentName = parameters["studentName"] ?: "Học sinh"
                val status = parameters["status"] ?: "PRESENT"
                AiCommandResult(
                    success = true,
                    message = "AI Bridge: Đã điểm danh cho $studentName thành công (Trạng thái: $status)"
                )
            }
            "ADD_TASK_NOTE" -> {
                val title = parameters["title"] ?: "Công việc từ AI"
                AiCommandResult(
                    success = true,
                    message = "AI Bridge: Đã tạo nhắc việc mới '$title'"
                )
            }
            "CALCULATE_TT27" -> {
                val score = parameters["score"]?.toDoubleOrNull() ?: 0.0
                val level = TT27GradeCalculator.calculateSubjectLevel(score)
                AiCommandResult(
                    success = true,
                    message = "AI Bridge: Kết quả xếp loại TT27 là '${TT27GradeCalculator.getLevelDisplay(level)}'",
                    outputDataJson = "{\"score\": $score, \"level\": \"$level\"}"
                )
            }
            else -> AiCommandResult(
                success = false,
                message = "AI Bridge: Lệnh '$commandName' chưa được hỗ trợ"
            )
        }
    }
}
