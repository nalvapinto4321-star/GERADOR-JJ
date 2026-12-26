package com.example.data.model

enum class PlatformType(val label: String, val subtitle: String, val apiName: String) {
    ANDROID("Android", "Suporte a DPI e ponteiro", "Android"),
    IOS("iPhone (iOS)", "Cursor e modo refinado", "iPhone (iOS)")
}

enum class SensitivityLevel(
    val label: String,
    val description: String,
    val powerUnits: Int
) {
    LOW("Baixo", "Controle máximo e estabilidade", 1),
    MEDIUM("Médio", "Equilíbrio entre capa e precisão", 2),
    HIGH("Alto", "Puxada rápida e resposta agressiva", 3)
}

enum class StyleCategory(val label: String) {
    ALL("Todos"),
    CAPA("Capa & Insta"),
    COMPETITIVE("Camp / Pro"),
    RUSH("Rush / Mobile"),
    CREATORS("Criadores")
}

data class ProPlayerStyle(
    val id: String,
    val name: String,
    val tag: String,
    val category: StyleCategory,
    val profileNote: String
)

object ProPlayerCatalog {
    val styles: List<ProPlayerStyle> = listOf(
        ProPlayerStyle("fantasma", "Fantasma FF", "INSTA CAPA", StyleCategory.CAPA, "Puxada seca e mira cravada na cabeça"),
        ProPlayerStyle("mano_max", "Mano Max FF", "CAPA RÁPIDO", StyleCategory.CAPA, "Alta velocidade de arrasto em curta distância"),
        ProPlayerStyle("apela_pato", "Apela Pato FF", "CAPA EXTREMO", StyleCategory.CAPA, "Mira leve para subir capa fácil em SMG e AR"),
        ProPlayerStyle("deusa", "Deusa FF", "PRECISÃO", StyleCategory.CAPA, "Controle fino e capa consistente em rajada"),
        ProPlayerStyle("phzinho", "Phzinho FF", "ONE TAP", StyleCategory.CAPA, "Foco em Desert Eagle, M1887 e dois tiros"),
        ProPlayerStyle("mikasa", "Mikasa FF", "ÁGIL", StyleCategory.RUSH, "Movimentação veloz com virada rápida"),
        ProPlayerStyle("karamello", "Karamello FF", "EQUILÍBRIO", StyleCategory.CAPA, "Estável na 2x e solta na Geral"),
        ProPlayerStyle("marechal", "Marechal FF", "TÁTICO", StyleCategory.COMPETITIVE, "Mira firme para trocação média e longa"),
        ProPlayerStyle("alone", "Alone FF", "SOLO RUSH", StyleCategory.RUSH, "Agressivo no gelo e capa de perto"),
        ProPlayerStyle("gorila", "Gorila FF", "PESADO", StyleCategory.RUSH, "Controle bruto sem passar da cabeça"),
        ProPlayerStyle("chataco", "Chataco FF", "X1 INSANO", StyleCategory.CAPA, "Ritmo rápido para duelo e 4v4 apostado"),
        ProPlayerStyle("sprite", "Sprite FF", "LEVE", StyleCategory.RUSH, "Sensibilidade macia para deslize suave"),
        ProPlayerStyle("two9", "Two9 FF", "RESPOSTA", StyleCategory.CAPA, "Aceleração limpa e precisão no gelo agachando"),
        ProPlayerStyle("fanta_sensi", "Fanta Sensi FF", "CALIBRADA", StyleCategory.CAPA, "Ajuste fino focado na escala 0–200"),
        ProPlayerStyle("alok", "Alok FF", "SHOW", StyleCategory.CREATORS, "Confortável para jogar fluido em qualquer modo"),
        ProPlayerStyle("anitta", "Anitta FF", "VERSÁTIL", StyleCategory.CREATORS, "Sensi intuitiva com ótimo controle de recuo"),
        ProPlayerStyle("bak", "Bak FF", "MIRA TRAVADA", StyleCategory.COMPETITIVE, "Referência em controle de mira e rotação"),
        ProPlayerStyle("cerol", "Cerol FF", "RUSH LENDA", StyleCategory.CREATORS, "Equilíbrio entre movimentação e capa forte"),
        ProPlayerStyle("coringa", "Coringa FF", "COMPLETO", StyleCategory.CREATORS, "Versátil para AR, SMG e sniper"),
        ProPlayerStyle("crusher_fooxi", "Crusher Fooxi FF", "FULL CAPA", StyleCategory.CAPA, "Puxada vertical constante e agressiva"),
        ProPlayerStyle("dacruz", "DaCruz FF", "AWM & MIRA", StyleCategory.COMPETITIVE, "Sniping rápido com Red Dot precisa"),
        ProPlayerStyle("dantes", "Dantes FF", "EXCLUSIVO", StyleCategory.CAPA, "Toque ágil com controle de 4x"),
        ProPlayerStyle("el_gato", "El Gato FF", "CLÁSSICO", StyleCategory.CREATORS, "Ritmo balanceado para ranqueada e CS"),
        ProPlayerStyle("freitas", "Freitas FF", "HIGHLIGHT", StyleCategory.CAPA, "Ideal para clipes de um tiro e movimentação"),
        ProPlayerStyle("hudson_amorim", "Hudson Amorim FF", "SUPORTE", StyleCategory.COMPETITIVE, "Mira estável para segurar pixel"),
        ProPlayerStyle("ingredy_barbi", "Ingredy Barbi FF", "DINÂMICO", StyleCategory.CREATORS, "Fácil de dominar com capa consistente"),
        ProPlayerStyle("japabkr", "JapaBKR FF", "CAPITÃO", StyleCategory.COMPETITIVE, "Precisão competitiva sob pressão"),
        ProPlayerStyle("jonvlogs", "JonVlogs FF", "ESTILO LIVRE", StyleCategory.CREATORS, "Sensibilidade rápida para trocação franca"),
        ProPlayerStyle("levelup_007", "LevelUp 007 FF", "RUSH PRO", StyleCategory.COMPETITIVE, "Estouro de capa em close combat"),
        ProPlayerStyle("lucca", "Lucca FF", "SNIPER & AR", StyleCategory.COMPETITIVE, "Precisão limpa na 2x, 4x e AWM"),
        ProPlayerStyle("lzinn", "Lzinn FF", "MOBILE PRO", StyleCategory.COMPETITIVE, "Calibragem forte para campeonato mobile"),
        ProPlayerStyle("mob", "Mob FF", "CONTROLADO", StyleCategory.CREATORS, "Sem tremedeira, ótimo para rajada"),
        ProPlayerStyle("natividade", "Natividade FF", "ESTRATÉGIA", StyleCategory.COMPETITIVE, "Mira firme para manter dano constante"),
        ProPlayerStyle("nobru", "Nobru FF", "MVP", StyleCategory.COMPETITIVE, "Foco em estabilidade, capa e gelo rápido"),
        ProPlayerStyle("thurzin", "Thurzin FF", "NOISE STYLE", StyleCategory.RUSH, "Muito veloz para 360 e gelo colado"),
        ProPlayerStyle("ronaldo777", "Ronaldo777 FF", "CHALLENGE", StyleCategory.CAPA, "Puxada veloz com mira Red Dot agressiva"),
        ProPlayerStyle("boss_yt", "BOSS YT FF", "APELÃO", StyleCategory.RUSH, "Alta resposta para trocação intensa"),
        ProPlayerStyle("brazukinho", "Brazukinho FF", "SMOOTH", StyleCategory.CAPA, "Deslize natural e ajuste fino de mira"),
        ProPlayerStyle("blackn444", "Blackn444 FF", "GOD AIM", StyleCategory.CAPA, "Puxada ultra precisa e troca rápida")
    )

    val popularAndroidDevices = listOf(
        "Samsung Galaxy A54",
        "Xiaomi Redmi Note 12",
        "POCO X6 Pro",
        "Motorola Moto G84",
        "Samsung Galaxy S23"
    )

    val popularIosDevices = listOf(
        "iPhone 13",
        "iPhone 14 Pro",
        "iPhone 11",
        "iPhone 15 Pro Max",
        "iPhone XR"
    )
}

data class SensitivityRequest(
    val platform: PlatformType,
    val deviceName: String,
    val includeDpi: Boolean,
    val includeFireButton: Boolean,
    val style: ProPlayerStyle,
    val level: SensitivityLevel
)

data class GeneratedSensitivity(
    val id: Long = 0,
    val platform: String,
    val deviceName: String,
    val styleName: String,
    val styleTag: String,
    val levelLabel: String,
    val includeDpi: Boolean,
    val includeFireButton: Boolean,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val awmScope: Int,
    val freeLook: Int,
    val dpiValue: Int?,
    val dpiNote: String,
    val fireButtonSize: Int?,
    val fireButtonTip: String,
    val deviceSummary: String,
    val displaySpecs: String,
    val touchSpecs: String,
    val performanceTier: String,
    val dragTechnique: String,
    val extraSystemTip: String,
    val modelUsed: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

fun GeneratedSensitivity.toShareText(): String = buildString {
    appendLine("🔥 GERADOR JJ • SENSI FF (0–200)")
    appendLine("📱 Aparelho: $deviceName ($platform)")
    appendLine("🎯 Estilo: $styleName • Nível: $levelLabel")
    appendLine("━━━━━━━━━━━━━━━━━━")
    appendLine("• Geral: $general")
    appendLine("• Ponto Vermelho: $redDot")
    appendLine("• Mira 2x: $scope2x")
    appendLine("• Mira 4x: $scope4x")
    appendLine("• Mira AWM: $awmScope")
    appendLine("• Olhadinha: $freeLook")
    if (includeDpi && dpiValue != null) {
        appendLine("⚙️ DPI / Ajuste: $dpiValue")
    } else if (includeDpi && dpiNote.isNotBlank()) {
        appendLine("⚙️ Ajuste de Tela: $dpiNote")
    }
    if (includeFireButton && fireButtonSize != null) {
        appendLine("🔴 Botão de Atirar: ${fireButtonSize}%")
    }
    appendLine("━━━━━━━━━━━━━━━━━━")
    appendLine("💡 Dica: $dragTechnique")
    append("Gerado por IA no Gerador JJ")
}
