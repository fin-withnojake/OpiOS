package com.example.opios.data.local.dao

import androidx.room.*
import com.example.opios.data.local.entity.GroupEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: GroupEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(groups: List<GroupEntity>)

    @Query("SELECT * FROM groups ORDER BY name")
    suspend fun getAllGroups(): List<GroupEntity>

    @Query("SELECT * FROM groups WHERE id = :groupId")
    suspend fun getGroupById(groupId: Int): GroupEntity?

    @Query("DELETE FROM groups")
    suspend fun deleteAll()

    @Query("SELECT * FROM groups ORDER BY name")
    fun getAllGroupsFlow(): Flow<List<GroupEntity>>
}