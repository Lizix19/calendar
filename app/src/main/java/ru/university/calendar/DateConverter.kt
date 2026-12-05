package ru.university.calendar

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

object DateConverter {

    private val uiFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    // LocalDate -> "05.12.2026" (для показа пользователю)
    fun formatForUi(date: LocalDate): String = date.format(uiFormatter)

    // "05.12.2026" -> LocalDate, а если текст некорректный, то null
    fun parseUi(text: String): LocalDate? =
        try {
            LocalDate.parse(text, uiFormatter)
        } catch (e: DateTimeParseException) {
            null
        }

    // "2026-12-05" (как лежит в базе) -> "05.12.2026"
    // Если строка в старом формате (тестовые данные), возвращаем её как есть
    fun isoToUi(iso: String): String =
        try {
            LocalDate.parse(iso).format(uiFormatter)
        } catch (e: DateTimeParseException) {
            iso
        }

    // "05.12.2026" -> "2026-12-05" (для сохранения в базу), а при ошибке null
    fun uiToIso(text: String): String? = parseUi(text)?.toString()
}