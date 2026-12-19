package com.trolygiaovien.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "evaluations_tt27",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["studentId", "term", "subjectCode"])]
)
data class EvaluationTT27Entity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentId: Long,
    val term: String, // "GK1", "HK1", "GK2", "CN"
    val subjectCode: String,
    val testScore: Double = 0.0, // Điểm KTĐK (0-10)
    val subjectLevel: String = "H", // "T", "H", "C"
    val competencyLevel: String = "Đ", // "T", "Đ", "C"
    val qualityLevel: String = "Đ", // "T", "Đ", "C"
    val note: String = ""
)
