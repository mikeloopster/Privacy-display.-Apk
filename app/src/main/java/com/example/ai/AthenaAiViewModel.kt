package com.example.ai

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PrivacyFilterMode
import com.example.data.PrivacySettingsRepository
import com.example.data.TiltTriggerAxis
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AthenaAiViewModel"

data class AiRecommendedPreset(
    val environmentLabel: String,
    val filterMode: PrivacyFilterMode,
    val thresholdDegrees: Float,
    val maxIntensity: Float,
    val triggerAxis: TiltTriggerAxis,
    val riskLevel: String,
    val reasoning: String
)

sealed interface PresetAdvisorState {
    data object Idle : PresetAdvisorState
    data object Loading : PresetAdvisorState
    data class Success(val preset: AiRecommendedPreset, val applied: Boolean = false) : PresetAdvisorState
    data class Error(val message: String) : PresetAdvisorState
}

sealed interface CoachChatState {
    data object Idle : CoachChatState
    data object Loading : CoachChatState
    data class Streaming(val question: String, val answer: String) : CoachChatState
    data class Success(val question: String, val answer: String) : CoachChatState
    data class Error(val message: String) : CoachChatState
}

data class AthenaAiUiState(
    val environmentQuery: String = "",
    val presetState: PresetAdvisorState = PresetAdvisorState.Idle,
    val coachQuery: String = "",
    val coachState: CoachChatState = CoachChatState.Idle
)

class AthenaAiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PrivacySettingsRepository(application.applicationContext)

    private val presetSchema = Schema.obj(
        properties = mapOf(
            "environmentLabel" to Schema.string(description = "Short 2-4 word label of the user's setting"),
            "filterMode" to Schema.enumeration(
                values = listOf("S26_FLEX_LOUVER", "FROSTED_POLARIZER", "DEEP_STEALTH"),
                description = "Recommended S26 privacy display filter mode"
            ),
            "thresholdDegrees" to Schema.integer(
                description = "Tilt trigger angle in degrees between 8 and 45"
            ),
            "maxIntensityPercent" to Schema.integer(
                description = "Privacy shield opacity percentage between 40 and 92"
            ),
            "triggerAxis" to Schema.enumeration(
                values = listOf("SIDE_ROLL_ONLY", "BOTH_AXES", "PITCH_ONLY"),
                description = "Best tilt detection axis for this environment"
            ),
            "riskLevel" to Schema.enumeration(
                values = listOf("Low", "Moderate", "High"),
                description = "Shoulder-surfing risk level"
            ),
            "reasoning" to Schema.string(
                description = "Concise 1-2 sentence explanation for these S26 privacy display settings"
            )
        )
    )

    private val presetModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = presetSchema
            },
            systemInstruction = content {
                text(
                    "You are Athena, the built-in optical privacy advisor for the Privacy Display Android app. " +
                        "Recommend optimal Galaxy S26-style tilt threshold (8-45 deg), shield opacity (40-92%), " +
                        "filter mode, and detection axis based on the user's physical surroundings. Keep reasoning crisp and practical."
                )
            }
        )
    }

    private val coachModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    "You are Athena, a concise and helpful mobile screen-privacy specialist built into Privacy Display. " +
                        "Give practical, accurate advice on shoulder-surfing prevention, viewing angles, calibration, " +
                        "and mobile privacy hygiene in 2-4 short sentences or clear bullet points."
                )
            }
        )
    }

    private val _uiState = MutableStateFlow(AthenaAiUiState())
    val uiState: StateFlow<AthenaAiUiState> = _uiState.asStateFlow()

    fun updateEnvironmentQuery(query: String) {
        _uiState.update { it.copy(environmentQuery = query) }
    }

    fun updateCoachQuery(query: String) {
        _uiState.update { it.copy(coachQuery = query) }
    }

    fun recommendPresetForEnvironment(scenario: String = _uiState.value.environmentQuery) {
        val trimmed = scenario.trim()
        if (trimmed.isEmpty()) return

        _uiState.update {
            it.copy(
                environmentQuery = trimmed,
                presetState = PresetAdvisorState.Loading
            )
        }

        viewModelScope.launch {
            try {
                val prompt = "Recommend Privacy Display settings for this environment: $trimmed"
                val response = withTimeout(60_000L) {
                    presetModel.generateContent(prompt)
                }
                val jsonText = response.text
                    ?: throw IllegalStateException("Gemini returned an empty preset response.")

                val json = JSONObject(jsonText)
                val modeName = json.optString("filterMode", "S26_FLEX_LOUVER")
                val axisName = json.optString("triggerAxis", "BOTH_AXES")
                val threshold = json.optInt("thresholdDegrees", 18).coerceIn(8, 45).toFloat()
                val intensityPct = json.optInt("maxIntensityPercent", 78).coerceIn(40, 92)

                val preset = AiRecommendedPreset(
                    environmentLabel = json.optString("environmentLabel", trimmed),
                    filterMode = PrivacyFilterMode.entries.firstOrNull { it.name == modeName }
                        ?: PrivacyFilterMode.S26_FLEX_LOUVER,
                    thresholdDegrees = threshold,
                    maxIntensity = (intensityPct / 100f).coerceIn(0.35f, 0.92f),
                    triggerAxis = TiltTriggerAxis.entries.firstOrNull { it.name == axisName }
                        ?: TiltTriggerAxis.BOTH_AXES,
                    riskLevel = json.optString("riskLevel", "Moderate"),
                    reasoning = json.optString(
                        "reasoning",
                        "Balanced optical shielding for your current surroundings."
                    )
                )

                _uiState.update {
                    it.copy(presetState = PresetAdvisorState.Success(preset = preset, applied = false))
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Preset generation timed out", e)
                _uiState.update {
                    it.copy(
                        presetState = PresetAdvisorState.Error(
                            "Gemini request timed out after 60 seconds. Please try again."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate environment preset", e)
                _uiState.update {
                    it.copy(
                        presetState = PresetAdvisorState.Error(
                            e.localizedMessage ?: "Unable to reach Gemini AI right now."
                        )
                    )
                }
            }
        }
    }

    fun applyRecommendedPreset(preset: AiRecommendedPreset) {
        viewModelScope.launch {
            repository.setFilterMode(preset.filterMode)
            repository.setTiltThresholdDegrees(preset.thresholdDegrees)
            repository.setMaxDimIntensity(preset.maxIntensity)
            repository.setTriggerAxis(preset.triggerAxis)
            _uiState.update { state ->
                val current = state.presetState
                if (current is PresetAdvisorState.Success) {
                    state.copy(presetState = current.copy(applied = true))
                } else {
                    state
                }
            }
        }
    }

    fun askPrivacyCoach(question: String = _uiState.value.coachQuery) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return

        _uiState.update {
            it.copy(
                coachQuery = "",
                coachState = CoachChatState.Loading
            )
        }

        viewModelScope.launch {
            val buffer = StringBuilder()
            try {
                withTimeout(60_000L) {
                    coachModel.generateContentStream(trimmed).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            buffer.append(chunkText)
                            _uiState.update {
                                it.copy(
                                    coachState = CoachChatState.Streaming(
                                        question = trimmed,
                                        answer = buffer.toString()
                                    )
                                )
                            }
                        }
                    }
                }
                val finalAnswer = buffer.toString().trim()
                if (finalAnswer.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            coachState = CoachChatState.Success(
                                question = trimmed,
                                answer = finalAnswer
                            )
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(coachState = CoachChatState.Error("Gemini returned an empty response."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Coach streaming timed out", e)
                _uiState.update {
                    it.copy(
                        coachState = CoachChatState.Error(
                            "Response timed out after 60 seconds. Please try again."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Coach streaming failed", e)
                _uiState.update {
                    it.copy(
                        coachState = CoachChatState.Error(
                            e.localizedMessage ?: "Failed to get response from Gemini."
                        )
                    )
                }
            }
        }
    }
}
