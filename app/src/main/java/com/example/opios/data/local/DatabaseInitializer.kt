// DataSeeder.kt
package com.example.opios.data.local

import com.example.opios.data.local.dao.DetailItemDao
import com.example.opios.data.local.dao.SemesterDao
import com.example.opios.data.local.dao.SubjectDao
import com.example.opios.data.mapper.toEntity
import com.example.opios.presentation.marks.mockSemesters

class DataSeeder(
    private val semesterDao: SemesterDao,
    private val subjectDao: SubjectDao,
    private val detailItemDao: DetailItemDao
) {
    suspend fun seed() {
        // Проверяем, есть ли уже данные
        if (semesterDao.getAllSemesters().isNotEmpty()) {
            return
        }

        // Вставляем семестры
        val semesterEntities = mockSemesters.map { it.toEntity() }
        semesterDao.insertAll(semesterEntities)

        // Вставляем предметы
        val subjectEntities = mockSemesters.flatMap { semester ->
            semester.subjects.map { subject ->
                subject.toEntity(semester.key)
            }
        }
        subjectDao.insertAll(subjectEntities)

        // Вставляем детали
        val detailEntities = mockSemesters.flatMap { semester ->
            semester.subjects.flatMap { subject ->
                subject.details.map { detail ->
                    detail.toEntity(subject.id) // subject.id из мока
                }
            }
        }
        detailItemDao.insertAll(detailEntities)
    }
}