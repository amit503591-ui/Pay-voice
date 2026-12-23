package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payment_alerts")
data class PaymentAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val amountPaise: Long,
    val payerName: String,
    val appPackage: String,
    val appName: String,
    val rawText: String,
    val soundLabel: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val isTest: Boolean = false,
)
