package com.trolygiaovien.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trolygiaovien.data.local.entity.EvaluationTT27Entity
import kotlinx.coroutines.flow.Flow

@Dao
interface EvaluationTT27Dao {
    @Query("SELECT * FROM evaluations_tt27 WHERE term = :term")
    fun getEvaluationsByTerm(term: String): Flow<List<EvaluationTT27Entity>>

    @Query("SELECT * FROM evaluations_tt27 WHERE studentId = :studentId")
    fun getEvaluationsForStudent(studentId: Long): Flow<List<EvaluationTT27Entity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateEvaluation(evaluation: EvaluationTT27Entity)
}
