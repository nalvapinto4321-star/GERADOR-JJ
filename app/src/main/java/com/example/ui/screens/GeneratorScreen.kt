package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PlatformType
import com.example.data.model.ProPlayerCatalog
import com.example.data.model.ProPlayerStyle
import com.example.data.model.SensitivityLevel
import com.example.ui.GenerationUiState
import com.example.ui.GeneratorFormState
import com.example.ui.components.DualOptionCard
import com.example.ui.components.HeroBannerHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.StylePickerBottomSheet
import com.example.ui.components.TacticalSurfaceCard
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CyanGlowSoft
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OptimalGreen
import com.example.ui.theme.PlasmaViolet
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TacticalCardBorder
import com.example.ui.theme.TacticalCardElevated
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GeneratorScreen(
    formState: GeneratorFormState,
    generationState: GenerationUiState,
    onPlatformChange: (PlatformType) -> Unit,
    onDeviceNameChange: (String) -> Unit,
    onIncludeDpiChange: (Boolean) -> Unit,
    onIncludeFireButtonChange: (Boolean) -> Unit,
    onStyleSelect: (ProPlayerStyle) -> Unit,
    onLevelSelect: (SensitivityLevel) -> Unit,
    onGenerateClick: () -> Unit,
    onGenerateOfflineClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var showStyleSheet by remember { mutableStateOf(false) }

    val quickDevices = remember(formState.platform) {
        if (formState.platform == PlatformType.ANDROID) {
            ProPlayerCatalog.popularAndroidDevices
        } else {
            ProPlayerCatalog.popularIosDevices
        }
    }

    val previewStyles = remember(formState.selectedStyle) {
        val base = ProPlayerCatalog.styles.take(10)
        if (base.any { it.id == formState.selectedStyle.id }) base
        else listOf(formState.selectedStyle) + base.dropLast(1)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeroBannerHeader(
                badgeText = stringResource(R.string.hero_badge),
                title = stringResource(R.string.hero_title),
                subtitle = stringResource(R.string.hero_subtitle)
            )

            // 1. Platform Selector
            TacticalSurfaceCard(glowColor = CyanGlowSoft.copy(alpha = 0.4f)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        indexBadge = "01",
                        title = "Sistema do Celular",
                        icon = Icons.Rounded.Devices,
                        accentColor = ElectricCyan
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DualOptionCard(
                            selected = formState.platform == PlatformType.ANDROID,
                            title = PlatformType.ANDROID.label,
                            subtitle = PlatformType.ANDROID.subtitle,
                            icon = Icons.Rounded.Android,
                            accentColor = OptimalGreen,
                            onClick = { onPlatformChange(PlatformType.ANDROID) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("platform_android_card")
                        )
                        DualOptionCard(
                            selected = formState.platform == PlatformType.IOS,
                            title = PlatformType.IOS.label,
                            subtitle = PlatformType.IOS.subtitle,
                            icon = Icons.Rounded.PhoneIphone,
                            accentColor = ElectricCyan,
                            onClick = { onPlatformChange(PlatformType.IOS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("platform_ios_card")
                        )
                    }
                }
            }

            // 2. Device Brand & Model
            TacticalSurfaceCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        indexBadge = "02",
                        title = "Marca e Modelo do Celular",
                        icon = Icons.Rounded.Search,
                        accentColor = ElectricCyan
                    )
                    OutlinedTextField(
                        value = formState.deviceName,
                        onValueChange = onDeviceNameChange,
                        placeholder = {
                            Text(
                                text = if (formState.platform == PlatformType.ANDROID) {
                                    "Ex: Samsung Galaxy A54, POCO X6 Pro"
                                } else {
                                    "Ex: iPhone 13, iPhone 14 Pro Max"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary.copy(alpha = 0.7f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (formState.platform == PlatformType.ANDROID) {
                                    Icons.Rounded.Android
                                } else {
                                    Icons.Rounded.PhoneIphone
                                },
                                contentDescription = null,
                                tint = ElectricCyan
                            )
                        },
                        trailingIcon = {
                            if (formState.deviceName.isNotEmpty()) {
                                IconButton(onClick = { onDeviceNameChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = stringResource(R.string.cd_clear_device),
                                        tint = TextSecondary
                                    )
                                }
                            }
                        },
                        isError = formState.validationError != null,
                        supportingText = {
                            Text(
                                text = formState.validationError
                                    ?: stringResource(R.string.device_helper),
                                color = if (formState.validationError != null) LaserCrimson else TextSecondary
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = TacticalCardBorder,
                            focusedContainerColor = ObsidianBg,
                            unfocusedContainerColor = ObsidianBg,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            errorBorderColor = LaserCrimson,
                            cursorColor = ElectricCyan
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("device_name_input")
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(quickDevices) { suggestion ->
                            val isSelected = formState.deviceName.equals(suggestion, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) ElectricCyan.copy(alpha = 0.18f) else TacticalCardElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) ElectricCyan else TacticalCardBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        onDeviceNameChange(suggestion)
                                        focusManager.clearFocus()
                                    }
                            ) {
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) ElectricCyan else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3 & 4. DPI and Fire Button Options
            TacticalSurfaceCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SectionHeader(
                        indexBadge = "03",
                        title = if (formState.platform == PlatformType.IOS) {
                            "Ajuste de Tela / DPI iOS"
                        } else {
                            "Calibração de DPI"
                        },
                        icon = Icons.Rounded.Tune,
                        accentColor = PlasmaViolet
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DualOptionCard(
                            selected = formState.includeDpi,
                            title = if (formState.platform == PlatformType.IOS) "Com Cursor iOS" else "Com DPI",
                            subtitle = if (formState.platform == PlatformType.IOS) "Refinado ideal" else "Segura p/ marca",
                            icon = Icons.Rounded.Speed,
                            accentColor = PlasmaViolet,
                            onClick = { onIncludeDpiChange(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dpi_with_card")
                        )
                        DualOptionCard(
                            selected = !formState.includeDpi,
                            title = "Sem DPI",
                            subtitle = "Padrão de fábrica",
                            icon = Icons.Rounded.TouchApp,
                            accentColor = ElectricCyan,
                            onClick = { onIncludeDpiChange(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dpi_without_card")
                        )
                    }

                    SectionHeader(
                        indexBadge = "04",
                        title = "Tamanho do Botão de Atirar",
                        icon = Icons.Rounded.RadioButtonChecked,
                        accentColor = LaserCrimson
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DualOptionCard(
                            selected = formState.includeFireButton,
                            title = "Com Tamanho",
                            subtitle = "Exibir % e dica",
                            icon = Icons.Rounded.GpsFixed,
                            accentColor = LaserCrimson,
                            onClick = { onIncludeFireButtonChange(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fire_btn_with_card")
                        )
                        DualOptionCard(
                            selected = !formState.includeFireButton,
                            title = "Sem Tamanho",
                            subtitle = "Usar meu HUD",
                            icon = Icons.Rounded.RadioButtonChecked,
                            accentColor = ElectricCyan,
                            onClick = { onIncludeFireButtonChange(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fire_btn_without_card")
                        )
                    }
                }
            }

            // 5. Pro Player / Creator Style Selector
            TacticalSurfaceCard(
                borderColor = ChampionshipGold.copy(alpha = 0.45f),
                glowColor = ChampionshipGold.copy(alpha = 0.08f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        indexBadge = "05",
                        title = "Estilo do Jogador",
                        icon = Icons.Rounded.SportsEsports,
                        accentColor = ChampionshipGold,
                        trailing = {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ChampionshipGold.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showStyleSheet = true }
                                    .testTag("open_style_picker_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ver todos (${ProPlayerCatalog.styles.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampionshipGold
                                    )
                                }
                            }
                        }
                    )

                    // Currently selected style showcase card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showStyleSheet = true }
                            .testTag("selected_style_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.5.dp, ChampionshipGold.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ChampionshipGold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = null,
                                    tint = ChampionshipGold,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = formState.selectedStyle.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = ChampionshipGold.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = formState.selectedStyle.tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampionshipGold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = formState.selectedStyle.profileNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Trocar estilo",
                                tint = ChampionshipGold
                            )
                        }
                    }

                    // Quick style chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(previewStyles, key = { it.id }) { style ->
                            val isSelected = style.id == formState.selectedStyle.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) ChampionshipGold.copy(alpha = 0.2f) else TacticalCardElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) ChampionshipGold else TacticalCardBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onStyleSelect(style) }
                            ) {
                                Text(
                                    text = style.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) ChampionshipGold else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 6. Sensitivity Level Selector
            TacticalSurfaceCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        indexBadge = "06",
                        title = "Nível de Sensibilidade",
                        icon = Icons.Rounded.Bolt,
                        accentColor = ElectricCyan
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SensitivityLevel.entries.forEach { level ->
                            val isSelected = formState.level == level
                            val levelColor = when (level) {
                                SensitivityLevel.LOW -> OptimalGreen
                                SensitivityLevel.MEDIUM -> ChampionshipGold
                                SensitivityLevel.HIGH -> LaserCrimson
                            }
                            val bg by animateColorAsState(
                                targetValue = if (isSelected) levelColor.copy(alpha = 0.18f) else TacticalCardElevated,
                                animationSpec = tween(200),
                                label = "levelBg"
                            )
                            val border by animateColorAsState(
                                targetValue = if (isSelected) levelColor else TacticalCardBorder,
                                animationSpec = tween(200),
                                label = "levelBorder"
                            )

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onLevelSelect(level) }
                                    .testTag("level_${level.name.lowercase()}_chip"),
                                shape = RoundedCornerShape(14.dp),
                                color = bg,
                                border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, border)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        repeat(3) { barIdx ->
                                            val lit = barIdx < level.powerUnits
                                            Box(
                                                modifier = Modifier
                                                    .width(12.dp)
                                                    .height(5.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(
                                                        if (lit) {
                                                            if (isSelected) levelColor else levelColor.copy(alpha = 0.55f)
                                                        } else TacticalCardBorder
                                                    )
                                            )
                                        }
                                    }
                                    Text(
                                        text = level.label,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isSelected) TextPrimary else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = formState.level.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Error banner placed directly above the Generate CTA so it's always visible on phone screens
            if (generationState is GenerationUiState.Error) {
                TacticalSurfaceCard(
                    borderColor = LaserCrimson.copy(alpha = 0.85f),
                    glowColor = LaserCrimson.copy(alpha = 0.16f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = LaserCrimson,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(22.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Bot de IA indisponível agora",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = LaserCrimson
                                )
                                Text(
                                    text = generationState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    onDismissError()
                                    onGenerateOfflineClick()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampionshipGold,
                                    contentColor = TextOnAccent
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("calculate_offline_button")
                            ) {
                                Text(
                                    text = "Calcular Offline",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                            TextButton(
                                onClick = {
                                    onDismissError()
                                    onGenerateClick()
                                },
                                modifier = Modifier.testTag("retry_ai_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.cta_retry),
                                    color = ElectricCyan
                                )
                            }
                        }
                    }
                }
            }

            if (formState.validationError != null) {
                Text(
                    text = formState.validationError,
                    style = MaterialTheme.typography.bodySmall,
                    color = LaserCrimson,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // Primary Futuristic Generate CTA Button
            val isGenerating = generationState is GenerationUiState.Loading
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(ElectricCyan, PlasmaViolet, LaserCrimson)
                        )
                    )
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.28f),
                        RoundedCornerShape(18.dp)
                    )
            ) {
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onGenerateClick()
                    },
                    enabled = !isGenerating,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = TextOnAccent,
                        disabledContainerColor = Color.Transparent,
                        disabledContentColor = TextOnAccent.copy(alpha = 0.7f)
                    ),
                    contentPadding = PaddingValues(vertical = 18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = ObsidianBg,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isGenerating) {
                            stringResource(R.string.cta_generating)
                        } else {
                            stringResource(R.string.cta_generate)
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = ObsidianBg
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showStyleSheet) {
        StylePickerBottomSheet(
            selectedStyle = formState.selectedStyle,
            onSelect = onStyleSelect,
            onDismiss = { showStyleSheet = false }
        )
    }
}
