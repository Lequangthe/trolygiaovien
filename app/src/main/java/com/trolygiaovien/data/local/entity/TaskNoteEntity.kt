package com.trolygiaovien.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_notes")
data class TaskNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String = "",
    val category: String = "CHUYEN_MON", // "CHUYEN_MON", "CHU_NHIEM", "CUOC_HOP"
    val dueDate: String = "",
    val isCompleted: Boolean = false
)
