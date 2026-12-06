package ru.university.calendar

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

// Вызывается системой, когда срабатывает будильник от AlarmManager
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra(EXTRA_TASK_ID, 0)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        NotificationHelper.showTaskNotification(context, taskId, title)
    }

    companion object {
        const val EXTRA_TASK_ID = "REMINDER_TASK_ID"
        const val EXTRA_TITLE = "REMINDER_TITLE"
    }
}