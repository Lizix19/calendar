package ru.university.calendar

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    // Поток из базы превращаем в LiveData: экран подписывается через observe, как и раньше
    val tasks: LiveData<List<Task>> = repository.allTasks.asLiveData()

    fun addTask(task: Task): Job = viewModelScope.launch {
        repository.addTask(task)
    }

    fun updateTask(task: Task): Job = viewModelScope.launch {
        repository.updateTask(task)
    }

    fun deleteTask(task: Task): Job = viewModelScope.launch {
        repository.deleteTask(task)
    }

    suspend fun getTaskById(id: Int): Task? = repository.getTaskById(id)
}