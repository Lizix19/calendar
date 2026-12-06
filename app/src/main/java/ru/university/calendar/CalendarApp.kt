package ru.university.calendar

import android.app.Application

class CalendarApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        NotificationHelper.createChannel(this)
    }

    companion object {
        // Контекст приложения живёт всё время работы процесса, утечки памяти он не вызывает
        lateinit var instance: CalendarApp
            private set
    }
}