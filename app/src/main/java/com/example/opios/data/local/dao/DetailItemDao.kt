package com.example.opios.data.local.dao

import androidx.room.*
import com.example.opios.data.local.entity.DetailItemEntity

@Dao
interface DetailItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetailItem(item: DetailItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DetailItemEntity>)

    @Query("SELECT * FROM detail_items WHERE subjectId = :subjectId")
    suspend fun getDetailsForSubject(subjectId: Int): List<DetailItemEntity>

    @Query("SELECT * FROM detail_items WHERE subjectId = :subjectId AND workType = :type")
    suspend fun getDetailsForSubjectByType(subjectId: Int, type: String): List<DetailItemEntity>

    @Query("DELETE FROM detail_items WHERE subjectId = :subjectId")
    suspend fun deleteDetailsForSubject(subjectId: Int)

    @Query("DELETE FROM detail_items")
    suspend fun deleteAll()
}