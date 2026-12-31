package com.trolygiaovien.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "schedule_overrides",
    indices = [
        Index(
            value = ["date", "session", "periodIndex"],
            unique = true,
            name = "index_schedule_overrides_date_session_periodIndex"
        )
    ]
)
data class ScheduleOverrideEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // Format YYYY-MM-DD
    val session: String, // "MORNING" or "AFTERNOON"
    val periodIndex: Int,
    val overrideType: String, // "CANCELLED", "SWAPPED", "CUSTOM"
    val customSubjectName: String = "",
    val customTopicName: String = "",
    val note: String = ""
)
