package com.trolygiaovien.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "classrooms")
data class ClassroomEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val className: String,
    val schoolYear: String,
    val gradeLevel: Int,
    val totalStudents: Int = 0
)
