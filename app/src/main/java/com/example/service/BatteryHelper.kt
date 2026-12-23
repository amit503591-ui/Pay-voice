package com.example.service

import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.provider.Settings

data class BatteryStatusInfo(
    val isIgnoringBatteryOptimizations: Boolean = false,
    val isSystemPowerSaveMode: Boolean = false,
)

object BatteryHelper {
    fun readStatus(context: Context): BatteryStatusInfo {
        return try {
            val pm = context.getSystemService(PowerManager::class.java)
            BatteryStatusInfo(
                isIgnoringBatteryOptimizations = pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false,
                isSystemPowerSaveMode = pm?.isPowerSaveMode ?: false,
            )
        } catch (_: Throwable) {
            BatteryStatusInfo()
        }
    }

    /**
     * Opens the standard system battery optimization list (Play-policy compliant;
     * does not require the restricted REQUEST_IGNORE_BATTERY_OPTIMIZATIONS permission).
     */
    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Throwable) {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }
}
