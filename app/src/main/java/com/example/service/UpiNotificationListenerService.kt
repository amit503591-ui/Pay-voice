package com.example.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.ChimePayApp
import com.example.data.local.AlertRuleEntity
import com.example.data.local.PaymentAlertEntity
import com.example.data.model.AlertSettings
import com.example.data.model.ChimePreset
import com.example.data.model.SupportedUpiApps
import com.example.parser.UpiNotificationParser
import java.util.Calendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class UpiNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val recentFingerprints = LinkedHashMap<String, Long>()

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val pkg = sbn.packageName ?: return
        if (pkg == applicationContext.packageName) return

        val notification = sbn.notification ?: return
        // Ignore ongoing background service notifications and group summaries
        if (isNonAlertNotification(notification.flags)) return

        val app = applicationContext as? ChimePayApp ?: return
        val container = app.container

        serviceScope.launch {
            val settings = container.preferencesRepository.getCurrentSettings()
            if (!settings.isListeningEnabled) return@launch
            if (!shouldInspectPackage(pkg, settings)) return@launch

            val extras = notification.extras ?: return@launch
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
            val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()

            val parsed = UpiNotificationParser.parse(pkg, title, text, bigText) ?: return@launch
            if (isDuplicate(parsed.appPackage, parsed.amountPaise, parsed.rawText)) return@launch

            val rules = container.alertRepository.getEnabledRules()
            val matchedRule = selectBestRule(rules, parsed.appPackage, parsed.amountPaise / 100.0)

            val chimeId = matchedRule?.chimeId ?: settings.selectedChimeId
            val customUri = if (chimeId == ChimePreset.CUSTOM.id) {
                matchedRule?.customAudioUri ?: settings.customAudioUri
            } else {
                null
            }
            val soundLabel = resolveSoundLabel(chimeId, matchedRule, settings)
            val speakEnabled = matchedRule?.speakEnabled ?: settings.voiceEnabled

            container.alertRepository.recordAlert(
                PaymentAlertEntity(
                    amountPaise = parsed.amountPaise,
                    payerName = parsed.payerName,
                    appPackage = parsed.appPackage,
                    appName = parsed.appName,
                    rawText = parsed.rawText,
                    soundLabel = soundLabel,
                    timestampMs = System.currentTimeMillis(),
                    isTest = false,
                ),
            )

            val mutedByQuietHours = isWithinQuietHours(settings)
            if (!mutedByQuietHours) {
                container.audioEngine.playPaymentAlert(
                    amountPaise = parsed.amountPaise,
                    payerName = parsed.payerName,
                    appName = parsed.appName,
                    chimeId = chimeId,
                    customAudioUri = customUri,
                    soundLabel = soundLabel,
                    speakEnabled = speakEnabled,
                    settings = settings,
                    isTest = false,
                )
            } else {
                container.audioEngine.emitPulse(
                    amountPaise = parsed.amountPaise,
                    payerName = parsed.payerName,
                    appName = parsed.appName,
                    soundLabel = "Quiet Hours",
                    isTest = false,
                )
            }

            if (settings.postSummaryNotification) {
                NotificationAccessHelper.postSummaryNotification(
                    context = applicationContext,
                    amountPaise = parsed.amountPaise,
                    payerName = parsed.payerName,
                    appName = parsed.appName,
                    isTest = false,
                )
            }
        }
    }

    private fun isDuplicate(pkg: String, amountPaise: Long, rawText: String): Boolean {
        val now = System.currentTimeMillis()
        val key = "$pkg|$amountPaise|${rawText.take(64)}"
        synchronized(recentFingerprints) {
            recentFingerprints.entries.removeAll { now - it.value > 10_000L }
            while (recentFingerprints.size >= MAX_FINGERPRINTS) {
                val oldestKey = recentFingerprints.entries.firstOrNull()?.key ?: break
                recentFingerprints.remove(oldestKey)
            }
            val previous = recentFingerprints[key]
            if (previous != null && now - previous < 6_000L) {
                return true
            }
            recentFingerprints[key] = now
            return false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        private const val MAX_FINGERPRINTS = 100

        fun isNonAlertNotification(flags: Int): Boolean {
            return (flags and Notification.FLAG_ONGOING_EVENT) != 0 ||
                (flags and Notification.FLAG_GROUP_SUMMARY) != 0
        }

        /**
         * Determines whether to inspect a notification package:
         * - Explicitly curated apps follow the user's per-app toggle.
         * - Unknown/regional UPI or bank apps are inspected when listenAllAppsMode is ON,
         *   excluding unrelated system/social apps.
         */
        fun shouldInspectPackage(packageName: String, settings: AlertSettings): Boolean {
            if (SupportedUpiApps.excludedSystemPackages.contains(packageName)) return false
            val isKnownApp = SupportedUpiApps.findByPackage(packageName) != null
            return if (isKnownApp) {
                settings.enabledAppPackages.contains(packageName)
            } else {
                settings.listenAllAppsMode
            }
        }

        fun selectBestRule(
            rules: List<AlertRuleEntity>,
            appPackage: String,
            amountRupees: Double,
        ): AlertRuleEntity? {
            return rules
                .filter { rule ->
                    rule.enabled &&
                        amountRupees >= rule.minAmountRupees &&
                        (rule.appPackageFilter.isNullOrBlank() || rule.appPackageFilter == appPackage)
                }
                .maxWithOrNull(
                    compareBy<AlertRuleEntity>(
                        { if (!it.appPackageFilter.isNullOrBlank()) 1 else 0 },
                        { it.minAmountRupees },
                        { it.createdAtMs },
                    ),
                )
        }

        fun resolveSoundLabel(
            chimeId: String,
            matchedRule: AlertRuleEntity?,
            settings: AlertSettings,
        ): String {
            return if (chimeId == ChimePreset.CUSTOM.id) {
                matchedRule?.customAudioName ?: settings.customAudioName ?: "Custom Audio"
            } else {
                ChimePreset.fromId(chimeId).title
            }
        }

        fun isWithinQuietHours(settings: AlertSettings, nowHour: Int? = null): Boolean {
            if (!settings.quietHoursEnabled) return false
            val hour = nowHour ?: Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val start = settings.quietStartHour
            val end = settings.quietEndHour
            return if (start == end) {
                false
            } else if (start < end) {
                hour in start until end
            } else {
                hour >= start || hour < end
            }
        }
    }
}
