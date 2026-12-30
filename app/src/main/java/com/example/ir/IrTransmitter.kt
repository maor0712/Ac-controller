package com.example.ir

import android.content.Context
import android.hardware.ConsumerIrManager

data class IrHardwareStatus(
    val hasIrEmitter: Boolean,
    val supports38kHz: Boolean,
    val carrierRangeSummary: String?
)

sealed interface IrTransmitResult {
    val frame: EncodedIrFrame

    data class Success(override val frame: EncodedIrFrame) : IrTransmitResult
    data class NoHardware(override val frame: EncodedIrFrame) : IrTransmitResult
    data class Error(
        val reason: String,
        override val frame: EncodedIrFrame
    ) : IrTransmitResult
}

interface IrTransmitter {
    val hardwareStatus: IrHardwareStatus
    fun encodeOnly(state: AcState): EncodedIrFrame
    fun transmit(state: AcState): IrTransmitResult
}

class AndroidIrTransmitter(
    context: Context,
    private val encoders: Map<AcProtocol, IrProtocolEncoder> = mapOf(
        AcProtocol.GREE to GreeIrEncoder(),
        AcProtocol.ELECTRA_AUX to ElectraAuxIrEncoder()
    )
) : IrTransmitter {

    private val irManager: ConsumerIrManager? = runCatching {
        context.applicationContext.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
    }.getOrNull()

    override val hardwareStatus: IrHardwareStatus = probeHardware()

    private fun probeHardware(): IrHardwareStatus {
        val manager = irManager ?: return IrHardwareStatus(
            hasIrEmitter = false,
            supports38kHz = false,
            carrierRangeSummary = null
        )

        val hasEmitter = runCatching { manager.hasIrEmitter() }.getOrDefault(false)
        if (!hasEmitter) {
            return IrHardwareStatus(
                hasIrEmitter = false,
                supports38kHz = false,
                carrierRangeSummary = null
            )
        }

        val ranges = runCatching { manager.carrierFrequencies }.getOrNull().orEmpty()
        val supports38k = if (ranges.isEmpty()) {
            true
        } else {
            ranges.any { range ->
                AcState.CARRIER_FREQUENCY_HZ in range.minFrequency..range.maxFrequency
            }
        }
        val summary = if (ranges.isNotEmpty()) {
            val minKhz = ranges.minOf { it.minFrequency } / 1000
            val maxKhz = ranges.maxOf { it.maxFrequency } / 1000
            "${minKhz}–${maxKhz} kHz"
        } else {
            "38 kHz"
        }

        return IrHardwareStatus(
            hasIrEmitter = true,
            supports38kHz = supports38k,
            carrierRangeSummary = summary
        )
    }

    override fun encodeOnly(state: AcState): EncodedIrFrame {
        val encoder = encoders[state.protocol] ?: GreeIrEncoder()
        return encoder.encode(state)
    }

    override fun transmit(state: AcState): IrTransmitResult {
        val frame = encodeOnly(state)
        val manager = irManager
        if (manager == null || !hardwareStatus.hasIrEmitter) {
            return IrTransmitResult.NoHardware(frame)
        }

        return try {
            manager.transmit(frame.carrierFrequencyHz, frame.pattern)
            IrTransmitResult.Success(frame)
        } catch (e: SecurityException) {
            IrTransmitResult.Error(e.message ?: "TRANSMIT_IR permission denied", frame)
        } catch (e: RuntimeException) {
            IrTransmitResult.Error(e.message ?: "IR transmit failed", frame)
        }
    }
}
