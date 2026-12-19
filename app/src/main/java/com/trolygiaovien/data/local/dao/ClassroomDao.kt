package com.trolygiaovien.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trolygiaovien.data.local.entity.ClassroomEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassroomDao {
    @Query("SELECT * FROM classrooms")
    fun getAllClassrooms(): Flow<List<ClassroomEntity>>

    @Query("SELECT * FROM classrooms")
    suspend fun getAllClassroomsList(): List<ClassroomEntity>

    @Query("SELECT * FROM classrooms WHERE className = :name LIMIT 1")
    suspend fun getClassroomByName(name: String): ClassroomEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassroom(classroom: ClassroomEntity): Long

    @Query("SELECT COUNT(*) FROM classrooms")
    suspend fun getClassroomCount(): Int
}
