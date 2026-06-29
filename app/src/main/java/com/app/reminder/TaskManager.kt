package com.app.reminder

import android.content.Context
import com.app.reminder.database.AppDatabase
import com.app.reminder.database.TaskEntity

class TaskManager(context: Context) {
    private val taskDao = AppDatabase.getDatabase(context).taskDao()

    fun getAllTasks(): List<TaskEntity> = taskDao.getAllTasks()
    fun addTask(task: TaskEntity) = taskDao.insertTask(task)
    fun updateTask(task: TaskEntity) = taskDao.updateTask(task)
    fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)

    // Helper Statistik
    fun getTotalTasks(): Int = taskDao.getTotalTaskCount()
    fun getCompletedTasks(): Int = taskDao.getCompletedTaskCount()
    fun getActiveTasks(): Int = taskDao.getActiveTaskCount()

    // Helper Search, Filter & Sort
    fun searchTasks(keyword: String): List<TaskEntity> = taskDao.searchTask(keyword)
    fun filterByMatkul(matkul: String): List<TaskEntity> = taskDao.filterByMatkul(matkul)
    fun sortByDeadline(): List<TaskEntity> = taskDao.sortByDeadline()
    fun sortByAZ(): List<TaskEntity> = taskDao.sortByAZ()
    fun sortByZA(): List<TaskEntity> = taskDao.sortByZA()
    fun sortDone(): List<TaskEntity> = taskDao.sortDone()
    fun sortNotDone(): List<TaskEntity> = taskDao.sortNotDone()
}