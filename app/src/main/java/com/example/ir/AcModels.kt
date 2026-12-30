package com.example.ir

enum class AcProtocol(val id: String) {
    GREE("gree"),
    ELECTRA_AUX("electra_aux");

    companion object {
        fun fromId(id: String?): AcProtocol =
            entries.firstOrNull { it.id == id } ?: GREE
    }
}

enum class AcMode(val id: String) {
    AUTO("auto"),
    COOL("cool"),
    DRY("dry"),
    FAN("fan"),
    HEAT("heat");

    fun next(): AcMode {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    companion object {
        fun fromId(id: String?): AcMode =
            entries.firstOrNull { it.id == id } ?: COOL
    }
}

enum class FanSpeed(val id: String) {
    AUTO("auto"),
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    fun next(): FanSpeed {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    companion object {
        fun fromId(id: String?): FanSpeed =
            entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    HEBREW("he");

    companion object {
        fun fromCode(code: String?): AppLanguage? =
            entries.firstOrNull { it.code == code }
    }
}

data class AcState(
    val power: Boolean = false,
    val temperature: Int = DEFAULT_TEMP,
    val mode: AcMode = AcMode.COOL,
    val fanSpeed: FanSpeed = FanSpeed.AUTO,
    val swing: Boolean = false,
    val protocol: AcProtocol = AcProtocol.GREE
) {
    val clampedTemp: Int
        get() = temperature.coerceIn(MIN_TEMP, MAX_TEMP)

    companion object {
        const val MIN_TEMP = 16
        const val MAX_TEMP = 30
        const val DEFAULT_TEMP = 24
        const val CARRIER_FREQUENCY_HZ = 38000
    }
}

data class EncodedIrFrame(
    val protocol: AcProtocol,
    val carrierFrequencyHz: Int,
    val pattern: IntArray,
    val rawBytes: ByteArray,
    val bitCount: Int,
    val durationMicros: Long
) {
    fun hexString(): String = rawBytes.joinToString(" ") { byte ->
        "%02X".format(byte.toInt() and 0xFF)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EncodedIrFrame) return false
        return protocol == other.protocol &&
            carrierFrequencyHz == other.carrierFrequencyHz &&
            pattern.contentEquals(other.pattern) &&
            rawBytes.contentEquals(other.rawBytes) &&
            bitCount == other.bitCount &&
            durationMicros == other.durationMicros
    }

    override fun hashCode(): Int {
        var result = protocol.hashCode()
        result = 31 * result + carrierFrequencyHz
        result = 31 * result + pattern.contentHashCode()
        result = 31 * result + rawBytes.contentHashCode()
        result = 31 * result + bitCount
        result = 31 * result + durationMicros.hashCode()
        return result
    }
}
