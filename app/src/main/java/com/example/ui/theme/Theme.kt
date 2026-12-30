package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.ir.AcMode

@Immutable
data class RemoteHardwarePalette(
    val chassisSurface: Color,
    val displayGlass: Color,
    val keySurface: Color,
    val keySurfaceElevated: Color,
    val hairlineBorder: Color,
    val hairlineBorderSubtle: Color,
    val coolAccent: Color,
    val heatAccent: Color,
    val dryAccent: Color,
    val fanAccent: Color,
    val autoAccent: Color,
    val standbyAccent: Color,
    val irReady: Color,
    val irMissing: Color,
    val irTransmit: Color,
    val powerOn: Color
) {
    fun accentForMode(mode: AcMode, powerOn: Boolean): Color {
        if (!powerOn) return standbyAccent
        return when (mode) {
            AcMode.COOL -> coolAccent
            AcMode.HEAT -> heatAccent
            AcMode.DRY -> dryAccent
            AcMode.FAN -> fanAccent
            AcMode.AUTO -> autoAccent
        }
    }
}

val DefaultDarkHardwarePalette = RemoteHardwarePalette(
    chassisSurface = ChassisSurface,
    displayGlass = DisplayGlassDark,
    keySurface = KeySurfaceDefault,
    keySurfaceElevated = KeySurfaceElevated,
    hairlineBorder = HairlineBorder,
    hairlineBorderSubtle = HairlineBorderSubtle,
    coolAccent = ModeCoolAccent,
    heatAccent = ModeHeatAccent,
    dryAccent = ModeDryAccent,
    fanAccent = ModeFanAccent,
    autoAccent = ModeAutoAccent,
    standbyAccent = ModeStandbyAccent,
    irReady = IrReadyGreen,
    irMissing = IrMissingAmber,
    irTransmit = IrTransmitPulse,
    powerOn = PowerOnGlow
)

val LocalRemotePalette = staticCompositionLocalOf { DefaultDarkHardwarePalette }

private val TadiranDarkColorScheme = darkColorScheme(
    primary = ModeCoolAccent,
    onPrimary = ObsidianBackground,
    primaryContainer = KeySurfaceElevated,
    onPrimaryContainer = InkPrimary,
    secondary = ModeHeatAccent,
    onSecondary = ObsidianBackground,
    secondaryContainer = KeySurfaceDefault,
    onSecondaryContainer = InkPrimary,
    tertiary = ModeAutoAccent,
    onTertiary = ObsidianBackground,
    background = ObsidianBackground,
    onBackground = InkPrimary,
    surface = ChassisSurface,
    onSurface = InkPrimary,
    surfaceVariant = KeySurfaceDefault,
    onSurfaceVariant = InkSecondary,
    outline = HairlineBorder,
    outlineVariant = HairlineBorderSubtle,
    error = ErrorCoral,
    onError = ObsidianBackground
)

@Composable
fun TadiranIrTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalRemotePalette provides DefaultDarkHardwarePalette) {
        MaterialTheme(
            colorScheme = TadiranDarkColorScheme,
            typography = TadiranTypography,
            content = content
        )
    }
}
