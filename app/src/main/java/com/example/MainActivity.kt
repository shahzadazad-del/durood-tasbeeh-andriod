package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.TasbeehViewModel
import com.example.ui.components.CompletionDialog
import com.example.ui.components.EmeraldGeometricBackground
import com.example.ui.components.IntervalDialog
import com.example.ui.components.ResetConfirmDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.components.TargetCountDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.TasbeehScreen
import com.example.ui.theme.DuroodTasbeehTheme
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoftTint
import com.example.ui.theme.SageMuted

enum class AppTab(val routeTag: String) {
    TASBEEH("tab_tasbeeh"),
    LIBRARY("tab_library"),
    HISTORY("tab_history")
}

class MainActivity : ComponentActivity() {

    private val viewModel: TasbeehViewModel by viewModels {
        val app = application as DuroodApp
        TasbeehViewModel.Factory(app.repository, app.feedbackHelper)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            DuroodTasbeehTheme {
                DuroodTasbeehRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DuroodTasbeehRoot(viewModel: TasbeehViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var currentTab by rememberSaveable { mutableStateOf(AppTab.TASBEEH) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showIntervalDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    EmeraldGeometricBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = EmeraldDeep.copy(alpha = 0.94f),
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = { TabIcon(tab, selected) },
                                    label = { Text(tabLabel(tab), maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = GoldBright,
                                        selectedTextColor = GoldBright,
                                        indicatorColor = GoldSoftTint,
                                        unselectedIconColor = SageMuted,
                                        unselectedTextColor = SageMuted
                                    ),
                                    modifier = Modifier.testTag(tab.routeTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = EmeraldDeep.copy(alpha = 0.92f),
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = { TabIcon(tab, selected) },
                                    label = { Text(tabLabel(tab), maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = GoldBright,
                                        selectedTextColor = GoldBright,
                                        indicatorColor = GoldSoftTint,
                                        unselectedIconColor = SageMuted,
                                        unselectedTextColor = SageMuted
                                    ),
                                    modifier = Modifier.testTag(tab.routeTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (currentTab) {
                            AppTab.TASBEEH -> TasbeehScreen(
                                state = state,
                                onTapCount = { viewModel.incrementManual() },
                                onStartAuto = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !hasNotifPermission &&
                                        state.preferences.notificationEnabled
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    viewModel.startAuto()
                                },
                                onPauseAuto = { viewModel.pauseAuto() },
                                onResumeAuto = { viewModel.resumeAuto() },
                                onOpenReset = { showResetDialog = true },
                                onOpenTargetDialog = { showTargetDialog = true },
                                onOpenIntervalDialog = { showIntervalDialog = true },
                                onOpenSettingsDialog = { showSettingsDialog = true },
                                onOpenLibrary = { currentTab = AppTab.LIBRARY }
                            )

                            AppTab.LIBRARY -> LibraryScreen(
                                state = state,
                                onSelectDurood = { id ->
                                    viewModel.selectDurood(id)
                                    currentTab = AppTab.TASBEEH
                                }
                            )

                            AppTab.HISTORY -> HistoryScreen(
                                state = state,
                                onDeleteEntry = { id -> viewModel.deleteHistoryEntry(id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTargetDialog) {
        TargetCountDialog(
            currentTarget = state.activeProgress.targetCount,
            onDismiss = { showTargetDialog = false },
            onConfirm = { newTarget -> viewModel.updateTarget(newTarget) }
        )
    }

    if (showIntervalDialog) {
        IntervalDialog(
            currentSeconds = state.activeProgress.intervalSeconds,
            onDismiss = { showIntervalDialog = false },
            onConfirm = { sec -> viewModel.updateIntervalSeconds(sec) }
        )
    }

    if (showResetDialog) {
        ResetConfirmDialog(
            duroodTitle = state.activeDurood.titleEn,
            currentCount = state.activeProgress.currentCount,
            onDismiss = { showResetDialog = false },
            onConfirmReset = { viewModel.resetCurrent() }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            vibrationEnabled = state.preferences.vibrationEnabled,
            notificationEnabled = state.preferences.notificationEnabled,
            hasNotificationPermission = hasNotifPermission,
            onToggleVibration = { viewModel.setVibrationEnabled(it) },
            onToggleNotification = { enabled ->
                viewModel.setNotificationEnabled(enabled)
                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onRequestPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    state.completionEvent?.let { event ->
        CompletionDialog(
            event = event,
            onStartNextRound = { viewModel.startNextRoundAfterCompletion() },
            onKeepCounting = { viewModel.dismissCompletionEvent() }
        )
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean) {
    val icon = when (tab) {
        AppTab.TASBEEH -> if (selected) Icons.Rounded.RadioButtonChecked else Icons.Outlined.RadioButtonChecked
        AppTab.LIBRARY -> if (selected) Icons.AutoMirrored.Rounded.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
        AppTab.HISTORY -> if (selected) Icons.Rounded.History else Icons.Outlined.History
    }
    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(23.dp))
}

@Composable
private fun tabLabel(tab: AppTab): String = when (tab) {
    AppTab.TASBEEH -> stringResource(R.string.nav_tasbeeh)
    AppTab.LIBRARY -> stringResource(R.string.nav_library)
    AppTab.HISTORY -> stringResource(R.string.nav_history)
}
