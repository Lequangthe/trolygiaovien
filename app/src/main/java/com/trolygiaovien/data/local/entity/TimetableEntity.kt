package com.trolygiaovien.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timetable_entries")
data class TimetableEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dayOfWeek: Int, // 2 = Thứ Hai, 3 = Thứ Ba, ..., 7 = Thứ Bảy
    val session: String, // "MORNING" or "AFTERNOON"
    val periodIndex: Int, // 1 to 5 for morning, 1 to 4 for afternoon
    val subjectName: String,
    val className: String,
    val topicName: String = ""
)
