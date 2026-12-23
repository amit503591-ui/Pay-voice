package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.text.NumberFormat
import java.util.Locale

object NotificationAccessHelper {
    const val CHANNEL_PAYMENT_ALERTS = "chimepay_payment_alerts"

    fun isListenerEnabled(context: Context): Boolean {
        return try {
            val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
            enabledPackages.contains(context.packageName)
        } catch (_: Throwable) {
            false
        }
    }

    fun openListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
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

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val existing = manager.getNotificationChannel(CHANNEL_PAYMENT_ALERTS)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_PAYMENT_ALERTS,
                    context.getString(R.string.notification_channel_alerts),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.notification_channel_alerts_desc)
                    setSound(null, null) // Sound is handled cleanly by AlertAudioEngine
                    enableVibration(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun postSummaryNotification(
        context: Context,
        amountPaise: Long,
        payerName: String,
        appName: String,
        isTest: Boolean,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        ensureNotificationChannel(context)

        val formattedAmount = formatRupees(amountPaise)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val publicVersion = NotificationCompat.Builder(context, CHANNEL_PAYMENT_ALERTS)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("ChimePay")
            .setContentText("New payment alert received")
            .setSilent(true)
            .build()

        val titlePrefix = if (isTest) "Test Alert • " else ""
        val notification = NotificationCompat.Builder(context, CHANNEL_PAYMENT_ALERTS)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("${titlePrefix}Received $formattedAmount")
            .setContentText("From $payerName via $appName")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .setAutoCancel(true)
            .setSilent(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify((System.currentTimeMillis() and 0xFFFFFF).toInt(), notification)
        } catch (_: SecurityException) {
        }
    }

    fun formatRupees(amountPaise: Long): String {
        val rupees = amountPaise / 100.0
        val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))
        formatter.maximumFractionDigits = if (amountPaise % 100L == 0L) 0 else 2
        formatter.minimumFractionDigits = if (amountPaise % 100L == 0L) 0 else 2
        return formatter.format(rupees)
    }
}
