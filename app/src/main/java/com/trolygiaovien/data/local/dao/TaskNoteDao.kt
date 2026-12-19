package com.trolygiaovien.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trolygiaovien.data.local.entity.TaskNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskNoteDao {
    @Query("SELECT * FROM task_notes ORDER BY isCompleted ASC, id DESC")
    fun getAllTaskNotes(): Flow<List<TaskNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaskNote(taskNote: TaskNoteEntity): Long

    @Query("UPDATE task_notes SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateTaskStatus(id: Long, isCompleted: Boolean)
}
