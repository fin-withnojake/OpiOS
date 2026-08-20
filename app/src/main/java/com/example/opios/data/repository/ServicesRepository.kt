package com.example.opios.data.repository

import com.example.opios.data.local.dao.GroupDao
import com.example.opios.data.local.dao.GroupMateDao
import com.example.opios.data.local.dao.TeacherDao
import com.example.opios.data.local.entity.GroupEntity
import com.example.opios.data.local.entity.GroupMateEntity
import com.example.opios.data.local.entity.TeacherEntity
import kotlinx.coroutines.flow.Flow

class ServicesRepository(
    private val groupDao: GroupDao,
    private val teacherDao: TeacherDao,
    private val groupMateDao: GroupMateDao
) {
    // Groups
    suspend fun insertGroup(group: GroupEntity) {
        groupDao.insertGroup(group)
    }

    suspend fun insertGroups(groups: List<GroupEntity>) {
        groupDao.insertAll(groups)
    }

    fun getAllGroups(): Flow<List<GroupEntity>> {
        return groupDao.getAllGroupsFlow()
    }

    suspend fun getGroupById(id: Int): GroupEntity? {
        return groupDao.getGroupById(id)
    }

    suspend fun clearGroups() {
        groupDao.deleteAll()
    }

    // Teachers
    suspend fun insertTeacher(teacher: TeacherEntity) {
        teacherDao.insertTeacher(teacher)
    }

    suspend fun insertTeachers(teachers: List<TeacherEntity>) {
        teacherDao.insertAll(teachers)
    }

    fun getAllTeachers(): Flow<List<TeacherEntity>> {
        return teacherDao.getAllTeachersFlow()
    }

    suspend fun searchTeachers(query: String): List<TeacherEntity> {
        return teacherDao.searchTeachers(query)
    }

    suspend fun getTeacherById(id: Int): TeacherEntity? {
        return teacherDao.getTeacherById(id)
    }

    suspend fun clearTeachers() {
        teacherDao.deleteAll()
    }

    // Group mates
    suspend fun insertGroupMate(mate: GroupMateEntity) {
        groupMateDao.insertGroupMate(mate)
    }

    suspend fun insertGroupMates(mates: List<GroupMateEntity>) {
        groupMateDao.insertAll(mates)
    }

    fun getGroupMates(groupId: Int): Flow<List<GroupMateEntity>> {
        return groupMateDao.getGroupMatesFlow(groupId)
    }

    suspend fun getGroupMatesSortedByBirthday(groupId: Int): List<GroupMateEntity> {
        return groupMateDao.getGroupMatesSortedByBirthday(groupId)
    }

    suspend fun getGroupMateById(id: Int): GroupMateEntity? {
        return groupMateDao.getGroupMateById(id)
    }

    suspend fun clearGroupMatesForGroup(groupId: Int) {
        groupMateDao.deleteGroupMatesForGroup(groupId)
    }
}