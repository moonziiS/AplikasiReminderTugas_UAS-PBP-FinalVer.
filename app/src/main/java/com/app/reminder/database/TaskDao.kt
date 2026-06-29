package com.app.reminder.database

import androidx.room.*

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks")
    fun getAllTasks(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTask(task: TaskEntity)

    @Update
    fun updateTask(task: TaskEntity)

    @Delete
    fun deleteTask(task: TaskEntity)

    // --- Statistik ---
    @Query("SELECT COUNT(*) FROM tasks")
    fun getTotalTaskCount(): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE selesai = 1")
    fun getCompletedTaskCount(): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE selesai = 0")
    fun getActiveTaskCount(): Int

    // --- Search ---
    @Query("SELECT * FROM tasks WHERE judul LIKE '%' || :keyword || '%'")
    fun searchTask(keyword: String): List<TaskEntity>

    // --- Langkah 4: Filter Berdasarkan Mata Kuliah ---
    @Query("SELECT * FROM tasks WHERE matkul = :matkul")
    fun filterByMatkul(matkul: String): List<TaskEntity>

    // --- Langkah 5: Sorting Lengkap ---
    @Query("SELECT * FROM tasks ORDER BY deadline ASC")
    fun sortByDeadline(): List<TaskEntity>

    @Query("SELECT * FROM tasks ORDER BY judul ASC")
    fun sortByAZ(): List<TaskEntity>

    @Query("SELECT * FROM tasks ORDER BY judul DESC")
    fun sortByZA(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE selesai = 1")
    fun sortDone(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE selesai = 0")
    fun sortNotDone(): List<TaskEntity>
}