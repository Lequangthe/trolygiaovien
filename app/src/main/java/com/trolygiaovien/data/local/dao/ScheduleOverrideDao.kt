package com.trolygiaovien.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trolygiaovien.data.local.entity.ScheduleOverrideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleOverrideDao {
    @Query("SELECT * FROM schedule_overrides WHERE date = :date")
    fun getOverridesForDate(date: String): Flow<List<ScheduleOverrideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateOverride(override: ScheduleOverrideEntity)

    @Query("DELETE FROM schedule_overrides WHERE date = :date AND session = :session AND periodIndex = :periodIndex")
    suspend fun removeOverride(date: String, session: String, periodIndex: Int)
}
