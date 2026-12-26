package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.GeneratedSensitivity
import com.example.data.model.toShareText
import com.example.ui.components.FireButtonSizePreview
import com.example.ui.components.SectionHeader
import com.example.ui.components.SensitivityGaugeBar
import com.example.ui.components.TacticalSurfaceCard
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CyanGlowSoft
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OptimalGreen
import com.example.ui.theme.PlasmaViolet
import com.example.ui.theme.TacticalCardBorder
import com.example.ui.theme.TacticalCardElevated
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ResultScreen(
    result: GeneratedSensitivity?,
    onBackToGenerator: () -> Unit,
    onToggleFavorite: (GeneratedSensitivity) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToGenerator() }

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    if (result == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            TacticalSurfaceCard(
                modifier = Modifier.widthIn(max = 460.dp),
                glowColor = CyanGlowSoft
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val previewBot = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_ai_bot_emblem)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_ai_bot_emblem,
                        contentDescription = stringResource(R.string.cd_ai_bot),
                        placeholder = previewBot,
                        error = previewBot,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .border(2.dp, ElectricCyan.copy(alpha = 0.6f), CircleShape)
                    )
                    Text(
                        text = stringResource(R.string.empty_result_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.empty_result_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onBackToGenerator,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = TextOnAccent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("empty_result_cta")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ir para o Gerador",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
        return
    }

    val previewLogo = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_jj_icon_clean)
    } else null

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Summary Card
            TacticalSurfaceCard(
                borderColor = ElectricCyan.copy(alpha = 0.6f),
                glowColor = CyanGlowSoft
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_jj_icon_clean,
                            contentDescription = stringResource(R.string.cd_jj_logo),
                            placeholder = previewLogo,
                            error = previewLogo,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.5.dp, ChampionshipGold, RoundedCornerShape(14.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = result.deviceName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            val isOffline = result.modelUsed == com.example.data.local.OFFLINE_ENGINE_TAG
                            Text(
                                text = if (isOffline) {
                                    "${result.platform} • Modo Offline (Fórmula)"
                                } else {
                                    "${result.platform} • Calibrado por Bot JJ IA"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isOffline) ChampionshipGold else ElectricCyan
                            )
                        }
                        IconButton(
                            onClick = { onToggleFavorite(result) },
                            modifier = Modifier.testTag("result_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (result.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = stringResource(R.string.cd_favorite),
                                tint = if (result.isFavorite) ChampionshipGold else TextSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusBadge(text = result.styleName, color = ChampionshipGold)
                        StatusBadge(text = "Nível ${result.levelLabel}", color = LaserCrimson)
                        StatusBadge(
                            text = if (result.includeDpi) "DPI ON" else "SEM DPI",
                            color = PlasmaViolet
                        )
                    }
                }
            }

            // Action Buttons Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(result.toShareText()))
                        onShowMessage("Sensibilidade completa copiada!")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = TextOnAccent
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copy_all_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.cta_copy_all),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, result.toShareText())
                            type = "text/plain"
                        }
                        runCatching {
                            context.startActivity(
                                Intent.createChooser(sendIntent, "Compartilhar sensi Gerador JJ")
                            )
                        }.onFailure {
                            onShowMessage("Nenhum app encontrado para compartilhar agora.")
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LaserCrimson.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LaserCrimson),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.cta_share),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Sensitivity 0-200 Gauge Board
            TacticalSurfaceCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        indexBadge = "FF",
                        title = "Sensibilidade Calibrada (0–200)",
                        icon = Icons.Rounded.GpsFixed,
                        accentColor = ElectricCyan,
                        trailing = {
                            Text(
                                text = "Toque p/ copiar",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    )

                    val copySingle: (String, Int) -> Unit = { label, value ->
                        clipboardManager.setText(AnnotatedString("$label: $value"))
                        onShowMessage("$label: $value copiado!")
                    }

                    SensitivityGaugeBar(
                        label = "Geral",
                        value = result.general,
                        accentColor = ElectricCyan,
                        icon = Icons.Rounded.Bolt,
                        onCopy = { copySingle("Geral", result.general) }
                    )
                    SensitivityGaugeBar(
                        label = "Ponto Vermelho (Red Dot)",
                        value = result.redDot,
                        accentColor = LaserCrimson,
                        icon = Icons.Rounded.CenterFocusStrong,
                        onCopy = { copySingle("Ponto Vermelho", result.redDot) }
                    )
                    SensitivityGaugeBar(
                        label = "Mira 2x",
                        value = result.scope2x,
                        accentColor = ChampionshipGold,
                        icon = Icons.Rounded.ZoomIn,
                        onCopy = { copySingle("Mira 2x", result.scope2x) }
                    )
                    SensitivityGaugeBar(
                        label = "Mira 4x",
                        value = result.scope4x,
                        accentColor = PlasmaViolet,
                        icon = Icons.Rounded.FilterCenterFocus,
                        onCopy = { copySingle("Mira 4x", result.scope4x) }
                    )
                    SensitivityGaugeBar(
                        label = "Mira AWM",
                        value = result.awmScope,
                        accentColor = OptimalGreen,
                        icon = Icons.Rounded.GpsFixed,
                        onCopy = { copySingle("Mira AWM", result.awmScope) }
                    )
                    SensitivityGaugeBar(
                        label = "Olhadinha",
                        value = result.freeLook,
                        accentColor = ElectricCyan.copy(alpha = 0.85f),
                        icon = Icons.Rounded.Visibility,
                        onCopy = { copySingle("Olhadinha", result.freeLook) }
                    )
                }
            }

            // DPI & Fire Button Size Calibration Cards
            if (result.includeDpi || result.includeFireButton) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (result.includeDpi) {
                        TacticalSurfaceCard(
                            modifier = Modifier.weight(1f),
                            borderColor = PlasmaViolet.copy(alpha = 0.55f),
                            glowColor = PlasmaViolet.copy(alpha = 0.12f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Speed,
                                        contentDescription = null,
                                        tint = PlasmaViolet,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (result.dpiValue != null) "DPI Segura" else "Ajuste iOS",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PlasmaViolet
                                    )
                                }
                                if (result.dpiValue != null) {
                                    Text(
                                        text = "${result.dpiValue}",
                                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 28.sp),
                                        color = TextPrimary
                                    )
                                }
                                Text(
                                    text = result.dpiNote.ifBlank {
                                        "Valor calibrado para não distorcer os ícones da tela."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    if (result.includeFireButton && result.fireButtonSize != null) {
                        TacticalSurfaceCard(
                            modifier = Modifier.weight(1f),
                            borderColor = LaserCrimson.copy(alpha = 0.55f),
                            glowColor = LaserCrimson.copy(alpha = 0.12f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RadioButtonChecked,
                                        contentDescription = null,
                                        tint = LaserCrimson,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Botão Atirar",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = LaserCrimson
                                    )
                                }
                                FireButtonSizePreview(sizePercent = result.fireButtonSize)
                                Text(
                                    text = result.fireButtonTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // AI Device Hardware Analysis
            TacticalSurfaceCard(
                borderColor = OptimalGreen.copy(alpha = 0.45f),
                glowColor = OptimalGreen.copy(alpha = 0.08f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        indexBadge = "IA",
                        title = "Análise do Aparelho",
                        icon = Icons.Rounded.Memory,
                        accentColor = OptimalGreen
                    )

                    Text(
                        text = result.deviceSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpecRow(
                            icon = Icons.Rounded.PhoneAndroid,
                            label = "Tela & Hz",
                            value = result.displaySpecs,
                            color = ElectricCyan
                        )
                        SpecRow(
                            icon = Icons.Rounded.TouchApp,
                            label = "Resposta de Toque",
                            value = result.touchSpecs,
                            color = OptimalGreen
                        )
                        SpecRow(
                            icon = Icons.Rounded.Bolt,
                            label = "Categoria",
                            value = result.performanceTier,
                            color = ChampionshipGold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianBg)
                            .border(1.dp, TacticalCardBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Técnica de Puxada • ${result.styleName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ChampionshipGold
                            )
                            Text(
                                text = result.dragTechnique,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            if (result.extraSystemTip.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Otimização Extra do Sistema",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ElectricCyan
                                )
                                Text(
                                    text = result.extraSystemTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Recalibrate Button
            OutlinedButton(
                onClick = onBackToGenerator,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(ElectricCyan, LaserCrimson))
                ),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recalibrate_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.cta_recalibrate),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatusBadge(
    text: String,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun SpecRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TacticalCardElevated.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
