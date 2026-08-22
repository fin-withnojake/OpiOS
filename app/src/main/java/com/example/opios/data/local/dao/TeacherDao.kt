package com.example.opios.data.local.dao

import androidx.room.*
import com.example.opios.data.local.entity.TeacherEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TeacherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: TeacherEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(teachers: List<TeacherEntity>)

    @Query("SELECT * FROM teachers ORDER BY fullName")
    suspend fun getAllTeachers(): List<TeacherEntity>

    @Query("SELECT * FROM teachers WHERE fullName LIKE '%' || :query || '%'")
    suspend fun searchTeachers(query: String): List<TeacherEntity>

    @Query("SELECT * FROM teachers WHERE id = :teacherId")
    suspend fun getTeacherById(teacherId: Int): TeacherEntity?

    // --- Новые методы для "моих" преподавателей ---
    @Query("SELECT DISTINCT teacherName FROM schedule_entries WHERE groupId = :groupId")
    suspend fun getDistinctTeachersForGroup(groupId: Int): List<String>

    @Query("SELECT * FROM teachers WHERE fullName = :name LIMIT 1")
    suspend fun getTeacherByName(name: String): TeacherEntity?

    @Query("DELETE FROM teachers")
    suspend fun deleteAll()

    @Query("SELECT * FROM teachers ORDER BY fullName")
    fun getAllTeachersFlow(): Flow<List<TeacherEntity>>
}