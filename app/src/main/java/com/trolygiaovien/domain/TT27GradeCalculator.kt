package com.trolygiaovien.domain

object TT27GradeCalculator {

    /**
     * Tự động gợi ý Mức đánh giá môn học (T / H / C) dựa trên điểm KTĐK
     * Theo Thông tư 27/2020/TT-BGDĐT
     */
    fun calculateSubjectLevel(testScore: Double): String {
        return when {
            testScore >= 9.0 -> "T" // Hoàn thành tốt
            testScore >= 5.0 -> "H" // Hoàn thành
            else -> "C"             // Chưa hoàn thành
        }
    }

    /**
     * Tự động gợi ý Đánh giá Năng lực & Phẩm chất (T / Đ / C)
     */
    fun calculateBehaviorLevel(scoreAverage: Double): String {
        return when {
            scoreAverage >= 8.5 -> "T" // Tốt
            scoreAverage >= 5.0 -> "Đ" // Đạt
            else -> "C"                // Cần cố gắng
        }
    }

    fun getLevelDisplay(level: String): String {
        return when (level) {
            "T" -> "Tốt (T)"
            "H" -> "Hoàn thành (H)"
            "Đ" -> "Đạt (Đ)"
            "C" -> "Chưa hoàn thành (C)"
            else -> level
        }
    }
}
