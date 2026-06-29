package com.app.reminder.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val judul: String,
    val matkul: String,
    val deadline: String,
    val deskripsi: String,
    val selesai: Boolean = false
)