package ru.university.calendar

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    // Все задачи
    val tasks: LiveData<List<Task>> = repository.allTasks.asLiveData()

    // Выбранный день и видимый месяц календаря
    private val _selectedDate = MutableLiveData(LocalDate.now())
    val selectedDate: LiveData<LocalDate> = _selectedDate

    private val _visibleMonth = MutableLiveData(YearMonth.now())
    val visibleMonth: LiveData<YearMonth> = _visibleMonth

    // Задачи выбранного дня: при смене дня запрос переключается сам
    val tasksForSelectedDate: LiveData<List<Task>> = _selectedDate.switchMap { date ->
        repository.observeTasksByDate(date.toString()).asLiveData()
    }

    // Сколько задач в каждом дне видимого месяца (для точек в календаре)
    val taskCountsForVisibleMonth: LiveData<Map<String, Int>> =
        _visibleMonth.switchMap { month ->
            repository.observeTaskCounts(
                month.atDay(1).toString(),
                month.atEndOfMonth().toString()
            ).asLiveData()
        }.map { list -> list.associate { it.date to it.taskCount } }

    // Поиск и сортировка
    private val _searchQuery = MutableLiveData("")
    val searchQuery: LiveData<String> = _searchQuery

    private val _sortMode = MutableLiveData(SortMode.BY_DATE)

    // Итоговый список для экрана: день или результаты поиска, отфильтрованные и отсортированные
    val visibleTasks: LiveData<List<Task>> = MediatorLiveData<List<Task>>().apply {
        fun recompute() {
            val query = _searchQuery.value.orEmpty()
            // Нет запроса: задачи выбранного дня. Есть запрос: ищем среди всех задач
            val source = (if (query.isEmpty()) tasksForSelectedDate.value else tasks.value)
                ?: return
            val filtered = if (query.isEmpty()) {
                source
            } else {
                source.filter { it.title.contains(query, ignoreCase = true) }
            }
            value = sortTasks(filtered, _sortMode.value ?: SortMode.BY_DATE)
        }
        addSource(tasksForSelectedDate) { recompute() }
        addSource(tasks) { recompute() }
        addSource(_searchQuery) { recompute() }
        addSource(_sortMode) { recompute() }
    }

    private fun sortTasks(list: List<Task>, mode: SortMode): List<Task> = when (mode) {
        SortMode.BY_DATE ->
            list.sortedWith(compareBy<Task>({ it.date }, { it.time }))
        SortMode.BY_TITLE ->
            list.sortedBy { it.title.lowercase() }
        // false идёт раньше true, поэтому невыполненные оказываются сверху
        SortMode.UNDONE_FIRST ->
            list.sortedWith(compareBy<Task>({ it.isDone }, { it.date }, { it.time }))
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query.trim()
    }

    fun setSortMode(mode: SortMode) {
        _sortMode.value = mode
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun showPreviousMonth() = showMonth(_visibleMonth.value!!.minusMonths(1))

    fun showNextMonth() = showMonth(_visibleMonth.value!!.plusMonths(1))

    // В текущем месяце выбираем сегодня, в остальных первое число
    private fun showMonth(month: YearMonth) {
        _visibleMonth.value = month
        _selectedDate.value =
            if (month == YearMonth.now()) LocalDate.now() else month.atDay(1)
    }

    fun addTask(task: Task): Job = viewModelScope.launch { repository.addTask(task) }

    fun updateTask(task: Task): Job = viewModelScope.launch { repository.updateTask(task) }

    fun deleteTask(task: Task): Job = viewModelScope.launch { repository.deleteTask(task) }

    suspend fun getTaskById(id: Int): Task? = repository.getTaskById(id)
}