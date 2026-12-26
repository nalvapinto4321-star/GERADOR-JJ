package com.example.data.local

import com.example.data.model.GeneratedSensitivity
import com.example.data.model.PlatformType
import com.example.data.model.SensitivityLevel
import com.example.data.model.SensitivityRequest
import com.example.data.model.StyleCategory
import kotlin.math.abs

const val OFFLINE_ENGINE_TAG = "OFFLINE_ENGINE"

object OfflineSensitivityCalculator {

    private data class DeviceProfile(
        val generalBase: Int,
        val redDotBase: Int,
        val scope2xBase: Int,
        val scope4xBase: Int,
        val awmBase: Int,
        val freeLookBase: Int,
        val maxSafeDpi: Int,
        val recommendedDpi: Int,
        val displaySpecs: String,
        val touchSpecs: String,
        val tier: String,
        val summary: String,
        val systemTip: String
    )

    fun calculate(request: SensitivityRequest): GeneratedSensitivity {
        val normalized = request.deviceName.trim().lowercase()
        val profile = resolveDeviceProfile(normalized, request.platform)
        val styleHash = abs(request.style.id.hashCode())

        val levelDelta = when (request.level) {
            SensitivityLevel.LOW -> -18
            SensitivityLevel.MEDIUM -> 0
            SensitivityLevel.HIGH -> 16
        }

        val categoryDelta = when (request.style.category) {
            StyleCategory.CAPA -> Triple(8, 10, 4)
            StyleCategory.RUSH -> Triple(12, 6, 2)
            StyleCategory.COMPETITIVE -> Triple(-4, 2, 6)
            StyleCategory.CREATORS -> Triple(2, 4, 2)
            StyleCategory.ALL -> Triple(0, 0, 0)
        }

        val fineOffsetG = (styleHash % 9) - 4
        val fineOffsetR = ((styleHash / 3) % 9) - 4
        val fineOffset2 = ((styleHash / 7) % 11) - 5
        val fineOffset4 = ((styleHash / 11) % 11) - 5

        val dpiCompensation = if (request.includeDpi) -6 else 10

        val general = (profile.generalBase + levelDelta + categoryDelta.first + dpiCompensation + fineOffsetG)
            .coerceIn(115, 198)
        val redDot = (profile.redDotBase + levelDelta + categoryDelta.second + dpiCompensation + fineOffsetR)
            .coerceIn(108, 196)
        val scope2x = (profile.scope2xBase + (levelDelta * 0.8f).toInt() + categoryDelta.third + fineOffset2)
            .coerceIn(95, 192)
        val scope4x = (profile.scope4xBase + (levelDelta * 0.7f).toInt() + categoryDelta.third + fineOffset4)
            .coerceIn(88, 188)
        val awm = (profile.awmBase + (levelDelta * 0.5f).toInt() + (styleHash % 15) - 7)
            .coerceIn(48, 145)
        val freeLook = (profile.freeLookBase + levelDelta + (styleHash % 13) - 6)
            .coerceIn(100, 198)

        val dpiValue: Int? = if (request.includeDpi && request.platform == PlatformType.ANDROID) {
            val dpiOffset = when (request.level) {
                SensitivityLevel.LOW -> -60
                SensitivityLevel.MEDIUM -> 0
                SensitivityLevel.HIGH -> 55
            }
            (profile.recommendedDpi + dpiOffset + ((styleHash % 5) - 2) * 10)
                .coerceIn(440, profile.maxSafeDpi)
        } else {
            null
        }

        val dpiNote = when {
            !request.includeDpi -> "Sem DPI ativado: miras compensadas para usar com a DPI padrão do aparelho."
            request.platform == PlatformType.IOS ->
                "O iPhone não possui DPI tradicional. Use Ajustes > Acessibilidade > Controle Assistivo > Cursor de Rastreamento em Refinado com velocidade ${
                    when (request.level) {
                        SensitivityLevel.LOW -> "88"
                        SensitivityLevel.MEDIUM -> "104"
                        SensitivityLevel.HIGH -> "118"
                    }
                }."
            else -> "DPI segura estimada para evitar erro na tela do ${request.deviceName.trim()}. Máximo recomendado: ${profile.maxSafeDpi}."
        }

        val fireButtonSize: Int? = if (request.includeFireButton) {
            val baseBtn = when (request.style.category) {
                StyleCategory.CAPA -> 48
                StyleCategory.RUSH -> 51
                StyleCategory.COMPETITIVE -> 55
                StyleCategory.CREATORS -> 58
                StyleCategory.ALL -> 54
            }
            val levelBtn = when (request.level) {
                SensitivityLevel.LOW -> 4
                SensitivityLevel.MEDIUM -> 0
                SensitivityLevel.HIGH -> -3
            }
            (baseBtn + levelBtn + (styleHash % 7) - 3).coerceIn(42, 66)
        } else {
            null
        }

        val fireButtonTip = if (request.includeFireButton && fireButtonSize != null) {
            "Posicione o botão um pouco abaixo do meio no lado direito e suba em movimento reto/J suave."
        } else {
            "Tamanho do botão mantido conforme seu HUD atual."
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
            awmScope = awm,
            freeLook = freeLook,
            dpiValue = dpiValue,
            dpiNote = dpiNote,
            fireButtonSize = fireButtonSize,
            fireButtonTip = fireButtonTip,
            deviceSummary = profile.summary,
            displaySpecs = profile.displaySpecs,
            touchSpecs = profile.touchSpecs,
            performanceTier = profile.tier,
            dragTechnique = "Inspirado em ${request.style.name} (${request.style.tag}): ${request.style.profileNote}. Treine 5 min na ilha ajustando ±5 na Geral.",
            extraSystemTip = profile.systemTip,
            modelUsed = OFFLINE_ENGINE_TAG
        )
    }

    private fun resolveDeviceProfile(name: String, platform: PlatformType): DeviceProfile {
        if (platform == PlatformType.IOS) {
            val isPro = "pro" in name || "15" in name || "16" in name || "14" in name || "13" in name
            return DeviceProfile(
                generalBase = if (isPro) 168 else 178,
                redDotBase = if (isPro) 156 else 166,
                scope2xBase = if (isPro) 148 else 156,
                scope4xBase = if (isPro) 140 else 148,
                awmBase = 92,
                freeLookBase = 158,
                maxSafeDpi = 0,
                recommendedDpi = 0,
                displaySpecs = if ("pro" in name) "OLED • até 120Hz (ProMotion)" else "Retina/OLED • 60Hz",
                touchSpecs = "Resposta instantânea iOS",
                tier = if (isPro) "Top de Linha iOS" else "iOS Otimizado",
                summary = "Calibração calculada localmente para iPhone com foco em puxada precisa sem precisar de DPI Android.",
                systemTip = "Ative 'Reduzir Movimento' ou ajuste o Cursor de Rastreamento em Acessibilidade > Controle Assistivo."
            )
        }

        val isGamingOrFlagship = listOf("rog", "s21", "s22", "s23", "s24", "s25", "poco x", "poco f", "gt", "edge", "ultra", "pro+", "12t", "13t", "black shark")
            .any { it in name }
        val isEntry = listOf("a01", "a02", "a03", "a04", "a05", "a10", "a11", "a12", "a13", "a14", "j2", "j4", "j5", "j7", "moto e", "redmi a", "redmi 9a", "9c", "go", "c11", "c21", "y11", "spark")
            .any { it in name }
        val isSamsung = "samsung" in name || "galaxy" in name || Regex("\\b[ams]\\d{2}").containsMatchIn(name)
        val isXiaomi = "xiaomi" in name || "redmi" in name || "poco" in name
        val isMotorola = "moto" in name || "motorola" in name

        val maxDpi = when {
            isSamsung -> if (isEntry) 720 else 920
            isXiaomi -> if (isEntry) 700 else 860
            isMotorola -> if (isEntry) 680 else 840
            else -> if (isEntry) 680 else 820
        }
        val recDpi = when {
            isGamingOrFlagship -> (maxDpi - 220).coerceIn(580, 720)
            isEntry -> (maxDpi - 120).coerceIn(520, 620)
            else -> (maxDpi - 180).coerceIn(560, 700)
        }

        return when {
            isGamingOrFlagship -> DeviceProfile(
                generalBase = 166,
                redDotBase = 154,
                scope2xBase = 146,
                scope4xBase = 138,
                awmBase = 88,
                freeLookBase = 152,
                maxSafeDpi = maxDpi,
                recommendedDpi = recDpi,
                displaySpecs = "Tela 90Hz–120Hz (estimado)",
                touchSpecs = "Alta taxa de toque • Resposta rápida",
                tier = "Gamer / Top de Linha",
                summary = "Perfil local calibrado para aparelhos rápidos com tela fluida, evitando que a mira passe da cabeça.",
                systemTip = "Ative modo jogo/FPS máximo, desative economia de bateria e deixe a escala de animação em 0.5x."
            )
            isEntry -> DeviceProfile(
                generalBase = 182,
                redDotBase = 172,
                scope2xBase = 162,
                scope4xBase = 154,
                awmBase = 104,
                freeLookBase = 166,
                maxSafeDpi = maxDpi,
                recommendedDpi = recDpi,
                displaySpecs = "Tela 60Hz (estimado)",
                touchSpecs = "Toque padrão • Boost de arrasto",
                tier = "Entrada Otimizado",
                summary = "Perfil local reforçado para celulares mais leves: aumenta resposta de puxada para facilitar capa no Free Fire.",
                systemTip = "Aumente Velocidade do Ponteiro ao máximo, feche apps em segundo plano e jogue em gráfico Suave + Alto FPS."
            )
            else -> DeviceProfile(
                generalBase = 174,
                redDotBase = 162,
                scope2xBase = 152,
                scope4xBase = 144,
                awmBase = 95,
                freeLookBase = 158,
                maxSafeDpi = maxDpi,
                recommendedDpi = recDpi,
                displaySpecs = "Tela 60Hz–90Hz (estimado)",
                touchSpecs = "Toque equilibrado",
                tier = "Intermediário Calibrado",
                summary = "Perfil local equilibrado para intermediários Android com ótimo controle entre capa de perto e mira aberta.",
                systemTip = "Ajuste Velocidade do Ponteiro para 85%–100% e ative o Game Booster do sistema antes de abrir o jogo."
            )
        }
    }
}
