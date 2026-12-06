package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utils.DocumentAnalysisHelper
import com.example.utils.PreparedDocumentPayload
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "DocAnalysisVM"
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

data class ExtractedStructuredField(
    val label: String,
    val value: String
)

data class DocumentAnalysisResult(
    val documentType: String,
    val summary: String,
    val keyPoints: List<String>,
    val structuredData: List<ExtractedStructuredField>,
    val suggestedQuestions: List<String>
)

data class DocumentQaMessage(
    val isUser: Boolean,
    val text: String
)

sealed interface DocumentAnalysisUiState {
    data object Idle : DocumentAnalysisUiState
    data object Loading : DocumentAnalysisUiState
    data class Success(val result: DocumentAnalysisResult) : DocumentAnalysisUiState
    data class Error(val message: String) : DocumentAnalysisUiState
}

sealed interface DocumentQaUiState {
    data object Idle : DocumentQaUiState
    data object Loading : DocumentQaUiState
    data class Streaming(val partialText: String) : DocumentQaUiState
    data class Error(val message: String) : DocumentQaUiState
}

class DocumentAnalysisViewModel : ViewModel() {

    private val analysisSchema = Schema.obj(
        properties = mapOf(
            "documentType" to Schema.string(description = "Type ou catégorie du document analysé (ex: Rapport, Contrat, CV, Tableau financier, Présentation)"),
            "summary" to Schema.string(description = "Résumé clair et synthétique des points principaux en français"),
            "keyPoints" to Schema.array(
                items = Schema.string(),
                description = "Liste des 3 à 7 points clés et faits importants extraits du document"
            ),
            "structuredData" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(description = "Nom de la donnée ou rubrique"),
                        "value" to Schema.string(description = "Valeur extraite du document")
                    )
                ),
                description = "Données structurées clés (montants, dates, personnes, organisations, indicateurs, délais)"
            ),
            "suggestedQuestions" to Schema.array(
                items = Schema.string(),
                description = "3 questions pertinentes que l'utilisateur peut poser sur ce document"
            )
        ),
        optionalProperties = listOf("suggestedQuestions")
    )

    private fun structuredConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = analysisSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun chatConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryStructuredModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = structuredConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackStructuredModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = structuredConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryChatModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = chatConfig(ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "Tu es un assistant d'analyse documentaire précis. Réponds en français uniquement à partir des informations contenues dans le document fourni. " +
                        "Si une information n'est pas présente dans le document, dis-le clairement sans inventer."
                )
            }
        )
    }

    private val fallbackChatModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = chatConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "Tu es un assistant d'analyse documentaire précis. Réponds en français uniquement à partir des informations contenues dans le document fourni. " +
                        "Si une information n'est pas présente dans le document, dis-le clairement sans inventer."
                )
            }
        )
    }

    private val _selectedDocument = MutableStateFlow<PreparedDocumentPayload?>(null)
    val selectedDocument: StateFlow<PreparedDocumentPayload?> = _selectedDocument.asStateFlow()

    private val _analysisState = MutableStateFlow<DocumentAnalysisUiState>(DocumentAnalysisUiState.Idle)
    val analysisState: StateFlow<DocumentAnalysisUiState> = _analysisState.asStateFlow()

    private val _qaMessages = MutableStateFlow<List<DocumentQaMessage>>(emptyList())
    val qaMessages: StateFlow<List<DocumentQaMessage>> = _qaMessages.asStateFlow()

    private val _qaState = MutableStateFlow<DocumentQaUiState>(DocumentQaUiState.Idle)
    val qaState: StateFlow<DocumentQaUiState> = _qaState.asStateFlow()

    fun selectAndAnalyzeDocument(context: Context, uri: Uri) {
        viewModelScope.launch {
            _analysisState.value = DocumentAnalysisUiState.Loading
            _qaMessages.value = emptyList()
            _qaState.value = DocumentQaUiState.Idle
            try {
                val payload = withContext(Dispatchers.IO) {
                    DocumentAnalysisHelper.prepareDocument(context, uri)
                }
                _selectedDocument.value = payload
                analyzeSelectedDocumentInternal(payload)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to read selected document", e)
                _selectedDocument.value = null
                _analysisState.value = DocumentAnalysisUiState.Error(
                    e.localizedMessage ?: "Impossible de lire ce fichier."
                )
            }
        }
    }

    fun retryAnalysis() {
        val payload = _selectedDocument.value ?: return
        viewModelScope.launch {
            _analysisState.value = DocumentAnalysisUiState.Loading
            analyzeSelectedDocumentInternal(payload)
        }
    }

    private suspend fun analyzeSelectedDocumentInternal(payload: PreparedDocumentPayload) {
        try {
            val prompt: Content = content {
                inlineData(payload.geminiBytes, payload.geminiMimeType)
                text(
                    "Analyse attentivement ce document (${payload.fileName}, format ${payload.format.label}) " +
                        "et fournis en français : le type du document, un résumé clair, les points essentiels, " +
                        "les données structurées clés (dates, montants, acteurs, objectifs, chiffres ou rubriques principales) " +
                        "et 3 questions suggérées pertinentes pour l'utilisateur."
                )
            }

            val jsonString = runWithFallback(
                primary = primaryStructuredModel,
                fallback = fallbackStructuredModel
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                _analysisState.value = DocumentAnalysisUiState.Error("Le modèle IA a renvoyé une réponse vide.")
                return
            }

            val parsed = parseStructuredAnalysis(jsonString)
            _analysisState.value = DocumentAnalysisUiState.Success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Document analysis timed out after fallback attempt", e)
            _analysisState.value = DocumentAnalysisUiState.Error(
                "Délai d'analyse dépassé. Vérifiez votre connexion internet et réessayez."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI document analysis failed", e)
            _analysisState.value = DocumentAnalysisUiState.Error(
                e.localizedMessage ?: "Erreur lors de l'analyse du document avec Gemini."
            )
        }
    }

    fun askQuestion(rawQuestion: String) {
        val question = rawQuestion.trim()
        val payload = _selectedDocument.value
        if (question.isBlank() || payload == null) return
        if (_qaState.value is DocumentQaUiState.Loading || _qaState.value is DocumentQaUiState.Streaming) return

        val priorHistory = _qaMessages.value
        _qaMessages.value = priorHistory + DocumentQaMessage(isUser = true, text = question)
        _qaState.value = DocumentQaUiState.Loading

        viewModelScope.launch {
            try {
                val historyContext = if (priorHistory.isNotEmpty()) {
                    priorHistory.takeLast(6).joinToString("\n") { msg ->
                        val role = if (msg.isUser) "Utilisateur" else "Assistant"
                        "$role : ${msg.text}"
                    } + "\n"
                } else {
                    ""
                }

                val prompt = content {
                    inlineData(payload.geminiBytes, payload.geminiMimeType)
                    text(
                        "${historyContext}Question de l'utilisateur à propos du document « ${payload.fileName} » :\n$question\n\n" +
                            "Réponds de façon claire, structurée et strictement basée sur le document fourni."
                    )
                }

                val answerText = runWithFallback(
                    primary = primaryChatModel,
                    fallback = fallbackChatModel
                ) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _qaState.value = DocumentQaUiState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString()
                }

                if (answerText.isNotBlank()) {
                    _qaMessages.value = _qaMessages.value + DocumentQaMessage(isUser = false, text = answerText.trim())
                    _qaState.value = DocumentQaUiState.Idle
                } else {
                    _qaState.value = DocumentQaUiState.Error("Le modèle n'a renvoyé aucune réponse.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Document Q&A timed out", e)
                _qaState.value = DocumentQaUiState.Error("Temps d'attente dépassé. Réessayez.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Document Q&A failed", e)
                _qaState.value = DocumentQaUiState.Error(
                    e.localizedMessage ?: "Impossible d'obtenir une réponse."
                )
            }
        }
    }

    private fun parseStructuredAnalysis(jsonString: String): DocumentAnalysisResult {
        val obj = JSONObject(jsonString)
        val docType = obj.optString("documentType", "Document").trim()
        val summary = obj.optString("summary", "").trim()

        val keyPointsArr = obj.optJSONArray("keyPoints")
        val keyPoints = mutableListOf<String>()
        if (keyPointsArr != null) {
            for (i in 0 until keyPointsArr.length()) {
                val p = keyPointsArr.optString(i).trim()
                if (p.isNotBlank()) keyPoints.add(p)
            }
        }

        val structuredArr = obj.optJSONArray("structuredData")
        val structuredData = mutableListOf<ExtractedStructuredField>()
        if (structuredArr != null) {
            for (i in 0 until structuredArr.length()) {
                val item = structuredArr.optJSONObject(i) ?: continue
                val label = item.optString("label").trim()
                val value = item.optString("value").trim()
                if (label.isNotBlank() && value.isNotBlank()) {
                    structuredData.add(ExtractedStructuredField(label = label, value = value))
                }
            }
        }

        val questionsArr = obj.optJSONArray("suggestedQuestions")
        val suggestedQuestions = mutableListOf<String>()
        if (questionsArr != null) {
            for (i in 0 until questionsArr.length()) {
                val q = questionsArr.optString(i).trim()
                if (q.isNotBlank()) suggestedQuestions.add(q)
            }
        }

        return DocumentAnalysisResult(
            documentType = docType,
            summary = summary,
            keyPoints = keyPoints,
            structuredData = structuredData,
            suggestedQuestions = suggestedQuestions
        )
    }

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
}
