package com.example.a0042_fleurista

import android.app.Application
import com.example.a0042_fleurista.service.NotificationHelper

class FleuristaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannel(this)
    }
}
