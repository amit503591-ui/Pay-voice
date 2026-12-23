package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import com.example.audio.AlertAudioEngine
import com.example.data.local.AlertPreferencesRepository
import com.example.data.local.ChimePayDatabase
import com.example.data.local.PaymentAlertRepository
import com.example.service.NotificationAccessHelper

class AppContainer(application: Application) {
    private val database: ChimePayDatabase by lazy { ChimePayDatabase.getInstance(application) }

    val preferencesRepository: AlertPreferencesRepository by lazy {
        AlertPreferencesRepository(application)
    }

    val alertRepository: PaymentAlertRepository by lazy {
        PaymentAlertRepository(database.chimePayDao())
    }

    val audioEngine: AlertAudioEngine by lazy {
        AlertAudioEngine(application)
    }
}

class ChimePayApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationAccessHelper.ensureNotificationChannel(this)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            container.audioEngine.trimMemory()
        }
    }

    override fun onTerminate() {
        container.audioEngine.release()
        super.onTerminate()
    }
}
