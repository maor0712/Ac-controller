package com.example.ui

import androidx.compose.runtime.Immutable
import com.example.ir.AcMode
import com.example.ir.AcProtocol
import com.example.ir.AppLanguage
import com.example.ir.FanSpeed

@Immutable
data class RemoteStrings(
    val appTitle: String,
    val irStatusReady: String,
    val irStatusMissing: String,
    val irStatusTransmitting: String,
    val protocolGreeShort: String,
    val protocolGreeName: String,
    val protocolGreeDesc: String,
    val protocolElectraShort: String,
    val protocolElectraName: String,
    val protocolElectraDesc: String,
    val powerOn: String,
    val powerOff: String,
    val powerButton: String,
    val tempUpCd: String,
    val tempDownCd: String,
    val modeAuto: String,
    val modeCool: String,
    val modeDry: String,
    val modeFan: String,
    val modeHeat: String,
    val modeCycle: String,
    val fanLabel: String,
    val fanAuto: String,
    val fanLow: String,
    val fanMedium: String,
    val fanHigh: String,
    val swingLabel: String,
    val swingOn: String,
    val swingOff: String,
    val settingsTitle: String,
    val protocolSectionTitle: String,
    val languageLabel: String,
    val sendTestSignal: String,
    val telemetryTitle: String,
    val telemetryBytesLabel: String,
    val telemetryPulsesLabel: String,
    val telemetryDurationLabel: String,
    val noIrBannerTitle: String,
    val noIrBannerDesc: String,
    val cdProtocolSelector: String,
    val cdPowerButton: String,
    val cdCoolQuick: String,
    val cdHeatQuick: String,
    val cdModeCycle: String,
    val cdFanCycle: String,
    val cdSwingToggle: String
) {
    fun modeLabel(mode: AcMode): String = when (mode) {
        AcMode.AUTO -> modeAuto
        AcMode.COOL -> modeCool
        AcMode.DRY -> modeDry
        AcMode.FAN -> modeFan
        AcMode.HEAT -> modeHeat
    }

    fun fanLabel(speed: FanSpeed): String = when (speed) {
        FanSpeed.AUTO -> fanAuto
        FanSpeed.LOW -> fanLow
        FanSpeed.MEDIUM -> fanMedium
        FanSpeed.HIGH -> fanHigh
    }

    fun protocolShort(protocol: AcProtocol): String = when (protocol) {
        AcProtocol.GREE -> protocolGreeShort
        AcProtocol.ELECTRA_AUX -> protocolElectraShort
    }

    companion object {
        fun forLanguage(language: AppLanguage): RemoteStrings = when (language) {
            AppLanguage.ENGLISH -> English
            AppLanguage.HEBREW -> Hebrew
        }

        private val English = RemoteStrings(
            appTitle = "Tadiran IR",
            irStatusReady = "IR Ready · 38 kHz",
            irStatusMissing = "No IR Blaster",
            irStatusTransmitting = "TX 38 kHz",
            protocolGreeShort = "Gree · Alpha",
            protocolGreeName = "Profile A · Gree",
            protocolGreeDesc = "Tadiran Alpha, Supreme & newer models · 35+32 bit (9000/4500µs)",
            protocolElectraShort = "Electra · Classic",
            protocolElectraName = "Profile B · Electra / AUX",
            protocolElectraDesc = "Older & classic Tadiran models · 104-bit full-state frame (38 kHz)",
            powerOn = "ACTIVE",
            powerOff = "STANDBY",
            powerButton = "Power",
            tempUpCd = "Increase temperature",
            tempDownCd = "Decrease temperature",
            modeAuto = "Auto",
            modeCool = "Cool",
            modeDry = "Dry",
            modeFan = "Fan",
            modeHeat = "Heat",
            modeCycle = "Mode",
            fanLabel = "Fan Speed",
            fanAuto = "Auto",
            fanLow = "Low",
            fanMedium = "Med",
            fanHigh = "High",
            swingLabel = "Swing",
            swingOn = "On",
            swingOff = "Off",
            settingsTitle = "Protocol & IR Settings",
            protocolSectionTitle = "Tadiran OEM Protocol",
            languageLabel = "Display Language",
            sendTestSignal = "Send Test 38 kHz Signal",
            telemetryTitle = "Encoded 38 kHz Frame",
            telemetryBytesLabel = "Frame",
            telemetryPulsesLabel = "Pulses",
            telemetryDurationLabel = "Length",
            noIrBannerTitle = "No IR Blaster detected",
            noIrBannerDesc = "Frames are encoded at 38 kHz, but hardware transmission needs an IR emitter.",
            cdProtocolSelector = "Open Tadiran IR protocol selector",
            cdPowerButton = "Toggle air conditioner power",
            cdCoolQuick = "Quick Cool mode",
            cdHeatQuick = "Quick Heat mode",
            cdModeCycle = "Cycle operating mode",
            cdFanCycle = "Cycle fan speed",
            cdSwingToggle = "Toggle vertical louver swing"
        )

        private val Hebrew = RemoteStrings(
            appTitle = "תדיראן IR",
            irStatusReady = "IR מוכן · 38 kHz",
            irStatusMissing = "אין משדר IR",
            irStatusTransmitting = "משדר 38 kHz",
            protocolGreeShort = "Gree · אלפא",
            protocolGreeName = "פרופיל A · Gree",
            protocolGreeDesc = "תדיראן אלפא, סופרים ודגמים חדשים · 35+32 סיביות (9000/4500µs)",
            protocolElectraShort = "Electra · קלאסי",
            protocolElectraName = "פרופיל B · Electra / AUX",
            protocolElectraDesc = "דגמי תדיראן קלאסיים וישנים · מסגרת 104 סיביות (38 kHz)",
            powerOn = "פועל",
            powerOff = "כבוי",
            powerButton = "הפעלה",
            tempUpCd = "העלאת טמפרטורה",
            tempDownCd = "הורדת טמפרטורה",
            modeAuto = "אוטומטי",
            modeCool = "קירור",
            modeDry = "ייבוש",
            modeFan = "אוורור",
            modeHeat = "חימום",
            modeCycle = "מצב",
            fanLabel = "מאוורר",
            fanAuto = "אוטומטי",
            fanLow = "נמוך",
            fanMedium = "בינוני",
            fanHigh = "גבוה",
            swingLabel = "תריס",
            swingOn = "פועל",
            swingOff = "כבוי",
            settingsTitle = "פרוטוקול IR והגדרות",
            protocolSectionTitle = "פרוטוקול תדיראן (OEM)",
            languageLabel = "שפת תצוגה",
            sendTestSignal = "שדר אות בדיקה 38 kHz",
            telemetryTitle = "מסגרת IR מקודדת (38 kHz)",
            telemetryBytesLabel = "בתים",
            telemetryPulsesLabel = "פולסים",
            telemetryDurationLabel = "משך",
            noIrBannerTitle = "לא זוהה משדר IR במכשיר",
            noIrBannerDesc = "האותות מקודדים בתדר 38 kHz, אך שידור פיזי דורש משדר אינפרה-אדום מובנה.",
            cdProtocolSelector = "פתיחת בורר פרוטוקול תדיראן",
            cdPowerButton = "הפעלה או כיבוי של המזגן",
            cdCoolQuick = "מעבר מהיר לקירור",
            cdHeatQuick = "מעבר מהיר לחימום",
            cdModeCycle = "החלפת מצב פעולה",
            cdFanCycle = "החלפת עוצמת מאוורר",
            cdSwingToggle = "הפעלה או כיבוי של תנועת תריס"
        )
    }
}
