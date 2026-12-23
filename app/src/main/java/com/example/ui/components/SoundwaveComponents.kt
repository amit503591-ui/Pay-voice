package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PaymentAlertEntity
import com.example.data.model.SupportedUpiApps
import com.example.service.NotificationAccessHelper
import com.example.ui.theme.HeroDeepPine
import com.example.ui.theme.HeroEmeraldBright
import com.example.ui.theme.HeroForestMid
import com.example.ui.theme.StatusLiveMint
import com.example.ui.theme.StatusWarnAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SoundboxPulseHero(
    isListening: Boolean,
    isListenerGranted: Boolean,
    isQuietNow: Boolean,
    todayTotalPaise: Long,
    todayCount: Int,
    activeSoundLabel: String,
    voiceSummary: String,
    voiceEnabled: Boolean,
    pulseSeq: Long,
    batterySaverActive: Boolean = false,
    onToggleListening: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val breathe: Float = if (isListening && !isQuietNow && !batterySaverActive) {
        val infiniteTransition = rememberInfiniteTransition(label = "soundwave_breathe")
        val animated by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "breathe_phase",
        )
        animated
    } else {
        0f
    }

    val burstProgress = remember { Animatable(1f) }
    LaunchedEffect(pulseSeq) {
        if (pulseSeq > 0L) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            )
        }
    }

    val statusText = when {
        !isListening -> "Soundbox Paused"
        isQuietNow -> "Quiet Hours Active"
        isListenerGranted -> "Listening Live"
        else -> "Ready for Test"
    }
    val statusDotColor = when {
        !isListening -> Color(0xFFB4C3BC)
        isQuietNow -> StatusWarnAmber
        isListenerGranted -> StatusLiveMint
        else -> StatusWarnAmber
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(HeroDeepPine, HeroForestMid, Color(0xFF0A3929)),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 680f),
                ),
            ),
    ) {
        // Acoustic background arcs + alert burst ripple
        Canvas(modifier = Modifier.matchParentSize()) {
            val anchor = Offset(size.width * 0.88f, size.height * 0.48f)
            val maxR = size.maxDimension * 0.9f

            // Subtle static architectural arcs
            for (i in 1..4) {
                drawCircle(
                    color = StatusLiveMint.copy(alpha = 0.055f),
                    radius = maxR * (0.20f * i),
                    center = anchor,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }

            // Gentle breathing rings when active (paused in Battery Saver mode to conserve power)
            if (isListening && !isQuietNow && !batterySaverActive) {
                val r1 = (breathe * 0.55f + 0.12f) * maxR
                val a1 = ((1f - breathe) * 0.22f).coerceIn(0f, 0.22f)
                drawCircle(
                    color = StatusLiveMint.copy(alpha = a1),
                    radius = r1,
                    center = anchor,
                    style = Stroke(width = 2.dp.toPx()),
                )
                val phase2 = (breathe + 0.5f) % 1f
                val r2 = (phase2 * 0.55f + 0.12f) * maxR
                val a2 = ((1f - phase2) * 0.18f).coerceIn(0f, 0.18f)
                drawCircle(
                    color = HeroEmeraldBright.copy(alpha = a2),
                    radius = r2,
                    center = anchor,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }

            // Dynamic burst wave whenever an alert actually plays!
            val burst = burstProgress.value
            if (burst < 1f) {
                drawCircle(
                    color = StatusLiveMint.copy(alpha = (1f - burst) * 0.55f),
                    radius = (0.08f + burst * 0.82f) * maxR,
                    center = anchor,
                    style = Stroke(width = (5.dp.toPx() * (1f - burst * 0.6f))),
                )
                drawCircle(
                    color = Color(0xFFF6C453).copy(alpha = (1f - burst) * 0.35f),
                    radius = (0.04f + burst * 0.58f) * maxR,
                    center = anchor,
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.12f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusDotColor),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = statusText.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }

                // Master Soundbox Power Button (48.dp+ touch target)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isListening) StatusLiveMint else Color.White.copy(alpha = 0.18f),
                    modifier = Modifier
                        .testTag("soundbox_power_toggle")
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onToggleListening),
                ) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.VolumeUp else Icons.Rounded.GraphicEq,
                            contentDescription = stringResource(R.string.cd_soundbox_power),
                            tint = if (isListening) HeroDeepPine else Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isListening) "ON" else "OFF",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isListening) HeroDeepPine else Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "TODAY'S COLLECTIONS",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = NotificationAccessHelper.formatRupees(todayTotalPaise),
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeroMetaPill(
                    text = if (todayCount == 1) "1 alert today" else "$todayCount alerts today",
                )
                HeroMetaPill(
                    text = "$activeSoundLabel • ${if (voiceEnabled) voiceSummary else "Chime only"}",
                )
            }
        }
    }
}

@Composable
private fun HeroMetaPill(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.Black.copy(alpha = 0.24f),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.90f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
fun PaymentAlertCard(
    alert: PaymentAlertEntity,
    onReplay: () -> Unit,
    onDelete: (() -> Unit)? = null,
    showRawText: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val badgeColor = appBadgeColor(alert.appPackage)
    val timeLabel = remember(alert.timestampMs) {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(alert.timestampMs))
    }
    val dateLabel = remember(alert.timestampMs) {
        SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(alert.timestampMs))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("payment_alert_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(badgeColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = SupportedUpiApps.badgeFor(alert.appPackage),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = alert.payerName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (alert.isTest) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                            ) {
                                Text(
                                    text = "TEST",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${alert.appName} • $dateLabel, $timeLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "+${NotificationAccessHelper.formatRupees(alert.amountPaise)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = alert.soundLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }

            if (showRawText && alert.rawText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = alert.rawText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onReplay,
                    modifier = Modifier.testTag("replay_alert_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_replay_alert),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_alert_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_alert),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun appBadgeColor(packageName: String): Color {
    return when {
        packageName.contains("paisa", ignoreCase = true) -> Color(0xFF1A73E8)
        packageName.contains("phonepe", ignoreCase = true) -> Color(0xFF673AB7)
        packageName.contains("paytm", ignoreCase = true) -> Color(0xFF0091EA)
        packageName.contains("bharatpe", ignoreCase = true) -> Color(0xFF00A896)
        packageName.contains("npci", ignoreCase = true) -> Color(0xFFE65100)
        packageName.contains("amazon", ignoreCase = true) -> Color(0xFFFF8F00)
        packageName.contains("dreamplug", ignoreCase = true) -> Color(0xFF37474F)
        else -> MaterialTheme.colorScheme.primary
    }
}

@Composable
fun NotificationAccessDisclosureDialog(
    onDismiss: () -> Unit,
    onContinue: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = "Enable Payment Detection",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Text(
                text = "ChimePay uses Android Notification Access strictly on your device to detect incoming UPI payment alerts from the apps you enable.\n\nNo bank credentials are required, and no notification data ever leaves your phone.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onContinue,
                modifier = Modifier.testTag("open_listener_settings_button"),
            ) {
                Text("Open Settings")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Not now")
            }
        },
    )
}
