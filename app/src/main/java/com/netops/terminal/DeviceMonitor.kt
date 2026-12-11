package com.netops.terminal

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

 data class MonitorResult(val online: Boolean, val latencyMs: Long?, val detail: String)

class DeviceMonitor {
    suspend fun check(device: DeviceProfile, timeoutMs: Int = 2500): MonitorResult = withContext(Dispatchers.IO) {
        val start = System.nanoTime()
        try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(device.host, device.port), timeoutMs)
            }
            val ms = (System.nanoTime() - start) / 1_000_000
            MonitorResult(true, ms, "TCP ${device.port} reachable")
        } catch (e: Exception) {
            MonitorResult(false, null, e.message ?: "Connection failed")
        }
    }
}
