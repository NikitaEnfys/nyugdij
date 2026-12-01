package com.nikitaenfys.nyugdij.data.project

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {

    @Query("SELECT COUNT(*) FROM projects WHERE status != 'Kész'")
    fun observeActiveProjectCount(): Flow<Int>

    @Query("""
        SELECT p.*, COALESCE(SUM(t.estimatedCost), 0.0) AS calculatedCost
        FROM projects p
        LEFT JOIN project_tasks t ON p.id = t.projectId
        GROUP BY p.id
        ORDER BY p.updatedAt DESC
    """)
    fun observeProjectsWithCost(): Flow<List<ProjectWithCost>>

    @Query("SELECT * FROM projects WHERE id = :projectId LIMIT 1")
    fun observeProject(projectId: Long): Flow<ProjectEntity?>

    @Query("SELECT * FROM project_tasks WHERE projectId = :projectId ORDER BY orderIndex, id")
    fun observeTasks(projectId: Long): Flow<List<ProjectTaskEntity>>

    @Insert
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: ProjectTaskEntity): Long

    @Update
    suspend fun updateTask(task: ProjectTaskEntity)

    @Delete
    suspend fun deleteTask(task: ProjectTaskEntity)
}
