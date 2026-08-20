package com.example.opios.data.repository

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.opios.data.local.AppDatabase
import com.example.opios.data.local.entity.ScheduleEntryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScheduleRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: ScheduleRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        repository = ScheduleRepository(database.scheduleEntryDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testInsertAndGetSchedule() = runBlocking {
        val entry = ScheduleEntryEntity(
            groupId = 1,
            date = "01-09-2025",
            timeStart = "09:00",
            timeEnd = "10:30",
            subject = "Математика",
            lessonType = "Лекция",
            teacherName = "Иванов И.И.",
            room = "301"
        )
        repository.insertEntry(entry)

        val entries = repository.getScheduleForDate(1, "01-09-2025").first()
        assertEquals(1, entries.size)
        assertEquals("Математика", entries[0].subject)
    }

    @Test
    fun testInsertMultipleAndGetFromDate() = runBlocking {
        val entries = listOf(
            ScheduleEntryEntity(groupId = 1, date = "01-09-2025", timeStart = "09:00", timeEnd = "10:30", subject = "Математика", lessonType = "Лекция"),
            ScheduleEntryEntity(groupId = 1, date = "02-09-2025", timeStart = "10:40", timeEnd = "12:10", subject = "Физика", lessonType = "Практика"),
            ScheduleEntryEntity(groupId = 1, date = "01-09-2025", timeStart = "14:00", timeEnd = "15:30", subject = "Информатика", lessonType = "Лабораторная")
        )
        repository.insertEntries(entries)

        val fromDate = "01-09-2025"
        val result = repository.getScheduleFromDate(1, fromDate).first()
        assertEquals(3, result.size)
        // Проверим, что все даты >= fromDate
        assert(result.all { it.date >= fromDate })
    }
}