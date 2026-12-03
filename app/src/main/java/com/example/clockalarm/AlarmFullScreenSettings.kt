package com.example.clockalarm

import android.app.NotificationManager
import android.content.Context
import android.os.Build

internal object AlarmFullScreenSettings {
    private const val PREFERENCES = "alarm_display_settings"
    private const val ENABLED = "full_screen_alarms_enabled"

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(ENABLED, enabled)
            .apply()
    }

    fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE ||
            context.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()

    fun shouldShowFullScreen(context: Context): Boolean =
        isEnabled(context) && hasPermission(context)
}
