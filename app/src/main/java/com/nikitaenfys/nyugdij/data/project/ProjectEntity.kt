package com.nikitaenfys.nyugdij.data.project

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val status: String = "Ötlet",
    val estimatedCost: Double? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "project_tasks",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("projectId")],
)
data class ProjectTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String = "",
    val completed: Boolean = false,
    val orderIndex: Int = 0,
    val taskType: String? = null,
    val estimatedCost: Double? = null,
    val purchasePlace: String? = null,
    val purchaseUrl: String? = null,
    val notes: String? = null,
)

data class ProjectWithCost(
    @Embedded val project: ProjectEntity,
    val calculatedCost: Double,
)
