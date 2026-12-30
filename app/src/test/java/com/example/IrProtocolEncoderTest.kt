package com.example

import com.example.ir.AcMode
import com.example.ir.AcProtocol
import com.example.ir.AcState
import com.example.ir.ElectraAuxIrEncoder
import com.example.ir.FanSpeed
import com.example.ir.GreeIrEncoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IrProtocolEncoderTest {

    private val greeEncoder = GreeIrEncoder()
    private val electraEncoder = ElectraAuxIrEncoder()

    @Test
    fun greeEncoder_produces35Plus32BitFrameWith9000And4500Header() {
        val state = AcState(
            power = true,
            temperature = 24,
            mode = AcMode.COOL,
            fanSpeed = FanSpeed.HIGH,
            swing = true,
            protocol = AcProtocol.GREE
        )

        val frame = greeEncoder.encode(state)

        assertEquals(38000, frame.carrierFrequencyHz)
        assertEquals(67, frame.bitCount)
        // 2 header + 70 (35 bits) + 2 inter-block gap + 64 (32 bits) + 2 trailer = 140
        assertEquals(140, frame.pattern.size)
        assertEquals(9000, frame.pattern[0])
        assertEquals(4500, frame.pattern[1])
        // Inter-block gap after 35 bits (index 2 + 70 = 72)
        assertEquals(GreeIrEncoder.BIT_MARK_US, frame.pattern[72])
        assertEquals(GreeIrEncoder.MESSAGE_SPACE_US, frame.pattern[73])
        assertTrue(frame.pattern.all { it > 0 })

        // Verify byte 0: Cool(1) | Power(1<<3=8) | High(3<<4=48) | Swing(1<<6=64) = 121 (0x79)
        assertEquals(0x79, frame.rawBytes[0].toInt() and 0xFF)
        // Verify byte 1: 24 - 16 = 8
        assertEquals(0x08, frame.rawBytes[1].toInt() and 0xFF)
        // Verify byte 3 fixed signature
        assertEquals(0x50, frame.rawBytes[3].toInt() and 0xFF)
        // Verify byte 4 swing flag
        assertEquals(0x01, frame.rawBytes[4].toInt() and 0xFF)
    }

    @Test
    fun greeEncoder_checksumChangesWithTemperature() {
        val state20 = AcState(power = true, temperature = 20, mode = AcMode.HEAT)
        val state26 = AcState(power = true, temperature = 26, mode = AcMode.HEAT)

        val frame20 = greeEncoder.encode(state20)
        val frame26 = greeEncoder.encode(state26)

        val checksum20 = (frame20.rawBytes[7].toInt() ushr 4) and 0x0F
        val checksum26 = (frame26.rawBytes[7].toInt() ushr 4) and 0x0F
        assertEquals((checksum20 + 6) and 0x0F, checksum26)
    }

    @Test
    fun electraAuxEncoder_produces104BitFrameWithValidHeaderAndChecksum() {
        val state = AcState(
            power = true,
            temperature = 22,
            mode = AcMode.COOL,
            fanSpeed = FanSpeed.MEDIUM,
            swing = true,
            protocol = AcProtocol.ELECTRA_AUX
        )

        val frame = electraEncoder.encode(state)

        assertEquals(38000, frame.carrierFrequencyHz)
        assertEquals(104, frame.bitCount)
        // 2 header + 208 (104 bits) + 2 trailer = 212
        assertEquals(212, frame.pattern.size)
        assertEquals(9000, frame.pattern[0])
        assertEquals(4500, frame.pattern[1])
        assertTrue(frame.pattern.all { it > 0 })

        // Verify fixed 0xC3 header byte
        assertEquals(0xC3, frame.rawBytes[0].toInt() and 0xFF)
        // Verify power bit in byte 9
        assertEquals(0x20, frame.rawBytes[9].toInt() and 0xFF)

        // Verify 8-bit additive checksum in byte 12
        var sum = 0
        for (i in 0 until 12) {
            sum += frame.rawBytes[i].toInt() and 0xFF
        }
        assertEquals(sum and 0xFF, frame.rawBytes[12].toInt() and 0xFF)
    }

    @Test
    fun encoders_clampOutOfRangeTemperatures() {
        val tooCold = AcState(power = true, temperature = 10)
        val tooHot = AcState(power = true, temperature = 40)

        assertEquals(0x00, greeEncoder.encode(tooCold).rawBytes[1].toInt() and 0xFF)
        assertEquals(0x0E, greeEncoder.encode(tooHot).rawBytes[1].toInt() and 0xFF)

        // Electra temp field is (temp - 8) << 3 -> 16C = 8<<3 = 0x40, 30C = 22<<3 = 0xB0
        assertEquals(0x40, (electraEncoder.encode(tooCold).rawBytes[1].toInt() and 0xF8))
        assertEquals(0xB0, (electraEncoder.encode(tooHot).rawBytes[1].toInt() and 0xF8))
    }
}
