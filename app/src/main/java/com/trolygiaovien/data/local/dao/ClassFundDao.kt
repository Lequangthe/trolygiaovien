package com.trolygiaovien.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trolygiaovien.data.local.entity.ClassFundEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassFundDao {
    @Query("SELECT * FROM class_funds ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<ClassFundEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: ClassFundEntity): Long
}
