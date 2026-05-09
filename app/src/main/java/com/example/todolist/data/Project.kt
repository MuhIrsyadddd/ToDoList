package com.example.todolist.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String = "",
    val icon: String = "📱", // Default icon for Mobile Dev
    val createdAt: Long = System.currentTimeMillis()
)
