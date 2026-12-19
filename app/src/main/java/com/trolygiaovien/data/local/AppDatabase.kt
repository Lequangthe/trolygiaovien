package com.trolygiaovien.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.trolygiaovien.data.local.dao.AttendanceDao
import com.trolygiaovien.data.local.dao.ClassFundDao
import com.trolygiaovien.data.local.dao.ClassroomDao
import com.trolygiaovien.data.local.dao.EvaluationTT27Dao
import com.trolygiaovien.data.local.dao.ScheduleOverrideDao
import com.trolygiaovien.data.local.dao.StudentDao
import com.trolygiaovien.data.local.dao.SubjectDao
import com.trolygiaovien.data.local.dao.TaskNoteDao
import com.trolygiaovien.data.local.dao.TimetableDao
import com.trolygiaovien.data.local.entity.AttendanceEntity
import com.trolygiaovien.data.local.entity.ClassFundEntity
import com.trolygiaovien.data.local.entity.ClassroomEntity
import com.trolygiaovien.data.local.entity.EvaluationTT27Entity
import com.trolygiaovien.data.local.entity.ScheduleOverrideEntity
import com.trolygiaovien.data.local.entity.StudentEntity
import com.trolygiaovien.data.local.entity.SubjectEntity
import com.trolygiaovien.data.local.entity.TaskNoteEntity
import com.trolygiaovien.data.local.entity.TimetableEntity

@Database(
    entities = [
        ClassroomEntity::class,
        StudentEntity::class,
        SubjectEntity::class,
        TimetableEntity::class,
        ScheduleOverrideEntity::class,
        EvaluationTT27Entity::class,
        AttendanceEntity::class,
        TaskNoteEntity::class,
        ClassFundEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun classroomDao(): ClassroomDao
    abstract fun studentDao(): StudentDao
    abstract fun subjectDao(): SubjectDao
    abstract fun timetableDao(): TimetableDao
    abstract fun scheduleOverrideDao(): ScheduleOverrideDao
    abstract fun evaluationTT27Dao(): EvaluationTT27Dao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun taskNoteDao(): TaskNoteDao
    abstract fun classFundDao(): ClassFundDao
}
