package com.trolygiaovien.ui.screens.tasks

import com.trolygiaovien.data.local.entity.AttendanceEntity
import com.trolygiaovien.data.local.entity.StudentEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class AttendanceViewModelTest {

    private val sampleStudents = listOf(
        StudentEntity(id = 1, classId = 1, studentCode = "HS01", fullName = "Nguyễn Văn A", gender = "Nam", dateOfBirth = "01/01/2018"),
        StudentEntity(id = 2, classId = 1, studentCode = "HS02", fullName = "Trần Thị B", gender = "Nữ", dateOfBirth = "02/02/2018")
    )

    @Test
    fun buildHistoryLogs_groupsByDateAndSession_andFormatsAbsences() {
        val records = listOf(
            AttendanceEntity(id = 1, studentId = 1, date = "2026-12-31", session = "Sáng", status = "PRESENT"),
            AttendanceEntity(id = 2, studentId = 2, date = "2026-12-31", session = "Sáng", status = "EXCUSED"),
            AttendanceEntity(id = 3, studentId = 1, date = "2026-12-31", session = "Chiều", status = "UNEXCUSED"),
            AttendanceEntity(id = 4, studentId = 2, date = "2026-12-31", session = "Chiều", status = "PRESENT")
        )

        val logs = AttendanceViewModel.buildHistoryLogs(records, sampleStudents)

        assertEquals(2, logs.size)
        val morning = logs.first { it.session == "Sáng" }
        assertEquals(1, morning.presentCount)
        assertEquals(1, morning.absentCount)
        assertEquals(listOf("Trần Thị B (Có phép)"), morning.absentStudents)

        val afternoon = logs.first { it.session == "Chiều" }
        assertEquals(1, afternoon.presentCount)
        assertEquals(listOf("Nguyễn Văn A (Không phép)"), afternoon.absentStudents)
    }

    @Test
    fun buildAbsenceSummary_countsExcusedAndUnexcusedSeparately() {
        val records = listOf(
            AttendanceEntity(studentId = 1, date = "2026-12-30", session = "Sáng", status = "EXCUSED"),
            AttendanceEntity(studentId = 1, date = "2026-12-31", session = "Sáng", status = "UNEXCUSED"),
            AttendanceEntity(studentId = 2, date = "2026-12-31", session = "Sáng", status = "PRESENT")
        )

        val summary = AttendanceViewModel.buildAbsenceSummary(records)

        assertEquals(StudentAbsenceCount(excusedCount = 1, unexcusedCount = 1), summary[1L])
        assertEquals(StudentAbsenceCount(excusedCount = 0, unexcusedCount = 0), summary[2L])
    }
}
