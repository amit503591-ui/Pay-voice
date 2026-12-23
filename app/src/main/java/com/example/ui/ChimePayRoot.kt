package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChimeTab
import com.example.ui.screens.AppsRulesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SoundsScreen

@Composable
fun ChimePayRoot(viewModel: ChimePayViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val stats by viewModel.homeStats.collectAsStateWithLifecycle()
    val allAlerts by viewModel.allAlerts.collectAsStateWithLifecycle()
    val filteredAlerts by viewModel.filteredAlerts.collectAsStateWithLifecycle()
    val rules by viewModel.allRules.collectAsStateWithLifecycle()
    val isListenerGranted by viewModel.isListenerGranted.collectAsStateWithLifecycle()
    val batteryStatus by viewModel.batteryStatus.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val pulseEvent by viewModel.pulseEvent.collectAsStateWithLifecycle()
    val voiceStatus by viewModel.voiceStatus.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val batterySaverActive = settings.batterySaverEnabled || batteryStatus.isSystemPowerSaveMode
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Refresh real listener & battery optimization states whenever returning from system Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemStatuses()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    BackHandler(enabled = isSettingsOpen || selectedTab != ChimeTab.HOME) {
        if (isSettingsOpen) {
            viewModel.closeSettings()
        } else {
            viewModel.selectTab(ChimeTab.HOME)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && !isSettingsOpen) {
                    NavigationBar {
                        ChimeTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && !isSettingsOpen) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        ChimeTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentModifier = Modifier.widthIn(max = 680.dp)
                    if (isSettingsOpen) {
                        SettingsScreen(
                            settings = settings,
                            batteryStatus = batteryStatus,
                            updateState = updateState,
                            onBack = viewModel::closeSettings,
                            onThemeModeChange = viewModel::setThemeMode,
                            onBatterySaverChange = viewModel::setBatterySaverEnabled,
                            onSaveGithubRepo = viewModel::saveGithubRepoSlug,
                            onCheckForUpdates = viewModel::checkForUpdates,
                            modifier = contentModifier,
                        )
                    } else {
                        when (selectedTab) {
                            ChimeTab.HOME -> HomeScreen(
                                settings = settings,
                                stats = stats,
                                recentAlerts = allAlerts,
                                isListenerGranted = isListenerGranted,
                                batterySaverActive = batterySaverActive,
                                pulseEvent = pulseEvent,
                                onToggleListening = viewModel::toggleListening,
                                onOpenListenerSettings = viewModel::markDisclosureAndOpenSettings,
                                onQuickTestAlert = { viewModel.triggerTestAlert() },
                                onCustomTestAlert = { amount, payer, pkg ->
                                    viewModel.triggerTestAlert(amount, payer, pkg)
                                },
                                onReplayAlert = viewModel::replayAlert,
                                onNavigateToHistory = { viewModel.selectTab(ChimeTab.HISTORY) },
                                onNavigateToSounds = { viewModel.selectTab(ChimeTab.SOUNDS) },
                                onOpenSettings = viewModel::openSettings,
                                modifier = contentModifier,
                            )

                            ChimeTab.HISTORY -> HistoryScreen(
                                alerts = filteredAlerts,
                                searchQuery = searchQuery,
                                activeFilter = historyFilter,
                                onSearchChange = viewModel::updateSearchQuery,
                                onFilterChange = viewModel::selectHistoryFilter,
                                onReplayAlert = viewModel::replayAlert,
                                onDeleteAlert = viewModel::deleteAlert,
                                onClearAll = viewModel::clearAllAlerts,
                                modifier = contentModifier,
                            )

                            ChimeTab.SOUNDS -> SoundsScreen(
                                settings = settings,
                                voiceStatus = voiceStatus,
                                onSelectChime = { viewModel.selectChime(it, preview = true) },
                                onPreviewChime = viewModel::previewChime,
                                onCustomAudioPicked = viewModel::onCustomAudioPicked,
                                onRemoveCustomAudio = viewModel::removeCustomAudio,
                                onVoiceEnabledChange = viewModel::setVoiceEnabled,
                                onVoiceTemplateChange = viewModel::setVoiceTemplate,
                                onVoiceLanguageChange = viewModel::setVoiceLanguage,
                                onVoiceGenderChange = viewModel::setVoiceGender,
                                onVoiceRateChange = viewModel::setVoiceRate,
                                onVoicePitchChange = viewModel::setVoicePitch,
                                onPreviewVoice = viewModel::previewVoice,
                                onAlertVolumeChange = viewModel::setAlertVolume,
                                onUseAlarmStreamChange = viewModel::setUseAlarmStream,
                                onVibrateChange = viewModel::setVibrateEnabled,
                                onPostSummaryChange = viewModel::setPostSummaryNotification,
                                onQuietHoursChange = viewModel::updateQuietHours,
                                onTestFullAlert = { viewModel.triggerTestAlert(saveToHistory = false) },
                                modifier = contentModifier,
                            )

                            ChimeTab.APPS -> AppsRulesScreen(
                                settings = settings,
                                rules = rules,
                                onToggleApp = viewModel::toggleAppPackage,
                                onToggleListenAllApps = viewModel::setListenAllAppsMode,
                                onSaveRule = viewModel::saveRule,
                                onToggleRule = viewModel::toggleRule,
                                onDeleteRule = viewModel::deleteRule,
                                onPreviewChime = viewModel::previewChime,
                                modifier = contentModifier,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: ChimeTab, selected: Boolean): ImageVector = when (tab) {
    ChimeTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    ChimeTab.HISTORY -> if (selected) Icons.Rounded.History else Icons.Outlined.History
    ChimeTab.SOUNDS -> if (selected) Icons.Rounded.GraphicEq else Icons.Outlined.GraphicEq
    ChimeTab.APPS -> if (selected) Icons.Rounded.Tune else Icons.Outlined.Tune
}
