package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PrivacyFilterMode
import com.example.data.TiltTriggerAxis
import com.example.ui.PrivacyUiState
import com.example.ui.components.S26PhonePreviewCard
import com.example.ui.theme.AmberBg
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GlacierBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceSurface
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MutedBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SlateBlue
import com.example.ui.theme.SnowBackground
import com.example.ui.theme.SoftSkyGlow
import kotlin.math.roundToInt

@Composable
fun PrivacyDashboardScreen(
    uiState: PrivacyUiState,
    onToggleProtection: (Boolean) -> Unit,
    onToggleAutoStartOnBoot: (Boolean) -> Unit,
    onThresholdChange: (Float) -> Unit,
    onIntensityChange: (Float) -> Unit,
    onFilterModeSelect: (PrivacyFilterMode) -> Unit,
    onTriggerAxisSelect: (TiltTriggerAxis) -> Unit,
    onCalibrateNow: () -> Unit,
    onResetCalibration: () -> Unit,
    onDismissCalibrationMessage: () -> Unit,
    onPreviewRollChange: (Float?) -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = SnowBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PureWhite, SnowBackground, IceSurface.copy(alpha = 0.45f))
                    )
                )
                .padding(innerPadding)
        ) {
            val isWide = maxWidth >= 680.dp

            Column(modifier = Modifier.fillMaxSize()) {
                TopBrandHeader(isActive = uiState.settings.isProtectionEnabled && uiState.runtime.isServiceRunning)

                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (!uiState.hasOverlayPermission || !uiState.hasNotificationPermission) {
                                item {
                                    PermissionsRequiredCard(
                                        hasOverlay = uiState.hasOverlayPermission,
                                        hasNotification = uiState.hasNotificationPermission,
                                        onRequestOverlay = onRequestOverlayPermission,
                                        onRequestNotification = onRequestNotificationPermission
                                    )
                                }
                            }
                            item {
                                MasterProtectionCard(
                                    uiState = uiState,
                                    onToggleProtection = onToggleProtection,
                                    onCalibrateNow = onCalibrateNow,
                                    onResetCalibration = onResetCalibration,
                                    onDismissCalibrationMessage = onDismissCalibrationMessage
                                )
                            }
                            item {
                                S26PhonePreviewCard(
                                    pitchDegrees = uiState.displayPitchDegrees,
                                    rollDegrees = uiState.displayRollDegrees,
                                    effectiveTiltDegrees = uiState.displayEffectiveTiltDegrees,
                                    privacyStrength = uiState.displayPrivacyStrength,
                                    maxDimIntensity = uiState.settings.maxDimIntensity,
                                    filterMode = uiState.settings.filterMode,
                                    thresholdDegrees = uiState.settings.tiltThresholdDegrees,
                                    previewRollOverride = uiState.previewRollOverrideDegrees,
                                    onPreviewRollChange = onPreviewRollChange
                                )
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                FilterAppearanceCard(
                                    selectedMode = uiState.settings.filterMode,
                                    onSelectMode = onFilterModeSelect
                                )
                            }
                            item {
                                TiltPrecisionCard(
                                    thresholdDegrees = uiState.settings.tiltThresholdDegrees,
                                    maxDimIntensity = uiState.settings.maxDimIntensity,
                                    triggerAxis = uiState.settings.triggerAxis,
                                    onThresholdChange = onThresholdChange,
                                    onIntensityChange = onIntensityChange,
                                    onTriggerAxisSelect = onTriggerAxisSelect
                                )
                            }
                            item {
                                BootAndBackgroundCard(
                                    autoStartOnBoot = uiState.settings.autoStartOnBoot,
                                    onToggleAutoStart = onToggleAutoStartOnBoot
                                )
                            }
                            item { AthenaSignatureFooter() }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 28.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!uiState.hasOverlayPermission || !uiState.hasNotificationPermission) {
                            item {
                                PermissionsRequiredCard(
                                    hasOverlay = uiState.hasOverlayPermission,
                                    hasNotification = uiState.hasNotificationPermission,
                                    onRequestOverlay = onRequestOverlayPermission,
                                    onRequestNotification = onRequestNotificationPermission,
                                    modifier = Modifier.widthIn(max = 600.dp)
                                )
                            }
                        }

                        item {
                            MasterProtectionCard(
                                uiState = uiState,
                                onToggleProtection = onToggleProtection,
                                onCalibrateNow = onCalibrateNow,
                                onResetCalibration = onResetCalibration,
                                onDismissCalibrationMessage = onDismissCalibrationMessage,
                                modifier = Modifier.widthIn(max = 600.dp)
                            )
                        }

                        item {
                            S26PhonePreviewCard(
                                pitchDegrees = uiState.displayPitchDegrees,
                                rollDegrees = uiState.displayRollDegrees,
                                effectiveTiltDegrees = uiState.displayEffectiveTiltDegrees,
                                privacyStrength = uiState.displayPrivacyStrength,
                                maxDimIntensity = uiState.settings.maxDimIntensity,
                                filterMode = uiState.settings.filterMode,
                                thresholdDegrees = uiState.settings.tiltThresholdDegrees,
                                previewRollOverride = uiState.previewRollOverrideDegrees,
                                onPreviewRollChange = onPreviewRollChange,
                                modifier = Modifier.widthIn(max = 600.dp)
                            )
                        }

                        item {
                            FilterAppearanceCard(
                                selectedMode = uiState.settings.filterMode,
                                onSelectMode = onFilterModeSelect,
                                modifier = Modifier.widthIn(max = 600.dp)
                            )
                        }

                        item {
                            TiltPrecisionCard(
                                thresholdDegrees = uiState.settings.tiltThresholdDegrees,
                                maxDimIntensity = uiState.settings.maxDimIntensity,
                                triggerAxis = uiState.settings.triggerAxis,
                                onThresholdChange = onThresholdChange,
                                onIntensityChange = onIntensityChange,
                                onTriggerAxisSelect = onTriggerAxisSelect,
                                modifier = Modifier.widthIn(max = 600.dp)
                            )
                        }

                        item {
                            BootAndBackgroundCard(
                                autoStartOnBoot = uiState.settings.autoStartOnBoot,
                                onToggleAutoStart = onToggleAutoStartOnBoot,
                                modifier = Modifier.widthIn(max = 600.dp)
                            )
                        }

                        item {
                            AthenaSignatureFooter(modifier = Modifier.widthIn(max = 600.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBrandHeader(isActive: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                shadowElevation = 3.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_s26_icon_fg),
                    contentDescription = "Privacy Display S26 Logo",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                        .clip(RoundedCornerShape(11.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Privacy Display",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepNavy
                )
                Text(
                    text = "Athena · by Evanson Marechu",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateBlue
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = if (isActive) IceContainer else PureWhite
        ) {
            Row(
                modifier = Modifier
                    .border(
                        1.dp,
                        if (isActive) LuminousCyan else GlacierBorder,
                        CircleShape
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isActive) SkyPrimary else MutedBlue)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isActive) "GUARD ON" else "STANDBY",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isActive) SkyPrimary else SlateBlue
                )
            }
        }
    }
}

@Composable
private fun PermissionsRequiredCard(
    hasOverlay: Boolean,
    hasNotification: Boolean,
    onRequestOverlay: () -> Unit,
    onRequestNotification: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = PureWhite,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .border(1.5.dp, LuminousCyan, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = AmberBg,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = AmberNotice,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Setup Required for Background Shield",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepNavy
                    )
                    Text(
                        text = "Grant overlay access so S26 Privacy Display protects every app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateBlue
                    )
                }
            }

            if (!hasOverlay) {
                Button(
                    onClick = onRequestOverlay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grant_overlay_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkyPrimary,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Allow Display Over Other Apps")
                }
            }

            if (!hasNotification && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                FilledTonalButton(
                    onClick = onRequestNotification,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grant_notification_button"),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = IceContainer,
                        contentColor = DeepNavy
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = SkyPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Allow Guard Status Notification")
                }
            }
        }
    }
}

@Composable
private fun MasterProtectionCard(
    uiState: PrivacyUiState,
    onToggleProtection: (Boolean) -> Unit,
    onCalibrateNow: () -> Unit,
    onResetCalibration: () -> Unit,
    onDismissCalibrationMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnabled = uiState.settings.isProtectionEnabled
    val isRunning = uiState.runtime.isServiceRunning
    val isPaused = uiState.runtime.isPaused

    val containerBg by animateColorAsState(
        targetValue = if (isEnabled && isRunning && !isPaused) {
            IceContainer.copy(alpha = 0.72f)
        } else {
            PureWhite
        },
        label = "master_card_bg"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = containerBg,
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .border(
                    1.5.dp,
                    if (isEnabled) LuminousCyan else GlacierBorder,
                    RoundedCornerShape(28.dp)
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isEnabled) SkyPrimary else IceSurface
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Privacy Shield",
                                tint = if (isEnabled) PureWhite else SkyPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = when {
                                !isEnabled -> "Background Protection Off"
                                isPaused -> "Protection Paused"
                                isRunning -> "S26 Tilt Guard Armed"
                                else -> "Ready to Activate"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepNavy
                        )
                        Text(
                            text = when {
                                !isEnabled -> "Switch on to monitor tilt across all apps"
                                isPaused -> "Resume from notification shade or toggle below"
                                else -> "Engages smoothly above ${uiState.settings.tiltThresholdDegrees.roundToInt()}° tilt"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Switch(
                    checked = isEnabled,
                    onCheckedChange = onToggleProtection,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = SkyPrimary,
                        uncheckedThumbColor = SkyPrimary,
                        uncheckedTrackColor = IceSurface,
                        uncheckedBorderColor = GlacierBorder
                    ),
                    modifier = Modifier.testTag("master_protection_switch")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Calibration Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onCalibrateNow,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calibrate_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = PureWhite,
                        contentColor = SkyPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CenterFocusStrong,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Calibrate Hold",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onResetCalibration,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("reset_calibration_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = "Reset calibration",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset")
                }
            }

            AnimatedVisibility(visible = uiState.calibrationBannerMessage != null) {
                uiState.calibrationBannerMessage?.let { msg ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clickable { onDismissCalibrationMessage() },
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite
                    ) {
                        Row(
                            modifier = Modifier
                                .border(1.dp, SoftSkyGlow, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SkyPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepNavy
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterAppearanceCard(
    selectedMode: PrivacyFilterMode,
    onSelectMode: (PrivacyFilterMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = PureWhite,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, GlacierBorder, RoundedCornerShape(28.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(
                icon = Icons.Rounded.AutoAwesome,
                title = "S26 Privacy Filter Style",
                subtitle = "Choose how the screen obscures from off-axis angles"
            )

            PrivacyFilterMode.entries.forEach { mode ->
                val selected = mode == selectedMode
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectMode(mode) }
                        .testTag("filter_mode_${mode.name.lowercase()}"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) IceContainer.copy(alpha = 0.8f) else IceSurface.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) SkyPrimary else GlacierBorder,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepNavy
                            )
                            Text(
                                text = mode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateBlue
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = SkyPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TiltPrecisionCard(
    thresholdDegrees: Float,
    maxDimIntensity: Float,
    triggerAxis: TiltTriggerAxis,
    onThresholdChange: (Float) -> Unit,
    onIntensityChange: (Float) -> Unit,
    onTriggerAxisSelect: (TiltTriggerAxis) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = PureWhite,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, GlacierBorder, RoundedCornerShape(28.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionHeader(
                icon = Icons.Rounded.Tune,
                title = "Tilt Sensitivity & Intensity",
                subtitle = "Fine-tune angle trigger and S26 dimming strength"
            )

            // Tilt angle threshold slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Trigger Tilt Angle",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepNavy
                    )
                    Text(
                        text = "${thresholdDegrees.roundToInt()}°",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = SkyPrimary
                    )
                }
                Slider(
                    value = thresholdDegrees,
                    onValueChange = onThresholdChange,
                    valueRange = 8f..45f,
                    colors = SliderDefaults.colors(
                        thumbColor = SkyPrimary,
                        activeTrackColor = LuminousCyan,
                        inactiveTrackColor = IceContainer
                    ),
                    modifier = Modifier.testTag("threshold_slider")
                )
                Text(
                    text = "Lower angle triggers faster when someone glances sideways.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateBlue
                )
            }

            // Max opacity intensity slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Privacy Shield Opacity",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepNavy
                    )
                    Text(
                        text = "${(maxDimIntensity * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = SkyPrimary
                    )
                }
                Slider(
                    value = maxDimIntensity,
                    onValueChange = onIntensityChange,
                    valueRange = 0.35f..0.92f,
                    colors = SliderDefaults.colors(
                        thumbColor = SkyPrimary,
                        activeTrackColor = LuminousCyan,
                        inactiveTrackColor = IceContainer
                    ),
                    modifier = Modifier.testTag("intensity_slider")
                )
                Text(
                    text = if (maxDimIntensity <= 0.79f) {
                        "Touch-passthrough friendly across Android 12+."
                    } else {
                        "Ultra blackout mode (>80% opacity)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateBlue
                )
            }

            // Detection Axis selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.ScreenRotation,
                        contentDescription = null,
                        tint = SkyPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tilt Detection Axis",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepNavy
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TiltTriggerAxis.entries.forEach { axis ->
                        val selected = axis == triggerAxis
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onTriggerAxisSelect(axis) }
                                .testTag("axis_${axis.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) SkyPrimary else IceSurface
                        ) {
                            Box(
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        if (selected) SkyPrimary else GlacierBorder,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = axis.title,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (selected) PureWhite else DeepNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                Text(
                    text = triggerAxis.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateBlue
                )
            }
        }
    }
}

@Composable
private fun BootAndBackgroundCard(
    autoStartOnBoot: Boolean,
    onToggleAutoStart: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = PureWhite,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, GlacierBorder, RoundedCornerShape(28.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionHeader(
                icon = Icons.Rounded.PowerSettingsNew,
                title = "Background & Auto-Restart",
                subtitle = "Runs reliably across apps and restarts on power-on"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(IceSurface.copy(alpha = 0.65f))
                    .border(1.dp, GlacierBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Auto-Restart on Phone Turn-On",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepNavy
                    )
                    Text(
                        text = "Restarts Privacy Display automatically after reboot when protection is armed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateBlue
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Switch(
                    checked = autoStartOnBoot,
                    onCheckedChange = onToggleAutoStart,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = SkyPrimary,
                        uncheckedThumbColor = SkyPrimary,
                        uncheckedTrackColor = PureWhite,
                        uncheckedBorderColor = GlacierBorder
                    ),
                    modifier = Modifier.testTag("auto_boot_switch")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(IceSurface.copy(alpha = 0.45f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.BatterySaver,
                    contentDescription = null,
                    tint = SkyPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Smart Power Guard automatically pauses tilt sensors while your screen is off, and you can also toggle Privacy Display from your Quick Settings tile.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateBlue
                )
            }
        }
    }
}

@Composable
private fun AthenaSignatureFooter(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = IceContainer.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, GlacierBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = SkyPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Production of Athena by Evanson Marechu",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = DeepNavy
            )
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = RoundedCornerShape(11.dp),
            color = IceContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SkyPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = DeepNavy
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SlateBlue
            )
        }
    }
}
