package com.example.opios.data.repository

import com.example.opios.data.local.dao.ScheduleEntryDao
import com.example.opios.data.local.entity.ScheduleEntryEntity
import kotlinx.coroutines.flow.Flow

class ScheduleRepository(
    private val scheduleEntryDao: ScheduleEntryDao
) {
    suspend fun insertEntries(entries: List<ScheduleEntryEntity>) {
        scheduleEntryDao.insertAll(entries)
    }

    suspend fun insertEntry(entry: ScheduleEntryEntity) {
        scheduleEntryDao.insertScheduleEntry(entry)
    }

    fun getScheduleForDate(groupId: Int, date: String): Flow<List<ScheduleEntryEntity>> {
        return scheduleEntryDao.getScheduleForDateFlow(groupId, date)
    }

    fun getScheduleFromDate(groupId: Int, fromDate: String): Flow<List<ScheduleEntryEntity>> {
        return scheduleEntryDao.getScheduleFromDateFlow(groupId, fromDate)
    }

    suspend fun getScheduleForDateRange(groupId: Int, startDate: String, endDate: String): List<ScheduleEntryEntity> {
        return scheduleEntryDao.getScheduleForDateRange(groupId, startDate, endDate)
    }

    suspend fun deleteOldEntries(groupId: Int, beforeDate: String) {
        scheduleEntryDao.deleteOldEntries(groupId, beforeDate)
    }

    suspend fun clearAllForGroup(groupId: Int) {
        scheduleEntryDao.deleteAllForGroup(groupId)
    }
}