package com.example.data.ai

import android.util.Log
import com.example.data.model.GeneratedSensitivity
import com.example.data.model.PlatformType
import com.example.data.model.SensitivityRequest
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
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.net.ConnectException
import java.net.UnknownHostException

private const val TAG = "AiSensitivityService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"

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

class AiSensitivityService {

    private val sensitivitySchema = Schema.obj(
        properties = mapOf(
            "general" to Schema.integer(description = "Sensibilidade Geral do Free Fire na nova escala de 0 a 200"),
            "redDot" to Schema.integer(description = "Sensibilidade Ponto Vermelho (Red Dot) de 0 a 200"),
            "scope2x" to Schema.integer(description = "Sensibilidade Mira 2x de 0 a 200"),
            "scope4x" to Schema.integer(description = "Sensibilidade Mira 4x de 0 a 200"),
            "awmScope" to Schema.integer(description = "Sensibilidade Mira AWM de 0 a 200"),
            "freeLook" to Schema.integer(description = "Sensibilidade Olhadinha de 0 a 200"),
            "dpiValue" to Schema.integer(description = "Valor exato de DPI recomendado para Android (ex: 580 a 960). Para iPhone ou quando sem DPI, use 0."),
            "dpiNote" to Schema.string(description = "Explicação curta sobre a DPI segura do aparelho ou ajuste equivalente no iPhone (Cursor de Rastreamento / Refinado)."),
            "fireButtonSize" to Schema.integer(description = "Tamanho recomendado do botão de atirar em porcentagem (38 a 72). Se não solicitado, use 0."),
            "fireButtonTip" to Schema.string(description = "Dica curta de posicionamento e puxada do botão de atirar para esse celular."),
            "deviceSummary" to Schema.string(description = "Análise resumida real do celular informado em português (máximo 2 frases)."),
            "displaySpecs" to Schema.string(description = "Especificação curta da tela e taxa de atualização (ex: AMOLED 6.4\" • 120Hz)."),
            "touchSpecs" to Schema.string(description = "Sensibilidade/resposta de toque estimada (ex: Touch 240Hz • Alta resposta)."),
            "performanceTier" to Schema.string(description = "Categoria do aparelho no Free Fire (ex: Intermediário Gamer / Top de Linha / Entrada Otimizado)."),
            "dragTechnique" to Schema.string(description = "Dica prática de puxada de capa calibrada para o estilo do jogador escolhido."),
            "extraSystemTip" to Schema.string(description = "Dica extra de calibração do sistema (ex: Velocidade do Ponteiro, Escala de Animação, Game Booster ou Controle Assistivo no iOS).")
        )
    )

    private val systemPrompt = content {
        text(
            "Você é o BOT DE IA OFICIAL do Gerador JJ, especialista técnico em calibração de Free Fire " +
                "para a nova atualização (escala de sensibilidade de 0 a 200). " +
                "Responda sempre em Português do Brasil com tom gamer profissional, objetivo e confiável. " +
                "Você conhece especificações reais de smartphones Android e iPhone (tamanho de tela, taxa de atualização Hz, " +
                "densidade PPI, resposta de toque, GPU/processador e limites seguros de DPI de cada fabricante: " +
                "Samsung, Xiaomi/POCO/Redmi, Motorola, Realme, Asus, Infinix, Apple iPhone). " +
                "NUNCA gere números aleatórios ou todos iguais a 200: calibre matematicamente cada mira (Geral, Red Dot, 2x, 4x, AWM, Olhadinha) " +
                "de forma realista para o aparelho, o estilo de pro player/criador e o nível (Baixo/Médio/Alto). " +
                "Quando for iPhone (iOS), explique honestamente que iOS não usa DPI de desenvolvedor e recomende o ajuste de " +
                "Cursor de Rastreamento (Refinado/Individual + valor). " +
                "Quando o usuário pedir DPI no Android, nunca ultrapasse um valor perigoso que quebre a interface da marca. " +
                "Todos os valores das miras devem estar estritamente entre 0 e 200."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = sensitivitySchema
        maxOutputTokens = 4096
        temperature = 0.7f
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException || e is org.json.JSONException) {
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
        block: suspend (GenerativeModel, String) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel, PRIMARY_MODEL_NAME) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel, FALLBACK_MODEL_NAME) }
    }

    private fun JSONObject.safeInt(key: String, defaultValue: Int): Int {
        if (!has(key) || isNull(key)) return defaultValue
        return when (val raw = opt(key)) {
            is Number -> raw.toInt()
            is String -> raw.trim().toDoubleOrNull()?.toInt() ?: defaultValue
            else -> defaultValue
        }
    }

    suspend fun generateSensitivity(request: SensitivityRequest): GeneratedSensitivity {
        val dpiInstruction = when {
            request.includeDpi && request.platform == PlatformType.ANDROID ->
                "COM DPI: calcule uma DPI otimizada e segura para este modelo Android (ex: 480 a 960, respeitando limites reais da marca)."
            request.includeDpi && request.platform == PlatformType.IOS ->
                "COM AJUSTE EQUIVALENTE iOS: o usuário pediu DPI no iPhone. Coloque dpiValue = 0 e explique em dpiNote o ajuste de Cursor de Rastreamento / Modo Refinado + número ideal no iOS."
            else ->
                "SEM DPI: coloque dpiValue = 0 e calibre as miras de 0 a 200 compensando a ausência de DPI para subir capa fácil."
        }

        val fireButtonInstruction = if (request.includeFireButton) {
            "COM TAMANHO DO BOTÃO DE ATIRAR: recomende um percentual exato entre 40 e 68 em fireButtonSize e uma dica curta de posicionamento em fireButtonTip."
        } else {
            "SEM TAMANHO DO BOTÃO DE ATIRAR: coloque fireButtonSize = 0 e escreva em fireButtonTip apenas que o tamanho não foi solicitado."
        }

        val userPrompt = buildString {
            appendLine("Gere uma configuração completa e calibrada de sensibilidade para a nova atualização do Free Fire (escala 0–200).")
            appendLine("Sistema: ${request.platform.apiName}")
            appendLine("Celular (Marca e Modelo): ${request.deviceName.trim()}")
            appendLine("Estilo do Jogador / Pro Player: ${request.style.name} (${request.style.tag} — ${request.style.profileNote})")
            appendLine("Nível de Sensibilidade desejado: ${request.level.label} (${request.level.description})")
            appendLine(dpiInstruction)
            appendLine(fireButtonInstruction)
            appendLine("Considere as especificações reais deste modelo (tela, Hz, toque, DPI nativa, desempenho) e justifique brevemente.")
        }

        val (jsonString, usedModel) = runWithFallback { model, modelName ->
            val buffer = StringBuilder()
            model.generateContentStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            val cleaned = buffer.toString().trimStart('\uFEFF').trim()
            if (cleaned.isBlank()) {
                throw IllegalStateException("O Bot de IA retornou uma resposta vazia. Tente novamente.")
            }
            // Validate JSON inside runWithFallback so transient stream truncation falls back cleanly.
            JSONObject(cleaned)
            cleaned to modelName
        }

        val json = JSONObject(jsonString)

        val general = json.safeInt("general", 172).coerceIn(0, 200)
        val redDot = json.safeInt("redDot", 160).coerceIn(0, 200)
        val scope2x = json.safeInt("scope2x", 150).coerceIn(0, 200)
        val scope4x = json.safeInt("scope4x", 142).coerceIn(0, 200)
        val awmScope = json.safeInt("awmScope", 98).coerceIn(0, 200)
        val freeLook = json.safeInt("freeLook", 155).coerceIn(0, 200)

        val rawDpi = json.safeInt("dpiValue", 0)
        val dpiValue = if (request.includeDpi && request.platform == PlatformType.ANDROID && rawDpi > 0) {
            rawDpi.coerceIn(320, 1440)
        } else {
            null
        }

        val rawButton = json.safeInt("fireButtonSize", 0)
        val fireButtonSize = if (request.includeFireButton && rawButton > 0) {
            rawButton.coerceIn(35, 80)
        } else {
            null
        }

        return GeneratedSensitivity(
            platform = request.platform.apiName,
            deviceName = request.deviceName.trim(),
            styleName = request.style.name,
            styleTag = request.style.tag,
            levelLabel = request.level.label,
            includeDpi = request.includeDpi,
            includeFireButton = request.includeFireButton,
            general = general,
            redDot = redDot,
            scope2x = scope2x,
            scope4x = scope4x,
            awmScope = awmScope,
            freeLook = freeLook,
            dpiValue = dpiValue,
            dpiNote = json.optString("dpiNote").trim(),
            fireButtonSize = fireButtonSize,
            fireButtonTip = json.optString("fireButtonTip").trim(),
            deviceSummary = json.optString("deviceSummary").trim(),
            displaySpecs = json.optString("displaySpecs").trim(),
            touchSpecs = json.optString("touchSpecs").trim(),
            performanceTier = json.optString("performanceTier").trim(),
            dragTechnique = json.optString("dragTechnique").trim(),
            extraSystemTip = json.optString("extraSystemTip").trim(),
            modelUsed = usedModel
        )
    }

    companion object {
        fun friendlyErrorMessage(e: Exception): String {
            val raw = e.message.orEmpty().lowercase()
            return when {
                "app check" in raw || "403" in raw || "permission_denied" in raw || "attestation" in raw ->
                    "O Firebase App Check recusou a validação neste celular (erro 403). Use o botão \"Calcular Offline\" ou rode a versão assinada pelo AI Studio."
                e is UnknownHostException || e is ConnectException || "unable to resolve host" in raw || "network" in raw ->
                    "Sem conexão com a internet no momento. Verifique o Wi-Fi/dados móveis ou toque em \"Calcular Offline\"."
                e is TimeoutCancellationException || e is RequestTimeoutException || "deadline" in raw ->
                    "A resposta do Bot de IA demorou demais. Tente novamente ou use \"Calcular Offline\"."
                e is QuotaExceededException || "429" in raw || "quota" in raw || "resource_exhausted" in raw ->
                    "Muitas tentativas no Bot de IA ao mesmo tempo. Aguarde alguns segundos e tente de novo."
                e is org.json.JSONException ->
                    "O Bot de IA enviou uma resposta incompleta. Toque em \"Tentar Novamente\"."
                "400" in raw ->
                    "O servidor de IA recusou o formato do pedido (erro 400). Tente novamente ou use \"Calcular Offline\"."
                else -> {
                    val clean = e.localizedMessage?.trim().orEmpty()
                    if (clean.isNotBlank()) "Erro ao conectar com o Bot de IA: $clean"
                    else "Não foi possível conectar ao Bot de IA agora. Verifique a internet ou use \"Calcular Offline\"."
                }
            }
        }
    }
}
