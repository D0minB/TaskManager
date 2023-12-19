package com.example.menedzerzadan

import androidx.room.*

@Dao
interface TaskDao {
    @Insert
    fun insertTask(task: Task)

    @Delete
    fun deleteTask(task: Task)

    @Query("SELECT * FROM tasks ORDER BY deadline LIMIT 1 OFFSET :position")
    fun getTask(position: Long): Task

    @Query("SELECT * FROM tasks ORDER BY deadline")
    fun getAllTasks(): List<Task>
}

