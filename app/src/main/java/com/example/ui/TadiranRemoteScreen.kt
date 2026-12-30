package com.example.ui

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ir.AcMode
import com.example.ir.AcProtocol
import com.example.ir.AppLanguage
import com.example.ir.IrHardwareStatus
import com.example.ui.components.DigitalAcDisplay
import com.example.ui.components.ProtocolSettingsSheet
import com.example.ui.components.RemoteControlDeck
import com.example.ui.theme.LocalRemotePalette

@Composable
fun TadiranRemoteScreen(
    uiState: RemoteUiState,
    onTogglePower: () -> Unit,
    onIncreaseTemp: () -> Unit,
    onDecreaseTemp: () -> Unit,
    onQuickCool: () -> Unit,
    onQuickHeat: () -> Unit,
    onCycleMode: () -> Unit,
    onCycleFan: () -> Unit,
    onToggleSwing: () -> Unit,
    onSelectProtocol: (AcProtocol) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSendTestSignal: () -> Unit
) {
    val strings = RemoteStrings.forLanguage(uiState.language)
    val layoutDirection = if (uiState.language == AppLanguage.HEBREW) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    var showProtocolSheet by rememberSaveable { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                RemoteTopHeader(
                    strings = strings,
                    hardwareStatus = uiState.hardwareStatus,
                    isTransmitting = uiState.isTransmitting,
                    selectedProtocol = uiState.acState.protocol,
                    onOpenProtocolSelector = { showProtocolSheet = true }
                )
            }
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val isWideLayout = maxWidth >= 600.dp

                if (isWideLayout) {
                    // Canonical Two-Pane Adaptive Layout for Tablets / Foldables / Landscape
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DigitalAcDisplay(
                                acState = uiState.acState,
                                isTransmitting = uiState.isTransmitting,
                                strings = strings
                            )
                            if (!uiState.hardwareStatus.hasIrEmitter) {
                                NoIrBlasterNotice(strings = strings)
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.Center
                        ) {
                            RemoteControlDeck(
                                acState = uiState.acState,
                                strings = strings,
                                onTogglePower = onTogglePower,
                                onIncreaseTemp = onIncreaseTemp,
                                onDecreaseTemp = onDecreaseTemp,
                                onQuickCool = onQuickCool,
                                onQuickHeat = onQuickHeat,
                                onCycleMode = onCycleMode,
                                onCycleFan = onCycleFan,
                                onToggleSwing = onToggleSwing
                            )
                        }
                    }
                } else {
                    // Compact Portrait Remote Layout
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 480.dp)
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            DigitalAcDisplay(
                                acState = uiState.acState,
                                isTransmitting = uiState.isTransmitting,
                                strings = strings
                            )

                            if (!uiState.hardwareStatus.hasIrEmitter) {
                                NoIrBlasterNotice(strings = strings)
                            }

                            RemoteControlDeck(
                                acState = uiState.acState,
                                strings = strings,
                                onTogglePower = onTogglePower,
                                onIncreaseTemp = onIncreaseTemp,
                                onDecreaseTemp = onDecreaseTemp,
                                onQuickCool = onQuickCool,
                                onQuickHeat = onQuickHeat,
                                onCycleMode = onCycleMode,
                                onCycleFan = onCycleFan,
                                onToggleSwing = onToggleSwing
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }

        if (showProtocolSheet) {
            ProtocolSettingsSheet(
                selectedProtocol = uiState.acState.protocol,
                selectedLanguage = uiState.language,
                hardwareStatus = uiState.hardwareStatus,
                previewFrame = uiState.previewFrame,
                strings = strings,
                onSelectProtocol = onSelectProtocol,
                onSelectLanguage = onSelectLanguage,
                onSendTestSignal = onSendTestSignal,
                onDismiss = { showProtocolSheet = false }
            )
        }
    }
}

@Composable
private fun RemoteTopHeader(
    strings: RemoteStrings,
    hardwareStatus: IrHardwareStatus,
    isTransmitting: Boolean,
    selectedProtocol: AcProtocol,
    onOpenProtocolSelector: () -> Unit
) {
    val palette = LocalRemotePalette.current
    val view = LocalView.current

    val statusDotColor by animateColorAsState(
        targetValue = when {
            isTransmitting && hardwareStatus.hasIrEmitter -> palette.irTransmit
            hardwareStatus.hasIrEmitter -> palette.irReady
            else -> palette.irMissing
        },
        animationSpec = tween(160),
        label = "ir_status_dot"
    )

    val statusText = when {
        isTransmitting && hardwareStatus.hasIrEmitter -> strings.irStatusTransmitting
        hardwareStatus.hasIrEmitter -> strings.irStatusReady
        else -> strings.irStatusMissing
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.testTag("ir_hardware_status_badge")
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(statusDotColor)
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusDotColor,
                    maxLines = 1
                )
            }
        }

        // Top Bar Protocol Selector Pill (>= 48.dp height for touch accessibility)
        Surface(
            onClick = {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                onOpenProtocolSelector()
            },
            shape = RoundedCornerShape(16.dp),
            color = palette.keySurface,
            border = BorderStroke(1.dp, palette.hairlineBorder),
            modifier = Modifier
                .height(48.dp)
                .testTag("protocol_selector_button")
                .semantics {
                    contentDescription = strings.cdProtocolSelector
                    role = Role.Button
                }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = strings.protocolShort(selectedProtocol),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun NoIrBlasterNotice(
    strings: RemoteStrings,
    modifier: Modifier = Modifier
) {
    val palette = LocalRemotePalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("no_ir_blaster_notice"),
        shape = RoundedCornerShape(16.dp),
        color = palette.irMissing.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, palette.irMissing.copy(alpha = 0.32f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = palette.irMissing,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = strings.noIrBannerTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.irMissing
                )
                Text(
                    text = strings.noIrBannerDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
