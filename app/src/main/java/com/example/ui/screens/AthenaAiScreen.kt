package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.ai.AiRecommendedPreset
import com.example.ai.AthenaAiUiState
import com.example.ai.CoachChatState
import com.example.ai.PresetAdvisorState
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberBg
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GlacierBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceSurface
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SlateBlue
import com.example.ui.theme.SnowBackground
import kotlin.math.roundToInt

private val quickEnvironments = listOf(
    "Crowded Metro / Bus",
    "Coffee Shop Table",
    "Middle Seat on Flight",
    "Banking PIN in Public",
    "Shared Office Desk"
)

private val quickCoachQuestions = listOf(
    "Best tilt angle for commuting?",
    "How do S26 micro-louvers block side views?",
    "Tips for typing passwords in public?"
)

@Composable
fun AthenaAiScreen(
    uiState: AthenaAiUiState,
    onEnvironmentQueryChange: (String) -> Unit,
    onRecommendPreset: (String) -> Unit,
    onApplyPreset: (AiRecommendedPreset) -> Unit,
    onCoachQueryChange: (String) -> Unit,
    onAskCoach: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = SnowBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PureWhite, SnowBackground, IceSurface.copy(alpha = 0.45f))
                    )
                )
                .padding(innerPadding)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = IceContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Athena Gemini AI",
                                tint = SkyPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Athena Gemini AI",
                            style = MaterialTheme.typography.headlineSmall,
                            color = DeepNavy
                        )
                        Text(
                            text = "Smart S26 Environment Optimizer",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateBlue
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = IceContainer
                ) {
                    Text(
                        text = "GEMINI 3.8",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SkyPrimary,
                        modifier = Modifier
                            .border(1.dp, LuminousCyan, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Smart Environment Preset Optimizer (Structured JSON)
                item {
                    EnvironmentOptimizerCard(
                        query = uiState.environmentQuery,
                        presetState = uiState.presetState,
                        onQueryChange = onEnvironmentQueryChange,
                        onRecommend = onRecommendPreset,
                        onApplyPreset = onApplyPreset,
                        modifier = Modifier.widthIn(max = 600.dp)
                    )
                }

                // 2. Streaming Privacy Coach Q&A
                item {
                    PrivacyCoachCard(
                        query = uiState.coachQuery,
                        coachState = uiState.coachState,
                        onQueryChange = onCoachQueryChange,
                        onAsk = onAskCoach,
                        modifier = Modifier.widthIn(max = 600.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EnvironmentOptimizerCard(
    query: String,
    presetState: PresetAdvisorState,
    onQueryChange: (String) -> Unit,
    onRecommend: (String) -> Unit,
    onApplyPreset: (AiRecommendedPreset) -> Unit,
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = IceContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = SkyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "AI Surroundings Auto-Tuner",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepNavy
                    )
                    Text(
                        text = "Describe where you are for tailored S26 tilt & opacity presets",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateBlue
                    )
                }
            }

            // Quick scenario chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickEnvironments.forEach { env ->
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onRecommend(env) }
                            .testTag("env_chip_${env.lowercase().replace(" ", "_")}"),
                        shape = CircleShape,
                        color = IceSurface
                    ) {
                        Text(
                            text = env,
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyPrimary,
                            modifier = Modifier
                                .border(1.dp, GlacierBorder, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("e.g., Standing on a busy train") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SkyPrimary,
                    unfocusedBorderColor = GlacierBorder,
                    focusedContainerColor = IceSurface.copy(alpha = 0.35f),
                    unfocusedContainerColor = IceSurface.copy(alpha = 0.35f)
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onRecommend(query) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("environment_input")
            )

            Button(
                onClick = { onRecommend(query) },
                enabled = query.isNotBlank() && presetState !is PresetAdvisorState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("optimize_with_gemini_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SkyPrimary,
                    contentColor = PureWhite
                )
            ) {
                if (presetState is PresetAdvisorState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = PureWhite,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analyzing Surroundings...")
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Optimize S26 Settings with Gemini")
                }
            }

            when (presetState) {
                is PresetAdvisorState.Error -> {
                    ErrorBanner(message = presetState.message)
                }
                is PresetAdvisorState.Success -> {
                    val p = presetState.preset
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = IceContainer.copy(alpha = 0.65f)
                    ) {
                        Column(
                            modifier = Modifier
                                .border(1.dp, LuminousCyan, RoundedCornerShape(20.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = p.environmentLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepNavy
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = if (p.riskLevel == "High") AmberBg else PureWhite
                                ) {
                                    Text(
                                        text = "${p.riskLevel} Risk",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (p.riskLevel == "High") AmberNotice else SkyPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = p.reasoning,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateBlue
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PresetStatPill("Mode", p.filterMode.title, Modifier.weight(1.3f))
                                PresetStatPill("Angle", "${p.thresholdDegrees.roundToInt()}°", Modifier.weight(0.75f))
                                PresetStatPill("Dim", "${(p.maxIntensity * 100).roundToInt()}%", Modifier.weight(0.75f))
                            }

                            Button(
                                onClick = { onApplyPreset(p) },
                                enabled = !presetState.applied,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("apply_ai_preset_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (presetState.applied) PureWhite else SkyPrimary,
                                    contentColor = if (presetState.applied) SkyPrimary else PureWhite
                                )
                            ) {
                                if (presetState.applied) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = SkyPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Applied to Privacy Display")
                                } else {
                                    Text("Apply Preset Now")
                                }
                            }
                        }
                    }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun PrivacyCoachCard(
    query: String,
    coachState: CoachChatState,
    onQueryChange: (String) -> Unit,
    onAsk: (String) -> Unit,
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = IceContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = SkyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Ask Athena Privacy Coach",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepNavy
                    )
                    Text(
                        text = "Real-time streaming advice on viewing angles & screen security",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateBlue
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickCoachQuestions.forEach { q ->
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onAsk(q) },
                        shape = CircleShape,
                        color = IceSurface
                    ) {
                        Text(
                            text = q,
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepNavy,
                            modifier = Modifier
                                .border(1.dp, GlacierBorder, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            when (coachState) {
                is CoachChatState.Loading -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = IceSurface
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = SkyPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Athena is thinking...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateBlue
                            )
                        }
                    }
                }
                is CoachChatState.Streaming -> {
                    CoachAnswerBubble(question = coachState.question, answer = coachState.answer)
                }
                is CoachChatState.Success -> {
                    CoachAnswerBubble(question = coachState.question, answer = coachState.answer)
                }
                is CoachChatState.Error -> {
                    ErrorBanner(message = coachState.message)
                }
                CoachChatState.Idle -> Unit
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Ask Athena about privacy...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyPrimary,
                        unfocusedBorderColor = GlacierBorder,
                        focusedContainerColor = IceSurface.copy(alpha = 0.35f),
                        unfocusedContainerColor = IceSurface.copy(alpha = 0.35f)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onAsk(query) }),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("coach_input")
                )

                Surface(
                    shape = CircleShape,
                    color = if (query.isNotBlank()) SkyPrimary else IceContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = { onAsk(query) },
                        enabled = query.isNotBlank() && coachState !is CoachChatState.Loading,
                        modifier = Modifier.testTag("ask_coach_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send question",
                            tint = if (query.isNotBlank()) PureWhite else SlateBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoachAnswerBubble(question: String, answer: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = IceSurface
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, GlacierBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = question,
                style = MaterialTheme.typography.labelLarge,
                color = SkyPrimary
            )
            Text(
                text = answer,
                style = MaterialTheme.typography.bodyMedium,
                color = DeepNavy
            )
        }
    }
}

@Composable
private fun PresetStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = PureWhite
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, GlacierBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = SlateBlue
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = DeepNavy,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = AlertRed.copy(alpha = 0.08f)
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, AlertRed.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = AlertRed,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = DeepNavy
            )
        }
    }
}
