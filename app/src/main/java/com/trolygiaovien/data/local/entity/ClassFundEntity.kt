package com.trolygiaovien.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "class_funds")
data class ClassFundEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val type: String, // "INCOME" or "EXPENSE"
    val amount: Double,
    val description: String
)
