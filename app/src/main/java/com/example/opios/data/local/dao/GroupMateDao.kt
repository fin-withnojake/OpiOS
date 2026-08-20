package com.example.opios.data.local.dao

import androidx.room.*
import com.example.opios.data.local.entity.GroupMateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupMateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupMate(mate: GroupMateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mates: List<GroupMateEntity>)

    @Query("SELECT * FROM group_mates WHERE groupId = :groupId ORDER BY fullName")
    suspend fun getGroupMates(groupId: Int): List<GroupMateEntity>

    @Query("SELECT * FROM group_mates WHERE groupId = :groupId ORDER BY birthday")
    suspend fun getGroupMatesSortedByBirthday(groupId: Int): List<GroupMateEntity>

    @Query("SELECT * FROM group_mates WHERE id = :mateId")
    suspend fun getGroupMateById(mateId: Int): GroupMateEntity?

    @Query("DELETE FROM group_mates WHERE groupId = :groupId")
    suspend fun deleteGroupMatesForGroup(groupId: Int)

    @Query("DELETE FROM group_mates")
    suspend fun deleteAll()

    @Query("SELECT * FROM group_mates WHERE groupId = :groupId ORDER BY fullName")
    fun getGroupMatesFlow(groupId: Int): Flow<List<GroupMateEntity>>
}