package dev.eledrissi.ft_hangouts

import android.app.Activity
import android.app.Application
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.core.content.edit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // Register the lifecycle callbacks globally
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            private var startedActivities = 0
            private var isConfigurationChanging = false

            lateinit var prefs: SharedPreferences

            override fun onActivityCreated(activity: Activity, bundle: Bundle?) {
                prefs = activity.getSharedPreferences("prefs", MODE_PRIVATE)
            }

            override fun onActivityStarted(activity: Activity) {
                if (startedActivities == 0 && !isConfigurationChanging) {
                    val lastBackgroundTime = prefs.getLong("last_background_timestamp", 0L)
                    Log.d("AppLifecycleTracker", "Last background timestamp: $lastBackgroundTime")
                    if (lastBackgroundTime != 0L) {
                        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        val formattedDate = formatter.format(Date(lastBackgroundTime))
                        val msg = activity.getString(R.string.last_background, formattedDate)
                        Toast.makeText(
                            activity,
                            msg,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                startedActivities++
                isConfigurationChanging = false
            }

            override fun onActivityStopped(activity: Activity) {
                isConfigurationChanging = activity.isChangingConfigurations
                startedActivities--

                if (startedActivities == 0 && !isConfigurationChanging) {
                    // App went to background: save the current timestamp
                    prefs.edit { putLong("last_background_timestamp", System.currentTimeMillis()) }
                }
            }

            // Not NEEDED
            override fun onActivityDestroyed(p0: Activity) {}
            override fun onActivityPaused(p0: Activity) {}
            override fun onActivityResumed(p0: Activity) {}
            override fun onActivitySaveInstanceState(p0: Activity, p1: Bundle) {}
        })
    }
}