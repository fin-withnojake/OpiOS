package com.example.opios.data.repository

import com.example.opios.data.local.dao.GroupMateDao
import com.example.opios.data.local.dao.ScheduleEntryDao
import com.example.opios.data.local.dao.TeacherDao
import com.example.opios.data.local.entity.GroupMateEntity
import com.example.opios.data.local.entity.TeacherEntity
import com.example.opios.data.network.LecturerApiClient
import com.example.opios.presentation.services.MyTeacher
import kotlinx.coroutines.flow.Flow

class ServicesRepository(
    private val teacherDao: TeacherDao,
    private val groupMateDao: GroupMateDao,
    private val scheduleEntryDao: ScheduleEntryDao // добавлен
) {

    // --- Преподаватели (все) ---
    suspend fun fetchAndSaveLecturers() {
        val names = LecturerApiClient.service.getLecturers()
        val entities = names.mapIndexed { index, name ->
            TeacherEntity(
                id = index + 1,
                fullName = name,
                position = null,
                email = null,
                phone = null,
                department = null
            )
        }
        teacherDao.insertAll(entities)
    }

    fun getTeachersFlow(): Flow<List<TeacherEntity>> =
        teacherDao.getAllTeachersFlow()

    suspend fun getTeachers(): List<TeacherEntity> =
        teacherDao.getAllTeachers()

    suspend fun searchTeachers(query: String): List<TeacherEntity> =
        teacherDao.searchTeachers(query)

    // --- "Мои" преподаватели (из расписания с предметами) ---
    suspend fun getMyTeachersWithSubjects(groupId: Int): List<MyTeacher> {
        val names = teacherDao.getDistinctTeachersForGroup(groupId)
        return names.map { name ->
            val entity = teacherDao.getTeacherByName(name) ?: TeacherEntity(
                fullName = name,
                position = null,
                email = null,
                phone = null,
                department = null
            )
            val subjects = scheduleEntryDao.getSubjectsForTeacher(groupId, name)
            MyTeacher(
                id = entity.id,
                name = entity.fullName,
                position = entity.position ?: "",
                email = entity.email ?: "",
                phone = entity.phone ?: "",
                subjects = subjects
            )
        }.sortedBy { it.name } // сортировка по алфавиту
    }

    // --- Одногруппники ---
    suspend fun fetchAndSaveGroupMates(groupId: Int) {
        // TODO: заменить на реальный парсинг
        val mates = listOf(
            GroupMateEntity(
                id = 1,
                groupId = groupId,
                fullName = "Иванов Иван Иванович",
                birthday = "15.03.2000",
                email = "ivanov@example.com",
                phone = "+7-911-123-45-67"
            ),
            GroupMateEntity(
                id = 2,
                groupId = groupId,
                fullName = "Петрова Анна Сергеевна",
                birthday = "22.07.2001",
                email = "petrova@example.com",
                phone = "+7-911-234-56-78"
            ),
            GroupMateEntity(
                id = 3,
                groupId = groupId,
                fullName = "Сидоров Максим Дмитриевич",
                birthday = "10.11.2000",
                email = "sidorov@example.com",
                phone = "+7-911-345-67-89"
            )
        )
        groupMateDao.deleteGroupMatesForGroup(groupId)
        groupMateDao.insertAll(mates)
    }

    fun getGroupMatesFlow(groupId: Int): Flow<List<GroupMateEntity>> =
        groupMateDao.getGroupMatesFlow(groupId)

    suspend fun getGroupMates(groupId: Int): List<GroupMateEntity> =
        groupMateDao.getGroupMates(groupId)
}