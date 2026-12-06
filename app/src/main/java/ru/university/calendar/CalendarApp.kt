package ru.university.calendar

import android.app.Application

class CalendarApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        // Тема применяется до создания первого экрана
        SettingsManager.applyTheme(this)
        NotificationHelper.createChannel(this)
    }

    companion object {
        lateinit var instance: CalendarApp
            private set
    }
}