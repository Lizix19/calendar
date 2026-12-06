package ru.university.calendar

import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    private val context get() = CalendarApp.instance

    val allTasks: Flow<List<Task>> = taskDao.observeAllTasks()

    fun observeTasksByDate(date: String): Flow<List<Task>> =
        taskDao.observeTasksByDate(date)

    fun observeTaskCounts(startDate: String, endDate: String): Flow<List<DateTaskCount>> =
        taskDao.observeTaskCounts(startDate, endDate)

    suspend fun addTask(task: Task) {
        // Вставка возвращает id, который база присвоила задаче
        val newId = taskDao.insertTask(task).toInt()
        ReminderScheduler.schedule(context, task.copy(id = newId))
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task)
        // schedule() сам отменяет старое напоминание и ставит новое, если время ещё не прошло
        ReminderScheduler.schedule(context, task)
    }

    suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task)
        // Отменяем будильник и убираем уже показанное уведомление
        ReminderScheduler.cancel(context, task.id)
        NotificationManagerCompat.from(context).cancel(task.id)
    }

    suspend fun getTaskById(id: Int): Task? = taskDao.getTaskById(id)

    suspend fun getAllTasks(): List<Task> = taskDao.getAllTasks()

    suspend fun getTasksByDate(date: String): List<Task> = taskDao.getTasksByDate(date)
}