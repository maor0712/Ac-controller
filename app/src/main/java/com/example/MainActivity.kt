package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ir.AcMode
import com.example.ui.RemoteViewModel
import com.example.ui.TadiranRemoteScreen
import com.example.ui.theme.TadiranIrTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            TadiranIrTheme {
                val remoteViewModel: RemoteViewModel = viewModel(
                    factory = RemoteViewModel.factory(applicationContext)
                )
                val uiState by remoteViewModel.uiState.collectAsStateWithLifecycle()

                TadiranRemoteScreen(
                    uiState = uiState,
                    onTogglePower = remoteViewModel::togglePower,
                    onIncreaseTemp = remoteViewModel::increaseTemperature,
                    onDecreaseTemp = remoteViewModel::decreaseTemperature,
                    onQuickCool = { remoteViewModel.selectQuickMode(AcMode.COOL) },
                    onQuickHeat = { remoteViewModel.selectQuickMode(AcMode.HEAT) },
                    onCycleMode = remoteViewModel::cycleMode,
                    onCycleFan = remoteViewModel::cycleFanSpeed,
                    onToggleSwing = remoteViewModel::toggleSwing,
                    onSelectProtocol = remoteViewModel::selectProtocol,
                    onSelectLanguage = remoteViewModel::selectLanguage,
                    onSendTestSignal = remoteViewModel::sendTestSignal
                )
            }
        }
    }
}
