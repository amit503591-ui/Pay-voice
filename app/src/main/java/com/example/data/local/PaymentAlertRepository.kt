package com.example.data.local

import kotlinx.coroutines.flow.Flow

class PaymentAlertRepository(private val dao: ChimePayDao) {
    val allAlerts: Flow<List<PaymentAlertEntity>> = dao.observeAllAlerts()
    val allRules: Flow<List<AlertRuleEntity>> = dao.observeAllRules()

    fun observeAlertsSince(sinceMs: Long): Flow<List<PaymentAlertEntity>> =
        dao.observeAlertsSince(sinceMs)

    suspend fun recordAlert(alert: PaymentAlertEntity): Long = dao.insertAlert(alert)

    suspend fun deleteAlert(id: Long) = dao.deleteAlertById(id)

    suspend fun clearAllAlerts() = dao.clearAllAlerts()

    suspend fun getEnabledRules(): List<AlertRuleEntity> = dao.getEnabledRules()

    suspend fun saveRule(rule: AlertRuleEntity): Long {
        return if (rule.id == 0L) {
            dao.insertRule(rule)
        } else {
            dao.updateRule(rule)
            rule.id
        }
    }

    suspend fun toggleRule(rule: AlertRuleEntity, enabled: Boolean) {
        dao.updateRule(rule.copy(enabled = enabled))
    }

    suspend fun deleteRule(id: Long) = dao.deleteRuleById(id)
}
