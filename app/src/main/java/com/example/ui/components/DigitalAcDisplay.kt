package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ir.AcMode
import com.example.ir.AcProtocol
import com.example.ir.AcState
import com.example.ir.FanSpeed
import com.example.ui.RemoteStrings
import com.example.ui.theme.LocalRemotePalette
import com.example.ui.theme.SpaceGroteskFontFamily

fun iconForAcMode(mode: AcMode): ImageVector = when (mode) {
    AcMode.COOL -> Icons.Rounded.AcUnit
    AcMode.HEAT -> Icons.Rounded.WbSunny
    AcMode.DRY -> Icons.Rounded.WaterDrop
    AcMode.FAN -> Icons.Rounded.Air
    AcMode.AUTO -> Icons.Rounded.AutoAwesome
}

@Composable
fun DigitalAcDisplay(
    acState: AcState,
    isTransmitting: Boolean,
    strings: RemoteStrings,
    modifier: Modifier = Modifier
) {
    val palette = LocalRemotePalette.current
    val targetAccent = palette.accentForMode(acState.mode, acState.power)
    val accentColor by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(durationMillis = 280),
        label = "display_accent"
    )
    val irPulseAlpha by animateFloatAsState(
        targetValue = if (isTransmitting) 1f else 0.18f,
        animationSpec = tween(durationMillis = 150),
        label = "ir_led_alpha"
    )
    val borderColor by animateColorAsState(
        targetValue = if (acState.power) accentColor.copy(alpha = 0.38f) else palette.hairlineBorder,
        animationSpec = tween(durationMillis = 280),
        label = "display_border"
    )

    val tempFraction by animateFloatAsState(
        targetValue = (acState.clampedTemp - AcState.MIN_TEMP).toFloat() /
            (AcState.MAX_TEMP - AcState.MIN_TEMP).toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "temp_bar_fraction"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ac_digital_display")
            .semantics(mergeDescendants = false) {},
        shape = RoundedCornerShape(28.dp),
        color = palette.displayGlass,
        border = BorderStroke(1.2.dp, borderColor),
        tonalElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Subtle radial ambient glow behind temperature readout
                    val glowAlpha = if (acState.power) 0.18f else 0.04f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = glowAlpha),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.44f),
                            radius = size.minDimension * 0.72f
                        )
                    )
                    // Subtle top-right IR emitter flash halo when transmitting
                    if (irPulseAlpha > 0.25f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.irTransmit.copy(alpha = irPulseAlpha * 0.22f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, 0f),
                                radius = size.width * 0.42f
                            )
                        )
                    }
                }
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top LCD Status Strip: Power Pill + Mode Pill + IR Pulse LED
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Power Status Badge
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (acState.power) {
                            accentColor.copy(alpha = 0.16f)
                        } else {
                            palette.keySurface.copy(alpha = 0.85f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (acState.power) accentColor.copy(alpha = 0.45f) else palette.hairlineBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (acState.power) accentColor else MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = if (acState.power) strings.powerOn else strings.powerOff,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (acState.power) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("display_power_status")
                            )
                        }
                    }

                    // Active Mode Badge + Live IR TX Icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.testTag("display_mode_indicator")
                        ) {
                            Icon(
                                imageVector = iconForAcMode(acState.mode),
                                contentDescription = strings.modeLabel(acState.mode),
                                tint = if (acState.power) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.modeLabel(acState.mode),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (acState.power) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        Icon(
                            imageVector = Icons.Rounded.Sensors,
                            contentDescription = strings.irStatusTransmitting,
                            tint = palette.irTransmit.copy(alpha = irPulseAlpha),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Centerpiece Digital Temperature Readout (forced LTR so "24°C" stays crisp in Hebrew)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            AnimatedContent(
                                targetState = acState.clampedTemp,
                                transitionSpec = {
                                    if (targetState > initialState) {
                                        (slideInVertically { -it / 3 } + fadeIn(tween(150))) togetherWith
                                            (slideOutVertically { it / 3 } + fadeOut(tween(120)))
                                    } else {
                                        (slideInVertically { it / 3 } + fadeIn(tween(150))) togetherWith
                                            (slideOutVertically { -it / 3 } + fadeOut(tween(120)))
                                    }
                                },
                                label = "temp_number_anim"
                            ) { temp ->
                                Text(
                                    text = "$temp",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 76.sp,
                                        lineHeight = 78.sp
                                    ),
                                    color = if (acState.power) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                    },
                                    modifier = Modifier.testTag("display_temperature_value")
                                )
                            }
                            Text(
                                text = "°C",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = if (acState.power) {
                                    accentColor
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                },
                                modifier = Modifier.padding(top = 10.dp, start = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Precision Temperature Scale Track (16° .. 30°)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${AcState.MIN_TEMP}°",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TemperatureScaleBar(
                                fraction = tempFraction,
                                activeColor = accentColor,
                                trackColor = palette.hairlineBorder,
                                isActive = acState.power,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(12.dp)
                            )
                            Text(
                                text = "${AcState.MAX_TEMP}°",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Subtle Divider Line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.hairlineBorderSubtle)
                )

                // Bottom LCD Telemetry Row: Fan Speed Meter + Swing Status + Protocol Tag
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Fan Speed Visual Indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("display_fan_status")
                    ) {
                        FanSpeedBars(
                            fanSpeed = acState.fanSpeed,
                            activeColor = accentColor,
                            inactiveColor = palette.hairlineBorder,
                            powerOn = acState.power
                        )
                        Text(
                            text = "${strings.fanLabel}: ${strings.fanLabel(acState.fanSpeed)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (acState.power) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    // Swing + Protocol Micro-Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.testTag("display_swing_status")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = strings.swingLabel,
                                tint = if (acState.power && acState.swing) {
                                    accentColor
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (acState.swing) strings.swingOn else strings.swingOff,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (acState.power && acState.swing) {
                                    accentColor
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = when (acState.protocol) {
                                    AcProtocol.GREE -> "GREE"
                                    AcProtocol.ELECTRA_AUX -> "AUX"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TemperatureScaleBar(
    fraction: Float,
    activeColor: Color,
    trackColor: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val centerY = size.height / 2f
        val barHeight = 4.dp.toPx()
        val thumbRadius = 5.dp.toPx()
        val usableWidth = (size.width - thumbRadius * 2).coerceAtLeast(1f)
        val thumbX = thumbRadius + usableWidth * fraction.coerceIn(0f, 1f)

        // Background track
        drawLine(
            color = trackColor,
            start = Offset(thumbRadius, centerY),
            end = Offset(size.width - thumbRadius, centerY),
            strokeWidth = barHeight,
            cap = StrokeCap.Round
        )

        // Active fill bar
        drawLine(
            color = if (isActive) activeColor else activeColor.copy(alpha = 0.45f),
            start = Offset(thumbRadius, centerY),
            end = Offset(thumbX, centerY),
            strokeWidth = barHeight,
            cap = StrokeCap.Round
        )

        // Indicator dot
        drawCircle(
            color = if (isActive) activeColor else trackColor,
            radius = thumbRadius,
            center = Offset(thumbX, centerY)
        )
    }
}

@Composable
fun FanSpeedBars(
    fanSpeed: FanSpeed,
    activeColor: Color,
    inactiveColor: Color,
    powerOn: Boolean,
    modifier: Modifier = Modifier
) {
    val activeBars = when (fanSpeed) {
        FanSpeed.AUTO -> 3
        FanSpeed.LOW -> 1
        FanSpeed.MEDIUM -> 2
        FanSpeed.HIGH -> 3
    }
    val barColor = if (powerOn) activeColor else inactiveColor.copy(alpha = 0.7f)

    Canvas(
        modifier = modifier
            .width(18.dp)
            .height(14.dp)
    ) {
        val barCount = 3
        val gap = 2.5.dp.toPx()
        val barWidth = (size.width - gap * (barCount - 1)) / barCount
        for (i in 0 until barCount) {
            val heightFraction = (i + 1) / 3f
            val barH = size.height * (0.4f + 0.6f * heightFraction)
            val left = i * (barWidth + gap)
            val top = size.height - barH
            val isLit = i < activeBars
            val color = when {
                !isLit -> inactiveColor
                fanSpeed == FanSpeed.AUTO && powerOn -> barColor.copy(alpha = 0.65f + i * 0.15f)
                else -> barColor
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }
    }
}
