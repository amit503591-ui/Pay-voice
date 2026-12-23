package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alert_rules")
data class AlertRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val minAmountRupees: Double = 0.0,
    val appPackageFilter: String? = null,
    val chimeId: String,
    val customAudioUri: String? = null,
    val customAudioName: String? = null,
    val speakEnabled: Boolean = true,
    val enabled: Boolean = true,
    val createdAtMs: Long = System.currentTimeMillis(),
)
