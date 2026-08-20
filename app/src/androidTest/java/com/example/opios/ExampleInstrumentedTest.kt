package com.example.opios.data.repository

import android.content.Context
import androidx.room3.*
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.opios.data.local.AppDatabase
import com.example.opios.presentation.reference.WorkItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReferenceRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: ReferenceRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).build()
        repository = ReferenceRepository(
            workDao = database.workDao(),
            linkDao = database.linkDao(),
            courseDao = database.courseDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testInsertAndGetWork() = runBlocking {
        val work = WorkItem(
            id = "test-id-1",
            title = "Тестовая работа",
            subject = "Математика",
            dueDate = "01-01-2025",
            status = false
        )
        repository.insertWork(work)

        val works = repository.getActiveWorks()
        assertEquals(1, works.size)
        assertEquals("Тестовая работа", works[0].title)
    }

    @Test
    fun testFlowEmitsUpdates() = runBlocking {
        val work1 = WorkItem(
            id = "flow-id-1",
            title = "Работа 1",
            subject = "Физика",
            dueDate = "02-02-2025",
            status = false
        )
        val work2 = WorkItem(
            id = "flow-id-2",
            title = "Работа 2",
            subject = "Физика",
            dueDate = "03-03-2025",
            status = false
        )

        repository.insertWork(work1)
        repository.insertWork(work2)

        val flow = repository.getActiveWorksFlow()
        val list = flow.first()
        assertEquals(2, list.size)
    }
}