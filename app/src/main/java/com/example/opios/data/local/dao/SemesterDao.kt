package com.example.opios.data.local.dao

import androidx.room.*
import com.example.opios.data.local.entity.SemesterEntity

@Dao
interface SemesterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemester(semester: SemesterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(semesters: List<SemesterEntity>)

    @Query("SELECT * FROM semesters ORDER BY key")
    suspend fun getAllSemesters(): List<SemesterEntity>

    @Query("SELECT * FROM semesters WHERE key = :semesterKey")
    suspend fun getSemesterByKey(semesterKey: String): SemesterEntity?

    @Query("DELETE FROM semesters")
    suspend fun deleteAll()
}