package com.example.opios.data.local

import android.content.Context
import androidx.room.*
import com.example.opios.data.local.dao.*
import com.example.opios.data.local.entity.*

@Database(
    entities = [
        GroupEntity::class,
        TeacherEntity::class,
        ScheduleEntryEntity::class,
        SemesterEntity::class,
        SubjectEntity::class,
        DetailItemEntity::class,
        WorkEntity::class,
        LinkEntity::class,
        CourseEntity::class,
        GroupMateEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun groupDao(): GroupDao
    abstract fun teacherDao(): TeacherDao
    abstract fun scheduleEntryDao(): ScheduleEntryDao
    abstract fun semesterDao(): SemesterDao
    abstract fun subjectDao(): SubjectDao
    abstract fun detailItemDao(): DetailItemDao
    abstract fun workDao(): WorkDao
    abstract fun linkDao(): LinkDao
    abstract fun courseDao(): CourseDao
    abstract fun groupMateDao(): GroupMateDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "opios_database"
                )
                    .fallbackToDestructiveMigration() // для разработки (пока нет миграций)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}