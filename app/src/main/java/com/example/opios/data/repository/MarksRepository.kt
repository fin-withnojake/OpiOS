package com.example.opios.data.repository

import com.example.opios.data.local.dao.DetailItemDao
import com.example.opios.data.local.dao.SemesterDao
import com.example.opios.data.local.dao.SubjectDao
import com.example.opios.data.local.entity.DetailItemEntity
import com.example.opios.data.local.entity.SemesterEntity
import com.example.opios.data.local.entity.SubjectEntity

class MarksRepository(
    private val semesterDao: SemesterDao,
    private val subjectDao: SubjectDao,
    private val detailItemDao: DetailItemDao
) {
    // Semesters
    suspend fun insertSemester(semester: SemesterEntity) {
        semesterDao.insertSemester(semester)
    }

    suspend fun insertSemesters(semesters: List<SemesterEntity>) {
        semesterDao.insertAll(semesters)
    }

    suspend fun getAllSemesters(): List<SemesterEntity> {
        return semesterDao.getAllSemesters()
    }

    suspend fun getSemesterByKey(key: String): SemesterEntity? {
        return semesterDao.getSemesterByKey(key)
    }

    // Subjects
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

    // Detail items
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

    // Helper: get full subject with details
    suspend fun getFullSubject(subjectId: Int): Pair<SubjectEntity, List<DetailItemEntity>>? {
        val subject = subjectDao.getSubjectById(subjectId) ?: return null
        val details = detailItemDao.getDetailsForSubject(subjectId)
        return subject to details
    }
}