package com.example.opios.data.local.dao

import androidx.room.*
import com.example.opios.data.local.entity.ScheduleEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduleEntry(entry: ScheduleEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<ScheduleEntryEntity>)

    @Query("SELECT * FROM schedule_entries WHERE groupId = :groupId AND date >= :fromDate ORDER BY date, timeStart")
    suspend fun getScheduleFromDate(groupId: Int, fromDate: String): List<ScheduleEntryEntity>

    @Query("SELECT * FROM schedule_entries WHERE groupId = :groupId AND date = :date ORDER BY timeStart")
    suspend fun getScheduleForDate(groupId: Int, date: String): List<ScheduleEntryEntity>

    @Query("SELECT * FROM schedule_entries WHERE groupId = :groupId AND date BETWEEN :startDate AND :endDate ORDER BY date, timeStart")
    suspend fun getScheduleForDateRange(groupId: Int, startDate: String, endDate: String): List<ScheduleEntryEntity>

    @Query("DELETE FROM schedule_entries WHERE groupId = :groupId AND date < :beforeDate")
    suspend fun deleteOldEntries(groupId: Int, beforeDate: String)

    @Query("DELETE FROM schedule_entries WHERE groupId = :groupId")
    suspend fun deleteAllForGroup(groupId: Int)

    @Query("DELETE FROM schedule_entries")
    suspend fun deleteAll()

    @Query("DELETE FROM schedule_entries WHERE groupId = :groupId AND date IN (:dates)")
    suspend fun deleteByDates(groupId: Int, dates: List<String>)

    @Query("SELECT * FROM schedule_entries WHERE groupId = :groupId AND date >= :fromDate ORDER BY date, timeStart")
    fun getScheduleFromDateFlow(groupId: Int, fromDate: String): Flow<List<ScheduleEntryEntity>>

    @Query("SELECT * FROM schedule_entries WHERE groupId = :groupId AND date = :date ORDER BY timeStart")
    fun getScheduleForDateFlow(groupId: Int, date: String): Flow<List<ScheduleEntryEntity>>

    // Новый метод для получения предметов преподавателя
    @Query("SELECT DISTINCT subject FROM schedule_entries WHERE groupId = :groupId AND teacherName = :teacherName")
    suspend fun getSubjectsForTeacher(groupId: Int, teacherName: String): List<String>
}