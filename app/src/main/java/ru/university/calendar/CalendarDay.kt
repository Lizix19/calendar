package ru.university.calendar

import java.time.LocalDate
import java.time.YearMonth

// Одна клетка календаря. date == null означает пустую клетку перед первым числом месяца
data class CalendarDay(
    val date: LocalDate?,
    val taskCount: Int,
    val isSelected: Boolean,
    val isToday: Boolean
)

// Собирает список клеток для месяца: сначала пустые, потом дни с 1-го по последнее
fun buildMonthDays(
    month: YearMonth,
    selected: LocalDate,
    counts: Map<String, Int>
): List<CalendarDay> {
    val today = LocalDate.now()
    val days = mutableListOf<CalendarDay>()

    // dayOfWeek.value: понедельник = 1 ... воскресенье = 7.
    // Неделя у нас начинается с понедельника, значит пустых клеток на одну меньше
    val leadingBlanks = month.atDay(1).dayOfWeek.value - 1
    repeat(leadingBlanks) {
        days.add(CalendarDay(null, 0, isSelected = false, isToday = false))
    }

    for (dayNumber in 1..month.lengthOfMonth()) {
        val date = month.atDay(dayNumber)
        days.add(
            CalendarDay(
                date = date,
                taskCount = counts[date.toString()] ?: 0,
                isSelected = date == selected,
                isToday = date == today
            )
        )
    }
    return days
}