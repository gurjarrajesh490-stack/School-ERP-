package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "EduSphereAi"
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
    "deadline exceeded",
)

data class AiChatMessage(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val timestamp: String = "",
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val partialText: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

/**
 * Live Gemini AI integration via Firebase AI Logic with explicit thinking config,
 * split-timeout failover (gemini-4-hydrogen -> gemini-3.5-flash-lite), and ERP context grounding.
 */
class AiAssistantManager {

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content {
            text(systemPrompt)
        }
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    suspend fun streamReply(
        userMessage: String,
        erpContextSummary: String,
        priorHistory: List<AiChatMessage>,
        onDelta: (String) -> Unit,
    ): String {
        val systemPrompt = """
            You are EduSphere AI, the embedded intelligent assistant inside the EduSphere Multi-School ERP platform (Indian school localization, INR ₹ with Indian numbering like ₹55,34,760, CBSE grading, UPI/Card/Wallet fee collection, biometric X-Face/AIMS sync, live GPS transport).
            Be concise, executive-friendly, accurate, and actionable. Answer using the LIVE ERP SNAPSHOT below. Never fabricate figures that contradict the snapshot. Format bullet lists cleanly with Indian Rupee symbol (₹).

            LIVE ERP SNAPSHOT:
            $erpContextSummary
        """.trimIndent()

        val historyContents: List<Content> = priorHistory.takeLast(8).map { msg ->
            content(role = if (msg.isUser) "user" else "model") {
                text(msg.text)
            }
        }

        val primary by lazy {
            createModel("gemini-4-hydrogen", ThinkingLevel.LOW, systemPrompt)
        }
        val fallback by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, systemPrompt)
        }

        return try {
            runStreamAttempt(primary, PRIMARY_TIMEOUT_MS, historyContents, userMessage, onDelta)
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
            runStreamAttempt(fallback, FALLBACK_TIMEOUT_MS, historyContents, userMessage, onDelta)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(TAG, "Non-transient AI error", e)
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; failing over to gemini-3.5-flash-lite", e)
            runStreamAttempt(fallback, FALLBACK_TIMEOUT_MS, historyContents, userMessage, onDelta)
        }
    }

    private suspend fun runStreamAttempt(
        model: GenerativeModel,
        timeoutMs: Long,
        history: List<Content>,
        userMessage: String,
        onDelta: (String) -> Unit
    ): String = withTimeout(timeoutMs) {
        val chat = model.startChat(history = history)
        val buffer = StringBuilder()
        chat.sendMessageStream(userMessage).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onDelta(buffer.toString())
            }
        }
        buffer.toString()
    }
}
