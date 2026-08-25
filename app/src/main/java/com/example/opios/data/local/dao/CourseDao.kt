package com.example.opios.data.local.dao

import androidx.room.*
import com.example.opios.data.local.entity.CourseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(courses: List<CourseEntity>)

    @Update
    suspend fun updateCourse(course: CourseEntity)

    @Query("SELECT * FROM courses ORDER BY title")
    suspend fun getAllCourses(): List<CourseEntity>

    @Query("SELECT * FROM courses WHERE subject = :subject")
    suspend fun getCoursesBySubject(subject: String): List<CourseEntity>

    @Query("SELECT * FROM courses WHERE id = :id")
    suspend fun getCourseById(id: String): CourseEntity?

    @Delete
    suspend fun deleteCourse(course: CourseEntity)

    @Query("DELETE FROM courses WHERE isFromMoodle = 1")
    suspend fun deleteMoodleCourses()

    @Query("SELECT * FROM courses ORDER BY title")
    fun getAllCoursesFlow(): Flow<List<CourseEntity>>
}