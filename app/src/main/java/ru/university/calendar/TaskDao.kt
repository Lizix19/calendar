package ru.university.calendar

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Insert
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    // Поток: сам присылает новый список при любом изменении таблицы tasks
    @Query("SELECT * FROM tasks ORDER BY date ASC, time ASC")
    fun observeAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks ORDER BY date ASC, time ASC")
    suspend fun getAllTasks(): List<Task>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Int): Task?

    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY time ASC")
    suspend fun getTasksByDate(date: String): List<Task>
}