package com.example.laporkampus.util

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class NotificationPreferences(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)

    fun isEnabled(): Boolean {
        return sharedPreferences.getBoolean("notifications_enabled", true)
    }

    fun setEnabled(enabled: Boolean) {
        sharedPreferences.edit {
            putBoolean("notifications_enabled", enabled)
        }
    }
}