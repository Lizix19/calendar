package ru.university.calendar

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeParseException

object ReminderScheduler {

    // Одинаковые requestCode (= id задачи) и Intent дают «тот же» PendingIntent:
    // по нему AlarmManager понимает, какой именно будильник отменить или заменить
    private fun pendingIntent(context: Context, taskId: Int, title: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TASK_ID, taskId)
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
        }
        return PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    // Запланировать напоминание для задачи (старое, если было, заменяется)
    fun schedule(context: Context, task: Task) {
        cancel(context, task.id)

        // Выполненной задаче и задаче без времени напоминание не нужно
        if (task.isDone || task.time.isBlank()) return

        val triggerAt = try {
            LocalDateTime.of(LocalDate.parse(task.date), LocalTime.parse(task.time))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        } catch (e: DateTimeParseException) {
            return
        }

        // Время уже прошло: напоминать не о чем
        if (triggerAt <= System.currentTimeMillis()) return

        scheduleAt(context, task.id, task.title, triggerAt)
    }

    fun cancel(context: Context, taskId: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(pendingIntent(context, taskId, ""))
    }

    private fun scheduleAt(context: Context, taskId: Int, title: String, triggerAt: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val pending = pendingIntent(context, taskId, title)

        val canBeExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()

        if (canBeExact) {
            // Точное время, срабатывает даже в режиме сна (Doze)
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        } else {
            // Запасной вариант: если права на точные будильники нет, система сработает примерно вовремя
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }
}