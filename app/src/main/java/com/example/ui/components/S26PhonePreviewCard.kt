package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PrivacyFilterMode
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GlacierBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceSurface
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MutedBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SlateBlue
import com.example.ui.theme.SoftSkyGlow
import kotlin.math.roundToInt

@Composable
fun S26PhonePreviewCard(
    pitchDegrees: Float,
    rollDegrees: Float,
    effectiveTiltDegrees: Float,
    privacyStrength: Float,
    maxDimIntensity: Float,
    filterMode: PrivacyFilterMode,
    thresholdDegrees: Float,
    previewRollOverride: Float?,
    onPreviewRollChange: (Float?) -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedStrength by animateFloatAsState(
        targetValue = privacyStrength,
        animationSpec = spring(stiffness = 380f),
        label = "preview_strength"
    )
    val animatedRoll by animateFloatAsState(
        targetValue = rollDegrees.coerceIn(-50f, 50f),
        animationSpec = spring(stiffness = 320f),
        label = "preview_roll"
    )
    val animatedPitchOffset by animateFloatAsState(
        targetValue = ((pitchDegrees - 32f) * 0.35f).coerceIn(-18f, 18f),
        animationSpec = spring(stiffness = 320f),
        label = "preview_pitch"
    )

    val isShieldEngaged = animatedStrength > 0.05f
    val statusBadgeColor by animateColorAsState(
        targetValue = if (isShieldEngaged) SkyPrimary else IceContainer,
        label = "badge_color"
    )
    val statusTextColor by animateColorAsState(
        targetValue = if (isShieldEngaged) PureWhite else DeepNavy,
        label = "badge_text_color"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = PureWhite,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, GlacierBorder, RoundedCornerShape(28.dp))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "S26 Live Optical Simulator",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepNavy
                    )
                    Text(
                        text = if (previewRollOverride != null) {
                            "Interactive slider test mode"
                        } else {
                            "Live hardware tilt sensor active"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateBlue
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = statusBadgeColor
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isShieldEngaged) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = statusTextColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isShieldEngaged) {
                                "${(animatedStrength * 100).roundToInt()}% Shield"
                            } else {
                                "Clear View"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = statusTextColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 3D Tilting S26 Phone Visualization Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(224.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                IceContainer.copy(alpha = 0.85f),
                                IceSurface,
                                PureWhite
                            )
                        )
                    )
                    .border(1.dp, SoftSkyGlow.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Sleek Galaxy S26 Ultra-style angular white/silver frame
                Box(
                    modifier = Modifier
                        .size(width = 114.dp, height = 192.dp)
                        .graphicsLayer {
                            rotationY = animatedRoll * 0.72f
                            rotationX = animatedPitchOffset
                            cameraDistance = 14f * density
                        }
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFF8FAFC),
                                    Color(0xFFE2E8F0),
                                    Color(0xFFCBD5E1)
                                )
                            )
                        )
                        .border(2.dp, Color(0xFF94A3B8), RoundedCornerShape(12.dp))
                        .padding(4.dp)
                ) {
                    // Inner edge-to-edge S26 display
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(9.dp))
                            .background(PureWhite)
                    ) {
                        // Mock confidential screen content inside the S26 phone
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Punch-hole camera & status bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0F172A))
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = SkyPrimary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Private Vault",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepNavy
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(IceContainer),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = "PIN •••• 8492",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SkyPrimary,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(IceSurface)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.72f)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(IceSurface)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(SkyPrimary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "ATHENA SHIELD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyPrimary
                                )
                            }
                        }

                        // Real-time S26 Optical Privacy Filter Canvas inside mock screen
                        if (animatedStrength > 0.01f) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val alpha = (animatedStrength * maxDimIntensity).coerceIn(0f, 0.94f)
                                val baseColor = when (filterMode) {
                                    PrivacyFilterMode.S26_FLEX_LOUVER -> Color(0xFF060B14)
                                    PrivacyFilterMode.FROSTED_POLARIZER -> Color(0xFF0C2240)
                                    PrivacyFilterMode.DEEP_STEALTH -> Color(0xFF020408)
                                }
                                drawRect(color = baseColor.copy(alpha = alpha))

                                // Draw crisp micro-louver stripes
                                val spacing = 4.dp.toPx()
                                val lineAlpha = (animatedStrength * 0.72f).coerceIn(0f, 0.75f)
                                if (filterMode == PrivacyFilterMode.FROSTED_POLARIZER) {
                                    var x = -size.height
                                    while (x < size.width + size.height) {
                                        drawLine(
                                            color = LuminousCyan.copy(alpha = lineAlpha * 0.35f),
                                            start = Offset(x, size.height),
                                            end = Offset(x + size.height, 0f),
                                            strokeWidth = 1.5.dp.toPx()
                                        )
                                        x += spacing * 1.6f
                                    }
                                } else {
                                    var x = 0f
                                    while (x < size.width) {
                                        drawLine(
                                            color = Color.Black.copy(alpha = lineAlpha),
                                            start = Offset(x, 0f),
                                            end = Offset(x, size.height),
                                            strokeWidth = (spacing * 0.5f)
                                        )
                                        x += spacing
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Live Sensor Telemetry Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryChip(
                    label = "ROLL",
                    value = "${rollDegrees.roundToInt()}°",
                    modifier = Modifier.weight(1f)
                )
                TelemetryChip(
                    label = "PITCH",
                    value = "${pitchDegrees.roundToInt()}°",
                    modifier = Modifier.weight(1f)
                )
                TelemetryChip(
                    label = "TILT",
                    value = "${effectiveTiltDegrees.roundToInt()}° / ${thresholdDegrees.roundToInt()}°",
                    highlighted = effectiveTiltDegrees > thresholdDegrees,
                    modifier = Modifier.weight(1.35f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Tilt Test Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Simulate Tilt Angle",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepNavy
                )
                if (previewRollOverride != null) {
                    Surface(
                        shape = CircleShape,
                        color = IceContainer,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onPreviewRollChange(null) }
                            .testTag("reset_live_sensor_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sensors,
                                contentDescription = "Return to live sensor",
                                tint = SkyPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Use Live Sensor",
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyPrimary
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Drag to test without tilting",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedBlue
                    )
                }
            }

            Slider(
                value = previewRollOverride ?: rollDegrees.coerceIn(-50f, 50f),
                onValueChange = { onPreviewRollChange(it) },
                valueRange = -50f..50f,
                colors = SliderDefaults.colors(
                    thumbColor = SkyPrimary,
                    activeTrackColor = LuminousCyan,
                    inactiveTrackColor = IceContainer
                ),
                modifier = Modifier.testTag("simulate_tilt_slider")
            )
        }
    }
}

@Composable
private fun TelemetryChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) IceContainer else IceSurface
    ) {
        Column(
            modifier = Modifier
                .border(
                    1.dp,
                    if (highlighted) SkyPrimary.copy(alpha = 0.45f) else GlacierBorder,
                    RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateBlue
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (highlighted) SkyPrimary else DeepNavy
            )
        }
    }
}
