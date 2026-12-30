package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AcPreferencesRepository
import com.example.data.RemoteSettingsStorage
import com.example.ir.AcMode
import com.example.ir.AcProtocol
import com.example.ir.AcState
import com.example.ir.AndroidIrTransmitter
import com.example.ir.AppLanguage
import com.example.ir.EncodedIrFrame
import com.example.ir.IrHardwareStatus
import com.example.ir.IrTransmitResult
import com.example.ir.IrTransmitter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class RemoteUiState(
    val acState: AcState = AcState(),
    val hardwareStatus: IrHardwareStatus = IrHardwareStatus(
        hasIrEmitter = false,
        supports38kHz = false,
        carrierRangeSummary = null
    ),
    val isTransmitting: Boolean = false,
    val lastTransmitResult: IrTransmitResult? = null,
    val previewFrame: EncodedIrFrame? = null,
    val transmitCounter: Int = 0,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val isInitialized: Boolean = false
)

class RemoteViewModel(
    private val irTransmitter: IrTransmitter,
    private val settingsStorage: RemoteSettingsStorage,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    defaultLanguage: AppLanguage = detectSystemLanguage()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RemoteUiState(
            hardwareStatus = irTransmitter.hardwareStatus,
            previewFrame = irTransmitter.encodeOnly(AcState()),
            language = defaultLanguage
        )
    )
    val uiState: StateFlow<RemoteUiState> = _uiState.asStateFlow()

    private var pulseResetJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = settingsStorage.settingsFlow.first()
            val resolvedLanguage = saved.language ?: defaultLanguage
            _uiState.update { current ->
                current.copy(
                    acState = saved.acState,
                    previewFrame = irTransmitter.encodeOnly(saved.acState),
                    language = resolvedLanguage,
                    isInitialized = true
                )
            }
        }
    }

    fun togglePower() {
        applyStateAndTransmit { it.copy(power = !it.power) }
    }

    fun increaseTemperature() {
        applyStateAndTransmit { current ->
            val nextTemp = (current.temperature + 1).coerceAtMost(AcState.MAX_TEMP)
            current.copy(temperature = nextTemp)
        }
    }

    fun decreaseTemperature() {
        applyStateAndTransmit { current ->
            val nextTemp = (current.temperature - 1).coerceAtLeast(AcState.MIN_TEMP)
            current.copy(temperature = nextTemp)
        }
    }

    fun selectQuickMode(mode: AcMode) {
        applyStateAndTransmit { current ->
            current.copy(power = true, mode = mode)
        }
    }

    fun cycleMode() {
        applyStateAndTransmit { current ->
            current.copy(mode = current.mode.next())
        }
    }

    fun cycleFanSpeed() {
        applyStateAndTransmit { current ->
            current.copy(fanSpeed = current.fanSpeed.next())
        }
    }

    fun toggleSwing() {
        applyStateAndTransmit { current ->
            current.copy(swing = !current.swing)
        }
    }

    fun selectProtocol(protocol: AcProtocol) {
        val updatedState = _uiState.value.acState.copy(protocol = protocol)
        val preview = irTransmitter.encodeOnly(updatedState)
        _uiState.update { current ->
            current.copy(
                acState = updatedState,
                previewFrame = preview
            )
        }
        viewModelScope.launch(ioDispatcher) {
            settingsStorage.saveAcState(updatedState)
        }
    }

    fun sendTestSignal() {
        val currentState = _uiState.value.acState
        transmitCurrentState(currentState)
    }

    fun selectLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch(ioDispatcher) {
            settingsStorage.saveLanguage(language)
        }
    }

    private fun applyStateAndTransmit(transform: (AcState) -> AcState) {
        val nextState = transform(_uiState.value.acState)
        val encodedPreview = irTransmitter.encodeOnly(nextState)
        _uiState.update { current ->
            current.copy(
                acState = nextState,
                previewFrame = encodedPreview
            )
        }
        viewModelScope.launch(ioDispatcher) {
            settingsStorage.saveAcState(nextState)
        }
        transmitCurrentState(nextState)
    }

    private fun transmitCurrentState(state: AcState) {
        pulseResetJob?.cancel()
        _uiState.update { current ->
            current.copy(
                isTransmitting = true,
                transmitCounter = current.transmitCounter + 1
            )
        }

        pulseResetJob = viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                irTransmitter.transmit(state)
            }
            _uiState.update { current ->
                current.copy(
                    lastTransmitResult = result,
                    previewFrame = result.frame
                )
            }
            delay(260L)
            _uiState.update { current ->
                current.copy(isTransmitting = false)
            }
        }
    }

    companion object {
        fun detectSystemLanguage(): AppLanguage {
            val lang = Locale.getDefault().language.lowercase(Locale.ROOT)
            return if (lang == "he" || lang == "iw") AppLanguage.HEBREW else AppLanguage.ENGLISH
        }

        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appContext = context.applicationContext
                    return RemoteViewModel(
                        irTransmitter = AndroidIrTransmitter(appContext),
                        settingsStorage = AcPreferencesRepository(appContext)
                    ) as T
                }
            }
    }
}
