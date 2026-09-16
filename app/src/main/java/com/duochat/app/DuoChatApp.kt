package com.duochat.app

import android.app.Application
import com.duochat.app.di.AppContainer

class DuoChatApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        com.duochat.app.notification.NotificationHelper.createNotificationChannels(this)
    }
}
