package com.nikitaenfys.nyugdij.data.bucket

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BucketListDao {

    @Query("SELECT COUNT(*) FROM bucket_list_items WHERE completed = 1")
    fun observeCompletedCount(): Flow<Int>

    @Query("SELECT * FROM bucket_list_items ORDER BY completed ASC, updatedAt DESC")
    fun observeItems(): Flow<List<BucketListEntity>>

    @Insert
    suspend fun insert(item: BucketListEntity): Long

    @Update
    suspend fun update(item: BucketListEntity)

    @Delete
    suspend fun delete(item: BucketListEntity)
}
