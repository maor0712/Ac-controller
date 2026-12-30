package com.example.ir

interface IrProtocolEncoder {
    val protocol: AcProtocol
    fun encode(state: AcState): EncodedIrFrame
}

/**
 * Profile A: Gree-based IR protocol used in Tadiran Alpha, Supreme, Swift, and newer OEM models.
 *
 * Frame timing at 38 kHz:
 * - Header: 9000 us mark, 4500 us space
 * - Block 1: 32 data bits (bytes 0..3, LSB-first) + 3 fixed footer bits (0, 1, 0) = 35 bits
 * - Inter-block gap: 620 us mark, 19980 us space
 * - Block 2: 32 data bits (bytes 4..7, LSB-first) = 32 bits
 * - Bit mark: 620 us; Logical '1' space: 1600 us; Logical '0' space: 540 us
 * - Trailer: 620 us mark, 40000 us space
 */
class GreeIrEncoder : IrProtocolEncoder {

    override val protocol: AcProtocol = AcProtocol.GREE

    override fun encode(state: AcState): EncodedIrFrame {
        val bytes = buildStateBytes(state)
        val pulses = ArrayList<Int>(140)

        // Header mark & space
        pulses.add(HEADER_MARK_US)
        pulses.add(HEADER_SPACE_US)

        // Block 1: Bytes 0..3 (32 bits, LSB-first)
        for (i in 0..3) {
            appendByteLsbFirst(pulses, bytes[i].toInt() and 0xFF)
        }

        // 3-bit Gree block-1 footer: 0, 1, 0 (0b010)
        appendBit(pulses, 0)
        appendBit(pulses, 1)
        appendBit(pulses, 0)

        // Inter-block separator
        pulses.add(BIT_MARK_US)
        pulses.add(MESSAGE_SPACE_US)

        // Block 2: Bytes 4..7 (32 bits, LSB-first)
        for (i in 4..7) {
            appendByteLsbFirst(pulses, bytes[i].toInt() and 0xFF)
        }

        // Trailing mark + quiet space (even length for broad HAL compatibility)
        pulses.add(BIT_MARK_US)
        pulses.add(TRAILING_SPACE_US)

        val pattern = pulses.toIntArray()
        val duration = pattern.fold(0L) { acc, us -> acc + us.toLong() }

        return EncodedIrFrame(
            protocol = protocol,
            carrierFrequencyHz = AcState.CARRIER_FREQUENCY_HZ,
            pattern = pattern,
            rawBytes = bytes,
            bitCount = TOTAL_BITS,
            durationMicros = duration
        )
    }

    internal fun buildStateBytes(state: AcState): ByteArray {
        val modeCode = when (state.mode) {
            AcMode.AUTO -> 0
            AcMode.COOL -> 1
            AcMode.DRY -> 2
            AcMode.FAN -> 3
            AcMode.HEAT -> 4
        }
        val powerBit = if (state.power) 1 else 0
        val fanCode = when (state.fanSpeed) {
            FanSpeed.AUTO -> 0
            FanSpeed.LOW -> 1
            FanSpeed.MEDIUM -> 2
            FanSpeed.HIGH -> 3
        }
        val swingBit = if (state.swing) 1 else 0

        val byte0 = (modeCode and 0x07) or
            (powerBit shl 3) or
            ((fanCode and 0x03) shl 4) or
            (swingBit shl 6)

        val tempOffset = (state.clampedTemp - AcState.MIN_TEMP) and 0x0F
        val byte1 = tempOffset

        // Bit 5 enables the indoor unit LED display (standard Gree remote default)
        val byte2 = 0x20

        // Fixed Gree frame signature in upper nibble (0b0101_0000)
        val byte3 = 0x50

        // Vertical louver auto-swing control in block 2
        val byte4 = if (state.swing) 0x01 else 0x00
        val byte5 = 0x00
        val byte6 = 0x00

        // Standard Gree 4-bit checksum stored in upper nibble of byte 7
        val checksumNibble = (
            (byte0 and 0x0F) +
                (byte1 and 0x0F) +
                (byte2 and 0x0F) +
                (byte3 and 0x0F) +
                ((byte4 ushr 4) and 0x0F) +
                ((byte5 ushr 4) and 0x0F) +
                ((byte6 ushr 4) and 0x0F) +
                10
            ) and 0x0F
        val byte7 = (checksumNibble shl 4) and 0xF0

        return byteArrayOf(
            byte0.toByte(),
            byte1.toByte(),
            byte2.toByte(),
            byte3.toByte(),
            byte4.toByte(),
            byte5.toByte(),
            byte6.toByte(),
            byte7.toByte()
        )
    }

    private fun appendByteLsbFirst(pulses: MutableList<Int>, value: Int) {
        for (bitIndex in 0 until 8) {
            appendBit(pulses, (value ushr bitIndex) and 0x01)
        }
    }

    private fun appendBit(pulses: MutableList<Int>, bit: Int) {
        pulses.add(BIT_MARK_US)
        pulses.add(if (bit == 1) ONE_SPACE_US else ZERO_SPACE_US)
    }

    companion object {
        const val HEADER_MARK_US = 9000
        const val HEADER_SPACE_US = 4500
        const val BIT_MARK_US = 620
        const val ONE_SPACE_US = 1600
        const val ZERO_SPACE_US = 540
        const val MESSAGE_SPACE_US = 19980
        const val TRAILING_SPACE_US = 40000
        const val TOTAL_BITS = 67 // 35 bits + 32 bits
    }
}

/**
 * Profile B: Electra / AUX 13-byte (104-bit) 38 kHz IR protocol used in classic / older Tadiran units.
 *
 * Frame timing at 38 kHz:
 * - Header: 9000 us mark, 4500 us space
 * - Payload: 13 bytes (104 bits, LSB-first), Byte 0 = 0xC3, Byte 12 = sum(Bytes 0..11) & 0xFF
 * - Bit mark: 560 us; Logical '1' space: 1690 us; Logical '0' space: 560 us
 * - Trailer: 560 us mark, 40000 us space
 */
class ElectraAuxIrEncoder : IrProtocolEncoder {

    override val protocol: AcProtocol = AcProtocol.ELECTRA_AUX

    override fun encode(state: AcState): EncodedIrFrame {
        val bytes = buildStateBytes(state)
        val pulses = ArrayList<Int>(212)

        // Header mark & space
        pulses.add(HEADER_MARK_US)
        pulses.add(HEADER_SPACE_US)

        // 13 bytes = 104 bits, LSB-first
        for (byte in bytes) {
            appendByteLsbFirst(pulses, byte.toInt() and 0xFF)
        }

        // Trailing mark + quiet space
        pulses.add(BIT_MARK_US)
        pulses.add(TRAILING_SPACE_US)

        val pattern = pulses.toIntArray()
        val duration = pattern.fold(0L) { acc, us -> acc + us.toLong() }

        return EncodedIrFrame(
            protocol = protocol,
            carrierFrequencyHz = AcState.CARRIER_FREQUENCY_HZ,
            pattern = pattern,
            rawBytes = bytes,
            bitCount = TOTAL_BITS,
            durationMicros = duration
        )
    }

    internal fun buildStateBytes(state: AcState): ByteArray {
        val bytes = IntArray(FRAME_BYTES)

        // Byte 0: Fixed Electra / AUX header signature
        bytes[0] = HEADER_SIGNATURE

        // Byte 1: Bits 3..7 = (temp - 8), Bits 0..2 = Vertical swing (0b000 = On, 0b111 = Off)
        val tempField = (state.clampedTemp - TEMP_OFFSET) and 0x1F
        val swingVField = if (state.swing) 0x00 else 0x07
        bytes[1] = (tempField shl 3) or swingVField

        // Byte 2: Bits 5..7 = Horizontal swing off (0b111)
        bytes[2] = 0xE0

        // Byte 4: Bits 5..7 = Fan speed (Auto=5, Low=3, Med=2, High=1)
        val fanCode = when (state.fanSpeed) {
            FanSpeed.AUTO -> 5
            FanSpeed.LOW -> 3
            FanSpeed.MEDIUM -> 2
            FanSpeed.HIGH -> 1
        }
        bytes[4] = (fanCode and 0x07) shl 5

        // Byte 6: Bits 5..7 = Mode (Auto=0, Cool=1, Dry=2, Heat=4, Fan=6)
        val modeCode = when (state.mode) {
            AcMode.AUTO -> 0
            AcMode.COOL -> 1
            AcMode.DRY -> 2
            AcMode.HEAT -> 4
            AcMode.FAN -> 6
        }
        bytes[6] = (modeCode and 0x07) shl 5

        // Byte 9: Bit 5 = Power (1 = On, 0 = Off)
        bytes[9] = if (state.power) 0x20 else 0x00

        // Byte 11: Indoor unit LED / standard control flag
        bytes[11] = 0x08

        // Byte 12: 8-bit additive checksum of bytes 0..11
        var sum = 0
        for (i in 0 until FRAME_BYTES - 1) {
            sum += bytes[i]
        }
        bytes[12] = sum and 0xFF

        return ByteArray(FRAME_BYTES) { idx -> bytes[idx].toByte() }
    }

    private fun appendByteLsbFirst(pulses: MutableList<Int>, value: Int) {
        for (bitIndex in 0 until 8) {
            pulses.add(BIT_MARK_US)
            val isOne = ((value ushr bitIndex) and 0x01) == 1
            pulses.add(if (isOne) ONE_SPACE_US else ZERO_SPACE_US)
        }
    }

    companion object {
        const val HEADER_MARK_US = 9000
        const val HEADER_SPACE_US = 4500
        const val BIT_MARK_US = 560
        const val ONE_SPACE_US = 1690
        const val ZERO_SPACE_US = 560
        const val TRAILING_SPACE_US = 40000
        const val HEADER_SIGNATURE = 0xC3
        const val TEMP_OFFSET = 8
        const val FRAME_BYTES = 13
        const val TOTAL_BITS = FRAME_BYTES * 8 // 104 bits
    }
}
