package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ir.AcMode
import com.example.ir.AcState
import com.example.ui.RemoteStrings
import com.example.ui.theme.LocalRemotePalette

@Composable
fun RemoteControlDeck(
    acState: AcState,
    strings: RemoteStrings,
    onTogglePower: () -> Unit,
    onIncreaseTemp: () -> Unit,
    onDecreaseTemp: () -> Unit,
    onQuickCool: () -> Unit,
    onQuickHeat: () -> Unit,
    onCycleMode: () -> Unit,
    onCycleFan: () -> Unit,
    onToggleSwing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRemotePalette.current
    val view = LocalView.current
    val activeAccent = palette.accentForMode(acState.mode, acState.power)

    val triggerHaptic: (Boolean) -> Unit = { heavy ->
        val feedbackConstant = if (heavy) {
            HapticFeedbackConstants.LONG_PRESS
        } else {
            HapticFeedbackConstants.KEYBOARD_TAP
        }
        view.performHapticFeedback(feedbackConstant)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Primary Row: Big Tactile Power Button + Temperature Stepper (- / +)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Big Tactile Power Button
            PowerTactileButton(
                isPowerOn = acState.power,
                label = strings.powerButton,
                contentDesc = strings.cdPowerButton,
                onClick = {
                    triggerHaptic(true)
                    onTogglePower()
                },
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
                    .testTag("power_button")
            )

            // Dual Temperature Stepper (- / +)
            Surface(
                modifier = Modifier
                    .weight(1.55f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(24.dp),
                color = palette.keySurface,
                border = BorderStroke(1.dp, palette.hairlineBorder)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TempStepButton(
                        icon = Icons.Rounded.Remove,
                        contentDesc = strings.tempDownCd,
                        atLimit = acState.clampedTemp <= AcState.MIN_TEMP,
                        accentColor = activeAccent,
                        onClick = {
                            triggerHaptic(false)
                            onDecreaseTemp()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("temp_down_button")
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .padding(vertical = 2.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = palette.hairlineBorder
                        ) {}
                    }

                    TempStepButton(
                        icon = Icons.Rounded.Add,
                        contentDesc = strings.tempUpCd,
                        atLimit = acState.clampedTemp >= AcState.MAX_TEMP,
                        accentColor = activeAccent,
                        onClick = {
                            triggerHaptic(false)
                            onIncreaseTemp()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("temp_up_button")
                    )
                }
            }
        }

        // Row 2: Dedicated Quick Cool, Dedicated Quick Heat, and Mode Cycle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isCoolActive = acState.power && acState.mode == AcMode.COOL
            val isHeatActive = acState.power && acState.mode == AcMode.HEAT

            HardwareKeyTile(
                icon = Icons.Rounded.AcUnit,
                title = strings.modeCool,
                subtitle = null,
                isHighlighted = isCoolActive,
                accentColor = palette.coolAccent,
                contentDesc = strings.cdCoolQuick,
                onClick = {
                    triggerHaptic(false)
                    onQuickCool()
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("quick_cool_button")
            )

            HardwareKeyTile(
                icon = Icons.Rounded.WbSunny,
                title = strings.modeHeat,
                subtitle = null,
                isHighlighted = isHeatActive,
                accentColor = palette.heatAccent,
                contentDesc = strings.cdHeatQuick,
                onClick = {
                    triggerHaptic(false)
                    onQuickHeat()
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("quick_heat_button")
            )

            HardwareKeyTile(
                icon = Icons.Rounded.Sync,
                title = strings.modeCycle,
                subtitle = strings.modeLabel(acState.mode),
                isHighlighted = acState.power && acState.mode != AcMode.COOL && acState.mode != AcMode.HEAT,
                accentColor = activeAccent,
                contentDesc = strings.cdModeCycle,
                onClick = {
                    triggerHaptic(false)
                    onCycleMode()
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("mode_cycle_button")
            )
        }

        // Row 3: Fan Speed Cycle + Swing Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Fan Speed Cycle Tile
            TactileHardwareCard(
                onClick = {
                    triggerHaptic(false)
                    onCycleFan()
                },
                containerColor = palette.keySurface,
                borderColor = palette.hairlineBorder,
                contentDesc = strings.cdFanCycle,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("fan_speed_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.fanLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.fanLabel(acState.fanSpeed),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (acState.power) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    FanSpeedBars(
                        fanSpeed = acState.fanSpeed,
                        activeColor = activeAccent,
                        inactiveColor = palette.hairlineBorder,
                        powerOn = acState.power
                    )
                }
            }

            // Swing Toggle Tile
            val swingActive = acState.swing
            val swingBorder by animateColorAsState(
                targetValue = if (swingActive) activeAccent.copy(alpha = 0.55f) else palette.hairlineBorder,
                animationSpec = tween(200),
                label = "swing_border"
            )
            val swingBg by animateColorAsState(
                targetValue = if (swingActive) activeAccent.copy(alpha = 0.14f) else palette.keySurface,
                animationSpec = tween(200),
                label = "swing_bg"
            )

            TactileHardwareCard(
                onClick = {
                    triggerHaptic(false)
                    onToggleSwing()
                },
                containerColor = swingBg,
                borderColor = swingBorder,
                contentDesc = strings.cdSwingToggle,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("swing_toggle_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.swingLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (swingActive) strings.swingOn else strings.swingOff,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (swingActive) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = null,
                        tint = if (swingActive) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PowerTactileButton(
    isPowerOn: Boolean,
    label: String,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRemotePalette.current
    val containerColor by animateColorAsState(
        targetValue = if (isPowerOn) palette.powerOn.copy(alpha = 0.18f) else palette.keySurfaceElevated,
        animationSpec = tween(220),
        label = "power_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPowerOn) palette.powerOn.copy(alpha = 0.72f) else palette.hairlineBorder,
        animationSpec = tween(220),
        label = "power_border"
    )
    val contentTint by animateColorAsState(
        targetValue = if (isPowerOn) palette.powerOn else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(220),
        label = "power_tint"
    )

    TactileHardwareCard(
        onClick = onClick,
        containerColor = containerColor,
        borderColor = borderColor,
        shape = RoundedCornerShape(24.dp),
        contentDesc = contentDesc,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.PowerSettingsNew,
                contentDescription = null,
                tint = contentTint,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentTint,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TempStepButton(
    icon: ImageVector,
    contentDesc: String,
    atLimit: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "temp_step_scale"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        color = Color.Transparent,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
            }
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (atLimit) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                } else if (isPressed) {
                    accentColor
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun HardwareKeyTile(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    isHighlighted: Boolean,
    accentColor: Color,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRemotePalette.current
    val bgColor by animateColorAsState(
        targetValue = if (isHighlighted) accentColor.copy(alpha = 0.16f) else palette.keySurface,
        animationSpec = tween(200),
        label = "tile_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isHighlighted) accentColor.copy(alpha = 0.62f) else palette.hairlineBorder,
        animationSpec = tween(200),
        label = "tile_border"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isHighlighted) accentColor else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(200),
        label = "tile_icon"
    )

    TactileHardwareCard(
        onClick = onClick,
        containerColor = bgColor,
        borderColor = borderColor,
        contentDesc = contentDesc,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (isHighlighted) accentColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TactileHardwareCard(
    onClick: () -> Unit,
    containerColor: Color,
    borderColor: Color,
    contentDesc: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "hardware_key_scale"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
            }
    ) {
        content()
    }
}
