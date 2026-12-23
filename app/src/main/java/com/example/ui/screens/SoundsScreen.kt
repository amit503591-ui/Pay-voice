package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.AlertSettings
import com.example.data.model.ChimePreset
import com.example.data.model.VoiceGender
import com.example.data.model.VoiceLanguage
import com.example.data.model.VoiceStatusInfo
import com.example.ui.theme.HeroDeepPine
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundsScreen(
    settings: AlertSettings,
    voiceStatus: VoiceStatusInfo,
    onSelectChime: (String) -> Unit,
    onPreviewChime: (String, String?) -> Unit,
    onCustomAudioPicked: (Uri) -> Unit,
    onRemoveCustomAudio: () -> Unit,
    onVoiceEnabledChange: (Boolean) -> Unit,
    onVoiceTemplateChange: (String) -> Unit,
    onVoiceLanguageChange: (String) -> Unit,
    onVoiceGenderChange: (String) -> Unit,
    onVoiceRateChange: (Float) -> Unit,
    onVoicePitchChange: (Float) -> Unit,
    onPreviewVoice: () -> Unit,
    onAlertVolumeChange: (Float) -> Unit,
    onUseAlarmStreamChange: (Boolean) -> Unit,
    onVibrateChange: (Boolean) -> Unit,
    onPostSummaryChange: (Boolean) -> Unit,
    onQuietHoursChange: (Boolean, Int, Int) -> Unit,
    onTestFullAlert: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showLanguagePicker by remember { mutableStateOf(false) }

    // Zero-permission Storage Access Framework picker for custom MP3/WAV/OGG/M4A files
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onCustomAudioPicked(uri)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onPostSummaryChange(granted)
    }

    val activePresetName = if (settings.selectedChimeId == ChimePreset.CUSTOM.id) {
        settings.customAudioName ?: "Custom Audio"
    } else {
        ChimePreset.fromId(settings.selectedChimeId).title
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("sounds_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Sound Studio",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Customize your payment chime, audio file, and voice",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Visual acoustic wave banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sound_studio),
                    contentDescription = stringResource(R.string.cd_sound_studio_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    HeroDeepPine.copy(alpha = 0.88f),
                                    HeroDeepPine.copy(alpha = 0.45f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "ACTIVE ALERT SOUND",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activePresetName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Button(
                        onClick = onTestFullAlert,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("studio_test_full_alert"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play Full Alert")
                    }
                }
            }
        }

        // Custom Audio File import card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.AudioFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Custom Audio File",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "Use any MP3, WAV, OGG, or M4A clip on your phone",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (!settings.customAudioUri.isNullOrBlank()) {
                        val isCustomSelected = settings.selectedChimeId == ChimePreset.CUSTOM.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCustomSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectChime(ChimePreset.CUSTOM.id) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (isCustomSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = settings.customAudioName ?: "Imported Audio",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = { onPreviewChime(ChimePreset.CUSTOM.id, settings.customAudioUri) },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(R.string.cd_play_chime),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                IconButton(onClick = onRemoveCustomAudio) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_remove_custom_audio),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("import_audio_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = stringResource(R.string.cd_import_audio),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (settings.customAudioUri == null) "Import Custom Audio" else "Replace Audio File")
                    }
                }
            }
        }

        item {
            Text(
                text = "Built-in Chimes",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        items(ChimePreset.builtInPresets, key = { it.id }) { preset ->
            val isSelected = settings.selectedChimeId == preset.id
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .then(
                        if (isSelected) {
                            Modifier.border(
                                width = 1.5.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(18.dp),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clickable { onSelectChime(preset.id) }
                    .testTag("chime_preset_${preset.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = preset.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = preset.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = preset.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    IconButton(onClick = { onPreviewChime(preset.id, null) }) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_chime),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        // Voice Announcement Studio
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Voice Announcements",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "Speak amount & payer right after chime",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = settings.voiceEnabled,
                            onCheckedChange = onVoiceEnabledChange,
                            modifier = Modifier.testTag("voice_enabled_switch"),
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = "Voice Language",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    // Prominent quick switch between English (India) and Hindi
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        VoiceLanguage.primaryLanguages.forEach { lang ->
                            val selected = settings.voiceLanguageTag == lang.tag
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onVoiceLanguageChange(lang.tag) }
                                    .testTag("voice_lang_${lang.shortCode.lowercase(Locale.US)}"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (lang == VoiceLanguage.HI_IN) "हिन्दी • Hindi" else "English (IN)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Voice Style (Male / Female)",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VoiceGender.entries.forEach { gender ->
                            val selected = settings.voiceGender == gender.id
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .then(
                                        if (selected) {
                                            Modifier.border(
                                                width = 1.5.dp,
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(14.dp),
                                            )
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .clickable { onVoiceGenderChange(gender.id) }
                                    .testTag("voice_gender_${gender.id}"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = gender.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }

                    val activeLang = VoiceLanguage.fromTag(settings.voiceLanguageTag)
                    val activeLangLabel = if (activeLang.isEighthSchedule) {
                        "${activeLang.label} (${activeLang.englishName})"
                    } else activeLang.label
                    val activeGenderLabel = VoiceGender.fromId(settings.voiceGender).label
                    val resolvedLangLabel = VoiceLanguage.fromTag(voiceStatus.resolvedLanguageTag).englishName
                    val statusCopy = when {
                        !voiceStatus.ttsReady -> "Selected: $activeLangLabel • TTS initializes on playback."
                        voiceStatus.usingLanguageFallback ->
                            "Selected: $activeLangLabel • Device lacks this pack, speaking via $resolvedLangLabel ($activeGenderLabel)"
                        voiceStatus.matchedGenderVoice ->
                            "Active: $activeLangLabel • $activeGenderLabel voice (${voiceStatus.availableCountForLocale} installed)"
                        voiceStatus.usingPitchFallback && voiceStatus.availableCountForLocale > 0 ->
                            "Active: $activeLangLabel • $activeGenderLabel tone tuned (${voiceStatus.availableCountForLocale} voice installed)"
                        else -> "Using device default voice for $activeLangLabel"
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = statusCopy,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }

                    OutlinedButton(
                        onClick = { showLanguagePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("all_eighth_schedule_languages_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("All 22 Eighth Schedule Languages + English")
                    }

                    OutlinedTextField(
                        value = settings.voiceTemplate,
                        onValueChange = { onVoiceTemplateChange(it.take(120)) },
                        label = { Text("Announcement phrase") },
                        supportingText = { Text("Placeholders: {amount}, {app}, {payer}") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_template_input"),
                        shape = RoundedCornerShape(14.dp),
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val presets = listOf(
                            AlertSettings.DEFAULT_VOICE_TEMPLATE,
                            AlertSettings.DEFAULT_HINDI_TEMPLATE,
                            "Payment received {amount}",
                            "{payer} paid {amount}",
                            "{app} पर {amount} प्राप्त हुए",
                        )
                        items(presets) { phrase ->
                            FilterChip(
                                selected = settings.voiceTemplate == phrase,
                                onClick = { onVoiceTemplateChange(phrase) },
                                label = { Text(phrase, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }

                    LabeledSlider(
                        label = "Speech Speed",
                        valueText = "${String.format(Locale.US, "%.2f", settings.voiceRate)}x",
                        value = settings.voiceRate,
                        valueRange = 0.6f..1.5f,
                        onValueChange = onVoiceRateChange,
                    )

                    LabeledSlider(
                        label = "Voice Pitch",
                        valueText = String.format(Locale.US, "%.2f", settings.voicePitch),
                        value = settings.voicePitch,
                        valueRange = 0.75f..1.35f,
                        onValueChange = onVoicePitchChange,
                    )

                    OutlinedButton(
                        onClick = onPreviewVoice,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("preview_voice_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (settings.voiceLanguageTag.startsWith("hi", ignoreCase = true)) {
                                "Speak Hindi Sample (₹500 अमित से)"
                            } else {
                                "Speak Sample (₹500 from Amit)"
                            },
                        )
                    }
                }
            }
        }

        // Playback & Quiet Hours card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Playback & Quiet Hours",
                        style = MaterialTheme.typography.titleMedium,
                    )

                    LabeledSlider(
                        label = "Alert Volume",
                        valueText = "${(settings.alertVolume * 100).roundToInt()}%",
                        value = settings.alertVolume,
                        valueRange = 0.1f..1.0f,
                        onValueChange = onAlertVolumeChange,
                    )

                    SettingToggleRow(
                        title = "Loud Alarm Channel",
                        subtitle = "Plays alerts even when media volume is low",
                        checked = settings.useAlarmStream,
                        onCheckedChange = onUseAlarmStreamChange,
                    )
                    SettingToggleRow(
                        title = "Vibration Pulse",
                        subtitle = "Tactile buzz alongside payment chime",
                        checked = settings.vibrateEnabled,
                        onCheckedChange = onVibrateChange,
                    )
                    SettingToggleRow(
                        title = "Alert Banner Notifications",
                        subtitle = "Show silent summary card in shade",
                        checked = settings.postSummaryNotification,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS,
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onPostSummaryChange(true)
                                } else {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                onPostSummaryChange(enable)
                            }
                        },
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    SettingToggleRow(
                        title = "Quiet Hours",
                        subtitle = "Log payments silently during sleeping hours",
                        checked = settings.quietHoursEnabled,
                        onCheckedChange = { enabled ->
                            onQuietHoursChange(enabled, settings.quietStartHour, settings.quietEndHour)
                        },
                    )

                    if (settings.quietHoursEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            HourStepper(
                                label = "Start",
                                hour = settings.quietStartHour,
                                onChange = { onQuietHoursChange(true, it, settings.quietEndHour) },
                                modifier = Modifier.weight(1f),
                            )
                            HourStepper(
                                label = "End",
                                hour = settings.quietEndHour,
                                onChange = { onQuietHoursChange(true, settings.quietStartHour, it) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showLanguagePicker) {
        AllLanguagesBottomSheet(
            selectedTag = settings.voiceLanguageTag,
            onSelect = { tag ->
                onVoiceLanguageChange(tag)
                showLanguagePicker = false
            },
            onDismiss = { showLanguagePicker = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AllLanguagesBottomSheet(
    selectedTag: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase(Locale.US)
        if (q.isEmpty()) VoiceLanguage.entries
        else VoiceLanguage.entries.filter {
            it.englishName.lowercase(Locale.US).contains(q) ||
                it.label.lowercase(Locale.US).contains(q) ||
                it.shortCode.lowercase(Locale.US).contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Voice Languages (22 + 2)",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "Includes all 22 official languages under the Eighth Schedule of the Constitution of India.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search Hindi, Tamil, Bodo, Santali...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("language_search_input"),
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(filtered, key = { it.tag }) { lang ->
                    val isSelected = lang.tag.equals(selectedTag, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(lang.tag) }
                            .testTag("lang_option_${lang.shortCode.lowercase(Locale.US)}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                            ) {
                                Text(
                                    text = lang.shortCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lang.label,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = if (lang.isEighthSchedule) {
                                        "${lang.englishName} • Eighth Schedule"
                                    } else {
                                        lang.englishName
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelLarge)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun HourStepper(
    label: String,
    hour: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formatted = String.format(Locale.US, "%02d:00", hour)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onChange((hour + 23) % 24) }) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease $label hour",
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(onClick = { onChange((hour + 1) % 24) }) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase $label hour",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
