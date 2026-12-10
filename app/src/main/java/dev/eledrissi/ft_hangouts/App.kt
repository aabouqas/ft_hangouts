package dev.eledrissi.ft_hangouts

import android.app.Application

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // Register the lifecycle callbacks globally
        registerActivityLifecycleCallbacks(AppLifecycleTracker())
    }

}