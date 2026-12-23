package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import com.example.data.model.AlertSettings
import com.example.data.model.ChimePreset
import com.example.data.model.PlaybackPulseEvent
import com.example.data.model.VoiceGender
import com.example.data.model.VoiceLanguage
import com.example.data.model.VoiceStatusInfo
import java.text.DecimalFormat
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AlertAudioEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pulseCounter = AtomicLong(0L)
    private val _pulseEvents = MutableStateFlow(PlaybackPulseEvent())
    val pulseEvents: StateFlow<PlaybackPulseEvent> = _pulseEvents.asStateFlow()

    private val _voiceStatus = MutableStateFlow(VoiceStatusInfo())
    val voiceStatus: StateFlow<VoiceStatusInfo> = _voiceStatus.asStateFlow()

    @Volatile
    private var ttsReady = false
    private var tts: TextToSpeech? = null
    private var pendingSpeech: Pair<String, AlertSettings>? = null
    private var activeMediaPlayer: MediaPlayer? = null
    private var lastSettings: AlertSettings = AlertSettings()

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) {
                    refreshVoiceStatus(lastSettings.voiceLanguageTag, lastSettings.voiceGender)
                    val pending = pendingSpeech
                    pendingSpeech = null
                    if (pending != null) {
                        speakInternal(pending.first, pending.second)
                    }
                }
            }
        } catch (_: Throwable) {
            ttsReady = false
        }
    }

    fun refreshVoiceStatus(languageTag: String, genderId: String) {
        val gender = VoiceGender.fromId(genderId)
        val engine = tts
        if (engine == null || !ttsReady) {
            _voiceStatus.value = VoiceStatusInfo(
                languageTag = languageTag,
                requestedGender = gender,
                ttsReady = false,
            )
            return
        }
        try {
            val requestedLang = VoiceLanguage.fromTag(languageTag)
            val locale = Locale.forLanguageTag(requestedLang.tag)
            val requestedAvail = try {
                engine.isLanguageAvailable(locale)
            } catch (_: Throwable) {
                TextToSpeech.LANG_MISSING_DATA
            }
            val effectiveTag = if (requestedAvail >= TextToSpeech.LANG_AVAILABLE) {
                requestedLang.tag
            } else {
                requestedLang.fallbackTag
            }
            val effectiveLocale = Locale.forLanguageTag(effectiveTag)
            val allVoices = engine.voices?.toList().orEmpty()
            val resolution = resolveVoiceFor(allVoices, effectiveLocale, gender)
            _voiceStatus.value = VoiceStatusInfo(
                activeVoiceName = resolution.voice?.name.orEmpty(),
                languageTag = languageTag,
                resolvedLanguageTag = effectiveTag,
                requestedGender = gender,
                matchedGenderVoice = resolution.matchedGender,
                availableCountForLocale = resolution.matchingLocaleCount,
                usingPitchFallback = resolution.usingPitchFallback,
                usingLanguageFallback = effectiveTag != requestedLang.tag,
                ttsReady = true,
            )
        } catch (_: Throwable) {
            _voiceStatus.value = VoiceStatusInfo(
                languageTag = languageTag,
                requestedGender = gender,
                ttsReady = ttsReady,
            )
        }
    }

    fun emitPulse(
        amountPaise: Long,
        payerName: String,
        appName: String,
        soundLabel: String,
        isTest: Boolean,
    ) {
        _pulseEvents.value = PlaybackPulseEvent(
            seq = pulseCounter.incrementAndGet(),
            amountPaise = amountPaise,
            payerName = payerName,
            appName = appName,
            soundLabel = soundLabel,
            isTest = isTest,
            timestampMs = System.currentTimeMillis(),
        )
    }

    fun previewChime(
        chimeId: String,
        customAudioUri: String?,
        volume: Float,
        useAlarmStream: Boolean,
    ) {
        scope.launch {
            playSoundInternal(chimeId, customAudioUri, volume, useAlarmStream)
        }
    }

    fun previewVoice(
        template: String,
        amountPaise: Long,
        payerName: String,
        appName: String,
        settings: AlertSettings,
    ) {
        lastSettings = settings
        val message = formatAnnouncement(
            template = template,
            amountPaise = amountPaise,
            payerName = payerName,
            appName = appName,
            languageTag = settings.voiceLanguageTag,
        )
        speakInternal(message, settings)
    }

    fun playPaymentAlert(
        amountPaise: Long,
        payerName: String,
        appName: String,
        chimeId: String,
        customAudioUri: String?,
        soundLabel: String,
        speakEnabled: Boolean,
        settings: AlertSettings,
        isTest: Boolean,
    ) {
        lastSettings = settings
        emitPulse(
            amountPaise = amountPaise,
            payerName = payerName,
            appName = appName,
            soundLabel = soundLabel,
            isTest = isTest,
        )
        scope.launch {
            if (settings.vibrateEnabled) {
                triggerVibration(gentle = settings.batterySaverEnabled)
            }
            playSoundInternal(
                chimeId = chimeId,
                customAudioUri = customAudioUri,
                volume = settings.alertVolume,
                useAlarmStream = settings.useAlarmStream,
            )
            if (speakEnabled) {
                delay(120L)
                val message = formatAnnouncement(
                    template = settings.voiceTemplate,
                    amountPaise = amountPaise,
                    payerName = payerName,
                    appName = appName,
                    languageTag = settings.voiceLanguageTag,
                )
                speakInternal(message, settings)
            }
        }
    }

    private fun playSoundInternal(
        chimeId: String,
        customAudioUri: String?,
        volume: Float,
        useAlarmStream: Boolean,
    ) {
        if (chimeId == ChimePreset.CUSTOM.id && !customAudioUri.isNullOrBlank()) {
            val playedCustom = playCustomUriBlocking(customAudioUri, volume, useAlarmStream)
            if (playedCustom) return
        }
        val preset = ChimePreset.fromId(chimeId)
        ChimeSynthesizer.playPresetBlocking(preset, volume, useAlarmStream)
    }

    private fun playCustomUriBlocking(
        uriString: String,
        volume: Float,
        useAlarmStream: Boolean,
    ): Boolean {
        var player: MediaPlayer? = null
        return try {
            activeMediaPlayer?.release()
            activeMediaPlayer = null

            val uri = Uri.parse(uriString)
            // Security safeguard: only allow scoped content:// URIs from the Android document picker
            if (!isAllowedAudioUriScheme(uri.scheme)) {
                return false
            }
            val usage = if (useAlarmStream) {
                AudioAttributes.USAGE_ALARM
            } else {
                AudioAttributes.USAGE_MEDIA
            }
            val attrs = AudioAttributes.Builder()
                .setUsage(usage)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            player = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(context, uri)
                setVolume(volume, volume)
                prepare()
            }
            activeMediaPlayer = player
            player.start()
            val maxWait = player.duration.coerceIn(300, 6000)
            var waited = 0
            while (waited < maxWait && player.isPlaying) {
                Thread.sleep(60L)
                waited += 60
            }
            true
        } catch (_: Throwable) {
            false
        } finally {
            try {
                player?.release()
            } catch (_: Throwable) {
            }
            if (activeMediaPlayer === player) activeMediaPlayer = null
        }
    }

    private fun speakInternal(message: String, settings: AlertSettings) {
        lastSettings = settings
        val engine = tts
        if (engine == null || !ttsReady) {
            pendingSpeech = message to settings
            if (engine == null) initTts()
            return
        }
        try {
            val requestedLang = VoiceLanguage.fromTag(settings.voiceLanguageTag)
            val targetLocale = Locale.forLanguageTag(requestedLang.tag)
            val gender = VoiceGender.fromId(settings.voiceGender)
            val availability = engine.isLanguageAvailable(targetLocale)
            val resolvedTag = if (availability >= TextToSpeech.LANG_AVAILABLE) {
                requestedLang.tag
            } else {
                val fbLocale = Locale.forLanguageTag(requestedLang.fallbackTag)
                if (engine.isLanguageAvailable(fbLocale) >= TextToSpeech.LANG_AVAILABLE) {
                    requestedLang.fallbackTag
                } else {
                    VoiceLanguage.EN_IN.tag
                }
            }
            val resolvedLocale = Locale.forLanguageTag(resolvedTag)
            engine.language = resolvedLocale

            val allVoices = engine.voices?.toList().orEmpty()
            val resolution = resolveVoiceFor(allVoices, resolvedLocale, gender)
            if (resolution.voice != null) {
                engine.voice = resolution.voice
            }

            // Apply subtle natural pitch shaping if the device lacks distinct gender voices
            val effectivePitch = computeEffectivePitch(
                basePitch = settings.voicePitch,
                gender = gender,
                usingPitchFallback = resolution.usingPitchFallback,
            )

            _voiceStatus.value = VoiceStatusInfo(
                activeVoiceName = resolution.voice?.name.orEmpty(),
                languageTag = settings.voiceLanguageTag,
                resolvedLanguageTag = resolvedTag,
                requestedGender = gender,
                matchedGenderVoice = resolution.matchedGender,
                availableCountForLocale = resolution.matchingLocaleCount,
                usingPitchFallback = resolution.usingPitchFallback,
                usingLanguageFallback = resolvedTag != requestedLang.tag,
                ttsReady = true,
            )

            engine.setSpeechRate(settings.voiceRate)
            engine.setPitch(effectivePitch)

            val usage = if (settings.useAlarmStream) {
                AudioAttributes.USAGE_ALARM
            } else {
                AudioAttributes.USAGE_MEDIA
            }
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(usage)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            val params = android.os.Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, settings.alertVolume)
            }
            engine.speak(message, TextToSpeech.QUEUE_FLUSH, params, "chimepay_utterance")
        } catch (_: Throwable) {
        }
    }

    private fun triggerVibration(gentle: Boolean = false) {
        try {
            val pattern = if (gentle) longArrayOf(0, 50) else longArrayOf(0, 75, 55, 110)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(VibratorManager::class.java)
                manager?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(pattern, -1)
                }
            }
        } catch (_: Throwable) {
        }
    }

    fun formatAnnouncement(
        template: String,
        amountPaise: Long,
        payerName: String,
        appName: String,
        languageTag: String = VoiceLanguage.EN_IN.tag,
    ): String {
        val lang = VoiceLanguage.fromTag(languageTag)
        val rupees = amountPaise / 100.0
        val amountNumber = if (amountPaise % 100L == 0L) {
            (amountPaise / 100L).toString()
        } else {
            DecimalFormat("#.##").format(rupees)
        }
        val spokenAmount = if (lang.tag.startsWith("en", ignoreCase = true)) {
            "${lang.currencyWord} $amountNumber"
        } else {
            "$amountNumber ${lang.currencyWord}"
        }
        val cleanPayer = payerName.ifBlank { lang.customerWord }
        val cleanApp = appName.ifBlank { "UPI" }
        val safeTemplate = template.ifBlank { lang.defaultTemplate }
        return safeTemplate
            .replace("{amount}", spokenAmount, ignoreCase = true)
            .replace("{payer}", cleanPayer, ignoreCase = true)
            .replace("{app}", cleanApp, ignoreCase = true)
            .trim()
    }

    fun trimMemory() {
        try {
            if (activeMediaPlayer?.isPlaying == false) {
                activeMediaPlayer?.release()
                activeMediaPlayer = null
            }
        } catch (_: Throwable) {
        }
    }

    fun release() {
        try {
            activeMediaPlayer?.release()
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        }
    }

    data class VoiceCandidate(
        val name: String,
        val language: String,
        val country: String,
        val isNetworkRequired: Boolean,
        val features: Set<String> = emptySet(),
    )

    data class VoiceSelectionResult(
        val voice: Voice?,
        val matchedGender: Boolean,
        val matchingLocaleCount: Int,
        val usingPitchFallback: Boolean,
    )

    companion object {
        fun isAllowedAudioUriScheme(scheme: String?): Boolean {
            return scheme != null && scheme.equals("content", ignoreCase = true)
        }

        // Common Google/Android TTS voice gender markers for English & Indian voices
        private val FEMALE_NAME_MARKERS = listOf(
            "female", "woman", "sfg", "iob", "ena", "enc", "enf", "eng",
            "hia", "hic", "hif", "tpd", "tpf", "hie-f", "f-", "_f_",
        )
        private val MALE_NAME_MARKERS = listOf(
            "male", "man", "iod", "iol", "end", "ene", "enh",
            "hib", "hid", "hie", "tpa", "tpc", "m-", "_m_",
        )

        fun inferGenderFromName(name: String, features: Set<String> = emptySet()): VoiceGender? {
            val lower = name.lowercase(Locale.US)
            val featureText = features.joinToString(" ").lowercase(Locale.US)
            val combined = "$lower $featureText"
            // Check "female" BEFORE "male" because "female" contains "male"
            if (combined.contains("female") || FEMALE_NAME_MARKERS.any { marker ->
                    Regex("(^|[-_ ])${Regex.escape(marker)}($|[-_ ]|network|local)").containsMatchIn(lower)
                }
            ) {
                return VoiceGender.FEMALE
            }
            if (Regex("(^|[-_ ])(male|man)($|[-_ ])").containsMatchIn(combined) ||
                MALE_NAME_MARKERS.any { marker ->
                    Regex("(^|[-_ ])${Regex.escape(marker)}($|[-_ ]|network|local)").containsMatchIn(lower)
                }
            ) {
                return VoiceGender.MALE
            }
            return null
        }

        fun selectCandidateIndex(
            candidates: List<VoiceCandidate>,
            targetLanguage: String,
            targetCountry: String,
            desiredGender: VoiceGender,
        ): Triple<Int?, Boolean, Boolean> {
            if (candidates.isEmpty()) return Triple(null, false, desiredGender != VoiceGender.AUTO)

            val langMatches = candidates.mapIndexedNotNull { idx, c ->
                if (c.language.equals(targetLanguage, ignoreCase = true)) idx to c else null
            }
            if (langMatches.isEmpty()) return Triple(null, false, desiredGender != VoiceGender.AUTO)

            val sortedMatches = langMatches.sortedWith(
                compareByDescending<Pair<Int, VoiceCandidate>> { (_, c) ->
                    c.country.equals(targetCountry, ignoreCase = true)
                }.thenBy { (_, c) -> c.isNetworkRequired }
                    .thenBy { (_, c) -> c.name },
            )

            if (desiredGender == VoiceGender.AUTO) {
                return Triple(sortedMatches.first().first, true, false)
            }

            val exactGenderMatch = sortedMatches.firstOrNull { (_, c) ->
                inferGenderFromName(c.name, c.features) == desiredGender
            }
            if (exactGenderMatch != null) {
                return Triple(exactGenderMatch.first, true, false)
            }

            // If multiple voices exist for the locale, deterministically pick distinct slots
            if (sortedMatches.size >= 2) {
                val chosen = if (desiredGender == VoiceGender.FEMALE) {
                    sortedMatches.first()
                } else {
                    sortedMatches.last()
                }
                return Triple(chosen.first, false, true)
            }

            // Single voice installed -> apply subtle pitch fallback so Male vs Female sounds distinct
            return Triple(sortedMatches.first().first, false, true)
        }

        fun computeEffectivePitch(
            basePitch: Float,
            gender: VoiceGender,
            usingPitchFallback: Boolean,
        ): Float {
            if (!usingPitchFallback) return basePitch.coerceIn(0.65f, 1.45f)
            val multiplier = when (gender) {
                VoiceGender.FEMALE -> 1.12f
                VoiceGender.MALE -> 0.84f
                VoiceGender.AUTO -> 1.0f
            }
            return (basePitch * multiplier).coerceIn(0.65f, 1.45f)
        }

        private fun resolveVoiceFor(
            allVoices: List<Voice>,
            locale: Locale,
            desiredGender: VoiceGender,
        ): VoiceSelectionResult {
            val candidates = allVoices.map { voice ->
                VoiceCandidate(
                    name = voice.name,
                    language = voice.locale.language,
                    country = voice.locale.country,
                    isNetworkRequired = voice.isNetworkConnectionRequired,
                    features = voice.features.orEmpty(),
                )
            }
            val localeCount = candidates.count {
                it.language.equals(locale.language, ignoreCase = true)
            }
            val (chosenIndex, matchedGender, usingFallback) = selectCandidateIndex(
                candidates = candidates,
                targetLanguage = locale.language,
                targetCountry = locale.country,
                desiredGender = desiredGender,
            )
            return VoiceSelectionResult(
                voice = chosenIndex?.let { allVoices[it] },
                matchedGender = matchedGender,
                matchingLocaleCount = localeCount,
                usingPitchFallback = usingFallback,
            )
        }
    }
}
