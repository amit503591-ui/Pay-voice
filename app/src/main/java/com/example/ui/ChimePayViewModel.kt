package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.local.AlertRuleEntity
import com.example.data.local.PaymentAlertEntity
import com.example.data.model.AlertSettings
import com.example.data.model.ChimePreset
import com.example.data.model.ChimeTab
import com.example.data.model.PlaybackPulseEvent
import com.example.data.model.SupportedUpiApps
import com.example.BuildConfig
import com.example.data.model.AppThemeMode
import com.example.data.model.VoiceLanguage
import com.example.data.model.VoiceStatusInfo
import com.example.service.BatteryHelper
import com.example.service.BatteryStatusInfo
import com.example.service.NotificationAccessHelper
import com.example.service.UpiNotificationListenerService
import com.example.update.UpdateCheckState
import com.example.update.UpdateChecker
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HistoryFilter(val label: String) {
    ALL("All"),
    TODAY("Today"),
    REAL("Real Only"),
    GPAY("GPay"),
    PHONEPE("PhonePe"),
    PAYTM("Paytm"),
    BHIM("BHIM"),
}

data class HomeUiStats(
    val todayTotalPaise: Long = 0L,
    val todayCount: Int = 0,
    val allTimeCount: Int = 0,
    val isQuietNow: Boolean = false,
)

class ChimePayViewModel(
    application: Application,
    private val container: AppContainer,
) : AndroidViewModel(application) {

    private val appContext = application.applicationContext

    val settings: StateFlow<AlertSettings> = container.preferencesRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AlertSettings(),
        )

    val allAlerts: StateFlow<List<PaymentAlertEntity>> = container.alertRepository.allAlerts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val allRules: StateFlow<List<AlertRuleEntity>> = container.alertRepository.allRules
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val pulseEvent: StateFlow<PlaybackPulseEvent> = container.audioEngine.pulseEvents

    val voiceStatus: StateFlow<VoiceStatusInfo> = container.audioEngine.voiceStatus

    private val _selectedTab = MutableStateFlow(ChimeTab.HOME)
    val selectedTab: StateFlow<ChimeTab> = _selectedTab.asStateFlow()

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    private val _isListenerGranted = MutableStateFlow(
        NotificationAccessHelper.isListenerEnabled(appContext),
    )
    val isListenerGranted: StateFlow<Boolean> = _isListenerGranted.asStateFlow()

    private val _batteryStatus = MutableStateFlow(BatteryHelper.readStatus(appContext))
    val batteryStatus: StateFlow<BatteryStatusInfo> = _batteryStatus.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
    val updateState: StateFlow<UpdateCheckState> = _updateState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _historyFilter = MutableStateFlow(HistoryFilter.ALL)
    val historyFilter: StateFlow<HistoryFilter> = _historyFilter.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val homeStats: StateFlow<HomeUiStats> = combine(allAlerts, settings) { alerts, currentSettings ->
        val startOfDay = startOfTodayMs()
        val todayAlerts = alerts.filter { it.timestampMs >= startOfDay }
        HomeUiStats(
            todayTotalPaise = todayAlerts.sumOf { it.amountPaise },
            todayCount = todayAlerts.size,
            allTimeCount = alerts.size,
            isQuietNow = UpiNotificationListenerService.isWithinQuietHours(currentSettings),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiStats(),
    )

    val filteredAlerts: StateFlow<List<PaymentAlertEntity>> = combine(
        allAlerts,
        _searchQuery,
        _historyFilter,
    ) { alerts, query, filter ->
        val startOfDay = startOfTodayMs()
        val q = query.trim().lowercase()
        alerts.filter { alert ->
            val matchesFilter = when (filter) {
                HistoryFilter.ALL -> true
                HistoryFilter.TODAY -> alert.timestampMs >= startOfDay
                HistoryFilter.REAL -> !alert.isTest
                HistoryFilter.GPAY -> alert.appName.contains("GPay", ignoreCase = true) ||
                    alert.appName.contains("Google Pay", ignoreCase = true)
                HistoryFilter.PHONEPE -> alert.appName.contains("PhonePe", ignoreCase = true)
                HistoryFilter.PAYTM -> alert.appName.contains("Paytm", ignoreCase = true)
                HistoryFilter.BHIM -> alert.appName.contains("BHIM", ignoreCase = true)
            }
            val matchesQuery = q.isEmpty() ||
                alert.payerName.lowercase().contains(q) ||
                alert.appName.lowercase().contains(q) ||
                alert.soundLabel.lowercase().contains(q) ||
                NotificationAccessHelper.formatRupees(alert.amountPaise).lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    fun selectTab(tab: ChimeTab) {
        _isSettingsOpen.value = false
        _selectedTab.value = tab
    }

    fun openSettings() {
        refreshSystemStatuses()
        _isSettingsOpen.value = true
    }

    fun closeSettings() {
        _isSettingsOpen.value = false
    }

    fun refreshListenerStatus() {
        refreshSystemStatuses()
    }

    fun refreshSystemStatuses() {
        _isListenerGranted.value = NotificationAccessHelper.isListenerEnabled(appContext)
        _batteryStatus.value = BatteryHelper.readStatus(appContext)
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            container.preferencesRepository.setThemeMode(mode.id)
        }
    }

    fun setBatterySaverEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setBatterySaverEnabled(enabled)
        }
    }

    fun saveGithubRepoSlug(slug: String) {
        viewModelScope.launch {
            container.preferencesRepository.setGithubRepoSlug(slug)
        }
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            _updateState.value = UpdateCheckState.Checking
            val result = UpdateChecker.checkLatestRelease(
                repoSlug = AlertSettings.DEFAULT_GITHUB_REPO,
                currentVersion = BuildConfig.VERSION_NAME,
            )
            _updateState.value = result
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectHistoryFilter(filter: HistoryFilter) {
        _historyFilter.value = filter
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun toggleListening(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setListeningEnabled(enabled)
        }
    }

    fun setListenAllAppsMode(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setListenAllAppsMode(enabled)
        }
    }

    fun selectChime(chimeId: String, preview: Boolean = true) {
        viewModelScope.launch {
            container.preferencesRepository.setSelectedChime(chimeId)
            if (preview) {
                val s = settings.value
                container.audioEngine.previewChime(
                    chimeId = chimeId,
                    customAudioUri = s.customAudioUri,
                    volume = s.alertVolume,
                    useAlarmStream = s.useAlarmStream,
                )
            }
        }
    }

    fun previewChime(chimeId: String, customAudioUri: String? = null) {
        val s = settings.value
        container.audioEngine.previewChime(
            chimeId = chimeId,
            customAudioUri = customAudioUri ?: s.customAudioUri,
            volume = s.alertVolume,
            useAlarmStream = s.useAlarmStream,
        )
    }

    fun onCustomAudioPicked(uri: Uri) {
        // Security safeguard: accept only scoped content:// audio URIs
        if (!com.example.audio.AlertAudioEngine.isAllowedAudioUriScheme(uri.scheme)) {
            _snackbarMessage.value = "Only local audio files are supported"
            return
        }
        val mimeType = try {
            appContext.contentResolver.getType(uri)
        } catch (_: Throwable) {
            null
        }
        if (mimeType != null && !mimeType.startsWith("audio/", ignoreCase = true)) {
            _snackbarMessage.value = "Please select an audio file (MP3, WAV, OGG, M4A)"
            return
        }
        try {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            appContext.contentResolver.takePersistableUriPermission(uri, flags)
        } catch (_: SecurityException) {
            // Some providers grant temporary read access only
        }
        val displayName = (resolveDisplayName(uri) ?: "Custom Alert Tone").take(60)
        viewModelScope.launch {
            container.preferencesRepository.setCustomAudio(uri.toString(), displayName)
            val s = settings.value
            container.audioEngine.previewChime(
                chimeId = ChimePreset.CUSTOM.id,
                customAudioUri = uri.toString(),
                volume = s.alertVolume,
                useAlarmStream = s.useAlarmStream,
            )
            _snackbarMessage.value = "Loaded \"$displayName\""
        }
    }

    fun removeCustomAudio() {
        viewModelScope.launch {
            container.preferencesRepository.setCustomAudio(null, null)
            _snackbarMessage.value = "Custom audio removed"
        }
    }

    fun setVoiceEnabled(enabled: Boolean) {
        viewModelScope.launch { container.preferencesRepository.setVoiceEnabled(enabled) }
    }

    fun setVoiceTemplate(template: String) {
        viewModelScope.launch { container.preferencesRepository.setVoiceTemplate(template) }
    }

    fun setVoiceLanguage(tag: String) {
        viewModelScope.launch {
            val current = container.preferencesRepository.getCurrentSettings()
            container.preferencesRepository.setVoiceLanguage(tag)
            // Swap template smoothly if user was using any built-in language default phrase
            val usingBuiltInDefault = current.voiceTemplate.isBlank() ||
                VoiceLanguage.allBuiltInTemplates.contains(current.voiceTemplate)
            if (usingBuiltInDefault) {
                val targetLang = VoiceLanguage.fromTag(tag)
                container.preferencesRepository.setVoiceTemplate(targetLang.defaultTemplate)
            }
            container.audioEngine.refreshVoiceStatus(tag, current.voiceGender)
        }
    }

    fun setVoiceGender(genderId: String) {
        viewModelScope.launch {
            val current = container.preferencesRepository.getCurrentSettings()
            container.preferencesRepository.setVoiceGender(genderId)
            container.audioEngine.refreshVoiceStatus(current.voiceLanguageTag, genderId)
        }
    }

    fun setVoiceRate(rate: Float) {
        viewModelScope.launch { container.preferencesRepository.setVoiceRate(rate) }
    }

    fun setVoicePitch(pitch: Float) {
        viewModelScope.launch { container.preferencesRepository.setVoicePitch(pitch) }
    }

    fun setAlertVolume(volume: Float) {
        viewModelScope.launch { container.preferencesRepository.setAlertVolume(volume) }
    }

    fun setUseAlarmStream(enabled: Boolean) {
        viewModelScope.launch { container.preferencesRepository.setUseAlarmStream(enabled) }
    }

    fun setVibrateEnabled(enabled: Boolean) {
        viewModelScope.launch { container.preferencesRepository.setVibrateEnabled(enabled) }
    }

    fun setPostSummaryNotification(enabled: Boolean) {
        viewModelScope.launch { container.preferencesRepository.setPostSummaryNotification(enabled) }
    }

    fun updateQuietHours(enabled: Boolean, startHour: Int, endHour: Int) {
        viewModelScope.launch {
            container.preferencesRepository.setQuietHours(enabled, startHour, endHour)
        }
    }

    fun toggleAppPackage(packageName: String, enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.toggleAppPackage(packageName, enabled)
        }
    }

    fun markDisclosureAndOpenSettings() {
        viewModelScope.launch {
            container.preferencesRepository.markDisclosureSeen()
            NotificationAccessHelper.openListenerSettings(appContext)
        }
    }

    fun previewVoice() {
        val s = settings.value
        val isHindi = s.voiceLanguageTag.startsWith("hi", ignoreCase = true)
        container.audioEngine.previewVoice(
            template = s.voiceTemplate,
            amountPaise = 50000L,
            payerName = if (isHindi) "अमित" else "Amit",
            appName = if (isHindi) "गूगल पे" else "Google Pay",
            settings = s,
        )
    }

    fun triggerTestAlert(
        amountRupees: Double = 500.0,
        payerName: String = "Amit Sharma",
        appPackage: String = SupportedUpiApps.GOOGLE_PAY,
        saveToHistory: Boolean = true,
    ) {
        viewModelScope.launch {
            val s = container.preferencesRepository.getCurrentSettings()
            val rules = container.alertRepository.getEnabledRules()
            val matchedRule = UpiNotificationListenerService.selectBestRule(rules, appPackage, amountRupees)
            val chimeId = matchedRule?.chimeId ?: s.selectedChimeId
            val customUri = if (chimeId == ChimePreset.CUSTOM.id) {
                matchedRule?.customAudioUri ?: s.customAudioUri
            } else {
                null
            }
            val soundLabel = UpiNotificationListenerService.resolveSoundLabel(chimeId, matchedRule, s)
            val speakEnabled = matchedRule?.speakEnabled ?: s.voiceEnabled
            val appName = SupportedUpiApps.displayNameFor(appPackage)
            val amountPaise = (amountRupees.coerceAtLeast(1.0) * 100.0).toLong()

            if (saveToHistory) {
                container.alertRepository.recordAlert(
                    PaymentAlertEntity(
                        amountPaise = amountPaise,
                        payerName = payerName.ifBlank { "Test Payer" },
                        appPackage = appPackage,
                        appName = appName,
                        rawText = "Test alert: Received ${NotificationAccessHelper.formatRupees(amountPaise)} from $payerName on $appName",
                        soundLabel = soundLabel,
                        timestampMs = System.currentTimeMillis(),
                        isTest = true,
                    ),
                )
            }

            container.audioEngine.playPaymentAlert(
                amountPaise = amountPaise,
                payerName = payerName.ifBlank { "Test Payer" },
                appName = appName,
                chimeId = chimeId,
                customAudioUri = customUri,
                soundLabel = soundLabel,
                speakEnabled = speakEnabled,
                settings = s,
                isTest = true,
            )

            if (s.postSummaryNotification) {
                NotificationAccessHelper.postSummaryNotification(
                    context = appContext,
                    amountPaise = amountPaise,
                    payerName = payerName.ifBlank { "Test Payer" },
                    appName = appName,
                    isTest = true,
                )
            }
        }
    }

    fun replayAlert(alert: PaymentAlertEntity) {
        viewModelScope.launch {
            val s = container.preferencesRepository.getCurrentSettings()
            val matchedRule = UpiNotificationListenerService.selectBestRule(
                container.alertRepository.getEnabledRules(),
                alert.appPackage,
                alert.amountPaise / 100.0,
            )
            val chimeId = matchedRule?.chimeId ?: s.selectedChimeId
            val customUri = if (chimeId == ChimePreset.CUSTOM.id) {
                matchedRule?.customAudioUri ?: s.customAudioUri
            } else {
                null
            }
            val speakEnabled = matchedRule?.speakEnabled ?: s.voiceEnabled
            container.audioEngine.playPaymentAlert(
                amountPaise = alert.amountPaise,
                payerName = alert.payerName,
                appName = alert.appName,
                chimeId = chimeId,
                customAudioUri = customUri,
                soundLabel = alert.soundLabel,
                speakEnabled = speakEnabled,
                settings = s,
                isTest = alert.isTest,
            )
        }
    }

    fun deleteAlert(id: Long) {
        viewModelScope.launch {
            container.alertRepository.deleteAlert(id)
        }
    }

    fun clearAllAlerts() {
        viewModelScope.launch {
            container.alertRepository.clearAllAlerts()
            _snackbarMessage.value = "Alert history cleared"
        }
    }

    fun saveRule(rule: AlertRuleEntity) {
        viewModelScope.launch {
            container.alertRepository.saveRule(rule)
            _snackbarMessage.value = "Saved rule \"${rule.name}\""
        }
    }

    fun toggleRule(rule: AlertRuleEntity, enabled: Boolean) {
        viewModelScope.launch {
            container.alertRepository.toggleRule(rule, enabled)
        }
    }

    fun deleteRule(id: Long) {
        viewModelScope.launch {
            container.alertRepository.deleteRule(id)
            _snackbarMessage.value = "Rule deleted"
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return try {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        } catch (_: Throwable) {
            uri.lastPathSegment?.substringAfterLast('/')
        }
    }

    private fun startOfTodayMs(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    class Factory(
        private val application: Application,
        private val container: AppContainer,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ChimePayViewModel(application, container) as T
        }
    }
}
