package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.AthenaAiViewModel
import com.example.ai.configureAppCheck
import com.example.ui.PrivacyViewModel
import com.example.ui.components.AthenaSplashScreen
import com.example.ui.screens.AthenaAiScreen
import com.example.ui.screens.PrivacyDashboardScreen
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.IceContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SlateBlue
import com.example.ui.theme.SnowBackground
import com.example.ui.theme.PrivacyDisplayTheme

private enum class AppTab(val label: String) {
    SHIELD("Shield"),
    ATHENA_AI("Athena AI")
}

class MainActivity : ComponentActivity() {

    private var refreshCallback: (() -> Unit)? = null

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        refreshCallback?.invoke()
    }

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        refreshCallback?.invoke()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase ops
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        setContent {
            PrivacyDisplayTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }

                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(420),
                    label = "splash_to_app"
                ) { isSplash ->
                    if (isSplash) {
                        AthenaSplashScreen(onFinished = { showSplash = false })
                    } else {
                        PrivacyAppShell(
                            onRegisterRefresh = { callback -> refreshCallback = callback },
                            onLaunchOverlayPermission = ::launchOverlayPermissionSettings,
                            onRequestNotificationPermission = ::requestNotificationPermissionIfNeeded
                        )
                    }
                }
            }
        }
    }

    private fun launchOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        overlayPermissionLauncher.launch(intent)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
private fun PrivacyAppShell(
    onRegisterRefresh: (() -> Unit) -> Unit,
    onLaunchOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    privacyViewModel: PrivacyViewModel = viewModel(),
    athenaAiViewModel: AthenaAiViewModel = viewModel()
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, privacyViewModel) {
        onRegisterRefresh { privacyViewModel.refreshPermissionsAndSyncService() }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> privacyViewModel.onUiStarted()
                Lifecycle.Event.ON_STOP -> privacyViewModel.onUiStopped()
                Lifecycle.Event.ON_RESUME -> privacyViewModel.refreshPermissionsAndSyncService()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val privacyUiState by privacyViewModel.uiState.collectAsStateWithLifecycle()
    val aiUiState by athenaAiViewModel.uiState.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableStateOf(AppTab.SHIELD) }

    BackHandler(enabled = activeTab != AppTab.SHIELD) {
        activeTab = AppTab.SHIELD
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = PureWhite,
                    contentColor = DeepNavy,
                    modifier = Modifier.statusBarsPadding()
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { activeTab = tab },
                            icon = {
                                Icon(
                                    imageVector = when (tab) {
                                        AppTab.SHIELD -> if (selected) Icons.Rounded.Shield else Icons.Outlined.Shield
                                        AppTab.ATHENA_AI -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
                                    },
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = SkyPrimary,
                                selectedTextColor = SkyPrimary,
                                indicatorColor = IceContainer,
                                unselectedIconColor = SlateBlue,
                                unselectedTextColor = SlateBlue
                            ),
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    TabContent(
                        activeTab = activeTab,
                        privacyUiState = privacyUiState,
                        aiUiState = aiUiState,
                        privacyViewModel = privacyViewModel,
                        athenaAiViewModel = athenaAiViewModel,
                        onLaunchOverlayPermission = onLaunchOverlayPermission,
                        onRequestNotificationPermission = onRequestNotificationPermission
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = SnowBackground,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    NavigationBar(
                        containerColor = PureWhite,
                        tonalElevation = 4.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = when (tab) {
                                            AppTab.SHIELD -> if (selected) Icons.Rounded.Shield else Icons.Outlined.Shield
                                            AppTab.ATHENA_AI -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
                                        },
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SkyPrimary,
                                    selectedTextColor = SkyPrimary,
                                    indicatorColor = IceContainer,
                                    unselectedIconColor = SlateBlue,
                                    unselectedTextColor = SlateBlue
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                TabContent(
                    activeTab = activeTab,
                    privacyUiState = privacyUiState,
                    aiUiState = aiUiState,
                    privacyViewModel = privacyViewModel,
                    athenaAiViewModel = athenaAiViewModel,
                    onLaunchOverlayPermission = onLaunchOverlayPermission,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun TabContent(
    activeTab: AppTab,
    privacyUiState: com.example.ui.PrivacyUiState,
    aiUiState: com.example.ai.AthenaAiUiState,
    privacyViewModel: PrivacyViewModel,
    athenaAiViewModel: AthenaAiViewModel,
    onLaunchOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (activeTab) {
        AppTab.SHIELD -> {
            PrivacyDashboardScreen(
                uiState = privacyUiState,
                onToggleProtection = { enabled ->
                    privacyViewModel.setProtectionEnabled(
                        enabled = enabled,
                        onNeedsOverlayPermission = onLaunchOverlayPermission
                    )
                },
                onToggleAutoStartOnBoot = privacyViewModel::setAutoStartOnBoot,
                onThresholdChange = privacyViewModel::setTiltThresholdDegrees,
                onIntensityChange = privacyViewModel::setMaxDimIntensity,
                onFilterModeSelect = privacyViewModel::setFilterMode,
                onTriggerAxisSelect = privacyViewModel::setTriggerAxis,
                onCalibrateNow = privacyViewModel::calibrateCurrentHold,
                onResetCalibration = privacyViewModel::resetCalibration,
                onDismissCalibrationMessage = privacyViewModel::clearCalibrationMessage,
                onPreviewRollChange = privacyViewModel::setPreviewRollOverride,
                onRequestOverlayPermission = onLaunchOverlayPermission,
                onRequestNotificationPermission = onRequestNotificationPermission,
                modifier = modifier
            )
        }
        AppTab.ATHENA_AI -> {
            AthenaAiScreen(
                uiState = aiUiState,
                onEnvironmentQueryChange = athenaAiViewModel::updateEnvironmentQuery,
                onRecommendPreset = athenaAiViewModel::recommendPresetForEnvironment,
                onApplyPreset = athenaAiViewModel::applyRecommendedPreset,
                onCoachQueryChange = athenaAiViewModel::updateCoachQuery,
                onAskCoach = athenaAiViewModel::askPrivacyCoach,
                modifier = modifier
            )
        }
    }
}
