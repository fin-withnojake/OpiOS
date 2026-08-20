package com.example.opios.data.local.dao

import androidx.room.*
import com.example.opios.data.local.entity.SubjectEntity

@Dao
interface SubjectDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SubjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(subjects: List<SubjectEntity>)

    @Query("SELECT * FROM subjects WHERE semesterKey = :semesterKey ORDER BY name")
    suspend fun getSubjectsForSemester(semesterKey: String): List<SubjectEntity>

    @Query("SELECT * FROM subjects WHERE id = :subjectId")
    suspend fun getSubjectById(subjectId: Int): SubjectEntity?

    @Query("SELECT DISTINCT name FROM subjects")
    suspend fun getAllSubjectNames(): List<String>

    @Query("DELETE FROM subjects WHERE semesterKey = :semesterKey")
    suspend fun deleteSubjectsForSemester(semesterKey: String)

    @Query("DELETE FROM subjects")
    suspend fun deleteAll()
}