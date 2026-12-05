package ru.university.calendar

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    val allTasks: Flow<List<Task>> = taskDao.observeAllTasks()

    fun observeTasksByDate(date: String): Flow<List<Task>> = taskDao.observeTasksByDate(date)

    fun observeTaskCounts(startDate: String, endDate: String): Flow<List<DateTaskCount>> =
        taskDao.observeTaskCounts(startDate, endDate)

    suspend fun getAllTasks(): List<Task> = taskDao.getAllTasks()

    suspend fun getTaskById(id: Int): Task? = taskDao.getTaskById(id)

    suspend fun getTasksByDate(date: String): List<Task> = taskDao.getTasksByDate(date)

    suspend fun addTask(task: Task) {
        taskDao.insertTask(task)
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task)
    }
}