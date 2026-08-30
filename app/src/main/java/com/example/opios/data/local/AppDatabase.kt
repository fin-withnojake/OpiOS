package com.example.opios.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.opios.data.local.dao.*
import com.example.opios.data.local.entity.*

@Database(
    entities = [
        CourseEntity::class,
        DetailItemEntity::class,
        GroupEntity::class,
        GroupMateEntity::class,
        LinkEntity::class,
        ScheduleEntryEntity::class,
        SemesterEntity::class,
        SubjectEntity::class,
        TeacherEntity::class,
        WorkEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun courseDao(): CourseDao
    abstract fun detailItemDao(): DetailItemDao
    abstract fun groupDao(): GroupDao
    abstract fun groupMateDao(): GroupMateDao
    abstract fun linkDao(): LinkDao
    abstract fun scheduleEntryDao(): ScheduleEntryDao
    abstract fun semesterDao(): SemesterDao
    abstract fun subjectDao(): SubjectDao
    abstract fun teacherDao(): TeacherDao
    abstract fun workDao(): WorkDao

    companion object {
        private const val DB_NAME = "app_database"

        @Volatile
        private var instance: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE courses ADD COLUMN isFromMoodle INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE courses ADD COLUMN moodleId TEXT")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration() // только для разработки, потом убрать
                    .build().also { instance = it }
            }
        }
    }
}