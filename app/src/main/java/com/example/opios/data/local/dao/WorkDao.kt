package com.example.opios.data.local.dao

import androidx.room.*
import com.example.opios.data.local.entity.WorkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWork(work: WorkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(works: List<WorkEntity>)

    @Update
    suspend fun updateWork(work: WorkEntity)

    @Query("SELECT * FROM works WHERE isArchived = 0 ORDER BY dueDate ASC")
    suspend fun getActiveWorks(): List<WorkEntity>

    @Query("SELECT * FROM works WHERE isArchived = 1 ORDER BY dueDate DESC")
    suspend fun getArchivedWorks(): List<WorkEntity>

    @Query("SELECT * FROM works WHERE id = :id")
    suspend fun getWorkById(id: String): WorkEntity?

    @Query("SELECT * FROM works WHERE subject = :subject AND isArchived = 0")
    suspend fun getActiveWorksBySubject(subject: String): List<WorkEntity>

    @Query("SELECT * FROM works WHERE isArchived = 0 AND dueDate IS NOT NULL AND dueDate <= :date")
    suspend fun getActiveWorksDueBefore(date: String): List<WorkEntity>

    @Delete
    suspend fun deleteWork(work: WorkEntity)

    @Query("DELETE FROM works")
    suspend fun deleteAll()

    @Query("SELECT * FROM works WHERE isArchived = 0 ORDER BY dueDate ASC")
    fun getActiveWorksFlow(): Flow<List<WorkEntity>>

    @Query("SELECT * FROM works WHERE isArchived = 1 ORDER BY dueDate DESC")
    fun getArchivedWorksFlow(): Flow<List<WorkEntity>>
}