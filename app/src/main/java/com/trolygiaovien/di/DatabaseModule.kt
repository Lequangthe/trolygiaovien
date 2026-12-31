package com.trolygiaovien.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.trolygiaovien.data.local.AppDatabase
import com.trolygiaovien.data.local.SeedDataLoader
import com.trolygiaovien.data.local.dao.AttendanceDao
import com.trolygiaovien.data.local.dao.ClassFundDao
import com.trolygiaovien.data.local.dao.ClassroomDao
import com.trolygiaovien.data.local.dao.EvaluationTT27Dao
import com.trolygiaovien.data.local.dao.ScheduleOverrideDao
import com.trolygiaovien.data.local.dao.StudentDao
import com.trolygiaovien.data.local.dao.SubjectDao
import com.trolygiaovien.data.local.dao.TaskNoteDao
import com.trolygiaovien.data.local.dao.TimetableDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                DELETE FROM schedule_overrides
                WHERE id NOT IN (
                    SELECT MAX(id) FROM schedule_overrides GROUP BY date, session, periodIndex
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS index_schedule_overrides_date_session_periodIndex
                ON schedule_overrides(date, session, periodIndex)
                """.trimIndent()
            )
        }
    }

    private val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE attendance ADD COLUMN session TEXT NOT NULL DEFAULT 'Sáng'"
            )
            db.execSQL(
                """
                DELETE FROM attendance
                WHERE id NOT IN (
                    SELECT MAX(id) FROM attendance GROUP BY studentId, date, session
                )
                """.trimIndent()
            )
            db.execSQL("DROP INDEX IF EXISTS index_attendance_studentId_date")
            db.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS index_attendance_studentId_date_session
                ON attendance(studentId, date, session)
                """.trimIndent()
            )
        }
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        databaseProvider: Provider<AppDatabase>
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "trolygiaovien.db"
        )
            .addMigrations(MIGRATION_4_5, MIGRATION_5_6)
            .fallbackToDestructiveMigration()
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(Dispatchers.IO).launch {
                        val appDb = databaseProvider.get()
                        SeedDataLoader.populateInitialData(
                            appDb.classroomDao(),
                            appDb.studentDao(),
                            appDb.subjectDao(),
                            appDb.timetableDao()
                        )
                    }
                }
            })
            .build()
    }

    @Provides
    fun provideClassroomDao(database: AppDatabase): ClassroomDao = database.classroomDao()

    @Provides
    fun provideStudentDao(database: AppDatabase): StudentDao = database.studentDao()

    @Provides
    fun provideSubjectDao(database: AppDatabase): SubjectDao = database.subjectDao()

    @Provides
    fun provideTimetableDao(database: AppDatabase): TimetableDao = database.timetableDao()

    @Provides
    fun provideScheduleOverrideDao(database: AppDatabase): ScheduleOverrideDao = database.scheduleOverrideDao()

    @Provides
    fun provideEvaluationTT27Dao(database: AppDatabase): EvaluationTT27Dao = database.evaluationTT27Dao()

    @Provides
    fun provideAttendanceDao(database: AppDatabase): AttendanceDao = database.attendanceDao()

    @Provides
    fun provideTaskNoteDao(database: AppDatabase): TaskNoteDao = database.taskNoteDao()

    @Provides
    fun provideClassFundDao(database: AppDatabase): ClassFundDao = database.classFundDao()
}
