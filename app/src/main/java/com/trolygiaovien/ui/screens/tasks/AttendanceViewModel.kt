package com.trolygiaovien.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trolygiaovien.data.local.dao.AttendanceDao
import com.trolygiaovien.data.local.dao.StudentDao
import com.trolygiaovien.data.local.entity.AttendanceEntity
import com.trolygiaovien.data.local.entity.StudentEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class AttendanceHistoryLog(
    val date: String,
    val session: String,
    val totalStudents: Int,
    val presentCount: Int,
    val absentCount: Int,
    val absentStudents: List<String>
)

data class StudentAbsenceCount(
    val excusedCount: Int = 0,
    val unexcusedCount: Int = 0
) {
    val totalAbsent: Int get() = excusedCount + unexcusedCount
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AttendanceViewModel @Inject constructor(
    studentDao: StudentDao,
    private val attendanceDao: AttendanceDao
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now().toString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _selectedSession = MutableStateFlow("Sáng")
    val selectedSession: StateFlow<String> = _selectedSession.asStateFlow()

    val students: StateFlow<List<StudentEntity>> = studentDao.getStudentsByClass(1)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val savedSlotRecords: StateFlow<Map<Long, String>> = combine(_selectedDate, _selectedSession) { date, session ->
        date to session
    }.flatMapLatest { (date, session) ->
        attendanceDao.getAttendanceByDateAndSession(date, session)
            .map { list -> list.associate { it.studentId to it.status } }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    val allAttendanceRecords: StateFlow<List<AttendanceEntity>> = attendanceDao.getAllAttendance()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun selectSession(session: String) {
        _selectedSession.value = session
    }

    fun saveAttendance(
        date: String,
        session: String,
        studentsList: List<StudentEntity>,
        statusMap: Map<Long, String>
    ) {
        if (studentsList.isEmpty()) return
        val entities = studentsList.map { student ->
            AttendanceEntity(
                studentId = student.id,
                date = date,
                session = session,
                status = statusMap[student.id] ?: "PRESENT"
            )
        }
        viewModelScope.launch {
            attendanceDao.saveAttendance(entities)
        }
    }

    companion object {
        internal fun buildHistoryLogs(
            records: List<AttendanceEntity>,
            students: List<StudentEntity>
        ): List<AttendanceHistoryLog> {
            if (records.isEmpty()) return emptyList()
            val studentNames = students.associate { it.id to it.fullName }
            return records
                .groupBy { it.date to it.session }
                .entries
                .sortedWith(
                    compareByDescending<Map.Entry<Pair<String, String>, List<AttendanceEntity>>> { it.key.first }
                        .thenByDescending { it.key.second }
                )
                .map { (key, slotRecords) ->
                    val presentCount = slotRecords.count { it.status == "PRESENT" }
                    val absentList = slotRecords
                        .filter { it.status != "PRESENT" }
                        .map { rec ->
                            val name = studentNames[rec.studentId] ?: "HS #${rec.studentId}"
                            val label = if (rec.status == "EXCUSED") "Có phép" else "Không phép"
                            "$name ($label)"
                        }
                    AttendanceHistoryLog(
                        date = key.first,
                        session = key.second,
                        totalStudents = slotRecords.size,
                        presentCount = presentCount,
                        absentCount = slotRecords.size - presentCount,
                        absentStudents = absentList
                    )
                }
        }

        internal fun buildAbsenceSummary(
            records: List<AttendanceEntity>
        ): Map<Long, StudentAbsenceCount> {
            return records
                .groupBy { it.studentId }
                .mapValues { (_, list) ->
                    StudentAbsenceCount(
                        excusedCount = list.count { it.status == "EXCUSED" },
                        unexcusedCount = list.count { it.status == "UNEXCUSED" }
                    )
                }
        }
    }
}
