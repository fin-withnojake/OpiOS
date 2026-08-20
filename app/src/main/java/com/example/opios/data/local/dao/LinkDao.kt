package com.example.opios.data.local.dao

import androidx.room.*
import com.example.opios.data.local.entity.LinkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LinkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLink(link: LinkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(links: List<LinkEntity>)

    @Update
    suspend fun updateLink(link: LinkEntity)

    @Query("SELECT * FROM links ORDER BY name")
    suspend fun getAllLinks(): List<LinkEntity>

    @Query("SELECT * FROM links WHERE isDefault = 1 ORDER BY name")
    suspend fun getDefaultLinks(): List<LinkEntity>

    @Query("SELECT * FROM links WHERE isDefault = 0 ORDER BY name")
    suspend fun getUserLinks(): List<LinkEntity>

    @Query("SELECT * FROM links WHERE subject = :subject")
    suspend fun getLinksBySubject(subject: String): List<LinkEntity>

    @Query("SELECT * FROM links WHERE tag = :tag")
    suspend fun getLinksByTag(tag: String): List<LinkEntity>

    @Query("SELECT * FROM links WHERE id = :id")
    suspend fun getLinkById(id: String): LinkEntity?

    @Delete
    suspend fun deleteLink(link: LinkEntity)

    @Query("DELETE FROM links")
    suspend fun deleteAll()

    @Query("SELECT * FROM links ORDER BY name")
    fun getAllLinksFlow(): Flow<List<LinkEntity>>
}