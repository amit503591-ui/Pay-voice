package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PaymentAlertEntity
import com.example.data.model.AlertSettings
import com.example.data.model.ChimePreset
import com.example.data.model.PlaybackPulseEvent
import com.example.data.model.SupportedUpiApps
import com.example.data.model.VoiceGender
import com.example.data.model.VoiceLanguage
import com.example.service.NotificationAccessHelper
import com.example.ui.HomeUiStats
import com.example.ui.components.NotificationAccessDisclosureDialog
import com.example.ui.components.PaymentAlertCard
import com.example.ui.components.SoundboxPulseHero

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    settings: AlertSettings,
    stats: HomeUiStats,
    recentAlerts: List<PaymentAlertEntity>,
    isListenerGranted: Boolean,
    batterySaverActive: Boolean,
    pulseEvent: PlaybackPulseEvent,
    onToggleListening: (Boolean) -> Unit,
    onOpenListenerSettings: () -> Unit,
    onQuickTestAlert: () -> Unit,
    onCustomTestAlert: (Double, String, String) -> Unit,
    onReplayAlert: (PaymentAlertEntity) -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSounds: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDisclosure by remember { mutableStateOf(false) }
    var showSimulatorSheet by remember { mutableStateOf(false) }

    val activeSoundLabel = remember(settings.selectedChimeId, settings.customAudioName) {
        if (settings.selectedChimeId == ChimePreset.CUSTOM.id) {
            settings.customAudioName ?: "Custom Audio"
        } else {
            ChimePreset.fromId(settings.selectedChimeId).title
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "ChimePay",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Real-time UPI payment soundbox",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onNavigateToSounds)
                            .heightIn(min = 48.dp)
                            .testTag("home_sound_chip"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Open sound studio",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Studio",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Open settings",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }
        }

        item {
            SoundboxPulseHero(
                isListening = settings.isListeningEnabled,
                isListenerGranted = isListenerGranted,
                isQuietNow = stats.isQuietNow,
                todayTotalPaise = stats.todayTotalPaise,
                todayCount = stats.todayCount,
                activeSoundLabel = activeSoundLabel,
                voiceSummary = "${VoiceLanguage.fromTag(settings.voiceLanguageTag).shortCode} ${VoiceGender.fromId(settings.voiceGender).label}",
                voiceEnabled = settings.voiceEnabled,
                pulseSeq = pulseEvent.seq,
                batterySaverActive = batterySaverActive,
                onToggleListening = { onToggleListening(!settings.isListeningEnabled) },
            )
        }

        item {
            AnimatedVisibility(
                visible = pulseEvent.seq > 0L,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Last played: ${NotificationAccessHelper.formatRupees(pulseEvent.amountPaise)} from ${pulseEvent.payerName} (${pulseEvent.soundLabel})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }

        if (!isListenerGranted) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("listener_permission_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Turn on real-time detection",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Grant Notification Access so ChimePay speaks incoming Google Pay, PhonePe, Paytm, and BHIM credits automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showDisclosure = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("enable_access_button"),
                        ) {
                            Text("Enable Notification Access")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onQuickTestAlert,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("quick_test_alert_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_test_alert),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Test Alert")
                }

                OutlinedButton(
                    onClick = { showSimulatorSheet = true },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("custom_simulator_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Simulate ₹")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Recent Alerts",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (recentAlerts.isNotEmpty()) {
                    TextButton(
                        onClick = onNavigateToHistory,
                        modifier = Modifier.testTag("view_all_history_button"),
                    ) {
                        Text("View all (${stats.allTimeCount})")
                    }
                }
            }
        }

        if (recentAlerts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_empty_state"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFFEEF3EF)),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_alerts),
                                contentDescription = stringResource(R.string.cd_empty_alerts),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No payments captured yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Incoming UPI credits will appear here with instant audio replay. Tap Test Alert above to hear your soundbox right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(recentAlerts.take(5), key = { it.id }) { alert ->
                PaymentAlertCard(
                    alert = alert,
                    onReplay = { onReplayAlert(alert) },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showDisclosure) {
        NotificationAccessDisclosureDialog(
            onDismiss = { showDisclosure = false },
            onContinue = {
                showDisclosure = false
                onOpenListenerSettings()
            },
        )
    }

    if (showSimulatorSheet) {
        SimulatePaymentSheet(
            onDismiss = { showSimulatorSheet = false },
            onSimulate = { amount, payer, pkg ->
                showSimulatorSheet = false
                onCustomTestAlert(amount, payer, pkg)
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimulatePaymentSheet(
    onDismiss: () -> Unit,
    onSimulate: (Double, String, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("1250") }
    var payerText by remember { mutableStateOf("Priya Nair") }
    var selectedPkg by remember { mutableStateOf(SupportedUpiApps.PHONEPE) }

    val quickApps = remember {
        listOf(
            SupportedUpiApps.GOOGLE_PAY to "GPay",
            SupportedUpiApps.PHONEPE to "PhonePe",
            SupportedUpiApps.PAYTM to "Paytm",
            SupportedUpiApps.BHIM to "BHIM",
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Simulate Incoming Alert",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "Verify how your selected chime, custom amount rules, and spoken voice sound together. Logged with a TEST badge.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    if (input.all { it.isDigit() || it == '.' }) amountText = input
                },
                label = { Text("Amount (₹)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sim_amount_input"),
            )

            OutlinedTextField(
                value = payerText,
                onValueChange = { payerText = it.take(36) },
                label = { Text("Payer name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sim_payer_input"),
            )

            Text(
                text = "UPI App",
                style = MaterialTheme.typography.labelLarge,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickApps.forEach { (pkg, label) ->
                    FilterChip(
                        selected = selectedPkg == pkg,
                        onClick = { selectedPkg = pkg },
                        label = { Text(label) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 500.0
                    onSimulate(amount, payerText.ifBlank { "Customer" }, selectedPkg)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("sim_fire_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Play Test Alert")
            }
        }
    }
}
