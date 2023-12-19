package com.example.menedzerzadan

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    val name: String,
    val priority: String,
    val deadline: String,
    val progress: Int,
    val estimatedTime: String
) {
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0
}
