package ai.venice.blespam

import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.os.ParcelUuid
import java.util.UUID

data class Device(val mac: String, val name: String, val rssi: Int, val family: Payloads.Family) {
    val label: String get() = name.ifBlank { "sem nome" }

    companion object {
        fun from(r: ScanResult): Device {
            val rec = r.scanRecord
            val m = rec?.manufacturerSpecificData
            val fam = when {
                m?.get(0x004C) != null -> Payloads.Family.APPLE
                m?.get(0x0075) != null -> Payloads.Family.SAMSUNG
                m?.get(0x00E0) != null -> Payloads.Family.FASTPAIR
                rec?.serviceData?.containsKey(ParcelUuid(UUID.fromString(Payloads.FASTPAIR_UUID))) == true ->
                    Payloads.Family.FASTPAIR
                else -> Payloads.Family.FLOOD
            }
            return Device(r.device.address, rec?.deviceName ?: "", r.rssi, fam)
        }
    }
}

class BleScan(
    private val adapter: BluetoothAdapter,
    private val onDevice: (Device) -> Unit,
    private val onLog: (String, String) -> Unit
) {
    private val scanner = adapter.bluetoothLeScanner

    private val cb = object : ScanCallback() {
        override fun onScanResult(type: Int, result: ScanResult) = onDevice(Device.from(result))
        override fun onScanFailed(e: Int) = onLog("r", "scan falhou: $e")
    }

    fun start() {
        val s = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()
        runCatching { scanner?.startScan(null, s, cb) }
            .onSuccess { onLog("g", "hci_le_set_scan_enable(1)") }
            .onFailure { onLog("r", "sem scanner: ${it.message}") }
    }

    fun stop() = runCatching { scanner?.stopScan(cb) }.let { }
}
