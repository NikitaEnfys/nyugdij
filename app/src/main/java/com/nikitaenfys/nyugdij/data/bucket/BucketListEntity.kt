package com.nikitaenfys.nyugdij.data.bucket

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bucket_list_items")
data class BucketListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "Egyéb",
    val completed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
