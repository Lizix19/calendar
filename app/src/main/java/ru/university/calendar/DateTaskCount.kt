package ru.university.calendar

// Одна строка результата запроса: дата и сколько на неё задач
data class DateTaskCount(
    val date: String,
    val taskCount: Int
)