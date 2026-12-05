package ru.university.calendar

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    // Все задачи (пригодится позже для поиска)
    val tasks: LiveData<List<Task>> = repository.allTasks.asLiveData()

    // Выбранный день и показанный месяц хранятся здесь, поэтому переживают поворот экрана
    private val _selectedDate = MutableLiveData(LocalDate.now())
    val selectedDate: LiveData<LocalDate> = _selectedDate

    private val _visibleMonth = MutableLiveData(YearMonth.now())
    val visibleMonth: LiveData<YearMonth> = _visibleMonth

    // Задачи выбранного дня: при смене дня запрос переключается сам
    val tasksForSelectedDate: LiveData<List<Task>> = _selectedDate.switchMap { date ->
        repository.observeTasksByDate(date.toString()).asLiveData()
    }

    // «Дата -> сколько задач» для показанного месяца, из этого рисуются точки в календаре
    val taskCountsForVisibleMonth: LiveData<Map<String, Int>> = _visibleMonth.switchMap { month ->
        repository
            .observeTaskCounts(month.atDay(1).toString(), month.atEndOfMonth().toString())
            .map { counts -> counts.associate { it.date to it.taskCount } }
            .asLiveData()
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun showPreviousMonth() {
        showMonth((_visibleMonth.value ?: YearMonth.now()).minusMonths(1))
    }

    fun showNextMonth() {
        showMonth((_visibleMonth.value ?: YearMonth.now()).plusMonths(1))
    }

    // При смене месяца выбираем в нём день, чтобы выбранный день всегда был виден:
    // сегодняшний для текущего месяца, иначе первое число
    private fun showMonth(month: YearMonth) {
        _visibleMonth.value = month
        _selectedDate.value = if (month == YearMonth.now()) LocalDate.now() else month.atDay(1)
    }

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