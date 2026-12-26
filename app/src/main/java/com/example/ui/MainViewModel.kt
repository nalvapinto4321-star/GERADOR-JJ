package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiSensitivityService
import com.example.data.local.AppDatabase
import com.example.data.local.SensitivityRepository
import com.example.data.model.GeneratedSensitivity
import com.example.data.model.PlatformType
import com.example.data.model.ProPlayerCatalog
import com.example.data.model.ProPlayerStyle
import com.example.data.model.SensitivityLevel
import com.example.data.model.SensitivityRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

enum class AppTab {
    GENERATOR,
    RESULT,
    HISTORY
}

data class GeneratorFormState(
    val platform: PlatformType = PlatformType.ANDROID,
    val deviceName: String = "",
    val includeDpi: Boolean = true,
    val includeFireButton: Boolean = true,
    val selectedStyle: ProPlayerStyle = ProPlayerCatalog.styles.first(),
    val level: SensitivityLevel = SensitivityLevel.HIGH,
    val validationError: String? = null
)

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data class Loading(val statusMessage: String, val stepIndex: Int) : GenerationUiState
    data class Success(val result: GeneratedSensitivity) : GenerationUiState
    data class Error(val message: String) : GenerationUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val aiService = AiSensitivityService()
    private val repository = SensitivityRepository(
        AppDatabase.getInstance(application).sensitivityDao()
    )

    private val _currentTab = MutableStateFlow(AppTab.GENERATOR)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _formState = MutableStateFlow(GeneratorFormState())
    val formState: StateFlow<GeneratorFormState> = _formState.asStateFlow()

    private val _generationState = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val generationState: StateFlow<GenerationUiState> = _generationState.asStateFlow()

    private val _activeResult = MutableStateFlow<GeneratedSensitivity?>(null)
    val activeResult: StateFlow<GeneratedSensitivity?> = _activeResult.asStateFlow()

    val savedSensitivities: StateFlow<List<GeneratedSensitivity>> =
        repository.allSensitivities.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val loadingSteps = listOf(
        "Pesquisando especificações do celular…",
        "Calibrando taxa de toque e tela…",
        "Aplicando perfil do estilo pro player…",
        "Ajustando miras 0–200 e DPI segura…"
    )

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun updatePlatform(platform: PlatformType) {
        _formState.update { it.copy(platform = platform, validationError = null) }
    }

    fun updateDeviceName(name: String) {
        _formState.update { it.copy(deviceName = name, validationError = null) }
    }

    fun updateIncludeDpi(include: Boolean) {
        _formState.update { it.copy(includeDpi = include) }
    }

    fun updateIncludeFireButton(include: Boolean) {
        _formState.update { it.copy(includeFireButton = include) }
    }

    fun selectStyle(style: ProPlayerStyle) {
        _formState.update { it.copy(selectedStyle = style) }
    }

    fun selectLevel(level: SensitivityLevel) {
        _formState.update { it.copy(level = level) }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun dismissError() {
        if (_generationState.value is GenerationUiState.Error) {
            _generationState.value = GenerationUiState.Idle
        }
    }

    fun generateSensitivity() {
        val current = _formState.value
        val trimmedDevice = current.deviceName.trim()
        if (trimmedDevice.length < 2) {
            _formState.update {
                it.copy(validationError = "Digite a marca e o modelo do seu celular antes de gerar.")
            }
            return
        }

        if (_generationState.value is GenerationUiState.Loading) return

        val request = SensitivityRequest(
            platform = current.platform,
            deviceName = trimmedDevice,
            includeDpi = current.includeDpi,
            includeFireButton = current.includeFireButton,
            style = current.selectedStyle,
            level = current.level
        )

        viewModelScope.launch {
            _generationState.value = GenerationUiState.Loading(loadingSteps[0], 0)
            val tickerJob = launch {
                var idx = 0
                while (true) {
                    delay(2100L)
                    idx = (idx + 1) % loadingSteps.size
                    if (_generationState.value is GenerationUiState.Loading) {
                        _generationState.value = GenerationUiState.Loading(loadingSteps[idx], idx)
                    } else {
                        break
                    }
                }
            }

            try {
                val generated = aiService.generateSensitivity(request)
                val savedId = repository.save(generated)
                val persisted = generated.copy(id = savedId)
                _activeResult.value = persisted
                _generationState.value = GenerationUiState.Success(persisted)
                _currentTab.value = AppTab.RESULT
                _snackbarMessage.value = "Sensi calibrada pela IA e salva automaticamente!"
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI sensitivity generation timed out", e)
                _generationState.value = GenerationUiState.Error(
                    AiSensitivityService.friendlyErrorMessage(e)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI sensitivity generation failed", e)
                _generationState.value = GenerationUiState.Error(
                    AiSensitivityService.friendlyErrorMessage(e)
                )
            } finally {
                tickerJob.cancel()
            }
        }
    }

    fun generateOfflineSensitivity() {
        val current = _formState.value
        val trimmedDevice = current.deviceName.trim()
        if (trimmedDevice.length < 2) {
            _formState.update {
                it.copy(validationError = "Digite a marca e o modelo do seu celular antes de gerar.")
            }
            return
        }

        val request = SensitivityRequest(
            platform = current.platform,
            deviceName = trimmedDevice,
            includeDpi = current.includeDpi,
            includeFireButton = current.includeFireButton,
            style = current.selectedStyle,
            level = current.level
        )

        viewModelScope.launch {
            val offlineResult = com.example.data.local.OfflineSensitivityCalculator.calculate(request)
            val savedId = repository.save(offlineResult)
            val persisted = offlineResult.copy(id = savedId)
            _activeResult.value = persisted
            _generationState.value = GenerationUiState.Success(persisted)
            _currentTab.value = AppTab.RESULT
            _snackbarMessage.value = "Sensi calculada em modo offline e salva!"
        }
    }

    fun openSavedSensitivity(item: GeneratedSensitivity) {
        _activeResult.value = item
        _generationState.value = GenerationUiState.Success(item)
        _currentTab.value = AppTab.RESULT
    }

    fun toggleFavorite(item: GeneratedSensitivity) {
        viewModelScope.launch {
            repository.toggleFavorite(item.id, item.isFavorite)
            val currentActive = _activeResult.value
            if (currentActive != null && currentActive.id == item.id) {
                val updated = currentActive.copy(isFavorite = !currentActive.isFavorite)
                _activeResult.value = updated
                if (_generationState.value is GenerationUiState.Success) {
                    _generationState.value = GenerationUiState.Success(updated)
                }
            }
            _snackbarMessage.value = if (!item.isFavorite) {
                "Adicionada aos favoritos!"
            } else {
                "Removida dos favoritos."
            }
        }
    }

    fun deleteSaved(item: GeneratedSensitivity) {
        viewModelScope.launch {
            repository.delete(item.id)
            if (_activeResult.value?.id == item.id) {
                _activeResult.value = null
                _generationState.value = GenerationUiState.Idle
            }
            _snackbarMessage.value = "Sensibilidade removida do histórico."
        }
    }
}
