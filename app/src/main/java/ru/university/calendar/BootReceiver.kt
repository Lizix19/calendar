package ru.university.calendar

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Система вызывает его после включения устройства
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        // goAsync() даёт время дочитать базу в фоне, не блокируя основной поток
        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                AppDatabase.getDatabase(appContext).taskDao().getAllTasks().forEach { task ->
                    // schedule() сам пропустит выполненные задачи и те, чьё время прошло
                    ReminderScheduler.schedule(appContext, task)
                }
            } finally {
                pending.finish()
            }
        }
    }
}