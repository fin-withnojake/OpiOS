package com.example.opios.data.repository

import android.util.Log
import com.example.opios.data.local.dao.ScheduleEntryDao
import com.example.opios.data.local.entity.ScheduleEntryEntity
import com.example.opios.data.network.ScheduleApiClient
import com.example.opios.data.network.dto.LessonDto
import kotlinx.coroutines.flow.Flow

class ScheduleRepository(
    private val scheduleEntryDao: ScheduleEntryDao
) {
    companion object {
        private const val TAG = "ScheduleRepository"
    }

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

    suspend fun refreshSchedule(groupId: Int, entries: List<ScheduleEntryEntity>) {
        scheduleEntryDao.deleteAllForGroup(groupId)
        scheduleEntryDao.insertAll(entries)
    }

    suspend fun fetchAndSaveWeek(groupId: Int, weekStartDate: String) {
        try {
            val response = ScheduleApiClient.apiService.getSchedule(groupId, weekStartDate)
            val allDays = response.numerator + response.denominator
            val allLessons = allDays.flatten()
            if (allLessons.isEmpty()) {
                Log.w(TAG, "No lessons for week $weekStartDate")
                return
            }

            // 🔥 ИСПРАВЛЕНИЕ: заменяем точки на дефисы, чтобы формат совпадал с БД
            val dates = allLessons.map { it.date.replace('.', '-') }.distinct()
            scheduleEntryDao.deleteByDates(groupId, dates)

            val entities = allLessons.map { lessonDtoToEntity(it, groupId) }
            scheduleEntryDao.insertAll(entities)
            Log.d(TAG, "Saved ${entities.size} entries for week $weekStartDate (dates: $dates)")
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching week $weekStartDate", e)
            throw e
        }
    }

    suspend fun clearGroup(groupId: Int) {
        scheduleEntryDao.deleteAllForGroup(groupId)
    }

    private fun lessonDtoToEntity(dto: LessonDto, groupId: Int): ScheduleEntryEntity {
        val formattedDate = dto.date.replace('.', '-')
        return ScheduleEntryEntity(
            groupId = groupId,
            date = formattedDate,
            timeStart = dto.startTime,
            timeEnd = dto.endTime,
            subject = dto.name,
            lessonType = mapLessonType(dto.type),
            teacherName = dto.lecturer,
            room = dto.classroom,
            onlineLink = if (dto.online == true) dto.link ?: "online" else null,
            updatedAt = System.currentTimeMillis()
        )
    }

    private fun mapLessonType(rawType: String): String {
        return when {
            rawType.contains("Лек", ignoreCase = true) -> "Лекция"
            rawType.contains("Практ", ignoreCase = true) -> "Практика"
            rawType.contains("Сем", ignoreCase = true) -> "Семинар"
            rawType.contains("Лаб", ignoreCase = true) -> "Лабораторная"
            rawType.contains("Физ", ignoreCase = true) -> "Физкультура"
            else -> rawType
        }
    }
}