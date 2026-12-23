package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AlertRuleEntity
import com.example.data.model.AlertSettings
import com.example.data.model.ChimePreset
import com.example.data.model.SupportedUpiApps
import com.example.ui.components.appBadgeColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppsRulesScreen(
    settings: AlertSettings,
    rules: List<AlertRuleEntity>,
    onToggleApp: (String, Boolean) -> Unit,
    onToggleListenAllApps: (Boolean) -> Unit,
    onSaveRule: (AlertRuleEntity) -> Unit,
    onToggleRule: (AlertRuleEntity, Boolean) -> Unit,
    onDeleteRule: (Long) -> Unit,
    onPreviewChime: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingRule by remember { mutableStateOf<AlertRuleEntity?>(null) }
    var showRuleEditor by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("apps_rules_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Rules & Apps",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Assign unique chimes by amount or UPI app",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = {
                        editingRule = null
                        showRuleEditor = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_rule_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_add_rule),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Rule")
                }
            }
        }

        if (rules.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.tertiaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No custom rules yet",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "Example: Play Gold Coin for payments of ₹1,000 or more, or assign a special chime to PhonePe.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        } else {
            items(rules, key = { it.id }) { rule ->
                RuleCard(
                    rule = rule,
                    onToggle = { onToggleRule(rule, it) },
                    onPreview = { onPreviewChime(rule.chimeId, rule.customAudioUri) },
                    onEdit = {
                        editingRule = rule
                        showRuleEditor = true
                    },
                    onDelete = { onDeleteRule(rule.id) },
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Monitored UPI & Bank Apps",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "${SupportedUpiApps.all.size} major apps pre-configured plus smart all-apps detection",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("universal_all_apps_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Smart Detect All UPI & Bank Apps",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Also catches credits from regional banks, cooperative UPI apps, and other SMS apps using strict credit-only filtering.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = settings.listenAllAppsMode,
                        onCheckedChange = onToggleListenAllApps,
                        modifier = Modifier.testTag("universal_all_apps_switch"),
                    )
                }
            }
        }

        items(SupportedUpiApps.all, key = { it.packageName }) { app ->
            val enabled = settings.enabledAppPackages.contains(app.packageName)
            val badgeColor = appBadgeColor(app.packageName)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("app_toggle_${app.shortBadge.lowercase()}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = app.shortBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.displayName,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = app.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { onToggleApp(app.packageName, it) },
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showRuleEditor) {
        RuleEditorSheet(
            initial = editingRule,
            settings = settings,
            onDismiss = { showRuleEditor = false },
            onSave = { rule ->
                showRuleEditor = false
                onSaveRule(rule)
            },
        )
    }
}

@Composable
private fun RuleCard(
    rule: AlertRuleEntity,
    onToggle: (Boolean) -> Unit,
    onPreview: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val chimeName = if (rule.chimeId == ChimePreset.CUSTOM.id) {
        rule.customAudioName ?: "Custom Audio"
    } else {
        ChimePreset.fromId(rule.chimeId).title
    }
    val appLabel = rule.appPackageFilter?.let { SupportedUpiApps.displayNameFor(it) } ?: "All UPI Apps"
    val amountLabel = if (rule.minAmountRupees > 0.0) "≥ ₹${rule.minAmountRupees.toInt()}" else "Any amount"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("alert_rule_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rule.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RuleChip(text = amountLabel)
                        RuleChip(text = appLabel)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Plays $chimeName • ${if (rule.speakEnabled) "Voice ON" else "Chime only"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = rule.enabled, onCheckedChange = onToggle)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                IconButton(onClick = onPreview) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_chime),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.cd_edit_rule),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_rule),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleChip(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RuleEditorSheet(
    initial: AlertRuleEntity?,
    settings: AlertSettings,
    onDismiss: () -> Unit,
    onSave: (AlertRuleEntity) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initial?.name ?: "High-Value Alert") }
    var minAmountText by remember {
        mutableStateOf(
            if (initial == null) "1000"
            else if (initial.minAmountRupees > 0.0) initial.minAmountRupees.toInt().toString()
            else "",
        )
    }
    var selectedAppPkg by remember { mutableStateOf(initial?.appPackageFilter) }
    var selectedChimeId by remember { mutableStateOf(initial?.chimeId ?: ChimePreset.GOLD_COIN.id) }
    var speakEnabled by remember { mutableStateOf(initial?.speakEnabled ?: true) }

    val availableApps = remember {
        listOf<Pair<String?, String>>(
            null to "All Apps",
            SupportedUpiApps.GOOGLE_PAY to "GPay",
            SupportedUpiApps.PHONEPE to "PhonePe",
            SupportedUpiApps.PAYTM to "Paytm",
            SupportedUpiApps.BHIM to "BHIM",
            SupportedUpiApps.BHARATPE to "BharatPe",
        )
    }

    val availableChimes = remember(settings.customAudioUri, settings.customAudioName) {
        buildList {
            addAll(ChimePreset.builtInPresets)
            if (!settings.customAudioUri.isNullOrBlank()) {
                add(ChimePreset.CUSTOM)
            }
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
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (initial == null) "Create Alert Rule" else "Edit Alert Rule",
                style = MaterialTheme.typography.titleLarge,
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = { Text("Rule name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rule_name_input"),
            )

            OutlinedTextField(
                value = minAmountText,
                onValueChange = { input ->
                    if (input.all { it.isDigit() || it == '.' }) minAmountText = input
                },
                label = { Text("Minimum amount (₹, blank for any)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rule_min_amount_input"),
            )

            Text(text = "App Scope", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableApps) { (pkg, label) ->
                    FilterChip(
                        selected = selectedAppPkg == pkg,
                        onClick = { selectedAppPkg = pkg },
                        label = { Text(label) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            Text(text = "Alert Sound", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableChimes) { preset ->
                    val label = if (preset == ChimePreset.CUSTOM) {
                        settings.customAudioName ?: "Custom Audio"
                    } else preset.title
                    FilterChip(
                        selected = selectedChimeId == preset.id,
                        onClick = { selectedChimeId = preset.id },
                        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { speakEnabled = !speakEnabled }
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Speak voice announcement",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = speakEnabled, onCheckedChange = { speakEnabled = it })
            }

            Button(
                onClick = {
                    val rule = AlertRuleEntity(
                        id = initial?.id ?: 0L,
                        name = name.ifBlank { "Custom Alert Rule" },
                        minAmountRupees = minAmountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                        appPackageFilter = selectedAppPkg,
                        chimeId = selectedChimeId,
                        customAudioUri = if (selectedChimeId == ChimePreset.CUSTOM.id) settings.customAudioUri else null,
                        customAudioName = if (selectedChimeId == ChimePreset.CUSTOM.id) settings.customAudioName else null,
                        speakEnabled = speakEnabled,
                        enabled = initial?.enabled ?: true,
                        createdAtMs = initial?.createdAtMs ?: System.currentTimeMillis(),
                    )
                    onSave(rule)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("save_rule_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(if (initial == null) "Save Rule" else "Update Rule")
            }
        }
    }
}
