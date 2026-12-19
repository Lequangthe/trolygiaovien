package com.trolygiaovien.domain

import com.trolygiaovien.data.local.entity.StudentEntity

object ExcelImporterExporter {

    /**
     * Mô phỏng tạo mẫu CSV / Excel danh sách học sinh Lớp 3A6
     */
    fun exportStudentListToCsv(students: List<StudentEntity>): String {
        val sb = StringBuilder()
        sb.append("STT,Mã Học Sinh,Họ và Tên,Giới Tính,Ngày Sinh,SĐT Phụ Huynh,Chức Vụ\n")

        students.forEachIndexed { index, student ->
            val position = if (student.isMonitor) "Lớp trưởng" else "Học sinh"
            sb.append("${index + 1},${student.studentCode},${student.fullName},${student.gender},${student.dateOfBirth},${student.parentPhone},$position\n")
        }

        return sb.toString()
    }

    /**
     * Mô phỏng đọc danh sách học sinh từ CSV tệp nhập vào
     */
    fun parseCsvToStudents(csvText: String, classId: Long): List<StudentEntity> {
        val lines = csvText.lines()
        if (lines.size <= 1) return emptyList()

        val students = mutableListOf<StudentEntity>()
        lines.drop(1).forEach { line ->
            val parts = line.split(",")
            if (parts.size >= 5) {
                students.add(
                    StudentEntity(
                        classId = classId,
                        studentCode = parts.getOrNull(1)?.trim() ?: "HS_IMPORT",
                        fullName = parts.getOrNull(2)?.trim() ?: "Học sinh mới",
                        gender = parts.getOrNull(3)?.trim() ?: "Nam",
                        dateOfBirth = parts.getOrNull(4)?.trim() ?: "01/01/2016",
                        parentPhone = parts.getOrNull(5)?.trim() ?: "",
                        isMonitor = false
                    )
                )
            }
        }
        return students
    }
}
