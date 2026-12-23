package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AlertSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.ChimePreset
import com.example.data.model.SupportedUpiApps
import com.example.data.model.VoiceGender
import com.example.data.model.VoiceLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.chimePayDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "chimepay_preferences",
)

class AlertPreferencesRepository(private val context: Context) {

    private object Keys {
        val LISTENING_ENABLED = booleanPreferencesKey("listening_enabled")
        val LISTEN_ALL_APPS = booleanPreferencesKey("listen_all_apps_mode")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BATTERY_SAVER = booleanPreferencesKey("battery_saver_enabled")
        val GITHUB_REPO_SLUG = stringPreferencesKey("github_repo_slug")
        val SELECTED_CHIME_ID = stringPreferencesKey("selected_chime_id")
        val CUSTOM_AUDIO_URI = stringPreferencesKey("custom_audio_uri")
        val CUSTOM_AUDIO_NAME = stringPreferencesKey("custom_audio_name")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val VOICE_TEMPLATE = stringPreferencesKey("voice_template")
        val VOICE_LANGUAGE = stringPreferencesKey("voice_language")
        val VOICE_GENDER = stringPreferencesKey("voice_gender")
        val VOICE_RATE = floatPreferencesKey("voice_rate")
        val VOICE_PITCH = floatPreferencesKey("voice_pitch")
        val ALERT_VOLUME = floatPreferencesKey("alert_volume")
        val USE_ALARM_STREAM = booleanPreferencesKey("use_alarm_stream")
        val VIBRATE_ENABLED = booleanPreferencesKey("vibrate_enabled")
        val POST_SUMMARY_NOTIFICATION = booleanPreferencesKey("post_summary_notification")
        val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_START_HOUR = intPreferencesKey("quiet_start_hour")
        val QUIET_END_HOUR = intPreferencesKey("quiet_end_hour")
        val ENABLED_APPS = stringSetPreferencesKey("enabled_app_packages")
        val HAS_SEEN_DISCLOSURE = booleanPreferencesKey("has_seen_listener_disclosure")
    }

    val settingsFlow: Flow<AlertSettings> = context.chimePayDataStore.data.map { prefs ->
        AlertSettings(
            isListeningEnabled = prefs[Keys.LISTENING_ENABLED] ?: true,
            listenAllAppsMode = prefs[Keys.LISTEN_ALL_APPS] ?: true,
            themeMode = prefs[Keys.THEME_MODE] ?: AppThemeMode.LIGHT.id,
            batterySaverEnabled = prefs[Keys.BATTERY_SAVER] ?: false,
            githubRepoSlug = prefs[Keys.GITHUB_REPO_SLUG]?.ifBlank { AlertSettings.DEFAULT_GITHUB_REPO }
                ?: AlertSettings.DEFAULT_GITHUB_REPO,
            selectedChimeId = prefs[Keys.SELECTED_CHIME_ID] ?: ChimePreset.EMERALD_PING.id,
            customAudioUri = prefs[Keys.CUSTOM_AUDIO_URI],
            customAudioName = prefs[Keys.CUSTOM_AUDIO_NAME],
            voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
            voiceTemplate = prefs[Keys.VOICE_TEMPLATE] ?: AlertSettings.DEFAULT_VOICE_TEMPLATE,
            voiceLanguageTag = prefs[Keys.VOICE_LANGUAGE] ?: VoiceLanguage.EN_IN.tag,
            voiceGender = prefs[Keys.VOICE_GENDER] ?: VoiceGender.FEMALE.id,
            voiceRate = prefs[Keys.VOICE_RATE] ?: 1.0f,
            voicePitch = prefs[Keys.VOICE_PITCH] ?: 1.05f,
            alertVolume = prefs[Keys.ALERT_VOLUME] ?: 0.9f,
            useAlarmStream = prefs[Keys.USE_ALARM_STREAM] ?: true,
            vibrateEnabled = prefs[Keys.VIBRATE_ENABLED] ?: true,
            postSummaryNotification = prefs[Keys.POST_SUMMARY_NOTIFICATION] ?: true,
            quietHoursEnabled = prefs[Keys.QUIET_HOURS_ENABLED] ?: false,
            quietStartHour = prefs[Keys.QUIET_START_HOUR] ?: 23,
            quietEndHour = prefs[Keys.QUIET_END_HOUR] ?: 7,
            enabledAppPackages = prefs[Keys.ENABLED_APPS] ?: SupportedUpiApps.defaultEnabledPackages,
            hasSeenListenerDisclosure = prefs[Keys.HAS_SEEN_DISCLOSURE] ?: false,
        )
    }

    suspend fun getCurrentSettings(): AlertSettings = settingsFlow.first()

    suspend fun setListeningEnabled(enabled: Boolean) {
        context.chimePayDataStore.edit { it[Keys.LISTENING_ENABLED] = enabled }
    }

    suspend fun setListenAllAppsMode(enabled: Boolean) {
        context.chimePayDataStore.edit { it[Keys.LISTEN_ALL_APPS] = enabled }
    }

    suspend fun setThemeMode(modeId: String) {
        context.chimePayDataStore.edit { it[Keys.THEME_MODE] = modeId }
    }

    suspend fun setBatterySaverEnabled(enabled: Boolean) {
        context.chimePayDataStore.edit { it[Keys.BATTERY_SAVER] = enabled }
    }

    suspend fun setGithubRepoSlug(slug: String) {
        context.chimePayDataStore.edit { it[Keys.GITHUB_REPO_SLUG] = slug.trim() }
    }

    suspend fun setSelectedChime(chimeId: String) {
        context.chimePayDataStore.edit { it[Keys.SELECTED_CHIME_ID] = chimeId }
    }

    suspend fun setCustomAudio(uri: String?, name: String?) {
        context.chimePayDataStore.edit { prefs ->
            if (uri == null) {
                prefs.remove(Keys.CUSTOM_AUDIO_URI)
                prefs.remove(Keys.CUSTOM_AUDIO_NAME)
                if (prefs[Keys.SELECTED_CHIME_ID] == ChimePreset.CUSTOM.id) {
                    prefs[Keys.SELECTED_CHIME_ID] = ChimePreset.EMERALD_PING.id
                }
            } else {
                prefs[Keys.CUSTOM_AUDIO_URI] = uri
                prefs[Keys.CUSTOM_AUDIO_NAME] = name ?: "Custom Audio"
                prefs[Keys.SELECTED_CHIME_ID] = ChimePreset.CUSTOM.id
            }
        }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        context.chimePayDataStore.edit { it[Keys.VOICE_ENABLED] = enabled }
    }

    suspend fun setVoiceTemplate(template: String) {
        context.chimePayDataStore.edit { it[Keys.VOICE_TEMPLATE] = template }
    }

    suspend fun setVoiceLanguage(tag: String) {
        context.chimePayDataStore.edit { it[Keys.VOICE_LANGUAGE] = tag }
    }

    suspend fun setVoiceGender(genderId: String) {
        context.chimePayDataStore.edit { it[Keys.VOICE_GENDER] = genderId }
    }

    suspend fun setVoiceRate(rate: Float) {
        context.chimePayDataStore.edit { it[Keys.VOICE_RATE] = rate.coerceIn(0.6f, 1.6f) }
    }

    suspend fun setVoicePitch(pitch: Float) {
        context.chimePayDataStore.edit { it[Keys.VOICE_PITCH] = pitch.coerceIn(0.7f, 1.4f) }
    }

    suspend fun setAlertVolume(volume: Float) {
        context.chimePayDataStore.edit { it[Keys.ALERT_VOLUME] = volume.coerceIn(0.1f, 1.0f) }
    }

    suspend fun setUseAlarmStream(enabled: Boolean) {
        context.chimePayDataStore.edit { it[Keys.USE_ALARM_STREAM] = enabled }
    }

    suspend fun setVibrateEnabled(enabled: Boolean) {
        context.chimePayDataStore.edit { it[Keys.VIBRATE_ENABLED] = enabled }
    }

    suspend fun setPostSummaryNotification(enabled: Boolean) {
        context.chimePayDataStore.edit { it[Keys.POST_SUMMARY_NOTIFICATION] = enabled }
    }

    suspend fun setQuietHours(enabled: Boolean, startHour: Int, endHour: Int) {
        context.chimePayDataStore.edit { prefs ->
            prefs[Keys.QUIET_HOURS_ENABLED] = enabled
            prefs[Keys.QUIET_START_HOUR] = startHour.coerceIn(0, 23)
            prefs[Keys.QUIET_END_HOUR] = endHour.coerceIn(0, 23)
        }
    }

    suspend fun toggleAppPackage(packageName: String, enabled: Boolean) {
        context.chimePayDataStore.edit { prefs ->
            val current = (prefs[Keys.ENABLED_APPS] ?: SupportedUpiApps.defaultEnabledPackages).toMutableSet()
            if (enabled) current.add(packageName) else current.remove(packageName)
            prefs[Keys.ENABLED_APPS] = current
        }
    }

    suspend fun markDisclosureSeen() {
        context.chimePayDataStore.edit { it[Keys.HAS_SEEN_DISCLOSURE] = true }
    }
}
