package com.example.opios.data.repository

import android.util.Log
import com.example.opios.data.local.dao.DetailItemDao
import com.example.opios.data.local.dao.SemesterDao
import com.example.opios.data.local.dao.SubjectDao
import com.example.opios.data.local.entity.DetailItemEntity
import com.example.opios.data.local.entity.SemesterEntity
import com.example.opios.data.local.entity.SubjectEntity
import com.example.opios.data.mapper.toDomain
import com.example.opios.domain.model.Semester
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class MarksRepository(
    private val semesterDao: SemesterDao,
    private val subjectDao: SubjectDao,
    private val detailItemDao: DetailItemDao
) {
    // --- Semesters ---
    suspend fun insertSemester(semester: SemesterEntity) {
        semesterDao.insertSemester(semester)
    }

    suspend fun insertSemesters(semesters: List<SemesterEntity>) {
        semesterDao.insertAll(semesters)
    }

    suspend fun getAllSemesters(): List<SemesterEntity> {
        return semesterDao.getAllSemesters()
    }


    // --- Subjects ---
    suspend fun insertSubject(subject: SubjectEntity) {
        subjectDao.insertSubject(subject)
    }

    suspend fun insertSubjects(subjects: List<SubjectEntity>) {
        subjectDao.insertAll(subjects)
    }

    suspend fun getSubjectsForSemester(semesterKey: String): List<SubjectEntity> {
        return subjectDao.getSubjectsForSemester(semesterKey)
    }

    suspend fun getSubjectById(id: Int): SubjectEntity? {
        return subjectDao.getSubjectById(id)
    }

    suspend fun getAllSubjectNames(): List<String> {
        return subjectDao.getAllSubjectNames()
    }

    suspend fun deleteSubjectsForSemester(semesterKey: String) {
        subjectDao.deleteSubjectsForSemester(semesterKey)
    }

    // --- Detail items ---
    suspend fun insertDetailItem(item: DetailItemEntity) {
        detailItemDao.insertDetailItem(item)
    }

    suspend fun insertDetailItems(items: List<DetailItemEntity>) {
        detailItemDao.insertAll(items)
    }

    suspend fun getDetailsForSubject(subjectId: Int): List<DetailItemEntity> {
        return detailItemDao.getDetailsForSubject(subjectId)
    }

    suspend fun getDetailsForSubjectByType(subjectId: Int, type: String): List<DetailItemEntity> {
        return detailItemDao.getDetailsForSubjectByType(subjectId, type)
    }

    suspend fun deleteDetailsForSubject(subjectId: Int) {
        detailItemDao.deleteDetailsForSubject(subjectId)
    }

    // --- Helpers ---
    suspend fun getFullSubject(subjectId: Int): Pair<SubjectEntity, List<DetailItemEntity>>? {
        val subject = subjectDao.getSubjectById(subjectId) ?: return null
        val details = detailItemDao.getDetailsForSubject(subjectId)
        return subject to details
    }

    suspend fun getAllSemestersWithSubjects(): List<Semester> {
        val semesterEntities = semesterDao.getAllSemesters()
        val sorted = semesterEntities.sortedBy {
            it.key.removePrefix("semester_").toIntOrNull() ?: 0
        }
        return sorted.map { semesterEntity ->
            val subjects = subjectDao.getSubjectsForSemester(semesterEntity.key)
            Log.d("MarksRepo", "Semester ${semesterEntity.key} has ${subjects.size} subjects")
            val subjectModels = subjects.map { subjectEntity ->
                val details = detailItemDao.getDetailsForSubject(subjectEntity.id)
                    .map { it.toDomain() }
                subjectEntity.toDomain(details)
            }
            semesterEntity.toDomain().copy(subjects = subjectModels)
        }
    }

    // ---------- Синхронизация с сервером ----------
    private val _syncEvent = MutableSharedFlow<Unit>(replay = 1)
    val syncEvent: SharedFlow<Unit> = _syncEvent.asSharedFlow()

    /**
     * Синхронизирует семестры и предметы из мапы, полученной с сайта.
     * Очищает все старые данные и вставляет новые.
     */
    suspend fun syncSemestersFromMap(semestersMap: Map<Int, List<String>>) {
        Log.d("MarksRepo", "syncSemestersFromMap called with ${semestersMap.size} semesters")
        // 1. Очищаем все старые данные (семестры, предметы, детали)
        semesterDao.deleteAll()
        subjectDao.deleteAll()
        detailItemDao.deleteAll()

        // 2. Преобразуем мапу в списки Entity
        val semesterEntities = semestersMap.map { (number, subjects) ->
            SemesterEntity(
                key = "semester_$number",
                label = "Семестр $number"
            )
        }

        val subjectEntities = semestersMap.flatMap { (number, subjects) ->
            val semesterKey = "semester_$number"
            subjects.map { subjectName ->
                SubjectEntity(
                    id = 0, // автоинкремент
                    semesterKey = semesterKey,
                    name = subjectName,
                    examType = null,
                    teacherName = null,
                    grade = null
                )
            }
        }

        // 3. Вставляем данные в БД
        semesterDao.insertAll(semesterEntities)
        subjectDao.insertAll(subjectEntities)

        // 4. Уведомляем подписчиков об обновлении
        Log.d("MarksRepo", "Data inserted, emitting sync event")
        _syncEvent.tryEmit(Unit)
    }
}