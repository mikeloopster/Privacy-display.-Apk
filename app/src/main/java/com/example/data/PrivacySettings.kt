package com.example.data

enum class PrivacyFilterMode(
    val title: String,
    val subtitle: String
) {
    S26_FLEX_LOUVER(
        title = "S26 Flex Louver",
        subtitle = "Micro-louver optical grating + directional dim"
    ),
    FROSTED_POLARIZER(
        title = "Ice Polarizer",
        subtitle = "Light-blue crystalline frost + angled slats"
    ),
    DEEP_STEALTH(
        title = "Deep Blackout",
        subtitle = "High-contrast dark OLED privacy veil"
    )
}

enum class TiltTriggerAxis(
    val title: String,
    val description: String
) {
    SIDE_ROLL_ONLY(
        title = "Side Tilt",
        description = "Blocks shoulder-surfing when tilted left or right"
    ),
    BOTH_AXES(
        title = "All-Around Tilt",
        description = "Reacts to sideways roll and forward/back pitch"
    ),
    PITCH_ONLY(
        title = "Pitch Tilt",
        description = "Dims when tilted forward or backward"
    )
}

data class PrivacySettings(
    val isProtectionEnabled: Boolean = false,
    val autoStartOnBoot: Boolean = true,
    val tiltThresholdDegrees: Float = 18f,
    val maxDimIntensity: Float = 0.78f,
    val filterMode: PrivacyFilterMode = PrivacyFilterMode.S26_FLEX_LOUVER,
    val triggerAxis: TiltTriggerAxis = TiltTriggerAxis.BOTH_AXES,
    val neutralPitchDegrees: Float = 32f,
    val neutralRollDegrees: Float = 0f,
    val hasCompletedOnboarding: Boolean = false
)
