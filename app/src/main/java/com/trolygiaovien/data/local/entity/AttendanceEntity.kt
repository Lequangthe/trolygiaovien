package com.trolygiaovien.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(
            value = ["studentId", "date", "session"],
            unique = true,
            name = "index_attendance_studentId_date_session"
        )
    ]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentId: Long,
    val date: String, // YYYY-MM-DD
    val session: String = "Sáng", // "Sáng" or "Chiều"
    val status: String, // "PRESENT", "EXCUSED", "UNEXCUSED"
    val reason: String = ""
)
