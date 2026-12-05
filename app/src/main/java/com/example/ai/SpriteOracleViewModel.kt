package com.example.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.PetRecord
import com.example.data.model.SanctuaryLevel
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SpriteOracleVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class OracleProphecy(
    val title: String,
    val prophecy: String,
    val recommendedBiome: String,
    val recommendedPowerUp: String,
    val luckyComboHint: String
)

sealed interface OracleUiState {
    data object Idle : OracleUiState
    data object Loading : OracleUiState
    data class Streaming(val text: String) : OracleUiState
    data class Success(
        val text: String,
        val prophecy: OracleProphecy? = null
    ) : OracleUiState
    data class Error(val message: String) : OracleUiState
}

class SpriteOracleViewModel : ViewModel() {

    private val sharedSystemInstruction = content {
        text(
            "You are the Sprite Oracle of Sprite Hollow, a whimsical mystical guide for a fluffy " +
                "floating-island runner game called Puffle Rush. Give joyful, concise, game-accurate advice " +
                "tailored to the player's active Puffle, floating-island biome level (1-12), timed power-ups " +
                "(Speed Surge, Coin Magnet, Starlight Invincibility), Special Events (Coin Storm, Treasure Cave, " +
                "Sprite Portal, Rainbow Bridge, Mythic Egg Event, Crystal Rush, Boss Encounter, Golden Island, " +
                "Ancient Shrine), and rare breeding mutations. Keep answers upbeat and 3-5 sentences."
        )
    }

    private fun createStreamingModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = sharedSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val prophecySchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "A poetic 2-5 word title for today's island prophecy"),
            "prophecy" to Schema.string(description = "2-3 magical sentences about the player's active Puffle and adventure"),
            "recommendedBiome" to Schema.string(description = "Recommended Sprite Hollow biome or level name"),
            "recommendedPowerUp" to Schema.string(description = "Best timed power-up or Power Juice to focus on"),
            "luckyComboHint" to Schema.string(description = "Helpful breeding mutation or special event tip")
        )
    )

    private fun createProphecyModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = sharedSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = prophecySchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryStreamModel by lazy {
        createStreamingModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackStreamModel by lazy {
        createStreamingModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val primaryProphecyModel by lazy {
        createProphecyModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackProphecyModel by lazy {
        createProphecyModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<OracleUiState>(OracleUiState.Idle)
    val uiState: StateFlow<OracleUiState> = _uiState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun buildContextPrompt(
        userPrompt: String,
        activePet: PetRecord?,
        currentLevel: SanctuaryLevel
    ): String {
        val petContext = if (activePet != null) {
            "Active Puffle: ${activePet.name} (species=${activePet.speciesId}, level=${activePet.level}, " +
                "lineage=${activePet.lineageType}, finish=${activePet.finishStyle}, " +
                "abilities=${activePet.abilities.joinToString()}, mutations=${activePet.physicalMutations.joinToString()}). "
        } else {
            "Active Puffle: Blue Sprite Puffle starter. "
        }
        val worldContext = "Current Floating Island World: Level ${currentLevel.levelNumber} - ${currentLevel.title} " +
            "(${currentLevel.subtitle}, featured juice=${currentLevel.featuredJuice.label}). "
        return "$petContext$worldContext\nPlayer question: $userPrompt"
    }

    fun askOracleStream(
        question: String,
        activePet: PetRecord?,
        currentLevel: SanctuaryLevel
    ) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) {
            _uiState.value = OracleUiState.Error("Ask the Sprite Oracle a question first.")
            return
        }
        val prompt = buildContextPrompt(trimmed, activePet, currentLevel)
        viewModelScope.launch {
            try {
                val fullText = runWithFallback(
                    primary = primaryStreamModel,
                    fallback = fallbackStreamModel
                ) { model ->
                    _uiState.value = OracleUiState.Loading
                    val accumulated = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _uiState.value = OracleUiState.Streaming(accumulated.toString())
                        }
                    }
                    accumulated.toString()
                }
                if (fullText.isNotBlank()) {
                    _uiState.value = OracleUiState.Success(text = fullText.trim())
                } else {
                    _uiState.value = OracleUiState.Error("The Sprite Oracle returned an empty answer.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Oracle streaming timed out after fallback", e)
                _uiState.value = OracleUiState.Error("The Sprite Oracle timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Oracle streaming failed", e)
                _uiState.value = OracleUiState.Error(e.localizedMessage ?: "Failed to consult the Sprite Oracle.")
            }
        }
    }

    fun divineProphecy(
        activePet: PetRecord?,
        currentLevel: SanctuaryLevel
    ) {
        val prompt = buildContextPrompt(
            userPrompt = "Generate a personalized Sprite Hollow island prophecy card with recommended biome, timed power-up, and lucky breeding/event combo.",
            activePet = activePet,
            currentLevel = currentLevel
        )
        viewModelScope.launch {
            _uiState.value = OracleUiState.Loading
            try {
                val jsonString = runWithFallback(
                    primary = primaryProphecyModel,
                    fallback = fallbackProphecyModel
                ) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        buffer.append(chunk.text.orEmpty())
                    }
                    buffer.toString()
                }
                if (jsonString.isBlank()) {
                    _uiState.value = OracleUiState.Error("Sprite Oracle returned an empty prophecy.")
                    return@launch
                }
                val json = JSONObject(jsonString)
                val prophecy = OracleProphecy(
                    title = json.getString("title"),
                    prophecy = json.getString("prophecy"),
                    recommendedBiome = json.getString("recommendedBiome"),
                    recommendedPowerUp = json.getString("recommendedPowerUp"),
                    luckyComboHint = json.getString("luckyComboHint")
                )
                _uiState.value = OracleUiState.Success(
                    text = prophecy.prophecy,
                    prophecy = prophecy
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Prophecy generation timed out after fallback", e)
                _uiState.value = OracleUiState.Error("Prophecy generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Prophecy generation failed", e)
                _uiState.value = OracleUiState.Error(e.localizedMessage ?: "Failed to divine island prophecy.")
            }
        }
    }

    fun resetState() {
        _uiState.value = OracleUiState.Idle
    }
}
