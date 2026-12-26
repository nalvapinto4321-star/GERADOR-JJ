package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.configureAppCheck
import com.example.ui.AppTab
import com.example.ui.GenerationUiState
import com.example.ui.MainViewModel
import com.example.ui.components.AiCalibratingOverlay
import com.example.ui.components.CyberGridBackdrop
import com.example.ui.screens.GeneratorScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.theme.CyanGlowSoft
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GeradorJJTheme
import com.example.ui.theme.TacticalCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            GeradorJJTheme {
                GeradorJJApp()
            }
        }
    }
}

@Composable
private fun GeradorJJApp(
    viewModel: MainViewModel = viewModel()
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val activeResult by viewModel.activeResult.collectAsStateWithLifecycle()
    val savedList by viewModel.savedSensitivities.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val message = snackbarMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CyberGridBackdrop {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = TacticalCardElevated,
                            contentColor = TextPrimary,
                            actionColor = ElectricCyan
                        )
                    }
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = DeepNavySurface.copy(alpha = 0.96f),
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NavigationBarItem(
                            selected = currentTab == AppTab.GENERATOR,
                            onClick = { viewModel.selectTab(AppTab.GENERATOR) },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == AppTab.GENERATOR) {
                                        Icons.Rounded.Tune
                                    } else {
                                        Icons.Outlined.Tune
                                    },
                                    contentDescription = stringResource(R.string.nav_generator)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_generator),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricCyan,
                                selectedTextColor = ElectricCyan,
                                indicatorColor = CyanGlowSoft,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("nav_generator")
                        )

                        NavigationBarItem(
                            selected = currentTab == AppTab.RESULT,
                            onClick = { viewModel.selectTab(AppTab.RESULT) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (activeResult != null && currentTab != AppTab.RESULT) {
                                            Badge(containerColor = ElectricCyan)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (currentTab == AppTab.RESULT) {
                                            Icons.Rounded.Speed
                                        } else {
                                            Icons.Outlined.Speed
                                        },
                                        contentDescription = stringResource(R.string.nav_result)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_result),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricCyan,
                                selectedTextColor = ElectricCyan,
                                indicatorColor = CyanGlowSoft,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("nav_result")
                        )

                        NavigationBarItem(
                            selected = currentTab == AppTab.HISTORY,
                            onClick = { viewModel.selectTab(AppTab.HISTORY) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (savedList.isNotEmpty()) {
                                            Badge(
                                                containerColor = TacticalCardElevated,
                                                contentColor = ElectricCyan
                                            ) {
                                                Text(savedList.size.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (currentTab == AppTab.HISTORY) {
                                            Icons.Rounded.Bookmark
                                        } else {
                                            Icons.Outlined.BookmarkBorder
                                        },
                                        contentDescription = stringResource(R.string.nav_history)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_history),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricCyan,
                                selectedTextColor = ElectricCyan,
                                indicatorColor = CyanGlowSoft,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("nav_history")
                        )
                    }
                }
            ) { innerPadding ->
                Crossfade(
                    targetState = currentTab,
                    label = "tabTransition",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) { tab ->
                    when (tab) {
                        AppTab.GENERATOR -> GeneratorScreen(
                            formState = formState,
                            generationState = generationState,
                            onPlatformChange = viewModel::updatePlatform,
                            onDeviceNameChange = viewModel::updateDeviceName,
                            onIncludeDpiChange = viewModel::updateIncludeDpi,
                            onIncludeFireButtonChange = viewModel::updateIncludeFireButton,
                            onStyleSelect = viewModel::selectStyle,
                            onLevelSelect = viewModel::selectLevel,
                            onGenerateClick = viewModel::generateSensitivity,
                            onGenerateOfflineClick = viewModel::generateOfflineSensitivity,
                            onDismissError = viewModel::dismissError
                        )

                        AppTab.RESULT -> ResultScreen(
                            result = activeResult,
                            onBackToGenerator = { viewModel.selectTab(AppTab.GENERATOR) },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onShowMessage = viewModel::showMessage
                        )

                        AppTab.HISTORY -> HistoryScreen(
                            items = savedList,
                            onBackToGenerator = { viewModel.selectTab(AppTab.GENERATOR) },
                            onOpenItem = viewModel::openSavedSensitivity,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onDeleteItem = viewModel::deleteSaved,
                            onShowMessage = viewModel::showMessage
                        )
                    }
                }
            }
        }

        // Animated futuristic AI radar calibration overlay
        AnimatedVisibility(
            visible = generationState is GenerationUiState.Loading,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val loading = generationState as? GenerationUiState.Loading
            if (loading != null) {
                AiCalibratingOverlay(
                    deviceName = formState.deviceName.trim().ifBlank { formState.platform.label },
                    styleName = formState.selectedStyle.name,
                    statusMessage = loading.statusMessage,
                    stepIndex = loading.stepIndex
                )
            }
        }
    }
}
