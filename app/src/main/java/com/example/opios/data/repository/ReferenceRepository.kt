package com.example.opios.data.repository

import com.example.opios.data.local.dao.CourseDao
import com.example.opios.data.local.dao.LinkDao
import com.example.opios.data.local.dao.WorkDao
import com.example.opios.data.mapper.toDomain
import com.example.opios.data.mapper.toEntity
import com.example.opios.presentation.reference.items.CourseItem
import com.example.opios.presentation.reference.LinkItem
import com.example.opios.presentation.reference.WorkItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReferenceRepository(
    private val workDao: WorkDao,
    private val linkDao: LinkDao,
    private val courseDao: CourseDao
) {

    // ---------- Работы ----------
    suspend fun insertWork(work: WorkItem) {
        workDao.insertWork(work.toEntity())
    }

    suspend fun updateWork(work: WorkItem) {
        workDao.updateWork(work.toEntity())
    }

    suspend fun deleteWork(work: WorkItem) {
        workDao.deleteWork(work.toEntity())
    }

    fun getActiveWorksFlow(): Flow<List<WorkItem>> {
        return workDao.getActiveWorksFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getArchivedWorksFlow(): Flow<List<WorkItem>> {
        return workDao.getArchivedWorksFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getActiveWorks(): List<WorkItem> {
        return workDao.getActiveWorks().map { it.toDomain() }
    }

    suspend fun getArchivedWorks(): List<WorkItem> {
        return workDao.getArchivedWorks().map { it.toDomain() }
    }

    suspend fun getWorkById(id: String): WorkItem? {
        return workDao.getWorkById(id)?.toDomain()
    }

    // ---------- Ссылки ----------
    suspend fun insertLink(link: LinkItem) {
        linkDao.insertLink(link.toEntity())
    }

    suspend fun updateLink(link: LinkItem) {
        linkDao.updateLink(link.toEntity())
    }

    suspend fun deleteLink(link: LinkItem) {
        linkDao.deleteLink(link.toEntity())
    }

    fun getAllLinksFlow(): Flow<List<LinkItem>> {
        return linkDao.getAllLinksFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getAllLinks(): List<LinkItem> {
        return linkDao.getAllLinks().map { it.toDomain() }
    }

    suspend fun getDefaultLinks(): List<LinkItem> {
        return linkDao.getDefaultLinks().map { it.toDomain() }
    }

    suspend fun getUserLinks(): List<LinkItem> {
        return linkDao.getUserLinks().map { it.toDomain() }
    }

    suspend fun getLinkById(id: String): LinkItem? {
        return linkDao.getLinkById(id)?.toDomain()
    }

    // ---------- Курсы ----------
    suspend fun insertCourse(course: CourseItem) {
        courseDao.insertCourse(course.toEntity())
    }

    suspend fun updateCourse(course: CourseItem) {
        courseDao.updateCourse(course.toEntity())
    }

    suspend fun deleteCourse(course: CourseItem) {
        courseDao.deleteCourse(course.toEntity())
    }

    suspend fun insertAllCourses(courses: List<CourseItem>) {
        courseDao.insertAll(courses.map { it.toEntity() })
    }

    suspend fun deleteAllMoodleCourses() {
        courseDao.deleteMoodleCourses()
    }

    fun getAllCoursesFlow(): Flow<List<CourseItem>> {
        return courseDao.getAllCoursesFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getAllCourses(): List<CourseItem> {
        return courseDao.getAllCourses().map { it.toDomain() }
    }

    suspend fun getCoursesBySubject(subject: String): List<CourseItem> {
        return courseDao.getCoursesBySubject(subject).map { it.toDomain() }
    }

    suspend fun getCourseById(id: String): CourseItem? {
        return courseDao.getCourseById(id)?.toDomain()
    }

    suspend fun insertAllLinks(links: List<LinkItem>) {
        linkDao.insertAll(links.map { it.toEntity() })
    }
}