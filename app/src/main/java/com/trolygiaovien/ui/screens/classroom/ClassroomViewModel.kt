package com.trolygiaovien.ui.screens.classroom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trolygiaovien.data.local.dao.StudentDao
import com.trolygiaovien.data.local.entity.StudentEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClassroomViewModel @Inject constructor(
    private val studentDao: StudentDao
) : ViewModel() {

    val studentList: StateFlow<List<StudentEntity>> = studentDao.getStudentsByClass(1)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addStudent(student: StudentEntity) {
        viewModelScope.launch {
            studentDao.insertStudents(listOf(student))
        }
    }

    fun updateStudent(student: StudentEntity) {
        viewModelScope.launch {
            studentDao.insertStudents(listOf(student))
        }
    }

    fun deleteStudent(studentId: Long) {
        viewModelScope.launch {
            studentDao.deleteStudent(studentId)
        }
    }

    fun saveImportedStudents(students: List<StudentEntity>) {
        viewModelScope.launch {
            studentDao.insertStudents(students)
        }
    }
}
