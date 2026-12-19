package com.trolygiaovien.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "students",
    foreignKeys = [
        ForeignKey(
            entity = ClassroomEntity::class,
            parentColumns = ["id"],
            childColumns = ["classId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["classId"])]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val classId: Long,
    val studentCode: String = "",
    val fullName: String,
    val gender: String = "Nam", // "Nam" or "Nữ"
    val dateOfBirth: String = "",
    val placeOfBirth: String = "",
    val ethnicity: String = "",
    val address: String = "",
    val phone: String = "",
    val parentName: String = "",
    val parentPhone: String = "",
    val notes: String = "",
    val isMonitor: Boolean = false
)
