package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChimePayDao {
    @Query("SELECT * FROM payment_alerts ORDER BY timestampMs DESC")
    fun observeAllAlerts(): Flow<List<PaymentAlertEntity>>

    @Query("SELECT * FROM payment_alerts WHERE timestampMs >= :sinceMs ORDER BY timestampMs DESC")
    fun observeAlertsSince(sinceMs: Long): Flow<List<PaymentAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: PaymentAlertEntity): Long

    @Query("DELETE FROM payment_alerts WHERE id = :id")
    suspend fun deleteAlertById(id: Long)

    @Query("DELETE FROM payment_alerts")
    suspend fun clearAllAlerts()

    @Query("SELECT * FROM alert_rules ORDER BY minAmountRupees DESC, createdAtMs DESC")
    fun observeAllRules(): Flow<List<AlertRuleEntity>>

    @Query("SELECT * FROM alert_rules WHERE enabled = 1 ORDER BY minAmountRupees DESC, createdAtMs DESC")
    suspend fun getEnabledRules(): List<AlertRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: AlertRuleEntity): Long

    @Update
    suspend fun updateRule(rule: AlertRuleEntity)

    @Query("DELETE FROM alert_rules WHERE id = :id")
    suspend fun deleteRuleById(id: Long)
}
